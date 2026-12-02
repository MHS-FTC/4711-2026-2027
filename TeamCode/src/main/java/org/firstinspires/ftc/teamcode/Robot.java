package org.firstinspires.ftc.teamcode;

import androidx.annotation.NonNull;

import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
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
 * Represents the robot as a whole, containing subassemblies and other util objects. Accepts the
 * {@link HardwareMap} and {@link Telemetry} instances from the
 * {@link com.qualcomm.robotcore.eventloop.opmode.OpMode OpMode}. Automates the initialization of
 * subassemblies and objects, simplifying the interface later on.
 *
 * <p>Example Usage:
 * <pre>{@code
 * @Override
 * public void init() {
 *     robot = new Robot(hardwareMap, telemetry);
 * }
 *
 * @Override
 * public void loop() {
 *     robot.subassembly.action();
 *     robot.action();
 *
 *     if (robot.variable) {
 *         robot.otherSubassembly.action();
 *     }
 * }
 * }</pre>
 */
public class Robot {
    //TODO: Add default private final defaults to use in constructors at the top of the class

    /**
     * Debug value of the robot, can be used to trigger certain actions or events and can be set
     * or toggled when desired.
     *
     * @see #toggleDebug()
     * @see #setDebug(boolean)
     */
    private boolean debug;
    /**
     * Telemetry wrapper to handle telemetry events.
     *
     * @see #reportTelemetry()
     */
    private final RobotTelemetry robotTelemetry;

    /**
     * Quick access to all enabled subsystems that implement the {@link TelemetryReporter}
     * for reporting the telemetry of the subsystems.
     *
     * @see #reportTelemetry()
     */
    private final List<TelemetryReporter> activeSubsystems = new ArrayList<>();

    /**
     * Status object to keep track of status and aid in debugging.
     */
    public Status status;

    /**
     * {@link com.qualcomm.hardware.lynx.LynxModule LynxModule} manager for each hardware component.
     */
    public LynxHubManager lynxHubManager;

    /**
     * Drivetrain subassembly that is initialized and handled automatically.
     */
    public Drivetrain drivetrain;

    /**
     * Intake subassembly that is initialized and handled automatically.
     */
    public Intake intake;

    public enum Subsystem {
        DRIVETRAIN,
        INTAKE
    }

    /**
     * Minimal constructor with an initial {@link RobotStatus} value of {@link RobotStatus#INIT}
     * , an initial {@link #debug} value of {@code false} and all subsystems enabled by default.
     *
     * @param hardwareMap   An instance of {@link HardwareMap} given by
     * {@link com.qualcomm.robotcore.eventloop.opmode.OpMode OpMode}.
     * @param telemetry     The underlying FTC {@link Telemetry} object from the OpMode.
     * @see Robot(HardwareMap, Telemetry, RobotStatus)
     * @see Robot(HardwareMap, Telemetry, LynxModule.BulkCachingMode)
     * @see Robot(HardwareMap, Telemetry, boolean)
     * @see Robot(HardwareMap, Telemetry, Subsystem...)
     * @see Robot(HardwareMap, Telemetry, RobotStatus, LynxModule.BulkCachingMode, boolean, Subsystem...)
     */
    public Robot(
            @NonNull HardwareMap hardwareMap,
            @NonNull Telemetry telemetry
    ) {
        this(
                hardwareMap,
                telemetry,
                RobotStatus.INIT,
                LynxModule.BulkCachingMode.OFF,
                false,
                Subsystem.values()
        );
    }

    /**
     * Constructor with a custom initial {@link RobotStatus} value.
     *
     * @param hardwareMap   An instance of {@link HardwareMap} given by
     * {@link com.qualcomm.robotcore.eventloop.opmode.OpMode OpMode}.
     * @param telemetry     The underlying FTC {@link Telemetry} object from the OpMode.
     * @param initialStatus Desired status to be initially set.
     * @see Robot(HardwareMap, Telemetry)
     * @see Robot(HardwareMap, Telemetry, LynxModule.BulkCachingMode)
     * @see Robot(HardwareMap, Telemetry, boolean)
     * @see Robot(HardwareMap, Telemetry, Subsystem...)
     * @see Robot(HardwareMap, Telemetry, RobotStatus, LynxModule.BulkCachingMode, boolean, Subsystem...)
     */
    public Robot(
            @NonNull HardwareMap hardwareMap,
            @NonNull Telemetry telemetry,
            @NonNull RobotStatus initialStatus
    ) {
        this(
                hardwareMap,
                telemetry,
                initialStatus,
                LynxModule.BulkCachingMode.OFF,
                false,
                Subsystem.values()
        );
    }

    /**
     * Constructor with a custom initial {@link LynxModule.BulkCachingMode} value.
     *
     * @param hardwareMap       An instance of {@link HardwareMap} given by
     * {@link com.qualcomm.robotcore.eventloop.opmode.OpMode OpMode}.
     * @param telemetry         The underlying FTC {@link Telemetry} object from the OpMode.
     * @param bulkCachingMode   Initial bulk caching mode.
     * @see Robot(HardwareMap, Telemetry)
     * @see Robot(HardwareMap, Telemetry, RobotStatus)
     * @see Robot(HardwareMap, Telemetry, boolean)
     * @see Robot(HardwareMap, Telemetry, Subsystem...)
     * @see Robot(HardwareMap, Telemetry, RobotStatus, LynxModule.BulkCachingMode, boolean, Subsystem...)
     */
    public Robot(
            @NonNull HardwareMap hardwareMap,
            @NonNull Telemetry telemetry,
            @NonNull LynxModule.BulkCachingMode bulkCachingMode
    ) {
        this(
                hardwareMap,
                telemetry,
                RobotStatus.INIT,
                bulkCachingMode,
                false,
                Subsystem.values()
        );
    }

    /**
     * Constructor with a custom initial {@link #debug} value.
     *
     * @param hardwareMap   An instance of {@link HardwareMap} given by
     * {@link com.qualcomm.robotcore.eventloop.opmode.OpMode OpMode}.
     * @param telemetry     The underlying FTC {@link Telemetry} object from the OpMode.
     * @param debug         Whether debug actions occur initially.
     * @see Robot(HardwareMap, Telemetry)
     * @see Robot(HardwareMap, Telemetry, RobotStatus)
     * @see Robot(HardwareMap, Telemetry, LynxModule.BulkCachingMode)
     * @see Robot(HardwareMap, Telemetry, Subsystem...)
     * @see Robot(HardwareMap, Telemetry, RobotStatus, LynxModule.BulkCachingMode, boolean, Subsystem...)
     */
    public Robot(
            @NonNull HardwareMap hardwareMap,
            @NonNull Telemetry telemetry,
            boolean debug
    ) {
        this(
                hardwareMap,
                telemetry,
                RobotStatus.INIT,
                LynxModule.BulkCachingMode.OFF,
                debug,
                Subsystem.values()
        );
    }

    /**
     * Constructor that initializes only the specified subsystems.
     *
     * @param hardwareMap       An instance of {@link HardwareMap} given by
     * {@link com.qualcomm.robotcore.eventloop.opmode.OpMode OpMode}.
     * @param telemetry         The underlying FTC {@link Telemetry} object from the OpMode.
     * @param enabledSubsystems Enables the subsystems specified.
     * @see Robot(HardwareMap, Telemetry)
     * @see Robot(HardwareMap, Telemetry, RobotStatus)
     * @see Robot(HardwareMap, Telemetry, LynxModule.BulkCachingMode)
     * @see Robot(HardwareMap, Telemetry, RobotStatus, LynxModule.BulkCachingMode, boolean, Subsystem...)
     */
    public Robot(
            @NonNull HardwareMap hardwareMap,
            @NonNull Telemetry telemetry,
            Subsystem... enabledSubsystems
    ) {
        this(
                hardwareMap,
                telemetry,
                RobotStatus.INIT,
                LynxModule.BulkCachingMode.OFF,
                false,
                enabledSubsystems
        );
    }

    /**
     * Full constructor without defaults.
     *
     * @param hardwareMap       An instance of {@link HardwareMap} given by
     * {@link com.qualcomm.robotcore.eventloop.opmode.OpMode OpMode}.
     * @param telemetry         The underlying FTC {@link Telemetry} object from the OpMode.
     * @param initialStatus     Desired status to be initially set.
     * @param bulkCachingMode   Initial bulk caching mode.
     * @param debug             Whether debug actions occur initially.
     * @param enabledSubsystems Enables the subsystems specified.
     * @see Robot(HardwareMap, Telemetry)
     * @see Robot(HardwareMap, Telemetry, RobotStatus)
     * @see Robot(HardwareMap, Telemetry, LynxModule.BulkCachingMode)
     * @see Robot(HardwareMap, Telemetry, boolean)
     * @see Robot(HardwareMap, Telemetry, Subsystem...)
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
        robotTelemetry  = new RobotTelemetry(telemetry, debug);
        status          = new Status(initialStatus);
        lynxHubManager  = new LynxHubManager(hardwareMap, bulkCachingMode);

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
     * Calls the {@link org.firstinspires.ftc.teamcode.utils.telemetry.TelemetryReporter#reportTelemetry(RobotTelemetry) reportTelemetry(RobotTelemetry)}
     * method from appropriate subassemblies all at once, passing the same {@link RobotTelemetry}
     * instance to each one.
     */
    public void reportTelemetry() {
        if (!robotTelemetry.shouldUpdate()) { return; }

        status.reportTelemetry(robotTelemetry);

        for (TelemetryReporter subsystem : activeSubsystems) {
            subsystem.reportTelemetry(robotTelemetry);
        }
    }

    /**
     * Inverts the robot's debug state value. Calls {@link RobotTelemetry#toggleDebug() toggleDebug()}
     * from the {@link RobotTelemetry} instance, also updating its debug value.
     *
     * @see #debug
     */
    public void toggleDebug() {
        debug = !debug;
        robotTelemetry.toggleDebug();
    }

    /**
     * Inverts the robot's debug state value. Calls {@link RobotTelemetry#toggleDebug() toggleDebug()}
     * from the {@link RobotTelemetry} instance, also updating its debug value. Accepts a boolean
     * value derived from a buttonWasPressed or buttonWasReleased.
     *
     * @param buttonWasAction Makes sure that it does not go off every iteration.
     * @see #debug
     */
    public void toggleDebug(boolean buttonWasAction) {
        if (!buttonWasAction) { return; }
        debug = !debug;
        robotTelemetry.toggleDebug();
    }

    /**
     * Sets the debug state of the robot. Calls {@link RobotTelemetry#setDebug(boolean) toggleDebug(boolean)}
     * from the {@link RobotTelemetry} instance, also updating its debug value. Works best with the
     * boolean return value from {@link com.qualcomm.robotcore.hardware.Gamepad Gamepad} methods
     * such as {@link com.qualcomm.robotcore.hardware.Gamepad#backWasPressed() buttonWasReleased} or
     * {@link com.qualcomm.robotcore.hardware.Gamepad#backWasReleased() buttonWasReleased} being passed.
     *
     * @param value {@code true} enables debug actions or features; {@code false} suppresses them.
     *
     * @see #debug
     */
    public void setDebug(boolean value) {
        debug = value;
        robotTelemetry.setDebug(value);
    }

    /**
     * Getter method for the debug state of the robot.
     *
     * @return {@code true} if debug state is active; {@code false} otherwise.
     * @see #debug
     */
    public boolean getDebug() { return debug; }
}
