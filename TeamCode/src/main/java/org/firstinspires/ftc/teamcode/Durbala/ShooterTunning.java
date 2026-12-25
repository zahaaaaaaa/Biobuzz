package org.firstinspires.ftc.teamcode.Durbala;

import com.pedropathing.math.Pose;
import com.pedropathing.revhub.localizers.OctoQuadLocalizer;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Sensors;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Shooter;
import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Turret;
import org.firstinspires.ftc.teamcode.Durbala.Utils.Globals;
import org.firstinspires.ftc.teamcode.Durbala.Utils.Maths;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

@TeleOp(name = "Shooter Tunning")
public class ShooterTunning extends LinearOpMode {

    @Override
    public void runOpMode() {
        Globals.Toggle.sotm = false;
        Globals.Goals.resetSelection();
        if (Globals.alliance == null) Globals.alliance = Globals.Alliance.BLUE;

        Shooter shooter = new Shooter(hardwareMap, new Sensors(hardwareMap));
        Turret turret = new Turret(hardwareMap);

        // Doar odometria, fara Follower, ca sa nu primeasca putere rotile.
        OctoQuadLocalizer localizer = new OctoQuadLocalizer(hardwareMap, Constants.localizerConfig);
        localizer.setPose(Globals.autonomusEndPose);

        while (opModeInInit()) {
            if (gamepad1.cross) Globals.alliance = Globals.Alliance.BLUE;
            if (gamepad1.circle) Globals.alliance = Globals.Alliance.RED;

            telemetry.addData("Alianta (X = albastru, O = rosu)", Globals.alliance);
            telemetry.addLine("La START volantul si tureta pornesc singure. Scoate bilele din robot.");
            telemetry.update();
        }

        while (opModeIsActive()) {
            // Aceleasi pozitii de reset ca in Robot.
            if (gamepad1.share)
                localizer.setPose((Globals.alliance == Globals.Alliance.BLUE)
                        ? new Pose(105.3, 71, Math.toRadians(180))
                        : new Pose(37.4, 71, Math.toRadians(0)));

            localizer.update();
            Pose pose = localizer.pose();

            Maths.calculate.sotm(pose.x(), pose.y(), 0, 0, 0, pose.heading());
            turret.update(pose.heading());
            shooter.tunning();

            telemetry.addLine(shooter.tuneStatus);
            telemetry.addData("looking at", Globals.Goals.lookingAt);
            telemetry.addData("distance from goal", Globals.distanceFromGoal);
            telemetry.addData("x / y / heading", "%.1f %.1f %.1f", pose.x(), pose.y(), Math.toDegrees(pose.heading()));
            telemetry.update();
        }
    }
}
