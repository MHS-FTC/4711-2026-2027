package org.firstinspires.ftc.teamcode.utils.hardware;

import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.utils.telemetry.RobotTelemetry;
import org.firstinspires.ftc.teamcode.utils.telemetry.TelemetryReporter;

import java.util.List;

public class LynxHubManager implements TelemetryReporter {
    private final List<LynxModule> allHubs;

    @Override
    public void reportTelemetry(RobotTelemetry telemetry) {
        telemetry.addDebugData("LynxHubManager | BulkCaching", "Mode", bulkCachingMode);

    }
}
