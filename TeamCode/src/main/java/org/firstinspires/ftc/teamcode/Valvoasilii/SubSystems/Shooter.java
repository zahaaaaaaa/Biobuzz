package org.firstinspires.ftc.teamcode.Valvoasilii.SubSystems;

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

import org.firstinspires.ftc.teamcode.Valvoasilii.Utils.Globals;

import dev.frozenmilk.dairy.cachinghardware.CachingDcMotorEx;
import dev.frozenmilk.dairy.cachinghardware.CachingServo;

@Configurable
public class Shooter {
    final TelemetryManager telemetryM;
    public CachingDcMotorEx shooter1, shooter2;
    CachingServo stopper;
    Sensors sensors;
    public static double kP = 0.01, kV = 0.00038, kS = 0.045;
    public static double targetVel , error, pow;
    public static double stopperOpen = 0.605 , stopperClose = 0.4;
    public double shooterWorldX , shooterWorldY;
    public static boolean start = false;
    double xGoal, yGoal;
    VoltageSensor voltageSensorShooter;
    public enum State {
        Shoot,
        Idle,
    }
    public State state;

    public void update(double x, double y, double vx, double vy, double heading) {

        shooterWorldX = x + (Globals.shooterOffset * Math.cos(heading));
        shooterWorldY = y + (Globals.shooterOffset * Math.sin(heading));

        Pose selectedGoal = Globals.getSelectedGoal(Globals.alliance,new Pose(x,y));
        xGoal = selectedGoal.x();
        yGoal = selectedGoal.y();

        // CALCULE SOTM ----------------------------------------------------

        if(Globals.sotmActive) {
            double cleanVx = (Math.abs(vx) < Globals.deadBandShooter) ? 0 : vx;
            double cleanVy = (Math.abs(vy) < Globals.deadBandTurret) ? 0 : vy;

            double staticDistance = Math.hypot(xGoal - shooterWorldX, yGoal - shooterWorldY);

            double timeToGoal = sensors.getTOF(staticDistance);

            double predRobotX = shooterWorldX + (cleanVx * timeToGoal);
            double predRobotY = shooterWorldY + (cleanVy * timeToGoal);

            Globals.virtualDistanceFromGoal = Math.hypot(xGoal - predRobotX, yGoal - predRobotY);
//            targetVel = calculateShooterRPM(Globals.virtualDistanceFromGoal);
//            targetVel = calculateShooterRPM(testVel);

        } else {
            Globals.distanceFromGoal = Math.hypot(xGoal - shooterWorldX,  yGoal - shooterWorldY);
            targetVel = calculateShooterRPM(Globals.distanceFromGoal);
        }

        double vel = velocity();
        error = targetVel - vel;

        Globals.currentVel = vel;
        Globals.targetVel = targetVel;
        Globals.error = error;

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
            double voltageScaling = Globals.nominalVoltage / voltageSensorShooter.getVoltage();

            double feedForward = (kV * targetVel) + kS;
            double proportional = kP * (error);

            pow = (feedForward + proportional) * voltageScaling;
//            pow = (feedForward + proportional);

            pow = Math.max(-1.0, Math.min(1.0, pow));
            power(pow);
        } else power(0);

        telemetryM.addData("Shooter Target Vel", targetVel);
        telemetryM.addData("Shooter Current Vel", vel);
        telemetryM.addData("Shooter Error", error);
        telemetryM.addData("Shooter Power", pow);
        telemetryM.update();

    }

    public double calculateShooterRPM(double distance) {
//        return ((0.0266667 * Math.pow(distance,3) ) - 3.2 * Math.pow(distance,2) + (131.33333 * distance) - 420);
        return clamp(((0.0266667 * Math.pow(distance,3) ) - 3.2 * Math.pow(distance,2) + (131.33333 * distance) - 420), 1380, 1500);
    }

    private double clamp(double x,double min,double max) {
        return Math.max(min,Math.min(x,max));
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

    public Shooter(HardwareMap map) {
        shooter1 = new CachingDcMotorEx(map.get(DcMotorEx.class, "shooter"));
        shooter2 = new CachingDcMotorEx(map.get(DcMotorEx.class, "shooter2"));
        stopper = new CachingServo(map.get(Servo.class, Globals.servo_stopper));

        shooter1.setDirection(DcMotorSimple.Direction.REVERSE);
        shooter1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        shooter1.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        shooter2.setDirection(DcMotorSimple.Direction.FORWARD);
        shooter2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        shooter2.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        sensors = new Sensors(map);
        voltageSensorShooter = map.voltageSensor.iterator().next();

        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();

        state = State.Idle;
        sensors.resetTransfer();
    }

}
