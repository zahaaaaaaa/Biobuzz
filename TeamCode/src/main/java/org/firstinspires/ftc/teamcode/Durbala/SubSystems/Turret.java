package org.firstinspires.ftc.teamcode.Durbala.SubSystems;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.Durbala.Utils.Globals;

import dev.frozenmilk.dairy.cachinghardware.CachingServo;

@Configurable
public class Turret {
    final TelemetryManager telemetryM;
    CachingServo servoLeft, servoRight, servoCenter;
    Sensors sensors;

    public static double pos_test = 0.5;
    public static double target_angle, relative_angle, target_position;
    public static double shooterWorldX, shooterWorldY;
    public static double MIN_ANGLE = -140, MAX_ANGLE = 120, MIN_POS = 0.0545555555, MAX_POS = 0.883666666, heading_comp = 0.0;
    public static double xGoal, yGoal;

    // --- TUNING VARIABLES ---
    public static double sotmGain = 1.0;      // Scales SOTM lead (lower if it leads too far ahead)
    public static int SOTM_ITERATIONS = 3;
    public enum State {
        FailSafe,
        Normal
    }
    public State state;

    public void moveTo(double pos) {
        servoCenter.setPosition(pos);
        servoRight.setPosition(pos);
        servoLeft.setPosition(pos);
    }

    public void update(double x, double y, double vx, double vy, double vh, double heading) {
        shooterWorldX = x + (Globals.shooterOffset * Math.cos(heading));
        shooterWorldY = y + (Globals.shooterOffset * Math.sin(heading));

        Pose selectedGoal = Globals.getSelectedGoal(Globals.alliance, new Pose(x, y));
        xGoal = selectedGoal.x();
        yGoal = selectedGoal.y();

        // SOTM BIAS ----------------------------------------------------

        if (Globals.sotmActive) {
            double cleanVx = (Math.abs(vx) < Globals.deadBandTurret) ? 0.0 : vx;
            double cleanVy = (Math.abs(vy) < Globals.deadBandTurret) ? 0.0 : vy;
            double cleanVh = (Math.abs(vh) < Globals.deadBandTurret) ? 0.0 : vh;

            double rotationalVx = -cleanVh * Globals.shooterOffset * Math.sin(heading);
            double rotationalVy = cleanVh * Globals.shooterOffset * Math.cos(heading);

            double shooterVx = cleanVx + rotationalVx;
            double shooterVy = cleanVy + rotationalVy;

            double dist = Math.hypot(xGoal - shooterWorldX, yGoal - shooterWorldY);
            double timeToGoal;
            double ghostX = xGoal;
            double ghostY = yGoal;

            for (int i = 0; i < SOTM_ITERATIONS; i++) {
                timeToGoal = Globals.getTimeOfFlight(dist) * sotmGain;
                ghostX = xGoal - shooterVx * timeToGoal;
                ghostY = yGoal - shooterVy * timeToGoal;
                dist = Math.hypot(ghostX - shooterWorldX, ghostY - shooterWorldY);
            }

            Globals.ghostX = ghostX;
            Globals.ghostY = ghostY;

            target_angle = Math.atan2(ghostY - shooterWorldY, ghostX - shooterWorldX) + Math.PI;
        } else {
            target_angle = Math.atan2(yGoal - shooterWorldY, xGoal - shooterWorldX) + Math.PI;
        }

        // CALCUL TARGET ----------------------------------------------------

        target_angle = AngleUnit.normalizeRadians(target_angle);
        relative_angle = Math.toDegrees(AngleUnit.normalizeRadians(target_angle - heading)) + Globals.offset_turret;
        relative_angle = Math.max(MIN_ANGLE, Math.min(MAX_ANGLE, relative_angle));
        target_position = Range.scale(relative_angle, MIN_ANGLE, MAX_ANGLE, MIN_POS, MAX_POS);

        // STATES ----------------------------------------------------

        switch (state) {
            case FailSafe:
                moveTo(pos_test);
                break;
            case Normal:
               moveTo(target_position);
//                moveTo(pos_test);
                break;
        }
    }

    public Turret(HardwareMap map) {
        servoLeft   = new CachingServo (map.get(Servo.class, Globals.servo_left));
        servoRight  = new CachingServo (map.get(Servo.class, Globals.servo_right));
        servoCenter = new CachingServo (map.get(Servo.class, Globals.servo_center));

        servoCenter.setDirection(Servo.Direction.REVERSE);

        sensors     = new Sensors(map);
        telemetryM  = PanelsTelemetry.INSTANCE.getTelemetry();

        state       = State.Normal;
    }
}