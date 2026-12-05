package org.firstinspires.ftc.teamcode.Valvoasilii.SubSystems;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.Valvoasilii.Utils.Globals;

import dev.frozenmilk.dairy.cachinghardware.CachingServo;

@Configurable
public class Turret {
    final TelemetryManager telemetryM;
    CachingServo servoLeft, servoRight, servoCenter;
    Sensors sensors;
    ElapsedTime loopTimer = new ElapsedTime();

    public static double pos_test = 0.498;
    public static double target_angle, relative_angle, target_position;
    public static double shooterWorldX, shooterWorldY;
    public static double MIN_ANGLE = -140, MAX_ANGLE = 160, MIN_POS = 0.1651111111, MAX_POS = 0.8804444444, heading_comp = 0.0;
    public static double xGoal, yGoal;

    // --- NEW TUNING VARIABLES ---
    public static double maxPosPerSec = 0.9;   // Caps turret speed (lower = less overshoot)
    public static double velFilterAlpha = 0.2; // Smooths vx/vy noise (0.1 = smoother, 1.0 = raw)
    public static double sotmGain = 0.85;      // Scales SOTM lead (lower if it leads too far ahead)

    private double currentPosition = pos_test;
    private double filteredVx = 0, filteredVy = 0;
    private boolean initialized = false;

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
        double dt = loopTimer.seconds();
        loopTimer.reset();
        // Guard against huge dt on the very first loop
        if (dt > 0.2) dt = 0.02;

        shooterWorldX = x + (Globals.shooterOffset * Math.cos(heading));
        shooterWorldY = y + (Globals.shooterOffset * Math.sin(heading));

        Pose selectedGoal = Globals.getSelectedGoal(Globals.alliance, new Pose(x, y));
        xGoal = selectedGoal.x();
        yGoal = selectedGoal.y();

        // SOTM BIAS ----------------------------------------------------

        if (Globals.sotmActive) {
            double deadzone = Globals.deadBandTurret;

            double cleanVx = (Math.abs(vx) < deadzone) ? 0 : vx;
            double cleanVy = (Math.abs(vy) < deadzone) ? 0 : vy;

            // Low-pass filter on velocity to stop jittery lead spikes
            filteredVx = velFilterAlpha * cleanVx + (1.0 - velFilterAlpha) * filteredVx;
            filteredVy = velFilterAlpha * cleanVy + (1.0 - velFilterAlpha) * filteredVy;

            double timeToGoal = Globals.getTimeOfFlight(Globals.virtualDistanceFromGoal) * sotmGain;

            double ghostX = xGoal - (filteredVx * timeToGoal);
            double ghostY = yGoal - (filteredVy * timeToGoal);

            Globals.ghostX = ghostX;
            Globals.ghotY = ghostY;

            target_angle = Math.atan2(ghostY - shooterWorldY, ghostX - shooterWorldX) + Math.PI;
        } else {
            target_angle = Math.atan2(yGoal - shooterWorldY, xGoal - shooterWorldX) + Math.PI;
        }

        // CALCUL TARGET ----------------------------------------------------

        target_angle = AngleUnit.normalizeRadians(target_angle);
        relative_angle = Math.toDegrees(AngleUnit.normalizeRadians(target_angle - heading)) + Globals.offset_turret;
        relative_angle = Math.max(MIN_ANGLE, Math.min(MAX_ANGLE, relative_angle));
        target_position = Range.scale(relative_angle, MIN_ANGLE, MAX_ANGLE, MIN_POS, MAX_POS);

        if (!initialized) {
            currentPosition = target_position;
            initialized = true;
        }

        // SLEW-RATE LIMITER (prevents slamming & overshooting) -------------
        double maxStep = maxPosPerSec * dt;
        double delta = target_position - currentPosition;
        if (Math.abs(delta) > maxStep) {
            currentPosition += Math.signum(delta) * maxStep;
        } else {
            currentPosition = target_position;
        }

        // STATES ----------------------------------------------------

        switch (state) {
            case FailSafe:
                moveTo(pos_test);
                currentPosition = pos_test;
                break;
            case Normal:
                moveTo(currentPosition);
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