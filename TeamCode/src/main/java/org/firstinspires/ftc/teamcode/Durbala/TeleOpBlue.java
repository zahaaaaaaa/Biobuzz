package org.firstinspires.ftc.teamcode.Durbala;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Durbala.SubSystems.Turret;
import org.firstinspires.ftc.teamcode.Durbala.Utils.Globals;
import org.firstinspires.ftc.teamcode.Durbala.Utils.Robot;

@TeleOp(name = "TeleOp Blue")
public class TeleOpBlue extends LinearOpMode {
    Robot robot;

    @Override
    public void runOpMode() {
        Globals.Toggle.sotm = false;
        Globals.Toggle.voltage_comp = false;
        Globals.Toggle.force_flower = false;

        robot = new Robot(this, Globals.Alliance.BLUE, Globals.Faze.TeleOp);

        robot.setStartPose(Globals.autonomusEndPose);

        telemetry.setMsTransmissionInterval(15);
        telemetry.addLine("Ce i in mana nu i minciuna");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            robot.buttons();
            robot.update();

            Pose pose = robot.follower.pose();

            telemetry.addData("x", pose.x());
            telemetry.addData("y", pose.y());
            telemetry.addData("heading", Math.toDegrees(pose.heading()));
            telemetry.addData("distance from goal", Globals.distanceFromGoal);
            telemetry.addData("virtual distance", Globals.distanceFromVirtualGoal);
            telemetry.addData("time of flight", Globals.Sotm.timeOfFlight);
            telemetry.addData("looking at", Globals.Goals.lookingAt);

            telemetry.addData("shooter target vel", Globals.Shooter.targetVel);
            telemetry.addData("shooter vel", Globals.Shooter.velocity);
            telemetry.addData("shooter pow", Globals.Shooter.pow);

            telemetry.addData("turret relative angle", Turret.relative_angle);
            telemetry.addData("turret target angle", Math.toDegrees(Turret.target_angle));
            telemetry.addData("ghost x / y", "%.1f %.1f", Globals.Goals.ghostX, Globals.Goals.ghostY);
            telemetry.addData("offset turret", Globals.Turret.offset);
            telemetry.addData("offset shooter", Globals.Shooter.offset);

            telemetry.addData("balls", "%b %b %b %b", Globals.first_ball, Globals.second_ball, Globals.third_ball, Globals.fourth_ball);
            telemetry.update();
        }
    }
}
