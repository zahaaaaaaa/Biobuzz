package org.firstinspires.ftc.teamcode.Durbala.Utils;

import com.pedropathing.math.Pose;
import com.bylazar.configurables.annotations.Configurable;

@Configurable
public class Globals {

    // -- hardware map --

    public static final String
            motor_intake = "intake", motor_transfer = "transfer",
            motor_shooter1 = "shooter", motor_shooter2 = "shooter2";

    public static final String
            servo_dropdown = "dropdown", servo_flower = "flower",
            servo_center = "t_mijloc", servo_left = "t_stanga", servo_right = "t_dreapta",
            servo_stopper = "stopper", servo_hood = "hood";

    // -- globals --

    public static double clamp(double x,double min,double max) {
        return Math.max(min,Math.min(x,max));
    }
//    public static double getTimeOfFlight(double dist) {
//        double y = -9.16667e-7 * Math.pow(dist, 4)
//                + 0.000201667 * Math.pow(dist, 3)
//                - 0.0160583 * Math.pow(dist, 2)
//                + 0.549333 * dist
//                - 6.01;
//
//        return clamp(y,0.7,0.9377);
//    } // quatric

    public static double getTimeOfFlight(double dist) {
        double y = 0.00004 * Math.pow(dist, 3)
                - 0.00525 * Math.pow(dist, 2)
                + 0.2245 * dist
                - 2.35;

        return clamp(y, 0.2, 1.15);
    } // cubic 1.0

//    public static double getTimeOfFlight(double dist) {
//        return 0.0000183333 * Math.pow(dist, 3)
//                - 0.00271429 * Math.pow(dist, 2)
//                + 0.131595 * dist
//                - 1.27686;
//    } // cubic

    public static boolean first_ball = false,second_ball = false,third_ball = false,fourth_ball = false;
    public static boolean sotmActive = false,start_transfer = false, pre_spin;
    public static boolean force_dropdown = false, force_flower = false;
    public static double shooterOffset = -2.608307;
    public static double nominalVoltage = 12.2;
    public static double voltage_scaling;
    public static boolean usingVoltageComp = true;
    public static double deadBandShooter = 0.1, deadBandTurret = 0.1;
    public static double offset_shooter = 0.0, offset_turret = 0.0;
    public static double distanceFromGoal,virtualDistanceFromGoal;
    public static Pose autonomusEndPose = new Pose(0,0,0);
    // -- shooter --

    public static class Shooter {
        public static double velocity,targetVelocity,error,pow;
    }

    public static double voltageshooter;

    public static double predRobotY,predRobotX;
    public static double ghostX,ghostY;

    // -- enums --

    public enum Alliance {
        BLUE,
        RED
    }
    public static Alliance alliance;
    public enum Faze {
        Auto,
        TeleOp
    }
    public static Faze faze;

    // -- goals pose pedro --

    public static Pose center = new Pose(70.75,70.75);
    public static Pose leftBlueGoal = new Pose(84.5, 87.5);
    public static Pose leftRedGoal = new Pose(58,87.5);
    public static Pose rightBlueGoal = new Pose(84.5, 53);
    public static Pose rightRedGoal = new Pose(58,53);
    public static String leftBlue = "leftBlueGoal", leftRed = "leftRedGoal", rightBlue = "rightBlueGoal", rightRed = "rightRedGoal";
    public static String lookingAt = "";
    public static Pose getSelectedGoal(Globals.Alliance alliance, Pose currentPose) {
        if (alliance == Globals.Alliance.BLUE) {
            if (currentPose.y() > center.y()) {
                lookingAt = leftBlue;
                return leftBlueGoal;
            } else {
                lookingAt = rightBlue;
                return rightBlueGoal;

            }
        } else {
            if (currentPose.y() > center.y()) {
                lookingAt = leftRed;
                return leftRedGoal;
            } else {
                lookingAt = rightRed;
                return rightRedGoal;
            }
        }
    }

}
