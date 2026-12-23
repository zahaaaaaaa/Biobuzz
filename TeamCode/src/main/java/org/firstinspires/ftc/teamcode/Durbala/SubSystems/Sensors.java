package org.firstinspires.ftc.teamcode.Durbala.SubSystems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Durbala.Utils.Globals;

@Configurable
public class Sensors {
    public AnalogInput first_sensor, third_sensor, fourth_sensor, second_sensor;
    public static AnalogInput stopper_a;
    public static double stopper_open_voltage = 2.053;

    // TRANSFER -----------------------

    public void checkFullTransfer() {
        if ( first_sensor.getVoltage() >= Globals.SensorVoltage.first ) Globals.first_ball = true;
        if ( Globals.first_ball && second_sensor.getVoltage() >= Globals.SensorVoltage.second ) Globals.second_ball = true;
        if ( Globals.second_ball && third_sensor.getVoltage() >= Globals.SensorVoltage.third ) Globals.third_ball = true;
        if ( Globals.third_ball && fourth_sensor.getVoltage() >= Globals.SensorVoltage.fourth ) Globals.fourth_ball = true;
    }

//    public void checkTransfer() {
//        if ( first_sensor.getVoltage() >= 2.55 ) Globals.first_ball = true;
//        if ( Globals.first_ball && second_sensor.getVoltage() >= 2.7 ) Globals.second_ball = true;
//        if ( Globals.second_ball && third_sensor.getVoltage() >= 2.6 ) Globals.third_ball = true;
//        if ( Globals.third_ball && fourth_sensor.getVoltage() >= 2.598 ) Globals.fourth_ball = true;
//    }

    public void resetTransfer() {
        Globals.first_ball = false; Globals.second_ball = false;
        Globals.third_ball = false; Globals.fourth_ball = false;
    }


    // STOPPER -----------------------

    public static double readStopperAnalog() { return stopper_a.getVoltage(); }
    public boolean stopperOpen() { return (readStopperAnalog() >= stopper_open_voltage); }
    public Sensors(HardwareMap hardwareMap) {
        first_sensor = hardwareMap.get  (AnalogInput.class, "first");
        second_sensor = hardwareMap.get (AnalogInput.class, "second");
        third_sensor = hardwareMap.get  (AnalogInput.class, "third");
        fourth_sensor = hardwareMap.get (AnalogInput.class, "fourth");
        stopper_a = hardwareMap.get     (AnalogInput.class, "stopper_a");

        resetTransfer();
        checkFullTransfer();
    }
}