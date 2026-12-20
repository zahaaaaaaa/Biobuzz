    package org.firstinspires.ftc.teamcode.Durbala.Utils;

    import org.firstinspires.ftc.robotcore.external.Telemetry;

    // Măsoară timpul dintre două loop-uri.
    // update() se pune pe prima linie din loop, addTelemetry() înainte de telemetry.update().
    public class LoopTimer {
        // Mai mic = medie mai netedă.
        private static final double AVG_ALPHA = 0.05;
        // Fereastra pentru max (2 s).
        private static final long WINDOW_NS = 2_000_000_000L;

        private long lastNs = -1;
        private long windowStartNs;
        private long loopCount;

        private double lastMs;
        private double avgMs;
        private double windowMaxMs, prevWindowMaxMs;
        private double worstMs;

        // O dată pe loop, la început.
        public void update() {
            long now = System.nanoTime();

            if (lastNs < 0) {
                lastNs = now;
                windowStartNs = now;
                return;
            }

            lastMs = (now - lastNs) / 1e6;
            lastNs = now;
            loopCount++;

            avgMs = (loopCount == 1) ? lastMs : avgMs + AVG_ALPHA * (lastMs - avgMs);
            worstMs = Math.max(worstMs, lastMs);
            windowMaxMs = Math.max(windowMaxMs, lastMs);

            if (now - windowStartNs >= WINDOW_NS) {
                prevWindowMaxMs = windowMaxMs;
                windowMaxMs = 0;
                windowStartNs = now;
            }
        }

        public void reset() {
            lastNs = -1;
            loopCount = 0;
            lastMs = avgMs = windowMaxMs = prevWindowMaxMs = worstMs = 0;
        }

        public double getLastMs() {
            return lastMs;
        }

        public double getAvgMs() {
            return avgMs;
        }

        public double getHz() {
            return avgMs > 0 ? 1000.0 / avgMs : 0;
        }

        public double getMaxMs() {
            return Math.max(windowMaxMs, prevWindowMaxMs);
        }

        public double getWorstMs() {
            return worstMs;
        }

        public long getLoopCount() {
            return loopCount;
        }

        public void addTelemetry(Telemetry telemetry) {
            telemetry.addLine(" -- loop time -- ");

            telemetry.addData("loop avg (ms)", "%.1f", avgMs);
            telemetry.addData("loop Hz", "%.0f", getHz());
            telemetry.addData("loop last (ms)", "%.1f", lastMs);
            telemetry.addData("loop max 2s (ms)", "%.1f", getMaxMs());
            telemetry.addData("loop worst (ms)", "%.1f", worstMs);
        }
    }
