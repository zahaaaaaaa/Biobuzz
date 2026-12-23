package org.firstinspires.ftc.teamcode.Durbala.Utils;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Velocity;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.ElapsedTime;

//import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Hood;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Intake;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Sensors;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Shooter;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Turret;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

import java.util.List;

public class Robot {
    public Shooter shooter;
    public Turret turret;
    public Intake intake;
    public Sensors sensors;
//    public Hood hood;
    public Follower follower;

    // Gamepad-urile le luăm din opMode la fiecare loop.
    private final OpMode opMode;
    private final List<LynxModule> allHubs;
    private final ElapsedTime buttonTimer = new ElapsedTime();
    private final Pose resetPose;

    public void shoot() {
        shooter.state = Shooter.State.Shoot;
    }

    public void idle() {
        shooter.state = Shooter.State.Idle;
    }

    public void intake() {
        intake.state = Intake.State.Intake;
    }

    public void setStartPose(Pose startingPose) {
        follower.setPose(startingPose);
    }

    public void update() {
        for (LynxModule hub : allHubs) hub.clearBulkCache();

        follower.update();

        Pose pose = follower.pose();
        Velocity velo = follower.velocity();

        Maths.calculate.sotm(pose.x(), pose.y(), velo.vx, velo.vy, velo.omega, pose.heading());
        turret.update(pose.heading());
//        hood.update();
        shooter.update();
        intake.update(opMode.gamepad1);
    }

    public void buttons() {
        Gamepad gamepad1 = opMode.gamepad1;
        Gamepad gamepad2 = opMode.gamepad2;

        // DRIVE (field centric) ----------------------------------------------------
        // La albastru driverul stă pe partea opusă.

        double sign = (Globals.alliance == Globals.Alliance.BLUE) ? 1.0 : -1.0;

        DrivePowers powers = ManualDrive.fieldCentric(
                sign * gamepad1.left_stick_y,
                sign * gamepad1.left_stick_x,
                -gamepad1.right_stick_x,
                follower.pose().heading()
        );
        follower.manual(powers);

        // SHOOTER ----------------------------------------------------

        if (gamepad1.right_trigger >= 0.25) {
            shooter.state = Shooter.State.Shoot;
        } else {
            if (intake.state == Intake.State.Transfer)
                intake.state = Intake.State.Intake;
            shooter.state = Shooter.State.Idle;
        }

        // INTAKE ----------------------------------------------------

        if (gamepad1.right_bumper && !shooter.is_shooting() && buttonTimer.milliseconds() > 250) {
            if (intake.is_intaking())
                intake.state = Intake.State.Stopped;
            else
                intake.state = Intake.State.Intake;

            buttonTimer.reset();
        }

        if ((gamepad1.dpad_left || gamepad2.dpad_left) && buttonTimer.milliseconds() > 250) {
            if (intake.is_intaking())
                intake.state = Intake.State.Stopped;
            else {
                sensors.resetTransfer();
                intake.state = Intake.State.Reverse;
            }

            buttonTimer.reset();
        }

        if (gamepad1.left_bumper && buttonTimer.milliseconds() > 250) {
            Globals.Toggle.force_flower = !Globals.Toggle.force_flower;
            buttonTimer.reset();
        }

        // FAILSAFE ----------------------------------------------------

        if (gamepad2.right_bumper && buttonTimer.milliseconds() > 250) {
            Globals.Turret.offset += 1;
            buttonTimer.reset();
        }

        if (gamepad2.left_bumper && buttonTimer.milliseconds() > 250) {
            Globals.Turret.offset -= 1;
            buttonTimer.reset();
        }

        if (gamepad2.x && buttonTimer.milliseconds() > 250) {
            Globals.Shooter.offset += 20;
            buttonTimer.reset();
        }

        if (gamepad2.circle && buttonTimer.milliseconds() > 250) {
            Globals.Shooter.offset -= 20;
            buttonTimer.reset();
        }

        if (gamepad2.triangle && buttonTimer.milliseconds() > 250) {
            if (turret.state == Turret.State.Normal)
                turret.state = Turret.State.FailSafe;
            else
                turret.state = Turret.State.Normal;

            buttonTimer.reset();
        }

        if (gamepad1.share || gamepad2.share) {
            follower.setPose(resetPose);
            Globals.Shooter.offset = 0.0;
            Globals.Turret.offset = 0.0;
        }
    }

    public Robot(OpMode opMode, Globals.Alliance alliance, Globals.Faze faze) {
        this.opMode = opMode;

        Globals.alliance = alliance;
        Globals.faze = faze;
        Globals.Goals.resetSelection();

        allHubs = opMode.hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : allHubs) hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);

        sensors  = new Sensors(opMode.hardwareMap);
        shooter  = new Shooter(opMode.hardwareMap, sensors);
        intake   = new Intake(opMode.hardwareMap, sensors);
        turret   = new Turret(opMode.hardwareMap);
//        hood     = new Hood(opMode.hardwareMap);
        follower = Constants.create(opMode.hardwareMap);

        resetPose = (alliance == Globals.Alliance.BLUE)
                ? new Pose(105.3, 71, Math.toRadians(180))
                : new Pose(37.4, 71, Math.toRadians(0));
    }
}
