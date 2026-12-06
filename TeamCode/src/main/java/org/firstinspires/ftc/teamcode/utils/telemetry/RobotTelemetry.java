package org.firstinspires.ftc.teamcode.utils.telemetry;

import androidx.annotation.NonNull;

import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;

/**
 * A wrapper for the FTC {@link Telemetry} interface found in {@link com.qualcomm.robotcore.eventloop.opmode.OpMode OpMode}
 * that adds rate-limiting, subsystem prefixing, and toggleable debug logging.
 *
 * <p>To enforce the update interval, check {@link #shouldUpdate()} before adding
 * data, and call {@link #update()} at the end of the loop:
 * <pre>{@code
 * if (robotTelemetry.shouldUpdate()) {
 *     robotTelemetry.addData("Drive", "Velocity", velocity);
 *     robotTelemetry.update();
 * }
 * }</pre>
 * 
 * <p>Usage could include a global update with subassemblies adding their own specific data
 * themselves using {@link TelemetryReporter#reportTelemetry(RobotTelemetry) reportTelemetry}:
 * <pre>{@code
 * public void updateTelemetry() {
 *     // early return if shouldUpdate() returns false
 *     if (!robotTelemetry.shouldUpdate()) { return; }
 *
 *     // log telemetry data
 *     oneSubsystem.reportTelemetry(robotTelemetry);
 *     anotherSubsystem.reportTelemetry(robotTelemetry);
 *
 *     // global telemetry update
 *     robotTelemetry.update();
 * }
 * }</pre>
 */
public class RobotTelemetry {
    public static final int DEFAULT_UPDATE_INTERVAL_MS = 250;
    public static final boolean DEFAULT_DEBUG = false;

    private final Telemetry telemetry;
    private final ElapsedTime updateTimer = new ElapsedTime();
    private final int updateIntervalMs;
    private boolean debug;
    private boolean readyToUpdate = false;

    /**
     * Creates a robot telemetry with default initial update interval and debug state.
     *
     * @see RobotTelemetry(Telemetry, int, boolean)
     */
    public RobotTelemetry(@NonNull Telemetry telemetry) {
        this(telemetry, DEFAULT_UPDATE_INTERVAL_MS, DEFAULT_DEBUG);
    }

    /**
     * Creates a robot telemetry with default initial debug state and custom initial update interval.
     *
     * @param updateIntervalMs Minimum time in milliseconds between telemetry updates.
     * @see RobotTelemetry(Telemetry)
     * @see RobotTelemetry(Telemetry, int, boolean)
     */
    public RobotTelemetry(@NonNull Telemetry telemetry, int updateIntervalMs) {
        this(telemetry, updateIntervalMs, DEFAULT_DEBUG);
    }

    /**
     * Creates a robot telemetry with default initial update interval and custom initial debug state.
     *
     * @param debug Whether debug data should be displayed initially
     * @see RobotTelemetry(Telemetry)
     * @see RobotTelemetry(Telemetry, int, boolean)
     */
    public RobotTelemetry(@NonNull Telemetry telemetry, boolean debug) {
        this(telemetry, DEFAULT_UPDATE_INTERVAL_MS, debug);
    }

    /**
     * Creates a robot telemetry with custom initial update interval and debug state.
     *
     * @param updateIntervalMs  Minimum time in milliseconds between telemetry updates.
     * @param debug             Whether debug data should be displayed initially.
     * @see RobotTelemetry(Telemetry)
     * @see RobotTelemetry(Telemetry, int)
     * @see RobotTelemetry(Telemetry, boolean)
     */
    public RobotTelemetry(@NonNull Telemetry telemetry, int updateIntervalMs, boolean debug) {
        this.telemetry  = telemetry;
        this.updateIntervalMs = updateIntervalMs;
        this.debug = debug;
        telemetry.setMsTransmissionInterval(updateIntervalMs);
    }

    /**
     * Switches between hiding and showing debug telemetry data. Call once per state change
     * or conditionally rather than continuously in a loop.
     */
    public void toggleDebug() {
        debug = !debug;
    }

    public void setDebug(boolean value) {
        debug = value;
    }

    public boolean isDebug() {
        return debug;
    }

    /**
     * Checks if enough time has elapsed to update the telemetry.
     *
     * @return {@code true} if enough time was elapsed, {@code false} otherwise.
     */
    public boolean shouldUpdate() {
        if (updateTimer.milliseconds() >= updateIntervalMs) {
            readyToUpdate = true;
        }
        return readyToUpdate;
    }

    /**
     * Updates telemetry if {@link #shouldUpdate()} returns {@code true}. Resets the update
     * timer.
     */
    public void update() {
        if (readyToUpdate) {
            telemetry.update();
            updateTimer.reset();
            readyToUpdate = false;
        }
    }

    /**
     * Adds a standard key-value item to telemetry.
     *
     * @param caption   The caption to use.
     * @param value     The value to display.
     * @return a {@link RobotTelemetry} that can be used to update the value or append
     * {@link RobotTelemetry} methods.
     * @see #addData(String, String, Object)
     * @see #addData(String, String, Object...)
     * @see #addData(String, String, String, Object...)
     */
    public RobotTelemetry addData(String caption, Object value) {
        telemetry.addData(caption, value);
        return this;
    }

    /**
     * Adds a key-value item prefixed with a subsystem name (e.g., {@code "Subsystem | Caption"}).
     *
     * @param subsystem     The robot subsystem name.
     * @param caption       The caption to use.
     * @param value         The value to display.
     * @return a {@link RobotTelemetry} that can be used to update the value or append
     * {@link RobotTelemetry} methods.
     * @see #addData(String, Object)
     * @see #addData(String, String, Object...)
     * @see #addData(String, String, String, Object...)
     */
    public RobotTelemetry addData(String subsystem, String caption, Object value) {
        telemetry.addData(subsystem + " | " + caption, value);
        return this;
    }

    /**
     * Adds a formatted string item to telemetry.
     *
     * @param caption   The caption to use.
     * @param format    The string by which the arguments are to be formatted.
     * @param args      The arguments to format.
     * @return a {@link RobotTelemetry} that can be used to update the value or append
     * {@link RobotTelemetry} methods.
     * @see #addData(String, Object)
     * @see #addData(String, String, Object)
     * @see #addData(String, String, String, Object...)
     */
    public RobotTelemetry addData(String caption, String format, Object... args) {
        telemetry.addData(caption, format, args);
        return this;
    }

    /**
     * Adds a formatted string item prefixed with a subsystem name.
     *
     * @param subsystem     The robot subsystem name.
     * @param caption       The caption to use.
     * @param format        The string by which the arguments are to be formatted.
     * @param args          The arguments to format.
     * @return a {@link RobotTelemetry} that can be used to update the value or append
     * {@link RobotTelemetry} methods.
     * @see #addData(String, Object)
     * @see #addData(String, String, Object)
     * @see #addData(String, String, Object...)
     */
    public RobotTelemetry addData(String subsystem, String caption, String format, Object... args) {
        telemetry.addData(subsystem + " | " + caption, format, args);
        return this;
    }

    /**
     * Adds a standard key-value item to telemetry if {@link #isDebug()}. Adds
     * a prefix showing it is a debug value: {@code "[DEBUG] Caption"}
     *
     * @param caption   The caption to use.
     * @param value     The value to display.
     * @return a {@link RobotTelemetry} that can be used to update the value or append
     * {@link RobotTelemetry} methods.
     * @see #addDebugData(String, String, Object)
     * @see #addDebugData(String, String, Object...)
     * @see #addDebugData(String, String, String, Object...)
     */
    public RobotTelemetry addDebugData(String caption, Object value) {
        if (debug) telemetry.addData("[DEBUG] " + caption, value);
        return this;
    }

    /**
     * Adds a key-value item prefixed with a subsystem name if {@link #isDebug()}.
     * Adds a prefix showing it is a debug value in addition to the standard subsystem prefix:
     * {@code "[DEBUG] Subsystem | Caption"}.
     *
     * @param subsystem     The robot subsystem name.
     * @param caption       The caption to use.
     * @param value         The value to display.
     * @return a {@link RobotTelemetry} that can be used to update the value or append
     * {@link RobotTelemetry} methods.
     * @see #addDebugData(String, Object)
     * @see #addDebugData(String, String, Object...)
     * @see #addDebugData(String, String, String, Object...)
     */
    public RobotTelemetry addDebugData(String subsystem, String caption, Object value) {
        if (debug) telemetry.addData("[DEBUG] " + subsystem + " | " + caption, value);
        return this;
    }

    /**
     * Adds a formatted string item to telemetry if {@link #isDebug()}. Adds
     * a prefix showing it is a debug value: {@code "[DEBUG] Caption"}
     *
     * @param caption   The caption to use.
     * @param format    The string by which the arguments are to be formatted.
     * @param args      The arguments to format.
     * @return a {@link RobotTelemetry} that can be used to update the value or append
     * {@link RobotTelemetry} methods.
     * @see #addDebugData(String, Object)
     * @see #addDebugData(String, String, Object)
     * @see #addDebugData(String, String, String, Object...)
     */
    public RobotTelemetry addDebugData(String caption, String format, Object... args) {
        if (debug) telemetry.addData("[DEBUG] " + caption, format, args);
        return this;
    }

    /**
     * Adds a formatted string item prefixed with a subsystem name if {@link #isDebug()}.
     * Adds a prefix showing it is a debug value in addition to the standard subsystem prefix:
     * {@code "[DEBUG] Subsystem | Caption"}.
     *
     * @param subsystem     The robot subsystem name.
     * @param caption       The caption to use.
     * @param format        The string by which the arguments are to be formatted.
     * @param args          The arguments to format.
     * @return a {@link RobotTelemetry} that can be used to update the value or append
     * {@link RobotTelemetry} methods.
     * @see #addDebugData(String, Object)
     * @see #addDebugData(String, String, Object)
     * @see #addDebugData(String, String, Object...)
     */
    public RobotTelemetry addDebugData(String subsystem, String caption, String format, Object... args) {
        if (debug) telemetry.addData("[DEBUG] " + subsystem + " | " + caption, format, args);
        return this;
    }


}
