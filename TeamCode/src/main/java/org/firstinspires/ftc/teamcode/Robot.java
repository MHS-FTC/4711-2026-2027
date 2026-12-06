package org.firstinspires.ftc.teamcode;

import androidx.annotation.NonNull;

import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.subsystems.RobotIMU;
import org.firstinspires.ftc.teamcode.utils.hardware.LynxHubManager;
import org.firstinspires.ftc.teamcode.utils.status.RobotStatus;
import org.firstinspires.ftc.teamcode.utils.status.Status;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.utils.telemetry.RobotTelemetry;
import org.firstinspires.ftc.teamcode.utils.telemetry.TelemetryReporter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

/**
 * Central hardware container that initializes and coordinates robot subsystems, telemetry, and Lynx hubs.
 *
 * <p>Expects {@link HardwareMap} devices for the IMU, Lynx hubs, and any enabled subsystems to be
 * configured in the active robot configuration profile.
 *
 * <p>Example usage in {@link com.qualcomm.robotcore.eventloop.opmode.OpMode OpMode}:
 * <pre>{@code
 * public Robot robot;
 *
 * @Override
 * public void init() {
 *     robot = new Robot(hardwareMap, telemetry);
 * }
 *
 * public void loop() {
 *     robot.subsystem.action;
 *     robot.reportTelemetry;
 * }
 * }</pre>
 */
public class Robot {
    private static final RobotStatus DEFAULT_STATUS = RobotStatus.INIT;
    private static final LynxModule.BulkCachingMode DEFAULT_BULK_CACHING_MODE = LynxModule.BulkCachingMode.OFF;
    private static final boolean DEFAULT_DEBUG = false;
    private static final Subsystem[] DEFAULT_SUBSYSTEMS = Subsystem.values();

    private boolean debug;
    private final RobotTelemetry robotTelemetry;
    private final List<TelemetryReporter> activeSubsystems = new ArrayList<>();

    /**
     * Always initialized during construction.
     */
    public Status status;
    /**
     * Always initialized during construction.
     */
    public LynxHubManager lynxHubManager;
    /**
     * Always initialized during construction.
     */
    public RobotIMU imu;

    /**
     * Drivetrain subsystem; {@code null} if excluded from {@code enabledSubsystems} at construction.
     */
    public Drivetrain drivetrain;
    /**
     * Intake subsystem; {@code null} if excluded from {@code enabledSubsystems} at construction.
     */
    public Intake intake;

    public enum Subsystem {
        DRIVETRAIN,
        INTAKE
    }

    /**
     * Creates a robot with default initial status, bulk caching mode, debug state, and active subsystems.
     */
    public Robot(@NonNull HardwareMap hardwareMap, @NonNull Telemetry telemetry) {
        this(hardwareMap, telemetry, DEFAULT_STATUS, DEFAULT_BULK_CACHING_MODE, DEFAULT_DEBUG, DEFAULT_SUBSYSTEMS);
    }

    /**
     * Creates a robot with custom initial status and all subsystems enabled.
     */
    public Robot(@NonNull HardwareMap hardwareMap, @NonNull Telemetry telemetry, @NonNull RobotStatus initialStatus) {
        this(hardwareMap, telemetry, initialStatus, DEFAULT_BULK_CACHING_MODE, DEFAULT_DEBUG, DEFAULT_SUBSYSTEMS);
    }

    /**
     * Creates a robot with custom Lynx bulk caching mode and all subsystems enabled.
     */
    public Robot(@NonNull HardwareMap hardwareMap, @NonNull Telemetry telemetry, @NonNull LynxModule.BulkCachingMode bulkCachingMode) {
        this(hardwareMap, telemetry, DEFAULT_STATUS, bulkCachingMode, DEFAULT_DEBUG, DEFAULT_SUBSYSTEMS);
    }

    /**
     * Creates a robot with custom initial debug state and all subsystems enabled.
     */
    public Robot(@NonNull HardwareMap hardwareMap, @NonNull Telemetry telemetry, boolean debug) {
        this(hardwareMap, telemetry, DEFAULT_STATUS, DEFAULT_BULK_CACHING_MODE, debug, DEFAULT_SUBSYSTEMS);
    }

    /**
     * Creates a robot with only the specified subsystems enabled.
     *
     * @param enabledSubsystems Active subsystems for the robot. Cannot be altered after creation;
     *                          omitted subsystems remain {@code null}.
     */
    public Robot(@NonNull HardwareMap hardwareMap, @NonNull Telemetry telemetry, Subsystem... enabledSubsystems) {
        this(hardwareMap, telemetry, DEFAULT_STATUS, DEFAULT_BULK_CACHING_MODE, DEFAULT_DEBUG, enabledSubsystems);
    }

    /**
     * Creates a robot with custom initial status, bulk caching mode, debug state, and active subsystems.
     *
     * @param enabledSubsystems Active subsystems for the robot. Cannot be altered after creation;
     *                          omitted subsystems remain {@code null}.
     */
    public Robot(
            @NonNull HardwareMap hardwareMap,
            @NonNull Telemetry telemetry,
            @NonNull RobotStatus initialStatus,
            @NonNull LynxModule.BulkCachingMode bulkCachingMode,
            boolean debug,
            Subsystem... enabledSubsystems
    ) {
        this.debug = debug;
        robotTelemetry = new RobotTelemetry(telemetry, debug);
        status = new Status(initialStatus);
        lynxHubManager = new LynxHubManager(hardwareMap, bulkCachingMode);
        imu = new RobotIMU(hardwareMap);

        EnumSet<Subsystem> active = EnumSet.noneOf(Subsystem.class);
        if (enabledSubsystems != null) {
            Collections.addAll(active, enabledSubsystems);
        }

        if (active.contains(Subsystem.DRIVETRAIN)) {
            drivetrain = new Drivetrain(hardwareMap);
            activeSubsystems.add(drivetrain);
        }

        if (active.contains(Subsystem.INTAKE)) {
            intake = new Intake(hardwareMap);
            activeSubsystems.add(intake);
        }


    }

    /**
     * Logs current telemetry data from status and active subsystems if update interval has elapsed.
     */
    public void reportTelemetry() {
        if (!robotTelemetry.shouldUpdate()) {
            return;
        }

        status.reportTelemetry(robotTelemetry);

        for (TelemetryReporter subsystem : activeSubsystems) {
            subsystem.reportTelemetry(robotTelemetry);
        }
    }

    /**
     * Switches between hiding and showing debug telemetry data. Call once per state change
     * rather than continuously in a loop.
     *
     * @see #toggleDebug(boolean)
     */
    public void toggleDebug() {
        debug = !debug;
        robotTelemetry.toggleDebug();
    }

    /**
     * Switches between hiding and showing debug telemetry data.
     *
     * @param buttonWasAction Toggles showing debug data when {@code buttonWasAction} is
     *                        {@code true} (intended for edge-triggered button inputs).
     */
    public void toggleDebug(boolean buttonWasAction) {
        if (!buttonWasAction) {
            return;
        }
        debug = !debug;
        robotTelemetry.toggleDebug();
    }

    public void setDebug(boolean value) {
        debug = value;
        robotTelemetry.setDebug(value);
    }

    public boolean getDebug() {
        return debug;
    }
}
