//package org.firstinspires.ftc.teamcode.Durbala.Tests;
//
//import com.bylazar.configurables.annotations.Configurable;
//import com.bylazar.field.FieldManager;
//import com.bylazar.field.FieldPresets;
//import com.bylazar.field.PanelsField;
//import com.bylazar.telemetry.PanelsTelemetry;
//import com.bylazar.telemetry.TelemetryManager;
//import com.pedropathing.drivetrain.DrivePowers;
//import com.pedropathing.follower.Follower;
//import com.pedropathing.follower.ManualDrive;
//import com.pedropathing.math.Pose;
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
//import com.qualcomm.robotcore.util.ElapsedTime;
//
//import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
//
//import java.util.ArrayDeque;
//import java.util.Deque;
//import java.util.Iterator;
//import java.util.Locale;
//
//@Configurable
//@TeleOp(name = "Pedro Localizer Field", group = "Tests")
//public class PedroLocalizerFieldTeleOp extends OpMode {
//
//    Pose startingPose = new Pose(7.25, 6.12, Math.toRadians(0));
//
//    public static double START_X_IN = 7.25;
//    public static double START_Y_IN = 6.12;
//    public static double START_HEADING_DEGREES = 0.0;
//
//    public static double AUTO_TURN_POWER = 0.15;
//
//    public static double ROBOT_LENGTH_IN = 18.0;
//    public static double ROBOT_WIDTH_IN = 18.0;
//
//    // Durata în secunde cât rămâne vizibilă o bucată din urmă (fade out după 5 secunde)
//    private static final double TRAIL_LIFETIME_SECONDS = 5.0;
//    private static final double MIN_TRAIL_STEP_IN = 0.12;
//
//    private final Deque<FieldPoint> trail = new ArrayDeque<>();
//    private final ElapsedTime trailTimer = new ElapsedTime();
//
//    private Follower follower;
//    private FieldManager field;
//    private TelemetryManager panelsTelemetry;
//    private Pose startPose;
//
//    private static final class FieldPoint {
//        final double x;
//        final double y;
//        final double timestamp;
//
//        FieldPoint(double x, double y, double timestamp) {
//            this.x = x;
//            this.y = y;
//            this.timestamp = timestamp;
//        }
//    }
//
//    @Override
//    public void init() {
//        follower = Constants.create(hardwareMap);
//        field = PanelsField.INSTANCE.getField();
//        panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();
//
//        field.setOffsets(FieldPresets.INSTANCE.getPEDRO_PATHING());
//
//        startPose = new Pose(
//                START_X_IN,
//                START_Y_IN,
//                Math.toRadians(START_HEADING_DEGREES)
//        );
//        follower.setPose(startPose);
//        follower.update();
//
//        panelsTelemetry.addLine("Pedro Localizer Field gata.");
//        panelsTelemetry.update(telemetry);
//    }
//
//    @Override
//    public void start() {
//        trail.clear();
//        trailTimer.reset();
//        startPose = new Pose(
//                START_X_IN,
//                START_Y_IN,
//                Math.toRadians(START_HEADING_DEGREES)
//        );
//        follower.setPose(startPose);
//        follower.update();
//    }
//
//    @Override
//    public void loop() {
//        boolean autoSpin = gamepad1.a;
//
//        if (autoSpin) {
//            follower.manual(0.0, 0.0, AUTO_TURN_POWER);
//        } else {
//            DrivePowers powers = ManualDrive.fieldCentric(
//                    gamepad1.left_stick_y,
//                    -gamepad1.left_stick_x,
//                    -gamepad1.right_stick_x,
//                    follower.pose().heading()
//            );
//            follower.manual(powers);
//        }
//
//        follower.update();
//
//        Pose pose = follower.pose();
//        updatePanelsField(pose);
//        updateTelemetry(pose, autoSpin);
//    }
//
//    private void updatePanelsField(Pose pose) {
//        if (!field.getShouldUpdateCanvas()) {
//            return;
//        }
//
//        addTrailPoint(pose.x(), pose.y());
//        removeExpiredTrailPoints();
//
//        // Desenăm urma cu fade-out bazat pe vechimea fiecărui segment
//        Iterator<FieldPoint> points = trail.iterator();
//        if (trail.size() >= 2) {
//            FieldPoint previous = points.next();
//            double currentTime = trailTimer.seconds();
//
//            while (points.hasNext()) {
//                FieldPoint current = points.next();
//
//                // Calculăm opacitatea în funcție de cât timp a trecut de când a fost lăsat punctul
//                double age = currentTime - current.timestamp;
//                double alpha = Math.max(0.0, 1.0 - (age / TRAIL_LIFETIME_SECONDS));
//
//                if (alpha > 0.0) {
//                    field.setStyle(PanelsField.INSTANCE.getTRANSPARENT(), "green", alpha * 0.45);
//                    field.moveCursor(previous.x, previous.y);
//                    field.line(current.x, current.y);
//                }
//                previous = current;
//            }
//        }
//
//        drawStartMarker();
//        drawRobot(pose);
//        field.update();
//    }
//
//    private void addTrailPoint(double x, double y) {
//        FieldPoint last = trail.peekLast();
//        double now = trailTimer.seconds();
//        if (last == null || Math.hypot(x - last.x, y - last.y) >= MIN_TRAIL_STEP_IN) {
//            trail.addLast(new FieldPoint(x, y, now));
//        }
//    }
//
//    private void removeExpiredTrailPoints() {
//        double now = trailTimer.seconds();
//        while (!trail.isEmpty() && (now - trail.peekFirst().timestamp) > TRAIL_LIFETIME_SECONDS) {
//            trail.removeFirst();
//        }
//    }
//
//    private void drawStartMarker() {
//        field.setStyle("yellow", "yellow", 0.35);
//        field.moveCursor(startPose.x(), startPose.y());
//        field.circle(2.0);
//    }
//
//    private void drawRobot(Pose pose) {
//        double heading = pose.heading();
//        double halfLength = ROBOT_LENGTH_IN / 2.0;
//        double halfWidth = ROBOT_WIDTH_IN / 2.0;
//
//        // Am scos desenarea liniilor albastre ale conturului pătratului.
//        // Păstrăm doar cercul din centru și culoarea verde deschis.
//
//        // Punctul din centru devine verde deschis (culoarea "lime" sau cod personalizat / verde deschis)
//        field.setStyle("green", "green", 0.6);
//        field.moveCursor(pose.x(), pose.y());
//        field.circle(1.5);
//    }
//
//    private void updateTelemetry(Pose pose, boolean autoSpin) {
//        double driftFromStart = Math.hypot(
//                pose.x() - startPose.x(),
//                pose.y() - startPose.y()
//        );
//
//        panelsTelemetry.addData("Mode", autoSpin ? "AUTO SPIN (hold A)" : "MANUAL");
//        panelsTelemetry.addData("X (in)", String.format(Locale.US, "%.2f", pose.x()));
//        panelsTelemetry.addData("Y (in)", String.format(
//                Locale.US, "%.2f", pose.y()));
//        panelsTelemetry.addData(
//                "Heading (deg)",
//                String.format(Locale.US, "%.1f", Math.toDegrees(pose.heading()))
//        );
//        panelsTelemetry.addData(
//                "Drift from start (in)",
//                String.format(Locale.US, "%.2f", driftFromStart)
//        );
//        panelsTelemetry.update(telemetry);
//    }
//
//    @Override
//    public void stop() {
//        if (follower != null) {
//            follower.stop();
//        }
//    }
//}