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
    private final ElapsedTime voltageTimer = new ElapsedTime();
    private double voltage = 0;

    private double voltageComp() {
        if (!Globals.Toggle.voltage_comp) return 1.0;

        if (voltage == 0 || voltageTimer.seconds() > 0.2) {
            voltage = voltageSensorShooter.getVoltage();
            voltageTimer.reset();
        }

        return Math.max(0.8, Math.min(1.25, Globals.nominalVoltage / voltage));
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
