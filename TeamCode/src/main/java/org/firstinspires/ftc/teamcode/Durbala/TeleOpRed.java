package org.firstinspires.ftc.teamcode.Durbala;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Velocity;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Intake;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Sensors;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Shooter;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Turret;
import org.firstinspires.ftc.teamcode.Durbala.Utils.Globals;
//import org.firstinspires.ftc.teamcode.Durbala.Utils.LoopTimer;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

import java.util.List;

//@Disabled
@TeleOp(name = "TeleOp Red")
public class TeleOpRed extends LinearOpMode {
    Shooter shooter;
    Follower follower;
    Turret turret;
    Intake intake;
    Sensors sensors;
    ElapsedTime timer = new ElapsedTime();
//    LoopTimer loopTimer = new LoopTimer();
    Pose startingPose = new Pose(37.4, 71, Math.toRadians(0));
    public void updateTelemetry(Pose pose,Pose selectedGoal, Velocity velo) {
        telemetry.addLine(" -- sensors voltage -- ");

        telemetry.addData("first senspr v: ", sensors.first_sensor.getVoltage());
        telemetry.addData("second sensor v: ", sensors.second_sensor.getVoltage());
        telemetry.addData("third sensor v: ", sensors.third_sensor.getVoltage());
        telemetry.addData("fourth sensor v: ", sensors.fourth_sensor.getVoltage());
        telemetry.addData("stopper v: ", sensors.readStopperAnalog());
        telemetry.addData("stopper open: ", sensors.stopperOpen());

        telemetry.addLine(" -- robot pose -- ");

        telemetry.addData("x", pose.x());
        telemetry.addData("y", pose.y());
        telemetry.addData("heading", Math.toDegrees(pose.heading()));
        telemetry.addData("distance from goal", Globals.distanceFromGoal);
        telemetry.addData("virtual distance", Globals.virtualDistanceFromGoal);
        telemetry.addData("vel x", velo.vx);
        telemetry.addData("vel y", velo.vy);
        telemetry.addData("vel heading", velo.omega);
        telemetry.addData("time of flight", Globals.getTimeOfFlight(Globals.virtualDistanceFromGoal));

        telemetry.addData("ghostx", Globals.ghostX);
        telemetry.addData("ghosty", Globals.ghostY);

        telemetry.addData("pred robot x" , Globals.predRobotX);
        telemetry.addData("pred robot y", Globals.predRobotY);

        telemetry.addLine(" -- shooter values -- ");

        telemetry.addData("vel" , Globals.Shooter.velocity);
        telemetry.addData("error, ", Globals.Shooter.error);

        telemetry.addLine(" -- looking at goal -- ");

        telemetry.addData("looking at x: ", selectedGoal.x());
        telemetry.addData("looking at y: ", selectedGoal.y());
        telemetry.addData("looking at: ", Globals.lookingAt);
        telemetry.addData("target angle: ", Turret.target_angle);
        telemetry.addData("relativ angle: ", Turret.relative_angle);

        telemetry.addLine(" -- offsets -- ");

        telemetry.addData("offset turret deg: ", Globals.offset_turret);
        telemetry.addData("offset shooter vel: ", Globals.offset_shooter);

        telemetry.addLine(" -- balls in robot -- ");

        telemetry.addData("first ball", Globals.first_ball);
        telemetry.addData("second ball", Globals.second_ball);
        telemetry.addData("third ball", Globals.third_ball);
        telemetry.addData("fourth ball", Globals.fourth_ball);

        telemetry.addData("shooter voltage sensor", Globals.voltageshooter);

//        loopTimer.addTelemetry(telemetry);

        telemetry.update();
    }

    @Override
    public void runOpMode() throws InterruptedException {
        follower = Constants.create(hardwareMap);
        shooter = new Shooter(hardwareMap);
        turret = new Turret(hardwareMap);
        intake = new Intake(hardwareMap);
        sensors = new Sensors(hardwareMap);

        Globals.alliance = Globals.Alliance.RED;
        Globals.faze = Globals.Faze.TeleOp;
        Globals.sotmActive = false;
        Globals.usingVoltageComp = false;
        Globals.force_flower = false;
        Intake.transfer_pow = 0.9;

        double while_shooting = 1;

        shooter.state = Shooter.State.Idle;
        turret.state = Turret.State.Normal;

        follower.setPose(new Pose(Globals.autonomusEndPose.x(),Globals.autonomusEndPose.y(),Globals.autonomusEndPose.heading()));
        follower.update();

        telemetry.setMsTransmissionInterval(15);
        telemetry.addLine("Ce i in mana nu i minciuna");
        telemetry.update();

        timer.startTime();

        waitForStart();

        List<LynxModule> allHubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : allHubs) hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);

        while (opModeIsActive()) {
//            loopTimer.update();

            boolean shooting = (shooter.state == Shooter.State.Shoot);

            for (LynxModule hub : allHubs) hub.clearBulkCache();

            follower.update();

            double forward = -gamepad1.left_stick_y;
            double strafe = -gamepad1.left_stick_x;
            double heading = -gamepad1.right_stick_x;

            DrivePowers powers = ManualDrive.fieldCentric(
                    forward,
                    strafe,
                    heading,
//                    ( shooting ? forward * while_shooting : forward),
//                    ( shooting ? strafe * while_shooting : strafe),
//                    ( shooting ? heading * while_shooting : heading),
                    follower.pose().heading()
            );

            //                    -gamepad1.left_stick_y,
//                    -gamepad1.left_stick_x,
//                    -gamepad1.right_stick_x,

            follower.manual(powers);

            if(gamepad1.right_trigger >= 0.25) {
                shooter.state = Shooter.State.Shoot;
            } else {
                if(intake.state == Intake.State.Transfer)
                    intake.state = Intake.State.Intake;
                shooter.state = Shooter.State.Idle;
            }

            if(gamepad1.right_bumper && !shooter.is_shooting() && timer.milliseconds() > 250) {
                if(intake.is_intaking())
                    intake.state = Intake.State.Stopped;
                else
                    intake.state = Intake.State.Intake;

                timer.reset();
            }

            if((gamepad1.dpad_left || gamepad2.dpad_left) && timer.milliseconds() > 250) {
                if(intake.is_intaking())
                    intake.state = Intake.State.Stopped;
                else {
                    sensors.resetTransfer();
                    intake.state = Intake.State.Reverse;
                }

                timer.reset();
            }

            // Failsafe buttons

            if (gamepad2.right_bumper && timer.milliseconds() > 250) {
                Globals.offset_turret += 1;
                timer.reset();
            }

            if (gamepad2.left_bumper && timer.milliseconds() > 250) {
                Globals.offset_turret -= 1;
                timer.reset();
            }

            if (gamepad2.x && timer.milliseconds() > 250) {
                Globals.offset_shooter += 20;
                timer.reset();
            }

            if (gamepad2.circle && timer.milliseconds() > 250) {
                Globals.offset_shooter -= 20;
                timer.reset();
            }

            if (gamepad2.share || gamepad1.share) {
                follower.setPose(new Pose(startingPose.x(), startingPose.y(), startingPose.heading()));
                Globals.offset_shooter = 0.0;
                Globals.offset_turret = 0.0;
            }

            if (gamepad1.left_bumper && timer.milliseconds() > 250) {
                Globals.force_flower = !Globals.force_flower;
                timer.reset();
            }

            if (gamepad2.triangle && timer.milliseconds() > 250) {
                if (turret.state == Turret.State.Normal)
                    turret.state = Turret.State.FailSafe;
                else
                    turret.state = Turret.State.Normal;

                timer.reset();
            }

            Pose pose = follower.pose();
            Velocity velo = follower.velocity();
            shooter.update(pose.x(), pose.y(), velo.vx, velo.vy, velo.omega, pose.heading());
            turret.update(pose.x(), pose.y(), velo.vx, velo.vy, velo.omega, pose.heading());
            intake.update(gamepad1);

            Pose selectedGoal = Globals.getSelectedGoal(Globals.alliance,new Pose(pose.x(), pose.y()));

            updateTelemetry(pose,selectedGoal, velo);
        }
    }
}
