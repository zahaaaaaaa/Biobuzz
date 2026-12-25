package org.firstinspires.ftc.teamcode.Durbala.SubSystems;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Durbala.Utils.Globals;
import org.firstinspires.ftc.teamcode.Durbala.Utils.Maths;

import java.util.Locale;

import dev.frozenmilk.dairy.cachinghardware.CachingDcMotorEx;
import dev.frozenmilk.dairy.cachinghardware.CachingServo;

@Configurable
public class Shooter {
    final TelemetryManager telemetryM;
    public CachingDcMotorEx shooter1, shooter2;
    VoltageSensor voltageSensorShooter;
    CachingServo stopper;
    Sensors sensors;
    public static double kP = 0.003, kV = 0.00039, kS = 0.065;
    public static double minPow = -1.0;
    public static double targetVel, error, pow;
    public static double test = 20;
    public static double stopperOpen = 0.365 , stopperClose = 0.5;
    public static boolean start = false;

    public enum State {
        Shoot,
        Idle,
    }
    public State state;

    public void update() {

        // TARGET ----------------------------------------------------

        double distance = (Globals.Toggle.sotm) ? Globals.distanceFromVirtualGoal : Globals.distanceFromGoal;
//        targetVel = Maths.calculateShooterRPM(distance) - test + Globals.Shooter.offset;

        double vel = velocity();
        error = targetVel - vel;

        Globals.Shooter.velocity = vel;
        Globals.Shooter.targetVel = targetVel;
        Globals.Shooter.error = error;

        // STATES ----------------------------------------------------

        switch (state) {

            case Shoot:

                start = true;
                stopper.setPosition(stopperOpen);

                if(sensors.stopperOpen())
                    Globals.Toggle.start_transfer = true;

                sensors.resetTransfer();

                break;

            case Idle:

                start = true;
                Globals.Toggle.start_transfer = false;
                stopper.setPosition(stopperClose);

                break;
        }

        // APLICARE PUTERE ----------------------------------------------------

        if (start) {
            double feedForward = ((kV * targetVel) + kS) * voltageComp();
            double proportional = kP * (error);

            pow = (feedForward + proportional);
            Globals.Shooter.pow = pow;

            pow = Math.max(minPow, Math.min(1.0, pow));
            power(pow);
        } else {
            power(pow);
        }

        telemetryM.addData("Shooter Target Vel", targetVel);
        telemetryM.addData("Shooter Current Vel", vel);
        telemetryM.update();
    }

    // VOLTAJ ----------------------------------------------------
    // kV si kS sunt tunate la Globals.nominalVoltage. Citirea costa timp, de asta e doar la 0.2 s.

    private final ElapsedTime voltageTimer = new ElapsedTime();
    private double voltage = 0;

    private double voltageComp() {
        if (!Globals.Toggle.voltage_comp) return 1.0;

        if (voltage == 0 || voltageTimer.seconds() > 0.2) {
            voltage = voltageSensorShooter.getVoltage();
            voltageTimer.reset();
        }

        // Limitat, ca o citire gresita sa nu dea volantul la maxim.
        return Math.max(0.8, Math.min(1.25, Globals.nominalVoltage / voltage));
    }

    // TUNNING ----------------------------------------------------
    // Gaseste singur kV, kS si voltajul la care au fost tunate. Se cheama in fiecare loop IN LOC de update(), nu impreuna cu el.
    // Daca hub-urile sunt pe BulkCachingMode.MANUAL, trebuie clearBulkCache() in fiecare loop.

    public enum TuneState {
        Start,
        Measure,
        Done,
        Error,
    }
    public TuneState tuneState = TuneState.Start;
    public String tuneStatus = "";

    public static double tuneMinPow = 0.50, tuneMaxPow = 0.75;
    public static int tunePoints = 6;
    public static double tuneWindow = 1.0;     // secunde pe care se face media vitezei
    public static double tuneTolerance = 2.0;  // tick/s intre doua medii la rand ca sa fie stabil
    public static double tuneTimeout = 30.0;   // secunde maxim pe o putere

    private final ElapsedTime windowTimer = new ElapsedTime(), pointTimer = new ElapsedTime();
    private double[] tunePow, tuneVel, tuneVolt;
    private int point, samples;
    private double velSum, voltSum, preciseVel, preciseVolt;

    public void tunning() {
        double vel = velocity();

        switch (tuneState) {

            case Start:

                stopper.setPosition(stopperClose);

                int n = Math.max(2, tunePoints);
                tunePow = new double[n];
                tuneVel = new double[n];
                tuneVolt = new double[n];
                for (int i = 0; i < n; i++)
                    tunePow[i] = tuneMinPow + i * (tuneMaxPow - tuneMinPow) / (n - 1);

                startPoint(0);
                tuneState = TuneState.Measure;

                break;

            case Measure:

                power(tunePow[point]);

                // Hub-ul citeste din 20 in 20, dar media pe o secunda ajunge la ~1 tick/s.
                velSum += vel; samples++;
                voltSum += voltageSensorShooter.getVoltage();

                if (windowTimer.seconds() < tuneWindow) break;

                double lastVel = preciseVel;
                preciseVel = velSum / samples;
                preciseVolt = voltSum / samples;
                resetWindow();

                if (preciseVel < 100) {
                    tuneError("Encoderul de la shooter1 nu citeste sau e invers (" + Math.round(preciseVel) + " tick/s)");
                } else if (Math.abs(preciseVel - lastVel) < tuneTolerance) {
                    tuneVel[point] = preciseVel;
                    tuneVolt[point] = preciseVolt;
                    if (point + 1 < tunePow.length) startPoint(point + 1);
                    else tuneFinish();
                } else if (pointTimer.seconds() > tuneTimeout) {
                    tuneError("Viteza nu se stabilizeaza, mareste tuneTolerance");
                }

                break;

            case Done:
            case Error:

                power(0);

                break;
        }

        if (tuneState == TuneState.Measure)
            tuneStatus = String.format(Locale.US, "Masor %d/%d, putere %.2f", point + 1, tunePow.length, tunePow[point]);

        telemetryM.addData("Tune Status", tuneStatus);
        telemetryM.addData("Tune Hub Vel", vel);
        telemetryM.addData("Tune Precise Vel", preciseVel);
        telemetryM.update();
    }

    private void startPoint(int i) {
        point = i;
        preciseVel = Double.NaN;
        pointTimer.reset();
        resetWindow();
    }

    private void resetWindow() {
        velSum = 0; voltSum = 0; samples = 0;
        windowTimer.reset();
    }

    private void tuneError(String message) {
        power(0);
        tuneStatus = "EROARE: " + message + ". kV si kS au ramas neschimbate.";
        tuneState = TuneState.Error;
    }

    // Dreapta care trece cel mai bine prin puncte: putere = kV * viteza + kS
    private void tuneFinish() {
        int n = tunePow.length;

        if (tuneVel[n - 1] - tuneVel[0] < 100) {
            tuneError("Viteza nu creste cu puterea");
            return;
        }

        // Bateria scade in timpul testului, asa ca aduc toate puterile la acelasi voltaj.
        double voltMean = 0;
        for (int i = 0; i < n; i++) voltMean += tuneVolt[i] / n;
        for (int i = 0; i < n; i++) tunePow[i] *= tuneVolt[i] / voltMean;

        double velMean = 0, powMean = 0;
        for (int i = 0; i < n; i++) {
            velMean += tuneVel[i] / n;
            powMean += tunePow[i] / n;
        }

        double cov = 0, var = 0;
        for (int i = 0; i < n; i++) {
            cov += (tuneVel[i] - velMean) * (tunePow[i] - powMean);
            var += (tuneVel[i] - velMean) * (tuneVel[i] - velMean);
        }

        double oldKV = kV, oldKS = kS;
        kV = cov / var;
        kS = powMean - kV * velMean;
        Globals.nominalVoltage = voltMean;

        double maxError = 0;
        for (int i = 0; i < n; i++)
            maxError = Math.max(maxError, Math.abs((tunePow[i] - kS) / kV - tuneVel[i]));

        power(0);
        tuneStatus = String.format(Locale.US,
                "GATA: kV = %.7f, kS = %.5f, nominalVoltage = %.2f\nvechi: kV = %.7f, kS = %.5f\nEroare maxima %.1f tick/s",
                kV, kS, voltMean, oldKV, oldKS, maxError);
        tuneState = TuneState.Done;
    }

    public boolean is_shooting() {
        return state == State.Shoot;
    }

    public void power(double pow) {
        shooter1.setPower(pow);
        shooter2.setPower(pow);
    }

    public double velocity() {
        return shooter1.getVelocity();
    }

    public Shooter(HardwareMap map, Sensors sensors) {
        shooter1   = new CachingDcMotorEx (map.get(DcMotorEx.class, Globals.Hardware.motor_shooter1));
        shooter2   = new CachingDcMotorEx (map.get(DcMotorEx.class, Globals.Hardware.motor_shooter2));
        stopper    = new CachingServo     (map.get(Servo.class,     Globals.Hardware.servo_stopper));
        telemetryM =                       PanelsTelemetry.INSTANCE.getTelemetry();

        shooter1.setDirection             (DcMotorSimple.Direction.REVERSE);
        shooter1.setZeroPowerBehavior     (DcMotor.ZeroPowerBehavior.FLOAT);
        shooter1.setMode                  (DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        shooter2.setDirection             (DcMotorSimple.Direction.FORWARD);
        shooter2.setZeroPowerBehavior     (DcMotor.ZeroPowerBehavior.FLOAT);
        shooter2.setMode                  (DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        stopper.setPosition               (stopperClose);

        this.sensors = sensors; state = State.Idle;
        voltageSensorShooter =           map.voltageSensor.iterator().next();
    }

}
