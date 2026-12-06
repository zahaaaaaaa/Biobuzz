package org.firstinspires.ftc.teamcode.Valvoasilii.SubSystems;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.Valvoasilii.Utils.Globals;

import dev.frozenmilk.dairy.cachinghardware.CachingServo;

@Configurable
public class Turret {
    final TelemetryManager telemetryM;
    CachingServo servoLeft, servoRight, servoCenter;
    Sensors sensors;

    public static double pos_test = 0.506;
    public static double target_angle, relative_angle, target_position;
    public static double shooterWorldX, shooterWorldY;
    public static double MIN_ANGLE = -160, MAX_ANGLE = 175, MIN_POS = 0.12911111, MAX_POS = 0.91822222, heading_comp = 0.0;
    public static double xGoal, yGoal;

    // --- TUNING VARIABLES ---
    public static double sotmGain = 0.85;      // Scales SOTM lead (lower if it leads too far ahead)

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

//        if (Globals.sotmActive) {
//            double deadzone = Globals.deadBandTurret;
//
//            double cleanVx = (Math.abs(vx) < deadzone) ? 0 : vx;
//            double cleanVy = (Math.abs(vy) < deadzone) ? 0 : vy;
//
//            // Low-pass filter on velocity to stop jittery lead spikes
//            double timeToGoal = Globals.getTimeOfFlight(Globals.virtualDistanceFromGoal) * sotmGain;
//
//            double ghostX = xGoal - (cleanVx * timeToGoal);
//            double ghostY = yGoal - (cleanVy * timeToGoal);
//
//            Globals.ghostX = ghostX;
//            Globals.ghotY = ghostY;
//
//            target_angle = Math.atan2(ghostY - shooterWorldY, ghostX - shooterWorldX) + Math.PI;
//        } else {
//            target_angle = Math.atan2(yGoal - shooterWorldY, xGoal - shooterWorldX) + Math.PI;
//        }

        if (Globals.sotmActive) {
            double deadzone = Globals.deadBandTurret;

            double cleanVx = Math.abs(vx) < deadzone ? 0.0 : vx;
            double cleanVy = Math.abs(vy) < deadzone ? 0.0 : vy;

            // Viteza shooterului produsă de rotația robotului în jurul centrului său
            double rotationalVx = -vh * Globals.shooterOffset * Math.sin(heading);
            double rotationalVy = vh * Globals.shooterOffset * Math.cos(heading);

            double shooterVx = cleanVx + rotationalVx;
            double shooterVy = cleanVy + rotationalVy;

            double timeToGoal = Globals.getTimeOfFlight(Globals.virtualDistanceFromGoal) * sotmGain;

            double ghostX = xGoal - shooterVx * timeToGoal;
            double ghostY = yGoal - shooterVy * timeToGoal;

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
                break;
        }
    }

    public Turret(HardwareMap map) {
        servoLeft   = new CachingServo(map.get(Servo.class, Globals.servo_left));
        servoRight  = new CachingServo(map.get(Servo.class, Globals.servo_right));
        servoCenter = new CachingServo(map.get(Servo.class, Globals.servo_center));

        servoCenter.setDirection(Servo.Direction.REVERSE);

        sensors     = new Sensors(map);
        telemetryM  = PanelsTelemetry.INSTANCE.getTelemetry();

        state       = State.Normal;
    }
}