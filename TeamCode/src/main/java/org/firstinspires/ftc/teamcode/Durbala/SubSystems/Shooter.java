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

import org.firstinspires.ftc.teamcode.Durbala.Utils.Globals;
import org.firstinspires.ftc.teamcode.Durbala.Utils.Maths;

import dev.frozenmilk.dairy.cachinghardware.CachingDcMotorEx;
import dev.frozenmilk.dairy.cachinghardware.CachingServo;

@Configurable
public class Shooter {
    final TelemetryManager telemetryM;
    public CachingDcMotorEx shooter1, shooter2;
    VoltageSensor voltageSensorShooter;
    CachingServo stopper;
    Sensors sensors;
    public static double kP = 0.006, kV = 0.00037, kS = 0.042;
    public static double targetVel , error, pow;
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
        targetVel = Maths.calculateShooterRPM(distance) - test + Globals.Shooter.offset;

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
            double voltageScaling = 1.0;

            // Voltajul nu e în bulk read (~2-3 ms), așa că îl citim doar când trebuie.
            if (Globals.Toggle.voltage_comp) {
                double voltage = voltageSensorShooter.getVoltage();
                if (voltage > 0)
                    voltageScaling = Globals.nominalVoltage / voltage;
            }

            double feedForward = (kV * targetVel) + kS;
            double proportional = kP * (error);

            pow = (feedForward + proportional) * voltageScaling;
            Globals.Shooter.pow = pow;

            pow = Math.max(-1.0, Math.min(1.0, pow));
            power(pow);
        } else power(0);

        telemetryM.addData("Shooter Target Vel", targetVel);
        telemetryM.addData("Shooter Current Vel", vel);
        telemetryM.update();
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
        shooter1 = new CachingDcMotorEx (map.get(DcMotorEx.class, Globals.Hardware.motor_shooter1));
        shooter2 = new CachingDcMotorEx (map.get(DcMotorEx.class, Globals.Hardware.motor_shooter2));
        stopper = new CachingServo      (map.get(Servo.class, Globals.Hardware.servo_stopper));

        shooter1.setDirection           (DcMotorSimple.Direction.REVERSE);
        shooter1.setZeroPowerBehavior   (DcMotor.ZeroPowerBehavior.FLOAT);
        shooter1.setMode                (DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        shooter2.setDirection           (DcMotorSimple.Direction.FORWARD);
        shooter2.setZeroPowerBehavior   (DcMotor.ZeroPowerBehavior.FLOAT);
        shooter2.setMode                (DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        this.sensors = sensors;
        voltageSensorShooter = map.voltageSensor.iterator().next();

        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
        stopper.setPosition(stopperClose);

        state = State.Idle;
    }

}
