package org.firstinspires.ftc.teamcode.Durbala.Utils;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.math.Pose;

@Configurable
public class Globals {
    public static double shooterOffset = -2.608307, deadBand = 0.1;
    public static double shooterWorldX,shooterWorldY;
    public static double distanceFromGoal,distanceFromVirtualGoal;
    public static double nominalVoltage = 12.0;
    public static boolean first_ball = false,second_ball = false,third_ball = false,fourth_ball = false;
    public static Pose autonomusEndPose = new Pose(0,0,0);

    public static class Hardware {
        public static final String
                motor_intake = "intake", motor_transfer = "transfer",
                motor_shooter1 = "shooter", motor_shooter2 = "shooter2";

        public static final String
                servo_dropdown = "dropdown", servo_flower = "flower",
                servo_center = "t_mijloc", servo_left = "t_stanga", servo_right = "t_dreapta",
                servo_stopper = "stopper", servo_hood = "hood";
    }

    @Configurable
    public static class Turret {
        public static double MIN_ANGLE = -150, MAX_ANGLE = 140, MIN_POS = 0.026666666, MAX_POS = 0.9514444;
        public static double offset = 0.0;
    }

    @Configurable
    public static class Shooter {
        public static double velocity,targetVel,error,pow;
        public static double offset = 0.0;
    }

    @Configurable
    public static class Hood {
        public static double full_down = 0.0, full_up = 0.49;
    }

    @Configurable
    public static class SensorVoltage {
        public static double first = 2.98,second = 2.595, third = 2.595, fourth = 2.6;
    }

    @Configurable
    public static class Sotm {
        public static double gain = 1.0;
        public static int iterations = 3;
        public static double tofMinDist = 30, tofMaxDist = 75;
        public static double tofMin = 0.2, tofMax = 1.15;
        public static double timeOfFlight;
    }

    @Configurable
    public static class Toggle {
        public static boolean sotm = false,voltage_comp = false,force_flower = false,
                start_transfer = false;
    }

    @Configurable
    public static class Failsafe {
        public static boolean turret;
    }

    @Configurable
    public static class Goals {
        public static double goalX,goalY;
        public static double ghostX,ghostY;
        public static Pose center = new Pose(70.75,70.75);
        public static Pose leftBlueGoal = new Pose(84.5, 87.5);
        public static Pose leftRedGoal = new Pose(58,87.5);
        public static Pose rightBlueGoal = new Pose(84.5, 53);
        public static Pose rightRedGoal = new Pose(58,53);
        public static String leftBlue = "leftBlueGoal", leftRed = "leftRedGoal", rightBlue = "rightBlueGoal", rightRed = "rightRedGoal";
        public static String lookingAt = "";

        public static double hysteresis = 2.0;
        private static int side = 0;

        public static void resetSelection() {
            side = 0;
        }

        public static Pose getSelectedGoal(Alliance alliance, double robotY) {
            if (side == 0) side = (robotY > center.y()) ? 1 : -1;
            else if (robotY > center.y() + hysteresis) side = 1;
            else if (robotY < center.y() - hysteresis) side = -1;

            boolean onLeft = side == 1;

            if (alliance == Alliance.BLUE) {
                if (onLeft) {
                    lookingAt = leftBlue;
                    return leftBlueGoal;
                } else {
                    lookingAt = rightBlue;
                    return rightBlueGoal;
                }
            } else {
                if (onLeft) {
                    lookingAt = leftRed;
                    return leftRedGoal;
                } else {
                    lookingAt = rightRed;
                    return rightRedGoal;
                }
            }
        }

    }

    // ENUMS ----------------------------------------------------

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

}