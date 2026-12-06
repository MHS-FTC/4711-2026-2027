package org.firstinspires.ftc.teamcode.subsystems;

import androidx.annotation.NonNull;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.utils.telemetry.RobotTelemetry;
import org.firstinspires.ftc.teamcode.utils.telemetry.TelemetryReporter;

/**
 * Controls a four-wheel mecanum drivetrain that includes both robot- and field-centric drive, and
 * a toggleable slow mode that applies a specified speed multiplier when active.
 *
 * <p>Presumes that left wheels spin normally and right wheels spin in reverse for forward movement.
 *
 * <p> Example usage in {@link com.qualcomm.robotcore.eventloop.opmode.OpMode OpMode}:
 * <pre>{@code
 * public Drivetrain drivetrain;
 *
 * &#64;Override
 * public void init() {
 *     drivetrain = new Drivetrain(hardwareMap);
 * }
 *
 * public void loop() {
 *     drivetrain.setSlowMode(gamepad.buttonWasPressed);
 *
 *     drivetrain.toggleFieldCentric(gamepad.buttonWasPressed);
 *     drivetrain.driveToggleable(
 *             -gamepad.left_stick_y,
 *             gamepad.left_stick_x,
 *             gamepad.right_stick_x,
 *             robotHeading,
 *             isClockwisePositive
 *         );
 * }
 * }</pre>
 */
public class Drivetrain implements TelemetryReporter {
    private static final DcMotor.ZeroPowerBehavior DEFAULT_ZERO_POWER_BEHAVIOR = DcMotor.ZeroPowerBehavior.BRAKE;
    private static final DcMotor.RunMode DEFAULT_RUN_MODE = DcMotor.RunMode.RUN_WITHOUT_ENCODER;

    private final WheelPositions currentPositions = new WheelPositions();

    private DcMotorEx frontLeftDrive;
    private DcMotorEx frontRightDrive;
    private DcMotorEx rearLeftDrive;
    private DcMotorEx rearRightDrive;

    private boolean fieldCentric = true;
    private boolean slowMode = false;
    private double slowFactor = 0.5;

    /**
     * Container for the reading of each motor encoder in number of ticks.
     */
    public static class WheelPositions {
        public int frontLeft;
        public int frontRight;
        public int rearLeft;
        public int rearRight;
    }

    /**
     * Creates a drivetrain with default zero power behavior and resets all motor encoders.
     *
     * @param hardwareMap Expects the following motor configuration names to be present:
     *                    {@code "frontLeftDrive"}, {@code "frontRightDrive"},
     *                    {@code "rearLeftDrive"}, and {@code "rearRightDrive"}.
     * @see #Drivetrain(HardwareMap, DcMotor.ZeroPowerBehavior)
     */
    public Drivetrain(@NonNull HardwareMap hardwareMap) {
        this(hardwareMap, DEFAULT_ZERO_POWER_BEHAVIOR);
    }

    /**
     * Creates a drivetrain with custom zero power behavior and resets all motor encoders.
     *
     * @param hardwareMap       Expects the following motor configuration names to be present:
     *                          {@code "frontLeftDrive"}, {@code "frontRightDrive"},
     *                          {@code "rearLeftDrive"}, and {@code "rearRightDrive"}.
     * @param zeroPowerBehavior The behavior of the motors when zero power is applied.
     * @see #Drivetrain(HardwareMap)
     */
    public Drivetrain(@NonNull HardwareMap hardwareMap, @NonNull DcMotor.ZeroPowerBehavior zeroPowerBehavior) {
        basicMotorSetup(hardwareMap);

        frontLeftDrive.setZeroPowerBehavior(zeroPowerBehavior);
        rearLeftDrive.setZeroPowerBehavior(zeroPowerBehavior);
        frontRightDrive.setZeroPowerBehavior(zeroPowerBehavior);
        rearRightDrive.setZeroPowerBehavior(zeroPowerBehavior);
    }

    /**
     * Drives with a field-centric heading if {@link #isFieldCentric()}, or a robot-centric
     * heading otherwise.
     *
     * @param axial               Forward/backward movement. {@code +1.0} moves forward.
     * @param lateral             Left/right movement. {@code +1.0} moves right.
     * @param yaw                 Rotational movement. {@code +1.0} rotates right.
     * @param headingRadians      Robot heading in reference to field heading.
     * @param isClockwisePositive {@code true} if headingRadians is positive when describing
     *                            a clockwise rotation, {@code false} otherwise.
     * @see #driveFieldCentric(double, double, double, double, boolean)
     * @see #driveRobotCentric(double, double, double)
     */
    public void driveToggleable(double axial, double lateral, double yaw, double headingRadians, boolean isClockwisePositive) {
        if (fieldCentric) {
            driveFieldCentric(axial, lateral, yaw, headingRadians, isClockwisePositive);
        } else {
            driveRobotCentric(axial, lateral, yaw);
        }
    }

    /**
     * Drives using a field-centric heading.
     *
     * @param axial               Forward/backward movement. {@code +1.0} moves forward.
     * @param lateral             Left/right movement. {@code +1.0} moves right.
     * @param yaw                 Rotational movement. {@code +1.0} rotates right.
     * @param headingRadians      Robot heading in reference to field heading.
     * @param isClockwisePositive {@code true} if headingRadians is positive when describing
     *                            a clockwise rotation, {@code false} otherwise.
     */
    public void driveFieldCentric(double axial, double lateral, double yaw, double headingRadians, boolean isClockwisePositive) {
        double ccwHeading = isClockwisePositive ? -headingRadians : headingRadians;

        double rotAxial = -lateral * Math.sin(ccwHeading) + axial * Math.cos(ccwHeading);
        double rotLateral = lateral * Math.cos(ccwHeading) + axial * Math.sin(ccwHeading);

        driveRobotCentric(rotAxial, rotLateral, yaw);
    }

    /**
     * Drives using a robot-centric heading.
     *
     * @param axial   Forward/backward movement. {@code +1.0} moves forward.
     * @param lateral Left/right movement. {@code +1.0} moves right.
     * @param yaw     Rotational movement. {@code +1.0} rotates right.
     */
    public void driveRobotCentric(double axial, double lateral, double yaw) {
        double max;

        double frontLeftPower = axial + lateral + yaw;
        double rearLeftPower = axial - lateral + yaw;
        double frontRightPower = axial - lateral - yaw;
        double rearRightPower = axial + lateral - yaw;

        max = Math.max(Math.abs(frontLeftPower), Math.abs(rearLeftPower));
        max = Math.max(max, Math.abs(frontRightPower));
        max = Math.max(max, Math.abs(rearRightPower));

        if (max > 1.0) {
            frontLeftPower /= max;
            rearLeftPower /= max;
            frontRightPower /= max;
            rearRightPower /= max;

        }

        if (slowMode) {
            frontLeftPower *= slowFactor;
            rearLeftPower *= slowFactor;
            frontRightPower *= slowFactor;
            rearRightPower *= slowFactor;
        }

        frontLeftDrive.setPower(frontLeftPower);
        rearLeftDrive.setPower(rearLeftPower);
        frontRightDrive.setPower(frontRightPower);
        rearRightDrive.setPower(rearRightPower);
    }

    public void setFieldCentric(boolean value) {
        fieldCentric = value;
    }

    /**
     * Gets heading state of the robot.
     *
     * @return {@code true} if field-centric heading is enabled, {@code false} if robot-centric
     * heading is enabled.
     */
    public boolean isFieldCentric() {
        return fieldCentric;
    }

    /**
     * Switches between field-centric and robot-centric headings. Call once per state change
     * rather than continuously in a loop.
     *
     * @see #toggleFieldCentric(boolean)
     */
    public void toggleFieldCentric() {
        fieldCentric = !fieldCentric;
    }

    /**
     * Switches between field-centric and robot-centric driving.
     *
     * @param wasButtonAction Toggles field-centric driving when {@code wasButtonAction} is
     *                        {@code true} (intended for edge-triggered button inputs).
     */
    public void toggleFieldCentric(boolean wasButtonAction) {
        if (wasButtonAction) {
            toggleFieldCentric();
        }
    }

    public void setSlowMode(boolean value) {
        slowMode = value;
    }

    /**
     * Switches between slow and regular speed. Call once per state change rather than
     * continuously in a loop.
     *
     * @see #toggleSlowMode(boolean)
     */
    public void toggleSlowMode() {
        slowMode = !slowMode;
    }

    /**
     * Switches between slow and regular speed.
     *
     * @param wasButtonAction Toggles slow mode when {@code wasButtonAction} is
     *                        {@code true} (intended for edge-triggered button inputs).
     */
    public void toggleSlowMode(boolean wasButtonAction) {
        if (wasButtonAction) {
            toggleSlowMode();
        }
    }

    /**
     * Resets the encoders from each motor. Sets the {@link DcMotor.RunMode} back to its default.
     */
    public void resetEncoders() {
        frontLeftDrive.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        frontRightDrive.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        rearLeftDrive.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        rearRightDrive.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        frontLeftDrive.setMode(DEFAULT_RUN_MODE);
        frontRightDrive.setMode(DEFAULT_RUN_MODE);
        rearLeftDrive.setMode(DEFAULT_RUN_MODE);
        rearRightDrive.setMode(DEFAULT_RUN_MODE);
    }

    /**
     * Reads and returns the current encoder positions for all four drive motors.
     *
     * @return A {@link WheelPositions} instance that is reused across calls and does not auto-update.
     */
    public WheelPositions getWheelPositions() {
        currentPositions.frontLeft = frontLeftDrive.getCurrentPosition();
        currentPositions.frontRight = frontRightDrive.getCurrentPosition();
        currentPositions.rearLeft = rearLeftDrive.getCurrentPosition();
        currentPositions.rearRight = rearRightDrive.getCurrentPosition();

        return currentPositions;
    }

    /**
     * Sets the speed multiplier applied when slow mode is active.
     *
     * @param value Range of {@code [0.0, 1.0]}. Invalid values automatically
     *              {@link Range#clip(double, double, double) clipped} to nearest in-range value.
     *              {@code 0.0} means no motor power, {@code 1.0} means no effect.
     */
    public void setSlowFactor(double value) {
        slowFactor = Range.clip(value, 0.0, 1.0);
    }

    @Override
    public void reportTelemetry(RobotTelemetry telemetry) {
        // @formatter:off
        telemetry.addData("Drivetrain | Slow", "Mode", slowMode)
                .addDebugData("Drivetrain | Slow", "Factor", slowFactor);

        getWheelPositions();

        telemetry.addDebugData("Drivetrain | frontLeftDrive", "Direction", frontLeftDrive.getDirection())
                .addDebugData("Drivetrain | frontLeftDrive", "Power", frontLeftDrive.getPower())
                .addDebugData("Drivetrain | frontLeftDrive", "Position", currentPositions.frontLeft);


        telemetry.addDebugData("Drivetrain | frontRightDrive", "Direction", frontRightDrive.getDirection())
                .addDebugData("Drivetrain | frontRightDrive", "Power", frontRightDrive.getPower())
                .addDebugData("Drivetrain | frontRightDrive", "Position", currentPositions.frontRight);


        telemetry.addDebugData("Drivetrain | rearLeftDrive", "Direction", rearLeftDrive.getDirection())
                .addDebugData("Drivetrain | rearLeftDrive", "Power", rearLeftDrive.getPower())
                .addDebugData("Drivetrain | rearLeftDrive", "Position", currentPositions.rearLeft);


        telemetry.addDebugData("Drivetrain | rearRightDrive", "Direction", rearRightDrive.getDirection())
                .addDebugData("Drivetrain | rearRightDrive", "Power", rearRightDrive.getPower())
                .addDebugData("Drivetrain | rearRightDrive", "Position", currentPositions.rearRight);
        // @formatter:on
    }

    private void basicMotorSetup(@NonNull HardwareMap hardwareMap) {
        frontLeftDrive = hardwareMap.get(DcMotorEx.class, "frontLeftDrive");
        frontRightDrive = hardwareMap.get(DcMotorEx.class, "frontRightDrive");
        rearLeftDrive = hardwareMap.get(DcMotorEx.class, "rearLeftDrive");
        rearRightDrive = hardwareMap.get(DcMotorEx.class, "rearRightDrive");

        frontLeftDrive.setDirection(DcMotorEx.Direction.FORWARD);
        frontRightDrive.setDirection(DcMotorEx.Direction.REVERSE);
        rearLeftDrive.setDirection(DcMotorEx.Direction.FORWARD);
        rearRightDrive.setDirection(DcMotorEx.Direction.REVERSE);

        resetEncoders();
    }
}