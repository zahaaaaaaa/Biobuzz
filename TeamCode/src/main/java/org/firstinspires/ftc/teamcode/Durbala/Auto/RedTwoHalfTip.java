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
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

import java.util.List;

//import org.firstinspires.ftc.teamcode.Durbala.Utils.LoopTimer;

@Disabled
@Autonomous(name = "Two half tip(RED)")
public class RedTwoHalfTip extends OpMode {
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
    private final Pose preFlowerPose = poseFactory.of(48, 125 , 75);
    private final Pose preFlowerSwitchPose = poseFactory.of(42.3864, 125, 180);
    private final Pose intakeFlowerPose = poseFactory.of(48,128.5, 90);
    private final Pose preSecondFlowerPose = poseFactory.of(21.2394, 46.5, 73.2659);
    private final Pose intakeSecondFlowerPose = poseFactory.of(9.5, 46.5, 180);
    private final Pose goScoreSecondPose = poseFactory.of(50.5647, 16.3725, 143.734);
    private final Pose parkPose = poseFactory.of(9.4643, 96.203, 117.2415);

    // Path methods
    private Path goCornerIntake() {
        return line(startPose, cornerIntakePose).linear(startPose, cornerIntakePose);
    }
    private Path goPreFlower() {
        return Paths.line(cornerIntakePose, preFlowerPose).heading(Interpolator.piecewise()
                .until(0.1, Interpolator.constant(preFlowerSwitchPose))
                .until(0.9, Interpolator.tangent)
                .until(1, Interpolator.constant(intakeFlowerPose.heading()))
        );
    }

    private Path intakeFlower() {
        return Paths.line(preFlowerPose,intakeFlowerPose).constant(intakeFlowerPose.heading());
    }

    private Path goPreSecondFlower() {
        return Paths.line(intakeFlowerPose,preSecondFlowerPose).heading(Interpolator.piecewise()
                .until(0.1, Interpolator.constant(intakeFlowerPose.heading()))
                .until(0.9, Interpolator.tangent.reverse())
                .until(1, Interpolator.constant(intakeSecondFlowerPose.heading()))
        );
//        return Paths.line(intakeFlowerPose,preSecondFlowerPose).reverseTangent();
    }

    private Path goIntakeSecondFlower() {
        return Paths.line(preFlowerPose,intakeSecondFlowerPose).constant(intakeSecondFlowerPose.heading());
    }

    private Path goScoreSecondFlower() {
        return Paths.line(intakeSecondFlowerPose,goScoreSecondPose).heading(Interpolator.piecewise()
                .until(0.1, Interpolator.constant(intakeSecondFlowerPose.heading()))
                .until(1, Interpolator.tangent.reverse())
        );
    }

    private Path goPark() {
        return Paths.line(goScoreSecondPose,parkPose).constant(parkPose.heading());
    }

    public void setPathState(int pState) {
        pathState = pState;
        pathTimer.reset();
    }

    public void update() {
        switch (pathState) {
            case 0:
                Globals.force_flower = false;
                if (pathTimer.seconds() > 2)
                    shooter.state = Shooter.State.Shoot;

                if (pathTimer.seconds() > 3){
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

                follower.follow(goPreSecondFlower());
                Globals.force_flower = false;
                setPathState(8);
                break;

            case 8:

                if (pathTimer.seconds() > 1)
                    Globals.force_flower = true;

                if (pathTimer.seconds() > 1.5)
                    setPathState(9);

                break;
            case 9:

                follower.follow(goIntakeSecondFlower());
                if (pathTimer.seconds() > 1 )
                    setPathState(10);

                break;
            case 10:

                follower.follow(goScoreSecondFlower());
                if (pathTimer.seconds() > 1.2)
                    setPathState(11);

                break;
            case 11:
                shooter.state = Shooter.State.Shoot;
                if(pathTimer.seconds() > 0.8)
                    setPathState(12);

                break;
            case 12:
                shooter.state = Shooter.State.Idle;
                intake.state = Intake.State.Intake;
                Globals.force_flower = false;
                setPathState(13);

                break;
            case 13:
                follower.follow(goPark());
                break;
//                follower.follow(goPark());
//                setPathState(8);
//                break;
//            case 8:
//                if (pathTimer.seconds() > 1)
//                    Globals.force_flower = false;
//                break;
        }
    }

    @Override
    public void init() {
        Globals.alliance = Globals.Alliance.RED;
        Globals.faze = Globals.Faze.Auto;
        Globals.sotmActive = false;
        Globals.force_flower = false;
//        Globals.offset_shooter += 20;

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

    public double getTvalue() {
        return (follower.remainingDistance() / follower.distanceToEndpoint());
    }

    double error_x,error_y;

    public boolean isAtPoint(double x,double y,Pose pose) {
        error_x = Math.abs(pose.x() - x);
        error_y = Math.abs(pose.y() - y);
        
        return ( (error_x < 1.0) && (error_y < 1.0) );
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
        telemetry.addData("t value", getTvalue());
//        Pose following = new Pose(follower.currentSegment().endPose().x(),follower.currentSegment().endPose().y());
//        telemetry.addData("going to pose: ",following.x());
//        telemetry.addData("going at pose y", following.y());
//        telemetry.addData("is at point", isAtPoint(follower.pose().x(),follower.pose().y(),follower.currentSegment().endPose()));
//        loopTimer.addTelemetry(telemetry);
        telemetry.addData("error x", error_x);
        telemetry.addData("error y", error_y);
        telemetry.addData("path complete", follower.parametricCompletion());
        telemetry.update();
    }
}