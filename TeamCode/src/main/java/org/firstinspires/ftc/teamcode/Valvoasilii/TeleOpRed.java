package org.firstinspires.ftc.teamcode.Valvoasilii;

import com.bylazar.gamepad.Gamepad;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Velocity;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Valvoasilii.SubSystems.Intake;
import org.firstinspires.ftc.teamcode.Valvoasilii.SubSystems.Sensors;
import org.firstinspires.ftc.teamcode.Valvoasilii.SubSystems.Shooter;
import org.firstinspires.ftc.teamcode.Valvoasilii.SubSystems.Turret;
import org.firstinspires.ftc.teamcode.Valvoasilii.Utils.Globals;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

import java.util.List;

@TeleOp(name = "TeleOp Red")
public class TeleOpRed extends LinearOpMode {
    Shooter shooter;
    Follower follower;
    Turret turret;
    Intake intake;
    Sensors sensors;
    ElapsedTime timer = new ElapsedTime();
    ElapsedTime loops = new ElapsedTime();
    Pose startingPose = new Pose(7.25, 6.12, Math.toRadians(0));
//    Pose[] resetPose = {
//            new Pose(7.25, 6.12, Math.toRadians(0)),
//            new Pose(0,0,Math.toRadians(0)),
//            new Pose(0,0,Math.toRadians(0)),
//            new Pose(0,0,Math.toRadians(0))
//    };

    @Override
    public void runOpMode() throws InterruptedException {
        follower = Constants.create(hardwareMap);
        shooter = new Shooter(hardwareMap);
        turret = new Turret(hardwareMap);
        intake = new Intake(hardwareMap);
        sensors = new Sensors(hardwareMap);
        List<LynxModule> allHubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : allHubs) hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);

        Globals.alliance = Globals.Alliance.RED;
        Globals.faze = Globals.Faze.TeleOp;

//        follower.setPose(startingPose);
        follower.update();

        telemetry.setMsTransmissionInterval(12);
        telemetry.addLine("Ce i in mana nu i minciuna");
        telemetry.update();

        timer.startTime();
        loops.startTime();

        waitForStart();


        while (opModeIsActive()) {
            for (LynxModule hub : allHubs) hub.clearBulkCache();

            follower.update();

            DrivePowers powers = ManualDrive.fieldCentric(
                    -gamepad1.left_stick_y,
                    -gamepad1.left_stick_x,
                    -gamepad1.right_stick_x,
                    follower.pose().heading()
            );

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

            if(gamepad1.dpad_left && timer.milliseconds() > 250) {
                if(intake.is_intaking())
                    intake.state = Intake.State.Stopped;
                else
                    intake.state = Intake.State.Reverse;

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

            if (gamepad2.ps || gamepad1.share) {
                follower.setPose(new Pose(startingPose.x(), startingPose.y(), startingPose.heading()));
                Globals.offset_shooter = 0.0;
                Globals.offset_turret = 0.0;
            }

            if (gamepad1.left_bumper && timer.milliseconds() >= 250) {
                Globals.force_flower = !Globals.force_flower;
                timer.reset();
            }

            Pose pose = follower.pose();
            Velocity velo = follower.velocity();
            shooter.update(pose.x(), pose.y(), velo.vx, velo.vy, pose.heading());
            turret.update(pose.x(), pose.y(), velo.vx, velo.vy, velo.omega , pose.heading());
            intake.update();

            Pose selectedGoal = Globals.getSelectedGoal(Globals.alliance,new Pose(pose.x(), pose.y()));

            telemetry.addLine(" -- sensors voltage -- ");

            telemetry.addData("first senspr v: ", sensors.first_sensor.getVoltage());
            telemetry.addData("second sensor v: ", sensors.second_sensor.getVoltage());
            telemetry.addData("third sensor v: ", sensors.third_sensor.getVoltage());
            telemetry.addData("fourth sensor v: ", sensors.fourth_sensor.getVoltage());
            telemetry.addData("stopper v: ", sensors.readStopperAnalog());
            telemetry.addData("stopper open: ", sensors.stopperOpen());


            telemetry.addLine(" -- shooter values -- ");

            telemetry.addData("vel" , Globals.currentVel);
            telemetry.addData("error, ",Globals.error);

            telemetry.addLine(" -- balls in robot -- ");

            telemetry.addData("first ball", Globals.first_ball);
            telemetry.addData("second ball", Globals.second_ball);
            telemetry.addData("third ball", Globals.third_ball);
            telemetry.addData("fourth ball", Globals.fourth_ball);

            telemetry.addLine(" -- looking at goal -- ");

            telemetry.addData("looking at x: ", selectedGoal.x());
            telemetry.addData("looking at y: ", selectedGoal.y());
            telemetry.addData("looking at: ", Globals.lookingAt);
            telemetry.addData("target angle: ", Turret.target_angle);

            telemetry.addData("relativ angle: ", Turret.relative_angle);

            telemetry.addLine(" -- robot pose -- ");

            telemetry.addData("x", pose.x());
            telemetry.addData("y", pose.y());
            telemetry.addData("heading", Math.toDegrees(pose.heading()));
            telemetry.addData("distance from goal", Globals.distanceFromGoal);

            telemetry.addLine(" -- offsets -- ");

            telemetry.addData("offset turret deg: ", Globals.offset_turret);
            telemetry.addData("offset shooter vel: ", Globals.offset_shooter);

            telemetry.addLine(" -- loop time -- ");

            telemetry.addData("miliseconds: ", loops.milliseconds());

            telemetry.update();
            loops.reset();
        }
    }
}
