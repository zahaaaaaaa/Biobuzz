//package org.firstinspires.ftc.teamcode.Durbala.Auto;
//
//import static com.pedropathing.api.Paths.curve;
//import static com.pedropathing.api.Paths.line;
//import static com.pedropathing.api.Paths.path;
//
//import com.pedropathing.api.Paths;
//import com.pedropathing.api.PoseFactory;
//import com.pedropathing.follower.Follower;
//import com.pedropathing.math.Pose;
//import com.pedropathing.math.Velocity;
//import com.pedropathing.paths.Path;
//import com.pedropathing.paths.interpolator.Interpolator;
//import com.pedropathing.utils.Timer;
//import com.qualcomm.hardware.lynx.LynxModule;
//import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//
//import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Intake;
//import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Sensors;
//import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Shooter;
//import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Turret;
//import org.firstinspires.ftc.teamcode.Durbala.Utils.Globals;
////import org.firstinspires.ftc.teamcode.Durbala.Utils.LoopTimer;
//import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
//
//import java.util.List;
//
//@Autonomous(name = "Gates of Olympus (Blue)")
//public class BlueTwoTip extends OpMode {
//    private Follower follower;
//    private List<LynxModule> allHubs;
//    private final PoseFactory poseFactory = PoseFactory.degrees().mirrorX(70.75).mirrorY(70.75);
//    Shooter shooter;
//    Intake intake;
//    Sensors sensors;
//    Turret turret;
//
//    public static int pathState = 0;
//    private Timer pathTimer;
////    private final LoopTimer loopTimer = new LoopTimer();
//
//    // Poses
//    private final Pose startPose = poseFactory.of(38.5, 8, 180);
//    private final Pose cornerIntakePose = poseFactory.of(8.28, 8, 180);
//    private final Pose preFlowerPose = poseFactory.of(50, 127 , 75);
//    private final Pose preFlowerSwitchPose = poseFactory.of(42.3864, 125, 180);
//    private final Pose intakeFlowerPose = poseFactory.of(50,130.8, 90);
//    private final Pose parkPose = poseFactory.of(11.38,117.4, 90);
//
//    // Path methods
//    private Path goCornerIntake() {
//        return line(startPose, cornerIntakePose).linear(startPose, cornerIntakePose);
//    }
//    private Path goPreFlower() {
//        return Paths.line(cornerIntakePose, preFlowerPose).heading(Interpolator.piecewise()
//                .until(0.1, Interpolator.constant(preFlowerSwitchPose))
//                .until(1, Interpolator.tangent));
//    }
//
//    private Path intakeFlower() {
//        return Paths.line(preFlowerPose,intakeFlowerPose).constant(intakeFlowerPose.heading());
//    }
//
//    private Path goPark() {
//        return Paths.line(intakeFlowerPose,parkPose).constant(parkPose.heading());
//    }
//
//    private Path intakeSecondFlower() {
//        return Paths.line(preFlowerPose,preFlowerPose);
//    }
//
//
//    public void setPathState(int pState) {
//        pathState = pState;
//        pathTimer.reset();
//    }
//
//    public void update() {
//        switch (pathState) {
//            case 0:
//                if (pathTimer.seconds() > 1.5)
//                    shooter.state = Shooter.State.Shoot;
//
//                if (pathTimer.seconds() > 2.5){
//                    follower.follow(goCornerIntake());
//                    setPathState(1);
//                }
//                break;
//            case 1:
//                if (pathTimer.milliseconds() > 500) {
//                    shooter.state = Shooter.State.Idle;
//                    intake.state = Intake.State.Intake;
//                    setPathState(2);
//                }
//                break;
//            case 2:
//                if (Globals.fourth_ball || pathTimer.seconds() > 1) {
//                    follower.follow(goPreFlower());
//                    setPathState(3);
//                }
//                break;
//            case 3:
//                if (follower.parametricCompletion() > 0.7)
//                    Globals.force_flower = true;
//
//                if (follower.parametricCompletion() > 0.995)
//                    setPathState(4);
//                break;
//            case 4:
//                if (pathTimer.seconds() > 1.3) {
//                    shooter.state = Shooter.State.Shoot;
//                    setPathState(5);
//                }
//                break;
//            case 5:
//                if (pathTimer.seconds() > 1) {
//                    shooter.state = Shooter.State.Idle;
//                    intake.state = Intake.State.Intake;
//                }
//
//                if (pathTimer.seconds() > 2.5) {
//                    follower.follow(intakeFlower());
//                    setPathState(6);
//                }
//                break;
//            case 6:
//                if (pathTimer.seconds() > 3)
//                    shooter.state = Shooter.State.Shoot;
//
//                if (pathTimer.seconds() > 4)
//                    setPathState(7);
//                break;
//            case 7:
//                shooter.state = Shooter.State.Idle;
//                intake.state = Intake.State.Intake;
//                follower.follow(goPark());
//                setPathState(8);
//                break;
//            case 8:
//                if (pathTimer.seconds() > 1)
//                    Globals.force_flower = false;
//                break;
//        }
//    }
//
//    @Override
//    public void init() {
//        Globals.alliance = Globals.Alliance.BLUE;
//        Globals.faze = Globals.Faze.Auto;
//        Globals.sotmActive = false;
//
//        allHubs = hardwareMap.getAll(LynxModule.class);
//        for (LynxModule hub : allHubs) hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
//        for (LynxModule hub : allHubs) hub.clearBulkCache();
//
//        pathTimer = new Timer();
//
//        shooter = new Shooter(hardwareMap);
//        turret = new Turret(hardwareMap);
//        intake = new Intake(hardwareMap);
//        sensors = new Sensors(hardwareMap);
//
//        follower = Constants.create(hardwareMap);
//        follower.setPose(startPose);
//        Pose pose = follower.pose();
//        Velocity velo = follower.velocity();
//        turret.update(pose.x(), pose.y(), velo.vx, velo.vy, velo.omega , pose.heading());
//        follower.update();
//    }
//
//    @Override
//    public void start() {
//        setPathState(0);
//    }
//
//    @Override
//    public void stop() {
//        Globals.autonomusEndPose = new Pose(follower.pose().x(), follower.pose().y(), follower.pose().heading());
//    }
//
//    @Override
//    public void loop() {
////        loopTimer.update();
//
//        for (LynxModule hub : allHubs) hub.clearBulkCache();
//
//        Pose pose = follower.pose();
//        Velocity velo = follower.velocity();
//
//        shooter.update(pose.x(), pose.y(), velo.vx, velo.vy, velo.omega, pose.heading());
//        turret.update(pose.x(), pose.y(), velo.vx, velo.vy, velo.omega , pose.heading());
//        intake.update(gamepad1);
//
//        update();
//
//        follower.update();
//        // add your other methods needed in the loop here
//
//        telemetry.addData("X", follower.pose().x());
//        telemetry.addData("Y", follower.pose().y());
//        telemetry.addData("Heading", Math.toDegrees(follower.pose().heading()));
//        telemetry.addData("Follower Mode", follower.mode());
////        loopTimer.addTelemetry(telemetry);
//        telemetry.update();
//    }
//}

package org.firstinspires.ftc.teamcode.Durbala.Auto;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;
import static com.pedropathing.api.Paths.path;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Velocity;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;
import com.pedropathing.utils.Timer;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Intake;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Sensors;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Shooter;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Turret;
import org.firstinspires.ftc.teamcode.Durbala.Utils.Globals;
//import org.firstinspires.ftc.teamcode.Durbala.Utils.LoopTimer;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

import java.util.List;

@Disabled
@Autonomous(name = "Gates of olympus (BLUE)")
public class BlueTwoTip extends OpMode {
    private Follower follower;
    private List<LynxModule> allHubs;
    private final PoseFactory poseFactory = PoseFactory.degrees().mirrorX(70.75).mirrorY(70.75);
    Shooter shooter;
    Intake intake;
    Sensors sensors;
    Turret turret;

    public static int pathState = 0;
    private Timer pathTimer;
//    private final LoopTimer loopTimer = new LoopTimer();

    // Poses
    private final Pose startPose = poseFactory.of(38.5, 8, 180);
    private final Pose cornerIntakePose = poseFactory.of(8.28, 8, 180);
    private final Pose preFlowerPose = poseFactory.of(48, 125 , 75);
    private final Pose preFlowerSwitchPose = poseFactory.of(42.3864, 125, 180);
    private final Pose intakeFlowerPose = poseFactory.of(48,128.5, 90);
    private final Pose parkPose = poseFactory.of(11.38,117.4, 90);

    // Path methods
    private Path goCornerIntake() {
        return line(startPose, cornerIntakePose).linear(startPose, cornerIntakePose);
    }
    private Path goPreFlower() {
        return Paths.line(cornerIntakePose, preFlowerPose).heading(Interpolator.piecewise()
                .until(0.1, Interpolator.constant(preFlowerSwitchPose))
                .until(0.9, Interpolator.tangent)
                .until(1, Interpolator.constant(intakeFlowerPose.heading())));
    }

    private Path intakeFlower() {
        return Paths.line(preFlowerPose,intakeFlowerPose).constant(intakeFlowerPose.heading());
    }

    private Path goPark() {
        return Paths.line(intakeFlowerPose,parkPose).constant(parkPose.heading());
    }


    public void setPathState(int pState) {
        pathState = pState;
        pathTimer.reset();
    }

    public void update() {
        switch (pathState) {
            case 0:
                Globals.force_flower = false;
                if (pathTimer.seconds() > 1.5)
                    shooter.state = Shooter.State.Shoot;

                if (pathTimer.seconds() > 2.5){
                    follower.follow(goCornerIntake());
                    setPathState(1);
                }
                break;
            case 1:
                if (pathTimer.milliseconds() > 500) {
                    shooter.state = Shooter.State.Idle;
                    intake.state = Intake.State.Intake;
                    setPathState(2);
                }
                break;
            case 2:
                if (Globals.fourth_ball || pathTimer.seconds() > 1) {
                    follower.follow(goPreFlower());
                    setPathState(3);
                }
                break;
            case 3:
                if (follower.parametricCompletion() > 0.7)
                    Globals.force_flower = true;

                if (follower.parametricCompletion() > 0.995)
                    setPathState(4);
                break;
            case 4:
                if (pathTimer.seconds() > 1.3) {
                    shooter.state = Shooter.State.Shoot;
                    setPathState(5);
                }
                break;
            case 5:
                if (pathTimer.seconds() > 1) {
                    shooter.state = Shooter.State.Idle;
                    intake.state = Intake.State.Intake;
                }

                if (pathTimer.seconds() > 2.5) {
                    follower.follow(intakeFlower());
                    setPathState(6);
                }
                break;
            case 6:
                if (pathTimer.seconds() > 3)
                    shooter.state = Shooter.State.Shoot;

                if (pathTimer.seconds() > 4)
                    setPathState(7);
                break;
            case 7:
                shooter.state = Shooter.State.Idle;
                intake.state = Intake.State.Intake;
                follower.follow(goPark());
                setPathState(8);
                break;
            case 8:
                if (pathTimer.seconds() > 1)
                    Globals.force_flower = false;
                break;
        }
    }

    @Override
    public void init() {
        Globals.alliance = Globals.Alliance.BLUE;
        Globals.faze = Globals.Faze.Auto;
        Globals.sotmActive = false;
        Globals.force_flower = false;
//        Globals.offset_shooter -= 20;

        allHubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : allHubs) hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        for (LynxModule hub : allHubs) hub.clearBulkCache();


        pathTimer = new Timer();

        shooter = new Shooter(hardwareMap);
        turret = new Turret(hardwareMap);
        intake = new Intake(hardwareMap);
        sensors = new Sensors(hardwareMap);

        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);
        Pose pose = follower.pose();
        Velocity velo = follower.velocity();
        turret.update(pose.x(), pose.y(), velo.vx, velo.vy, velo.omega , pose.heading());
        follower.update();
    }

    @Override
    public void start() {
        setPathState(0);
    }

    @Override
    public void stop() {
        Globals.autonomusEndPose = new Pose(follower.pose().x(), follower.pose().y(), follower.pose().heading());
        Globals.offset_shooter = 0;
        Globals.offset_turret = 0;
    }

    @Override
    public void loop() {
//        loopTimer.update();

        for (LynxModule hub : allHubs) hub.clearBulkCache();

        Pose pose = follower.pose();
        Velocity velo = follower.velocity();

        shooter.update(pose.x(), pose.y(), velo.vx, velo.vy, velo.omega, pose.heading());
        turret.update(pose.x(), pose.y(), velo.vx, velo.vy, velo.omega , pose.heading());
        intake.update(gamepad1);

        update();

        follower.update();
        // add your other methods needed in the loop here

        telemetry.addData("X", follower.pose().x());
        telemetry.addData("Y", follower.pose().y());
        telemetry.addData("Heading", Math.toDegrees(follower.pose().heading()));
        telemetry.addData("Follower Mode", follower.mode());
        telemetry.addData("shooter target vel,", Shooter.targetVel);
        telemetry.addData("shooter error vel,", Shooter.error);
        telemetry.addData("shooter target vel,", Globals.Shooter.velocity);
//        loopTimer.addTelemetry(telemetry);
        telemetry.update();
    }
}