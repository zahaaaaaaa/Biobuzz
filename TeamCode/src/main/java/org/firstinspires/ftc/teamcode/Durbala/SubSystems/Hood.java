package org.firstinspires.ftc.teamcode.Durbala.SubSystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Durbala.Utils.Globals;
import org.firstinspires.ftc.teamcode.Durbala.Utils.Maths;

import dev.frozenmilk.dairy.cachinghardware.CachingServo;

public class Hood {
    CachingServo hood;

    public void update() {
        double dist = (Globals.Toggle.sotm) ? Globals.distanceFromVirtualGoal : Globals.distanceFromGoal;
        double pos = Maths.calculateHoodAngle(dist);

        pos = Maths.calculate.clamp(pos, Globals.Hood.full_down, Globals.Hood.full_up);

        hood.setPosition(pos);
    }

    public Hood(HardwareMap hardwareMap) {
        hood = new CachingServo(hardwareMap.get(Servo.class, Globals.Hardware.servo_hood));

        hood.setPosition       (Globals.Hood.full_down);

//        hood.setPosition       (Servo.Direction.REVERSE);
    }
}
