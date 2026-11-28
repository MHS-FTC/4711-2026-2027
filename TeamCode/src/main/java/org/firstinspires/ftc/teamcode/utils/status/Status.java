package org.firstinspires.ftc.teamcode.utils.status;

import org.firstinspires.ftc.teamcode.utils.telemetry.RobotTelemetry;
import org.firstinspires.ftc.teamcode.utils.telemetry.TelemetryReporter;

/**
 * Makes use of {@link RobotStatus} and packages it into an object that holds the current
 * and previous status.
 *
 * <p>Example Usage:
 * <pre>{@code
 * @override
 * public void init() {
 *     status = Status(RobotStatus.YOUR_INITAL_STATUS);
 *     ...
 * }
 *
 * @override
 * public void loop() {
 *     status.set(RobotStatus.DEFAULT_LOOP_STATUS)
 * }
 * }</pre>
 */
public class Status implements TelemetryReporter {
    /**
     * Holds the current state of the robot. Has view-only access and a designated set method.
     * Default creation state of {@link RobotStatus#NONEXISTENT}.
     *
     * @see #current()
     * @see #set(RobotStatus)
     */
    private RobotStatus current = RobotStatus.NONEXISTENT;

    /**
     * Holds the previous state of the robot. Has view-only access and a designated set method.
     * Default creation state of {@link RobotStatus#NONEXISTENT}.
     *
     * @see #previous()
     * @see #set(RobotStatus)
     */
    private RobotStatus previous = RobotStatus.NONEXISTENT;

    /**
     * Minimal constructor relying on the default {@link RobotStatus#NONEXISTENT} value of
     * {@link #current} and {@link #previous}.
     *
     * @see Status(RobotStatus)
     */
    public Status() {}

    /**
     * Set the status as the object is created.
     *
     * @param status    Desired status to be initially set.
     * @see Status()
     */
    public Status(RobotStatus status) { set(status); }

    /**
     * Getter method for the {@link #current} status to force view-only usage.
     *
     * @return  the current {@link RobotStatus} status of the robot.
     * @see #current
     */
    public RobotStatus current() { return current; }

    /**
     * Getter method for the previous status to force view-only usage.
     *
     * @return  the previous {@link RobotStatus} status of the robot.
     * @see #previous
     */
    public RobotStatus previous() { return previous; }

    /**
     * Setter method for both {@link #current} and {@link #previous} that automatically handles
     * the rotation from the current status becoming the previous status and only applied changes
     * if the {@link RobotStatus} differs from the current one.
     *
     * @param status    Desired status to be initially set.
     */
    public void set(RobotStatus status) {
        if (status != this.current) {
            this.previous   = this.current;
            this.current    = status;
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
        telemetry.addData("Status", "Current", current());
        telemetry.addDebugData("Status", "Previous", previous());
    }
}
