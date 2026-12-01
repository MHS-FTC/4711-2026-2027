package org.firstinspires.ftc.teamcode.utils.hardware;

import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.utils.telemetry.RobotTelemetry;
import org.firstinspires.ftc.teamcode.utils.telemetry.TelemetryReporter;

import java.util.List;

public class LynxHubManager implements TelemetryReporter {
    private final List<LynxModule> allHubs;

    private LynxModule.BulkCachingMode bulkCachingMode;
    public LynxHubManager(HardwareMap hardwareMap) {
        this(hardwareMap, LynxModule.BulkCachingMode.OFF);
    }
    public LynxHubManager(HardwareMap hardwareMap, LynxModule.BulkCachingMode bulkCachingMode) {
        allHubs = hardwareMap.getAll(LynxModule.class);
        setCachingMode(bulkCachingMode);
    }
    public void setCachingMode(LynxModule.BulkCachingMode bulkCachingMode) {
        this.bulkCachingMode = bulkCachingMode;
        for (LynxModule hub : allHubs) {
            hub.setBulkCachingMode(bulkCachingMode);
        }
    }
    public void clearBulkCache() {
        for (LynxModule hub : allHubs) {
            hub.clearBulkCache();
        }
    }
    @Override
    public void reportTelemetry(RobotTelemetry telemetry) {
        telemetry.addDebugData("LynxHubManager | BulkCaching", "Mode", bulkCachingMode);

    }
}
