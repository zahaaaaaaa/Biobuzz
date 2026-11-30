package org.firstinspires.ftc.teamcode.Valvoasilii.SubSystems;

//import android.health.connect.changelog.ChangeLogsRequest;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.digitalchickenlabs.OctoQuad;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.Valvoasilii.Utils.Globals;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

public class Sensors {
    Follower follower;
    private Pose startingPose = new Pose(7.25, 6.12, Math.toRadians(0));
    public AnalogInput first_sensor, third_sensor, fourth_sensor, second_sensor;
    AnalogInput stopper_a;
    OctoQuad octoQuad;
    public static double stopper_open_voltage = 1.84;

    // TRANSFER -----------------------

    public void checkFullTransfer() {
        if ( first_sensor.getVoltage() >= 2.57 ) Globals.first_ball = true;
        if ( Globals.first_ball && second_sensor.getVoltage() >= 2.65 ) Globals.second_ball = true;
        if ( Globals.second_ball && third_sensor.getVoltage() >= 2.55 ) Globals.third_ball = true;
        if ( Globals.third_ball && fourth_sensor.getVoltage() >= 2.55 ) Globals.fourth_ball = true;
    }

    public void resetTransfer() {
        Globals.first_ball = false; Globals.second_ball = false;
        Globals.third_ball = false; Globals.fourth_ball = false;
    }

    public double getTOF(double distance) {return 0;}


    //STOPPER -----------------------

    public double readStopperAnalog() { return stopper_a.getVoltage(); }
    public boolean stopperOpen() { return (readStopperAnalog() > stopper_open_voltage); }
    public Sensors(HardwareMap hardwareMap) {
        follower = Constants.create(hardwareMap);

        first_sensor = hardwareMap.get(AnalogInput.class, "first");
        second_sensor = hardwareMap.get(AnalogInput.class, "second");
        third_sensor = hardwareMap.get(AnalogInput.class, "third");
        fourth_sensor = hardwareMap.get(AnalogInput.class, "fourth");
        stopper_a = hardwareMap.get(AnalogInput.class, "stopper_a");

        octoQuad = hardwareMap.get(OctoQuad.class, "octo");
    }
}