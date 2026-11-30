package org.firstinspires.ftc.teamcode.Valvoasilii.Auto;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;
import static com.pedropathing.api.Paths.path;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Vector;
import com.pedropathing.math.Velocity;
import com.pedropathing.paths.Path;
import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.Valvoasilii.SubSystems.Intake;
import org.firstinspires.ftc.teamcode.Valvoasilii.SubSystems.Sensors;
import org.firstinspires.ftc.teamcode.Valvoasilii.SubSystems.Shooter;
import org.firstinspires.ftc.teamcode.Valvoasilii.SubSystems.Turret;
import org.firstinspires.ftc.teamcode.Valvoasilii.Utils.Globals;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

@Autonomous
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
    private final Pose startPose = poseFactory.of(24, 24, 0);
    private final Pose cornerIntakePose = poseFactory.of(48, 48, 90);
    private final Pose shootingPose = poseFactory.of(100, 100 , 100);
    private final Pose shootingPose2 = poseFactory.of(1120, 100 , 100);
    private final Pose flowerPose = poseFactory.of(100, 100 , 100);

//    private final Pose parkPose = poseFactory.of(72, 48, 90);

    // Path methods
    private Path goCornerIntake() {
        return line(startPose, cornerIntakePose).linear(startPose, cornerIntakePose);
    }

    private Path goScore() {
        return line(cornerIntakePose, shootingPose).tangent();
    }


    private Path goFlower() {
        return line(shootingPose2, flowerPose).tangent();
    }


    public void setPathState(int pState) {
        pathState = pState;
        pathTimer.reset();
    }

    public void update() {
        switch (pathState) {
            case 0:
                shooter.state = Shooter.State.Shoot;
                setPathState(1);
                break;
            case 1:
                if (pathTimer.seconds() > 2) {
                    shooter.state = Shooter.State.Idle;
                    intake.state = Intake.State.Intake;
                    follower.follow(goCornerIntake());
                    setPathState(2);
                }
                break;
            case 2:
                if(Globals.fourth_ball || pathTimer.seconds() > 5) {
                    follower.follow(goScore());
                    setPathState(3);
                }
                break;
            case 3:
                if(pathTimer.seconds() > 4) {
                    shooter.state = Shooter.State.Shoot;
                    setPathState(4);
                }
                break;
            case 4:
                if(pathTimer.seconds() > 2) {
                    Globals.force_flower = true;
                    shooter.state = Shooter.State.Idle;
                    intake.state = Intake.State.Intake;
                    follower.follow(goFlower());
                    setPathState(5);
                }
                break;
            case 5:
                break;
        }
    }


    @Override
    public void init() {
        Globals.alliance = Globals.Alliance.RED;
        Globals.faze = Globals.Faze.Auto;

        pathTimer = new Timer();

        shooter = new Shooter(hardwareMap);
        turret = new Turret(hardwareMap);
        intake = new Intake(hardwareMap);
        sensors = new Sensors(hardwareMap);

        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);
        follower.update();
    }

    @Override
    public void start() {
        setPathState(0);
    }


    @Override
    public void loop() {
        Pose pose = follower.pose();
        Velocity velo = follower.velocity();

        shooter.update(pose.x(), pose.y(), velo.vx, velo.vy, pose.heading());
        turret.update(pose.x(), pose.y(), velo.vx, velo.vy, velo.omega , pose.heading());
        intake.update();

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