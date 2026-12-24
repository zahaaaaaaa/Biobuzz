package org.firstinspires.ftc.teamcode.Durbala.SubSystems;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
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

    public static double pos_test = 0.505;
    public static double target_angle, relative_angle, target_position;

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

    // Ghost-ul vine din Maths.calculate.sotm (fără SOTM e chiar goal-ul).
    public void update(double heading) {

        // CALCUL TARGET ----------------------------------------------------

        target_angle = Math.atan2(Globals.Goals.ghostY - Globals.shooterWorldY, Globals.Goals.ghostX - Globals.shooterWorldX) + Math.PI;
        target_angle = AngleUnit.normalizeRadians(target_angle);

        relative_angle = Math.toDegrees(AngleUnit.normalizeRadians(target_angle - heading)) + Globals.Turret.offset;
        relative_angle = Math.max(Globals.Turret.MIN_ANGLE, Math.min(Globals.Turret.MAX_ANGLE, relative_angle));
        target_position = Range.scale(relative_angle, Globals.Turret.MIN_ANGLE, Globals.Turret.MAX_ANGLE, Globals.Turret.MIN_POS, Globals.Turret.MAX_POS);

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
        servoLeft   = new CachingServo (map.get(Servo.class, Globals.Hardware.servo_left));
        servoRight  = new CachingServo (map.get(Servo.class, Globals.Hardware.servo_right));
        servoCenter = new CachingServo (map.get(Servo.class, Globals.Hardware.servo_center));
        telemetryM  =                   PanelsTelemetry.INSTANCE.getTelemetry();

        servoCenter.setDirection       (Servo.Direction.REVERSE);

        state       = State.Normal;
    }

}
