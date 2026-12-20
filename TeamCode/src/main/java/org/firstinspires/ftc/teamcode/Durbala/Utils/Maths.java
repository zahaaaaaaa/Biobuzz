package org.firstinspires.ftc.teamcode.Durbala.Utils;

import com.pedropathing.math.Pose;

public class Maths {

    // TIME OF FLIGHT ----------------------------------------------------
    public static double getTimeOfFlight(double dist) {
        double d = calculate.clamp(dist, Globals.Sotm.tofMinDist, Globals.Sotm.tofMaxDist);
        double t = -9.16667e-7 * Math.pow(d, 4)
                + 0.000201667 * Math.pow(d, 3)
                - 0.0160583 * Math.pow(d, 2)
                + 0.549333 * d
                - 6.01;

        return calculate.clamp(t,Globals.Sotm.tofMin,Globals.Sotm.tofMax);
    } // quatric

    public static double calculateShooterRPM(double distance) {
        double rpm = 0.005 * Math.pow(distance, 3)
                - 0.678571 * Math.pow(distance, 2)
                + 34.85714 * distance
                + 730.28571;

        return calculate.clamp(rpm, 1300, 1600);
    }// cubic 0.999

    public static double calculateHoodAngle(double distance) {
        double pos = distance;

        return calculate.clamp(pos, Globals.Hood.full_down, Globals.Hood.full_up);
    }

    public static class calculate {

        public static double clamp(double x,double min,double max) {
            return Math.max(min,Math.min(x,max));
        }

        // SOTM-ul din Durbala, calculat o singură dată pe loop pentru tureta și shooter.
        public static void sotm(double x, double y, double vx, double vy, double vh, double heading) {
            double cosH = Math.cos(heading);
            double sinH = Math.sin(heading);

            Globals.shooterWorldX = x + Globals.shooterOffset * cosH;
            Globals.shooterWorldY = y + Globals.shooterOffset * sinH;

            Pose selectedGoal = Globals.Goals.getSelectedGoal(Globals.alliance, y);
            double xGoal = selectedGoal.x();
            double yGoal = selectedGoal.y();
            Globals.Goals.goalX = xGoal;
            Globals.Goals.goalY = yGoal;

            double dist = Math.hypot(xGoal - Globals.shooterWorldX, yGoal - Globals.shooterWorldY);
            Globals.distanceFromGoal = dist;

            // Fără SOTM, ghost-ul e chiar goal-ul.
            double ghostX = xGoal;
            double ghostY = yGoal;
            double timeToGoal = 0.0;

            if (Globals.Toggle.sotm) {
                // Deadband pe viteza totală, ca pe diagonală să nu taie o singură axă.
                double speed = Math.hypot(vx, vy);
                double cleanVx = (speed < Globals.deadBand) ? 0.0 : vx;
                double cleanVy = (speed < Globals.deadBand) ? 0.0 : vy;
                double cleanVh = (Math.abs(vh) < Globals.deadBand) ? 0.0 : vh;

                // Viteza shooter-ului, cu tot cu rotație.
                double shooterVx = cleanVx - cleanVh * Globals.shooterOffset * sinH;
                double shooterVy = cleanVy + cleanVh * Globals.shooterOffset * cosH;

                for (int i = 0; i < Globals.Sotm.iterations; i++) {
                    timeToGoal = getTimeOfFlight(dist) * Globals.Sotm.gain;
                    ghostX = xGoal - shooterVx * timeToGoal;
                    ghostY = yGoal - shooterVy * timeToGoal;
                    dist = Math.hypot(ghostX - Globals.shooterWorldX, ghostY - Globals.shooterWorldY);
                }
            }

            Globals.Goals.ghostX = ghostX;
            Globals.Goals.ghostY = ghostY;
            Globals.distanceFromVirtualGoal = dist;
            Globals.Sotm.timeOfFlight = timeToGoal;
        }

    }

}
