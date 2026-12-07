package org.firstinspires.ftc.teamcode.Valvoasilii.Auto;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;
import static com.pedropathing.api.Paths.path;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;
import static org.firstinspires.ftc.teamcode.Valvoasilii.SubSystems.Intake.flower_up;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Vector;
import com.pedropathing.math.Velocity;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;
import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.Valvoasilii.SubSystems.Intake;
import org.firstinspires.ftc.teamcode.Valvoasilii.SubSystems.Sensors;
import org.firstinspires.ftc.teamcode.Valvoasilii.SubSystems.Shooter;
import org.firstinspires.ftc.teamcode.Valvoasilii.SubSystems.Turret;
import org.firstinspires.ftc.teamcode.Valvoasilii.Utils.Globals;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

@Autonomous(name = "Bate PLA in voi cum bate inima n noi (RED)")
public class RedTwoTip extends OpMode {
    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();
    Shooter shooter;
    Intake intake;
    Sensors sensors;
    Turret turret;

    public static int pathState = 0;
    private Timer pathTimer;

    // Poses
    private final Pose startPose = poseFactory.of(38.5, 8, 180);
    private final Pose cornerIntakePose = poseFactory.of(8.28, 8, 180);
    private final Pose preFlowerPose = poseFactory.of(50, 127 , 75);
    private final Pose preFlowerSwitchPose = poseFactory.of(42.3864, 125, 180);
    private final Pose intakeFlowerPose = poseFactory.of(50,130.8, 90);
    private final Pose parkPose = poseFactory.of(11.38,117.4, 90);

    // Path methods
    private Path goCornerIntake() {
        return line(startPose, cornerIntakePose).linear(startPose, cornerIntakePose);
    }
    private Path goPreFlower() {
        return Paths.line(cornerIntakePose, preFlowerPose).heading(Interpolator.piecewise()
                        .until(0.1, Interpolator.constant(preFlowerSwitchPose))
                        .until(1, Interpolator.tangent));
    }

    private Path intakeFlower() {
        return Paths.line(preFlowerPose,intakeFlowerPose).constant(intakeFlowerPose.heading());
    }

    private Path goPark() {
        return Paths.line(intakeFlowerPose,parkPose).constant(parkPose.heading());
    }

    private Path intakeSecondFlower() {
        return Paths.line(preFlowerPose,preFlowerPose);
    }


    public void setPathState(int pState) {
        pathState = pState;
        pathTimer.reset();
    }

    public void update() {
        switch (pathState) {
            case 0:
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
        Globals.alliance = Globals.Alliance.RED;
        Globals.faze = Globals.Faze.Auto;
        Globals.sotmActive = false;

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
        telemetry.update();
    }
}