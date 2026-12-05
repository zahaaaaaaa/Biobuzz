package org.firstinspires.ftc.teamcode.pedroPathing;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
//<<<<<<< HEAD
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorEx;
//=======
import com.pedropathing.revhub.localizers.OctoQuadConfig;
import com.pedropathing.revhub.localizers.OctoQuadLocalizer;
import com.qualcomm.hardware.digitalchickenlabs.OctoQuad;
//>>>>>>> e5373d65ab5ddba0c81d89c88aa3dfda32a939a1
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.Valvoasilii.Utils.Globals;

public class Constants {
//<<<<<<< HEAD

    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("motor_fl");
        c.frontRightName.set("motor_fr");
        c.backLeftName.set("motor_bl");
        c.backRightName.set("motor_br");
        c.frontLeftDirection.set(DcMotorSimple.Direction.FORWARD);
        c.frontRightDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backLeftDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backRightDirection.set(DcMotorSimple.Direction.REVERSE);
        c.manualBrakeMode.set(true);
    });

    public static OctoQuadConfig localizerConfig = new OctoQuadConfig(c -> {
        c.name.set("octo");
        c.xPodPort.set(0);
        c.yPodPort.set(1);
        c.ticksPerUnit.set(505.316944406);
        c.xPodOffset.set(-6.003937007874016);
        c.yPodOffset.set(-3.1692913385826773);
        c.xPodDirection.set(OctoQuad.EncoderDirection.REVERSE);
        c.yPodDirection.set(OctoQuad.EncoderDirection.REVERSE);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
        c.i2cRecoveryMode.set(OctoQuad.I2cRecoveryMode.MODE_1_PERIPH_RST_ON_FRAME_ERR);
        c.headingScalar.set(1.0184756365670482);
    });



    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.2581504240073514);
                Controller secondaryTranslationalForward = Controller.proportional(0.0953796837643463);
                Controller primaryTranslationalLateral = Controller.proportional(0.3299458886111096);
                Controller secondaryTranslationalLateral = Controller.proportional(0.1219061895252889);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.010352905472859091));
                c.brake.set(Controller.proportionalFeedforward(0.008799969651930228));

                c.headingFeedback.set(Controller.proportional(5.16006770120827));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.059822238115467434, 0.003005244080538625));

                c.linearBrakeCoefficients.set(Matrix.diag(0.10269308154648535, 0.053635309024560644));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.001233617548828344, 0.0017625191467511333));

                c.maxAchievableForwardVelocity.set(91.29711993010639);
                c.maxAchievableStrafeVelocity.set(73.1643897054378);
                c.naturalForwardDeceleration.set(20.786805941204346);
                c.naturalStrafeDeceleration.set(57.9913904612806);
            }
    );

    public static Follower create(HardwareMap h) {
        return new Follower(
                new OctoQuadLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }
}