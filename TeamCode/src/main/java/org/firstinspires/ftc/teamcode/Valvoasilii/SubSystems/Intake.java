package org.firstinspires.ftc.teamcode.Valvoasilii.SubSystems;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;

import com.pedropathing.controllers.Controller;
import com.pedropathing.controllers.PIDController;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoImpl;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.Valvoasilii.Utils.Globals;

import dev.frozenmilk.dairy.cachinghardware.CachingDcMotorEx;
import dev.frozenmilk.dairy.cachinghardware.CachingServo;

@Configurable
public class Intake {
    final TelemetryManager telemetryM;
    Sensors sensors;
    CachingDcMotorEx transfer, intake;
    public CachingServo flower, dropdown;
    private static double flower_up = 0.94, flower_down = 0.225;
    private static double dropdown_up = 0.68, dropdown_down = 0.775;
    private static double transfer_pow = 0.9, intake_pow = 1.0;

    VoltageSensor voltageSensorIntake;

    public enum State {
        Intake,
        Transfer,
        Stopped,
        Reverse
    }
    public State state;

    public void update(Gamepad gamepad) {
        sensors.checkFullTransfer();

        if (Globals.start_transfer)
            state = State.Transfer;

        switch (state) {
            case Intake:
                flower.setPosition((Globals.force_flower) ? flower_down : flower_up);

                if (Globals.fourth_ball) {
                    if (Globals.faze == Globals.Faze.TeleOp)
                        gamepad.rumble(50);
                    intake.setPower(0);
                    dropdown.setPosition(dropdown_up);
                } else {
                    intake.setPower(intake_pow);
                    dropdown.setPosition(dropdown_down);
                }

                if (Globals.second_ball) transfer.setPower(0);
                else transfer.setPower(1);

                break;
            case Stopped:
                intake.setPower(0);
                transfer.setPower(0);
                dropdown.setPosition(dropdown_up);

                flower.setPosition((Globals.force_flower) ? flower_down : flower_up);

                break;
            case Transfer:
                intake.setPower(transfer_pow);
                transfer.setPower(transfer_pow * 0.75);
                flower.setPosition((Globals.force_flower) ? flower_down : flower_up);
                dropdown.setPosition(dropdown_down);

                break;
            case Reverse:
                intake.setPower(-0.4);
                transfer.setPower(-0.4);
                flower.setPosition(flower_up);
                dropdown.setPosition(dropdown_down);
                break;
        }
    }

    public boolean is_intaking() {
        return intake.getPower() != 0;
    }
    public Intake(HardwareMap hardwareMap) {
        intake   = new CachingDcMotorEx  (hardwareMap.get(DcMotorEx.class, Globals.motor_intake));
        transfer = new CachingDcMotorEx  (hardwareMap.get(DcMotorEx.class, Globals.motor_transfer));
        flower   = new CachingServo      (hardwareMap.get(Servo.class, Globals.servo_flower));
        dropdown = new CachingServo      (hardwareMap.get(Servo.class, Globals.servo_dropdown));

        sensors = new Sensors(hardwareMap);

        transfer.setDirection            (DcMotorSimple.Direction.REVERSE);

        transfer.setZeroPowerBehavior    (DcMotor.ZeroPowerBehavior.FLOAT);
        intake.setZeroPowerBehavior      (DcMotor.ZeroPowerBehavior.FLOAT);

        intake.setMode                   (DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        transfer.setMode                 (DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        state = State.Intake;
        sensors.resetTransfer();
        flower.setPosition(flower_up);
        dropdown.setPosition(dropdown_down);

        voltageSensorIntake = hardwareMap.voltageSensor.iterator().next();

        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
    }
}