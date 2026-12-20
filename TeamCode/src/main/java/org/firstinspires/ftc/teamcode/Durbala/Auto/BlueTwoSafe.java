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
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Intake;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Sensors;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Shooter;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Turret;
import org.firstinspires.ftc.teamcode.Durbala.Utils.Globals;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

import java.util.List;

//import org.firstinspires.ftc.teamcode.Durbala.Utils.LoopTimer;

//@Disabled
@Autonomous(name = "Gates of Olympus (BLUE 2 SAFE)")
public class BlueTwoSafe extends OpMode {
    private Follower follower;
    private List<LynxModule> allHubs;
    private final PoseFactory poseFactory = PoseFactory.degrees().mirrorX(70.75).mirrorY(70.75);
    Shooter shooter;
    Intake intake;
    Sensors sensors;
    Turret turret;

    public static int pathState = 0;
    private Timer pathTimer;
    private final Pose startPose = poseFactory.of(38.5, 8, 180);
    private final Pose cornerIntakePose = poseFactory.of(8.28, 8, 180);
    private final Pose preFlowerPose = poseFactory.of(48.5, 125.4 , 75);
    private final Pose preFlowerSwitchPose = poseFactory.of(42.3864, 125, 180);
    private final Pose intakeFlowerPose = poseFactory.of(48.5,129, 90);
    private final Pose preSecondFlowerPose = poseFactory.of(24, 49.3, 180);
    private final Pose intakeSecondFlowerPose = poseFactory.of(10, 49.3, 180);
    private final Pose parkPose = poseFactory.of(11.38, 117.4, 180);

    // Path methods
    private Path goCornerIntake() {
        return line(startPose, cornerIntakePose).linear(startPose, cornerIntakePose);
    }
    private Path goPreFlower() {
        return Paths.line(cornerIntakePose, preFlowerPose).heading(Interpolator.piecewise()
                .until(0.1, Interpolator.constant(preFlowerSwitchPose))
                .until(0.8, Interpolator.tangent)
                .until(1, Interpolator.constant(intakeFlowerPose.heading())));
    }

    private Path intakeFlower() {
        return Paths.line(preFlowerPose,intakeFlowerPose).constant(intakeFlowerPose.heading());
    }

    private Path goPreSecondFlower() {
        return Paths.line(intakeFlowerPose,preSecondFlowerPose).heading(Interpolator.piecewise()
                .until(0.1, Interpolator.constant(intakeFlowerPose.heading()))
                .until(0.7, Interpolator.tangent.reverse())
                .until(1, Interpolator.constant(preSecondFlowerPose.heading())));
    }

    private Path goIntakeSecondFlower() {
        return Paths.line(preSecondFlowerPose,intakeSecondFlowerPose).constant(intakeSecondFlowerPose.heading());
    }

    private Path leaveSecondFlower() {
        return Paths.line(intakeSecondFlowerPose, preSecondFlowerPose).constant(preSecondFlowerPose.heading());
    }

    private Path goParkBeforeCycle() {
        return Paths.line(preFlowerPose,parkPose).constant(intakeSecondFlowerPose.heading());
    }

    private Path goScoreSecondFlower() {
        return Paths.line(parkPose,preFlowerPose).constant(parkPose.heading());
    }

    private Path goPark() {
        return Paths.line(preFlowerPose,parkPose).constant(parkPose.heading());
    }


    public void setPathState(int pState) {
        pathState = pState;
        pathTimer.reset();
    }

    public void update() {
        switch (pathState) {
            // -- preload + primul tip (RedTwoTip) --
            case 0:
                Globals.force_flower = false;
                if (pathTimer.seconds() > 2.5)
                    shooter.state = Shooter.State.Shoot;

                if (pathTimer.seconds() > 3.75){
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
                if (follower.parametricCompletion() > 0.5)
                    Globals.force_flower = true;

                if (follower.parametricCompletion() > 0.995)
                    setPathState(4);
                break;
            case 4:
                if (pathTimer.seconds() > 1.8) {
                    shooter.state = Shooter.State.Shoot;
                    setPathState(5);
                }
                break;

            // -- al doilea tip (RedTwoTip) --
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
                if (pathTimer.seconds() > 2.8)
                    shooter.state = Shooter.State.Shoot;

                if (pathTimer.seconds() > 4)
                    setPathState(7);
                break;
            case 7:
                shooter.state = Shooter.State.Idle;
                intake.state = Intake.State.Intake;
                Globals.force_flower = false;
                follower.follow(goPreSecondFlower());
                setPathState(8);
                break;
            case 8:
                if (pathTimer.seconds() > 1)
                    Globals.force_flower = true;

                if (pathTimer.seconds() > 1.65) {
                    follower.follow(goIntakeSecondFlower());
                    setPathState(9);
                }
                break;
            case 9:
                if (Globals.fourth_ball || pathTimer.seconds() > 1.5) {
                    follower.follow(leaveSecondFlower());
                    setPathState(10);
                }
                break;
            case 10:
                if (pathTimer.seconds() > 1){
                    follower.follow(goParkBeforeCycle());
                    Globals.force_flower = false;
                    setPathState(11);
                    break;
                }
                break;
            case 11:
                if (follower.parametricCompletion() > 0.995)
                    setPathState(12);
                break;
            case 12:
                if (pathTimer.seconds() > 2.5) {
                    setPathState(13);
                    follower.follow(goScoreSecondFlower());
                }
                break;
            case 13:
                if (follower.parametricCompletion() > 0.995) {
                    setPathState(14);
                }
                break;
            case 14:
                if (pathTimer.seconds() > 0.75)
                    shooter.state = Shooter.State.Shoot;

                if (pathTimer.seconds() > 2.8)
                    setPathState(15);
                break;
            case 15:
                intake.state = Intake.State.Intake;
                follower.follow(goPark());
                break;
        }
    }

    @Override
    public void init() {
        Globals.alliance = Globals.Alliance.BLUE;
        Globals.faze = Globals.Faze.Auto;
        Globals.sotmActive = false;
        Globals.usingVoltageComp = false;
        Globals.force_flower = false;
        Intake.transfer_pow = 0.7;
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

        telemetry.addData("path state", pathState);
        telemetry.addData("X", follower.pose().x());
        telemetry.addData("Y", follower.pose().y());
        telemetry.addData("path state", pathState);
        telemetry.addData("Heading", Math.toDegrees(follower.pose().heading()));
        telemetry.addData("Follower Mode", follower.mode());
        telemetry.addData("shooter target vel,", Shooter.targetVel);
        telemetry.addData("shooter error vel,", Shooter.error);
        telemetry.addData("shooter target vel,", Globals.Shooter.velocity);
        telemetry.addData("parametric completation:" , follower.parametricCompletion());
//        loopTimer.addTelemetry(telemetry);
        telemetry.update();
    }
}
