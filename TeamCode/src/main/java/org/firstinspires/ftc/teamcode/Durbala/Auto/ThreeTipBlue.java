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
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Intake;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Sensors;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Shooter;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Turret;
import org.firstinspires.ftc.teamcode.Durbala.Utils.Globals;
import org.firstinspires.ftc.teamcode.Durbala.Utils.LimeLight;
import org.firstinspires.ftc.teamcode.Durbala.Utils.Robot;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

public class ThreeTipBlue extends OpMode {
    Robot robot;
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
        robot = new Robot(this, Globals.Alliance.BLUE, Globals.Faze.Auto);
        robot.setStartPose(startingPose);
        limeLight = new LimeLight(hardwareMap);
        setPathState(0);
        robot.update();
    }

    @Override
    public void init_loop() {
        robot.update();
        limeLight = new LimeLight(hardwareMap);
    }

    @Override
    public void loop() {
        robot.update();
        update();
    }

    public void update() {
        switch (pathState) {
            case 0:
                if (pathTimer.seconds() > 1.2)
                    robot.shoot();

                if (pathTimer.seconds() > 1.5)
                    setPathState(1);

                break;
            case 1:
                robot.follower.follow(goCornerIntake());

                if (robot.follower.parametricCompletion() > 0.995 || Globals.fourth_ball) {
                    robot.follower.follow(goPreFlower());
                    setPathState(2);
                }

                break;
            case 2:
                if (robot.follower.parametricCompletion() > 0.995) {
                    robot.shoot();
                    setPathState(3);
                }

                break;
            case 3:
                if (pathTimer.milliseconds() > 500) {
                    robot.intake();
                    robot.idle();

                    robot.follower.follow(intakeFlower());
                    setPathState(4);
                }

                break;
            case 4:
                if (Globals.fourth_ball || robot.follower.parametricCompletion() > 0.995) {
                    robot.shoot();
                    setPathState(5);
                }

                break;
            case 5:
                if (pathTimer.milliseconds() > 500) {
                    robot.idle();
                    robot.intake();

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

    @Override
    public void stop() {
        Globals.autonomusEndPose = robot.follower.pose();
    }

    public void setPathState(int pState) {
        pathState = pState;
        pathTimer.reset();
    }
}
