package org.firstinspires.ftc.teamcode.Durbala.Auto;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;
import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

//import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Hood;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Hood;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Intake;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Sensors;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Shooter;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Turret;
import org.firstinspires.ftc.teamcode.Durbala.Utils.Globals;
import org.firstinspires.ftc.teamcode.Durbala.Utils.LimeLight;
import org.firstinspires.ftc.teamcode.Durbala.Utils.Maths;
import org.firstinspires.ftc.teamcode.Durbala.Utils.Robot;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

import javax.net.ssl.SNIHostName;

public class ThreeTipBlue extends OpMode {
//    Robot robot;
    Follower follower;
    Shooter shooter;
    Intake intake;
    Turret turret;
    Sensors sensors;
    Hood hood;
    LimeLight limeLight;
    Timer pathTimer;
    boolean tipped = false;
    int pathState = 0;
    private final PoseFactory poseFactory = PoseFactory.degrees();
    private final Pose startingPose = poseFactory.of(0,0,0);
    private final Pose cornerIntakePose = poseFactory.of(8.28, 8, 180);
    private final Pose preFlowerPose = poseFactory.of(48.5, 125.4 , 90);
    private final Pose intakeFlowerPose = poseFactory.of(48.5,129, 90);
    private Path goCornerIntake() {
        return Paths.line(startingPose,cornerIntakePose).tangent();
    }
    private Path goPreFlower() {
        return Paths.line(cornerIntakePose,preFlowerPose).heading(Interpolator.piecewise()
                .until(0.1,Interpolator.constant(cornerIntakePose.heading()))
                .until(0.9,Interpolator.tangent)
                .until(1.0,Interpolator.constant(preFlowerPose.heading()))
        );
    }
    private Path intakeFlower() {
        return Paths.line(preFlowerPose,intakeFlowerPose).tangent();
    }

    @Override
    public void init() {
        sensors = new Sensors(hardwareMap);
        intake = new Intake(hardwareMap,sensors);
        turret = new Turret(hardwareMap);
        shooter = new Shooter(hardwareMap,sensors);
        hood = new Hood(hardwareMap);
        follower = Constants.create(hardwareMap);

        follower.setPose(startingPose);
        Globals.alliance = Globals.Alliance.BLUE;
        Globals.faze = Globals.Faze.Auto;
        Globals.Toggle.sotm = false;
        Globals.Toggle.force_flower = false;
        Globals.Toggle.voltage_comp = false;

        Maths.calculate.sotm(follower.pose().x(),follower.pose().y(),follower.velocity().vx,follower.velocity().vy,follower.velocity().omega,follower.pose().heading());
        turret.update(follower.pose().heading());
        hood.update();

        limeLight = new LimeLight(hardwareMap);
        setPathState(0);
    }

    @Override
    public void init_loop() {
        Maths.calculate.sotm(follower.pose().x(),follower.pose().y(),follower.velocity().vx,follower.velocity().vy,follower.velocity().omega,follower.pose().heading());
        limeLight = new LimeLight(hardwareMap);
    }

    @Override
    public void loop() {
        Maths.calculate.sotm(follower.pose().x(),follower.pose().y(),follower.velocity().vx,follower.velocity().vy,follower.velocity().omega,follower.pose().heading());
        intake.update(gamepad1);
        turret.update(follower.pose().x());
        shooter.update();
        update();
    }

    public void update() {
        switch (pathState) {
            case 0:
                if (pathTimer.seconds() > 1.2)
                    shoot();

                if (pathTimer.seconds() > 1.5)
                    setPathState(1);

                break;
            case 1:
                follower.follow(goCornerIntake());

                if (follower.parametricCompletion() > 0.995 || Globals.fourth_ball) {
                    follower.follow(goPreFlower());
                    setPathState(2);
                }

                break;
            case 2:
                if (follower.parametricCompletion() > 0.995) {
                    shoot();
                    setPathState(3);
                }

                break;
            case 3:
                if (pathTimer.milliseconds() > 500) {
                    intake();
                    idle();

                    follower.follow(intakeFlower());
                    setPathState(4);
                }

                break;
            case 4:
                if (Globals.fourth_ball || follower.parametricCompletion() > 0.995) {
                    shoot();
                    setPathState(5);
                }

                break;
            case 5:
                if (pathTimer.milliseconds() > 500) {
                    idle();
                    intake();

                    setPathState(6);
                }

                break;
            case 6:
                boolean checking = pathTimer.seconds() < 1;

                if (checking)
                    tipped = limeLight.isTipped();

                if (!checking)
                    setPathState(7);

                break;
            case 7:

                break;
        }
    }

    public void shoot() {shooter.state = Shooter.State.Shoot;}
    public void idle() {shooter.state = Shooter.State.Idle;}
    public void intake() {intake.state = Intake.State.Intake;}

    @Override
    public void stop() {
        Globals.autonomusEndPose = follower.pose();
    }

    public void setPathState(int pState) {
        pathState = pState;
        pathTimer.reset();
    }
}
