package org.firstinspires.ftc.teamcode.utils.telemetry;

/**
 * Standardizes telemetry reporting method across subassemblies.
 * <pre>{@code
 * public class Subsystem implements TelemetryReporter {
 *     @Override
 *     public void reportTelemetry(RobotTelemetry telemetry) {
 *         // Add telemetry calls here
 *     }
 * }
 * }</pre>
 */
public interface TelemetryReporter {

    /**
     * Reports subsystem-specific telemetry data using the {@link RobotTelemetry} wrapper.
     *
     * <p>Example usage:
     * <pre>{@code
     * @Override
     * public void reportTelemetry(RobotTelemetry telemetry) {
     *     telemetry.addData("Drivetrain | SlowMode", slowMode);
     *     telemetry.addDebugData("Drivetrain | SlowFactor", slowFactor);
     *     telemetry.addDebugData("Drivetrain | leftFrontDrive", "Power", leftFrontDrive.getPower());
     * }
     * }</pre>
     *
     * @param telemetry The {@link RobotTelemetry} instance used to log subsystem data.
     */
    void reportTelemetry(RobotTelemetry telemetry);
}
