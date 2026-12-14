package org.firstinspires.ftc.teamcode.Durbala.Auto;

import static com.pedropathing.api.Paths.line;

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
@Autonomous(name = "Red Auto 3 tip")
public class RedThreeTip extends OpMode {
    private Follower follower;
    private List<LynxModule> allHubs;
    private final PoseFactory poseFactory = PoseFactory.degrees();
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
    private final Pose preFlowerPose = poseFactory.of(45, 127 , 75);
    private final Pose intakeFlowerPose = poseFactory.of(45,130.8, 90);
    private final Pose preSecondFlowerPose = poseFactory.of(21.24, 50.5, 180);
    private final Pose intakeSecondFlowerPose = poseFactory.of(6,50.5,180);
    private final Pose scoreSecondFlowerPose = poseFactory.of(50.19,8.54, 140.5074);
    private final Pose grabParkRobotPreloadPose = poseFactory.of(8.9513, 106.5352, 88.897);
    private final Pose grabParkRobotPreloadPoseControlPoint = poseFactory.of(8.0059, 57.4334, 0);
    private final Pose scoreLastPose = poseFactory.of(48.33, 12.08, 112.6314);
    private final Pose parkPose = poseFactory.of(11.38,117.4, 90);

    // Path methods
    private Path goCornerIntake() {
        return line(startPose, cornerIntakePose).linear(startPose, cornerIntakePose);
    }
    private Path goPreFlower() {
        return Paths.line(cornerIntakePose, preFlowerPose).heading(Interpolator.piecewise()
                .until(0.1, Interpolator.constant(intakeFlowerPose.heading()))
                .until(1, Interpolator.tangent));
    }

    private Path intakeFlower() {
        return Paths.line(preFlowerPose,intakeFlowerPose).constant(intakeFlowerPose.heading());
    }

    private Path goPreSecondFlower() {
        return Paths.line(intakeFlowerPose,preSecondFlowerPose).heading(Interpolator.piecewise()
                .until(0.8, Interpolator.tangent.reverse())
                .until(1, Interpolator.constant(preSecondFlowerPose.heading()))
        );
    }

    private Path intakeSecondFlower() {
        return Paths.line(preSecondFlowerPose, intakeSecondFlowerPose).tangent();
    }

    private Path goScoreSecondFlower() {
        return Paths.line(intakeSecondFlowerPose,scoreSecondFlowerPose).reverseTangent();
    }

    private Path goGetParkPoseRobot() {
        return Paths.curve(scoreSecondFlowerPose,grabParkRobotPreloadPoseControlPoint,grabParkRobotPreloadPose).tangent();
    }

    private Path goScoreLast() {
        return Paths.line(grabParkRobotPreloadPose,scoreLastPose).reverseTangent();
    }

    private Path goPark() {
        return Paths.line(scoreLastPose,parkPose).tangent();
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
                if (follower.parametricCompletion() > 0.2)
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

                follower.follow(goPreSecondFlower());

//                Globals.force_flower = false;
                if (follower.parametricCompletion() > 0.9)
                    setPathState(8);

                break;
            case 8:
//                Globals.force_flower = true;

                follower.follow(intakeSecondFlower());

                shooter.state = Shooter.State.Idle;
                intake.state = Intake.State.Intake;

                setPathState(9);
                break;
            case 9:
                if (Globals.fourth_ball)
                    follower.follow(goScoreSecondFlower());

                Globals.force_flower = false;

                setPathState(10);
                break;
            case 10:
                if (follower.parametricCompletion() > 0.995)
                    setPathState(11);

                break;
            case 11:
                shooter.state = Shooter.State.Shoot;

                if (pathTimer.seconds() > 1.2) {
                    shooter.state = Shooter.State.Idle;
                    intake.state = Intake.State.Intake;

                    follower.follow(goGetParkPoseRobot());
                    setPathState(12);
                }

                break;
            case 12:

                if (Globals.fourth_ball)
                    follower.follow(goScoreLast());

                break;
            case 13:

                if (follower.parametricCompletion() > 0.995)
                    setPathState(14);

                break;
            case 14:
                shooter.state = Shooter.State.Shoot;

                if (pathTimer.seconds() > 1) {
                    shooter.state = Shooter.State.Idle;
                    intake.state = Intake.State.Intake;

                    follower.follow(goPark());
                    setPathState(15);
                }
                break;
            case 15:
                Globals.force_flower = false;
                break;
        }
    }

    @Override
    public void init() {
        Globals.alliance = Globals.Alliance.RED;
        Globals.faze = Globals.Faze.Auto;
        Globals.sotmActive = false;
        Globals.force_flower = false;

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

        telemetry.addData("X", follower.pose().x());
        telemetry.addData("Y", follower.pose().y());
        telemetry.addData("Heading", Math.toDegrees(follower.pose().heading()));
        telemetry.addData("Follower Mode", follower.mode());
        telemetry.addData("path state ", pathState);
        telemetry.addData("parametric completion ", follower.parametricCompletion());
//        loopTimer.addTelemetry(telemetry);
        telemetry.update();
    }
}