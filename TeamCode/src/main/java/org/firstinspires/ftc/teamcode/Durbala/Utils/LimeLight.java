package org.firstinspires.ftc.teamcode.Durbala.Utils;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

@Configurable
public class LimeLight {
    Limelight3A limelight;

    public static int pipeline = 0;   // Pipeline-ul de AprilTag din Limelight.
    public static int lastTag = -1;   // Doar pentru telemetry.

    private int startCell = -1;

    // Tag-urile stau sub celule, cu fața în jos, deci vedem doar celula de sus.
    // 30-33 și 34-37 = HIVE roșu, 38-41 și 42-45 = HIVE albastru (4 tag-uri pe celulă).
    // Întoarce celula de sus a HIVE-ului nostru (0-3), sau -1 dacă nu vedem nimic.
    public int readCell() {
        LLResult result = limelight.getLatestResult();
        if (result == null || !result.isValid()) return -1;

        for (LLResultTypes.FiducialResult tag : result.getFiducialResults()) {
            int id = tag.getFiducialId();
            boolean ours = (Globals.alliance == Globals.Alliance.RED)
                    ? (id >= 30 && id <= 37)
                    : (id >= 38 && id <= 45);

            if (ours) {
                lastTag = id;
                return (id - 30) / 4;
            }
        }
        return -1;
    }

    // True dacă acum e sus altă celulă decât la start (sau la ultimul resetTip()).
    public boolean isTipped() {
        int cell = readCell();
        if (cell == -1) return false;

        if (startCell == -1) startCell = cell;
        return cell != startCell;
    }

    // După un tip: următoarea celulă văzută devine noul start.
    public void resetTip() {
        startCell = -1;
    }

    public void pipelineSwitch(int pipeline) {
        limelight.pipelineSwitch(pipeline);
    }

    public LimeLight(HardwareMap hardwareMap) {
        limelight = hardwareMap.get(Limelight3A.class, "limelight");

        limelight.setPollRateHz(100);
        limelight.pipelineSwitch(pipeline);
        limelight.start();
    }
}
