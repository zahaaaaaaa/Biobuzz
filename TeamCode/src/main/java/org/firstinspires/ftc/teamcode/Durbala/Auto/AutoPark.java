package org.firstinspires.ftc.teamcode.Durbala.Auto;

import androidx.annotation.AnyThread;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;

import java.util.Timer;

@Disabled
@Autonomous(name = "auto park")
public class AutoPark extends OpMode {
    DcMotor fata_stanga,fata_dreapta,spate_stanga,spate_dreapta;
    ElapsedTime timer = new ElapsedTime(ElapsedTime.Resolution.SECONDS);
    int timeout = 3;

    public void setPower(double pow) {
        fata_dreapta.setPower(pow);
        fata_stanga.setPower(pow);
        spate_stanga.setPower(pow);
        spate_dreapta.setPower(pow);
    }

    @Override
    public void init() {
        fata_stanga = hardwareMap.get(DcMotor.class, "fata_stanga");
        fata_dreapta = hardwareMap.get(DcMotor.class, "fata_drepata");
        spate_dreapta = hardwareMap.get(DcMotor.class, "spate_dreapta");
        spate_stanga = hardwareMap.get(DcMotor.class, "spate_stanga");

//        fata_stanga.setDirection(DcMotorSimple.Direction.REVERSE);
//        fata_dreapta.setDirection(DcMotorSimple.Direction.REVERSE);
//        spate_dreapta.setDirection(DcMotorSimple.Direction.REVERSE);
//        spate_stanga.setDirection(DcMotorSimple.Direction.REVERSE);

        fata_stanga.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        fata_dreapta.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        spate_dreapta.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        spate_stanga.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    @Override
    public void start() {
        timer.reset();
    }

    @Override
    public void loop() {
        if (timer.seconds() < timeout)
            setPower(0.5);
        else
            setPower(0);
    }

}
