package org.firstinspires.ftc.teamcode.utils.hardware;

import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.utils.telemetry.RobotTelemetry;
import org.firstinspires.ftc.teamcode.utils.telemetry.TelemetryReporter;

import java.util.List;

/**
 * Manages the state of {@link LynxModule} hardware components. Currently, it only handles
 * the bulk caching mode for each hardware component.
 *
 * <p>Example Usage:
 * <pre>{@code
 * // somewhere in your code
 * lyxnHubManager = new LyxnHubManager(hardwareMap);
 * ...
 * // in your opmode
 * @override
 * public void loop() {
 *     lynxHubManager.clearBulkCache();
 * }
 * }</pre>
 */
public class LynxHubManager implements TelemetryReporter {
    /**
     * List containing all the different {@link LynxModule} hardware components obtained by the
     * {@link HardwareMap}.
     */
    private final List<LynxModule> allHubs;

    /**
     * Representative of the {@link LynxModule.BulkCachingMode BulkCachingMode} of all
     * {@link LynxModule} hardware components found in {@link allHubs}. Value given when
     * constructor or {@link #setCachingMode(LynxModule.BulkCachingMode) setCachingMode()}
     * is called.
     *
     * @see #setCachingMode(LynxModule.BulkCachingMode)
     * @see #clearBulkCache()
     */
    private LynxModule.BulkCachingMode bulkCachingMode;

    /**
     * Minimal constructor with a {@link #bulkCachingMode} default enum value of
     * {@link LynxModule.BulkCachingMode#OFF OFF}.
     *
     * @param hardwareMap   An instance of {@link HardwareMap} given by
     * {@link com.qualcomm.robotcore.eventloop.opmode.OpMode OpMode}.
     * @see LynxHubManager(HardwareMap, LynxModule.BulkCachingMode)
     */
    public LynxHubManager(HardwareMap hardwareMap) {
        this(hardwareMap, LynxModule.BulkCachingMode.OFF);
    }

    /**
     * Full constructor with no default values.
     *
     * @param hardwareMap       An instance of {@link HardwareMap} given by
     * {@link com.qualcomm.robotcore.eventloop.opmode.OpMode OpMode}.
     * @param bulkCachingMode   Controls the initial {@link LynxModule.BulkCachingMode} value of
     *                          each {@link LynxModule} hardware component.
     * @see LynxHubManager(HardwareMap)
     */
    public LynxHubManager(HardwareMap hardwareMap, LynxModule.BulkCachingMode bulkCachingMode) {
        allHubs = hardwareMap.getAll(LynxModule.class);
        setCachingMode(bulkCachingMode);
    }

    /**
     * Sets a bulk caching mode {@link LynxModule.BulkCachingMode} enum value for each
     * {@link LynxModule} hardware component in {@link #allHubs}.
     *
     * @param bulkCachingMode   New {@link LynxModule.BulkCachingMode} value of
     *                          each {@link LynxModule} hardware component.
     * @see #bulkCachingMode
     */
    public void setCachingMode(LynxModule.BulkCachingMode bulkCachingMode) {
        this.bulkCachingMode = bulkCachingMode;
        for (LynxModule hub : allHubs) {
            hub.setBulkCachingMode(bulkCachingMode);
        }
    }

    /**
     * Clears the bulk read cache for each {@link LynxModule} hardware component in
     * {@link #allHubs}.
     *
     * @see #bulkCachingMode
     */
    public void clearBulkCache() {
        for (LynxModule hub : allHubs) {
            hub.clearBulkCache();
        }
    }

    /**
     * Standardized {@link TelemetryReporter#reportTelemetry(RobotTelemetry) reportTelemetry} method
     * with class specific data.
     *
     * @param telemetry The {@link RobotTelemetry} instance used to log subassembly data.
     */
    @Override
    public void reportTelemetry(RobotTelemetry telemetry) {
        telemetry.addDebugData("LynxHubManager | BulkCaching", "Mode", bulkCachingMode);

    }
}
