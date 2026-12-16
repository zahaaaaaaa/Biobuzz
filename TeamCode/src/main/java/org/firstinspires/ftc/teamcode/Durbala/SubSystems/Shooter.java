package org.firstinspires.ftc.teamcode.Durbala.SubSystems;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.Durbala.Utils.Globals;

import dev.frozenmilk.dairy.cachinghardware.CachingDcMotorEx;
import dev.frozenmilk.dairy.cachinghardware.CachingServo;

@Configurable
public class Shooter {
    final TelemetryManager telemetryM;
    public CachingDcMotorEx shooter1, shooter2;
    CachingServo stopper;
    Sensors sensors;
    public static double kP = 0.009, kV = 0.00037, kS = 0.042;
    public static double targetVel , error, pow;
    public static double stopperOpen = 0.34 , stopperClose = 0.0;
    public static double test = 20.0;
    public double shooterWorldX , shooterWorldY;
    public static boolean start = false;
    double xGoal, yGoal;
    VoltageSensor voltageSensorShooter;
    public static double sotmGain = 1.0;
    public static int SOTM_ITERATIONS = 3;
    public enum State {
        Shoot,
        Idle,
    }
    public State state;

    public void update(double x, double y, double vx, double vy, double vh, double heading) {

        shooterWorldX = x + (Globals.shooterOffset * Math.cos(heading));
        shooterWorldY = y + (Globals.shooterOffset * Math.sin(heading));

        Pose selectedGoal = Globals.getSelectedGoal(Globals.alliance,new Pose(x,y));
        xGoal = selectedGoal.x();
        yGoal = selectedGoal.y();

        // CALCULE SOTM ----------------------------------------------------

        if (Globals.sotmActive) {
            double cleanVx = (Math.abs(vx) < Globals.deadBandShooter) ? 0.0 : vx;
            double cleanVy = (Math.abs(vy) < Globals.deadBandShooter) ? 0.0 : vy;
            double cleanVh = (Math.abs(vh) < Globals.deadBandShooter) ? 0.0 : vh;

            double rotationalVx = -cleanVh * Globals.shooterOffset * Math.sin(heading);
            double rotationalVy = cleanVh * Globals.shooterOffset * Math.cos(heading);

            double shooterVx = cleanVx + rotationalVx;
            double shooterVy = cleanVy + rotationalVy;

            double dist = Math.hypot(xGoal - shooterWorldX, yGoal - shooterWorldY);
            double predRobotX = shooterWorldX;
            double predRobotY = shooterWorldY;

            for (int i = 0; i < SOTM_ITERATIONS; i++) {
                double timeToGoal = Globals.getTimeOfFlight(dist) * sotmGain;
                predRobotX = shooterWorldX + (shooterVx * timeToGoal);
                predRobotY = shooterWorldY + (shooterVy * timeToGoal);
                dist = Math.hypot(xGoal - predRobotX, yGoal - predRobotY);
            }

            Globals.predRobotX = predRobotX;
            Globals.predRobotY = predRobotY;
            Globals.virtualDistanceFromGoal = dist;

            targetVel = calculateShooterRPM(Globals.virtualDistanceFromGoal) - 20;
        } else {
            Globals.distanceFromGoal = Math.hypot(xGoal - shooterWorldX, yGoal - shooterWorldY);
            targetVel = calculateShooterRPM(Globals.distanceFromGoal) - test + Globals.offset_shooter;
        }

        double vel = velocity();
        error = targetVel - vel;

        Globals.Shooter.velocity = vel;
        Globals.Shooter.targetVelocity = targetVel;
        Globals.Shooter.error = error;

        // STATES ----------------------------------------------------

        switch (state) {

            case Shoot:

                start = true;
                Globals.pre_spin = false;
                stopper.setPosition(stopperOpen);

                if(sensors.stopperOpen())
                    Globals.start_transfer = true;

                sensors.resetTransfer();

                break;

            case Idle:

                start = true;
                Globals.start_transfer = false;
                Globals.pre_spin = true;
                stopper.setPosition(stopperClose);

                break;
        }

        // APLICARE PUTERE ----------------------------------------------------

        if (start) {
            double voltageScaling = 1.0;

            if (Globals.usingVoltageComp)
                voltageScaling = Globals.nominalVoltage / voltageSensorShooter.getVoltage();

//            if (Globals.usingVoltageComp) {
//                double voltage = voltageSensorShooter.getVoltage();
//                if (voltage < Globals.nominalVoltage)
//                    voltageScaling = Globals.nominalVoltage / voltage;
//            }

            Globals.voltage_scaling = voltageScaling;

            double feedForward = (kV * targetVel) + kS;
            feedForward *= voltageScaling;
            double proportional = kP * (error);

            Globals.voltageshooter = voltageSensorShooter.getVoltage();

            pow = (feedForward + proportional);
            Globals.Shooter.pow = pow;

            pow = Math.max(-1.0, Math.min(1.0, pow));
            power(pow);
        } else power(0);

        telemetryM.addData("Shooter Target Vel", targetVel);
        telemetryM.addData("Shooter Current Vel", vel);
        telemetryM.update();

    }

    public double calculateShooterRPM(double distance) {
        double rpm = -0.02 * Math.pow(distance, 3)
                + 2.7 * Math.pow(distance, 2)
                - 113 * distance
                + 2800;

        return Globals.clamp(rpm, 1300, 1600);
    } // cubic 1.000

//    public double calculateShooterRPM(double distance) {
//        double rpm = 0.005 * Math.pow(distance, 3)
//                - 0.678571 * Math.pow(distance, 2)
//                + 34.85714 * distance
//                + 730.28571;
//
//        return Globals.clamp(rpm, 1300, 1600);
//    }// cubic 0.999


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
    public Shooter(HardwareMap map) {
        shooter1 = new CachingDcMotorEx (map.get(DcMotorEx.class, Globals.motor_shooter1));
        shooter2 = new CachingDcMotorEx (map.get(DcMotorEx.class, Globals.motor_shooter2));
        stopper = new CachingServo      (map.get(Servo.class, Globals.servo_stopper));

        shooter1.setDirection           (DcMotorSimple.Direction.REVERSE);
        shooter1.setZeroPowerBehavior   (DcMotor.ZeroPowerBehavior.FLOAT);
        shooter1.setMode                (DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        shooter2.setDirection           (DcMotorSimple.Direction.FORWARD);
        shooter2.setZeroPowerBehavior   (DcMotor.ZeroPowerBehavior.FLOAT);
        shooter2.setMode                (DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        sensors = new Sensors(map);
        voltageSensorShooter = map.voltageSensor.iterator().next();

        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
        stopper.setPosition(stopperClose);

        state = State.Idle;
    }

}
