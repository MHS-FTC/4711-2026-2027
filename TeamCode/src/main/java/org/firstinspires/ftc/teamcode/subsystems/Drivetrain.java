package org.firstinspires.ftc.teamcode.subsystems;

import androidx.annotation.NonNull;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.utils.telemetry.RobotTelemetry;
import org.firstinspires.ftc.teamcode.utils.telemetry.TelemetryReporter;

/**
 * Subsystem that controls the driving system of the robot, making use of {@link DcMotorEx}.
 * Assumes a standard mecanum wheel layout, forming an "x" overhead and an "O" from beneath.
 * Contains and makes use of a {@link #slowMode} that slows down the robot speed by a {@link #slowFactor}.
 *
 * <p> Example Usage in OpMode:
 * <pre>{@code
 * @override
 * public void init() {
 *     drivetrain = new Drivetrain(harwareMap);
 * }
 *
 * @override
 * public void loop() {
 *     drivetrain.toggleSlowMode(gamepad.right_bumper);
 *     robot.drivetrain.drive(
 *             -gamepad.left_stick_y,
 *             gamepad.left_stick_x,
 *             gamepad.right_stick_x
 *     );
 * }
 * }</pre>
 */
public class Drivetrain implements TelemetryReporter {
    private static final DcMotor.ZeroPowerBehavior DEFAULT_ZERO_POWER_BEHAVIOR = DcMotor.ZeroPowerBehavior.BRAKE;
    private static final DcMotor.RunMode DEFAULT_RUN_MODE = DcMotor.RunMode.RUN_WITHOUT_ENCODER;
    private final WheelPositions currentPositions = new WheelPositions();

    /**
     * The front left drivetrain motor as {@link DcMotorEx} to additional capability.
     *
     * @see #basicMotorSetup(HardwareMap)
     */
    private DcMotorEx frontLeftDrive;

    /**
     * The front left drivetrain motor as {@link DcMotorEx} to additional capability.
     *
     * @see #basicMotorSetup(HardwareMap)
     */
    private DcMotorEx frontRightDrive;

    /**
     * The front left drivetrain motor as {@link DcMotorEx} to additional capability.
     *
     * @see #basicMotorSetup(HardwareMap)
     */
    private DcMotorEx rearLeftDrive;

    /**
     * The front left drivetrain motor as {@link DcMotorEx} to additional capability.
     *
     * @see #basicMotorSetup(HardwareMap)
     */
    private DcMotorEx rearRightDrive;

    /**
     * Indication of whether a field-centric heading is active. Controls what drive mode the
     * robot implements.
     */
    private boolean fieldCentric = true;

    /**
     * Indication of whether slowMode is active or not. Controls whether the {@link slowFactor}
     * is applied when setting the motor power.
     *
     * @see #setSlowMode(boolean)
     * @see #toggleSlowMode()
     * @see #toggleSlowMode(boolean)
     */
    private boolean slowMode = false;

    /**
     * A ratio, less than 1 and greater than 0. Controls the degree to which the robot is slowed down.
     * Application is controlled by {@link slowMode}.
     *
     * @see #setSlowFactor(double)
     */
    private double slowFactor = 0.5;

    public static class WheelPositions {
        public int frontLeft;
        public int frontRight;
        public int rearLeft;
        public int rearRight;
    }

    /**
     * Minimal constructor with a default {@link DcMotor.ZeroPowerBehavior} of
     * {@link DcMotor.ZeroPowerBehavior#FLOAT FLOAT}
     *
     * @param hardwareMap   An instance of {@link HardwareMap} given by
     * {@link com.qualcomm.robotcore.eventloop.opmode.OpMode OpMode}.
     * @see Drivetrain(HardwareMap, DcMotor.ZeroPowerBehavior)
     */
    public Drivetrain(@NonNull HardwareMap hardwareMap) {
        this(hardwareMap, DEFAULT_ZERO_POWER_BEHAVIOR);
    }

    /**
     * Full constructor with no defaults.
     *
     * @param hardwareMap   An instance of {@link HardwareMap} given by
     * {@link com.qualcomm.robotcore.eventloop.opmode.OpMode OpMode}.
     * @param zeroPowerBehavior Enum value from {@link DcMotor.ZeroPowerBehavior}.
     * @see Drivetrain(HardwareMap)
     */
    public Drivetrain(@NonNull HardwareMap hardwareMap, @NonNull DcMotor.ZeroPowerBehavior zeroPowerBehavior) {
        basicMotorSetup(hardwareMap);

        frontLeftDrive.setZeroPowerBehavior(zeroPowerBehavior);
        rearLeftDrive.setZeroPowerBehavior(zeroPowerBehavior);
        frontRightDrive.setZeroPowerBehavior(zeroPowerBehavior);
        rearRightDrive.setZeroPowerBehavior(zeroPowerBehavior);
    }

    /**
     * Used by constructor to quickly set up all four motors without repeating code.
     *
     * @param hardwareMap   An instance of {@link HardwareMap} given by
     *      * {@link com.qualcomm.robotcore.eventloop.opmode.OpMode OpMode}.
     */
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

    public void driveToggable(double axial, double lateral, double yaw, double headingRadians, boolean isClockwisePositive) {
    public void driveToggleable(double axial, double lateral, double yaw, double headingRadians, boolean isClockwisePositive) {
        if (fieldCentric) {
            driveFieldCentric(axial, lateral, yaw, headingRadians, isClockwisePositive);
        } else {
            driveRobotCentric(axial, lateral, yaw);
        }
    }


    /**
     * Drives the drivetrain with a constant heading that matches the heading of the driver.
     * Makes use of the already existing {@link #driveRobotCentric(double, double, double) driveRobotCentric}
     * method that takes in axial, lateral, and yaw values that control the movement of the
     * robot with a heading that always matches the true forward movement of the robot. This
     * method tweaks the input being given to {@link #driveRobotCentric(double, double, double) driveRobotCentric}
     * to maintain a constant heading in reference to the field.
     *
     * @param axial                 Controls forward and backward drive.
     * @param lateral               Controls left and right drive.
     * @param yaw                   Controls rotational drive.
     * @param headingRadians        The heading angle in radians of the robot in reference of the heading
     *                              angle of the driver's true forward direction.
     * @param isClockwisePositive   If the radians given in {@code headingRadians} is positive
     *                              when representing a clockwise rotation.
     * @see #driveRobotCentric(double, double, double)
     */
    public void driveFieldCentric(double axial, double lateral, double yaw, double headingRadians, boolean isClockwisePositive) {
        double ccwHeading = isClockwisePositive ? -headingRadians : headingRadians;

        double rotAxial = -lateral * Math.sin(ccwHeading) + axial * Math.cos(ccwHeading);
        double rotLateral = lateral * Math.cos(ccwHeading) + axial * Math.sin(ccwHeading);

        driveRobotCentric(rotAxial, rotLateral, yaw);
    }

    /**
     * Drives the drivetrain by setting motor power derived from the axis parameter values.
     * Calculates motor power through standard mecanum wheel kinematics, making sure that the
     * final power value is between -1 and 1, dividing by the larger denominator, maintaining
     * the ratio between the different values. If {@link #slowMode} is {@code true}, multiplies
     * every motor power value by the {@link #slowFactor}, decreasing speed equally.
     * @param axial     Controls forward and backward drive.
     * @param lateral   Controls left and right drive.
     * @param yaw       Controls rotational drive.
     */
     public void driveRobotCentric(double axial, double lateral, double yaw) {
        double max;

        double frontLeftPower   = axial + lateral + yaw;
        double rearLeftPower    = axial - lateral + yaw;
        double frontRightPower  = axial - lateral - yaw;
        double rearRightPower   = axial + lateral - yaw;

        max = Math.max(Math.abs(frontLeftPower), Math.abs(rearLeftPower));
        max = Math.max(max, Math.abs(frontRightPower));
        max = Math.max(max, Math.abs(rearRightPower));

        if (max > 1.0) {
            frontLeftPower  /= max;
            rearLeftPower   /= max;
            frontRightPower /= max;
            rearRightPower  /= max;

        }

        if (slowMode) {
            frontLeftPower  *= slowFactor;
            rearLeftPower   *= slowFactor;
            frontRightPower *= slowFactor;
            rearRightPower  *= slowFactor;
        }

        frontLeftDrive.setPower(frontLeftPower);
        rearLeftDrive.setPower(rearLeftPower);
        frontRightDrive.setPower(frontRightPower);
        rearRightDrive.setPower(rearRightPower);
     }

    public void setFieldCentric(boolean value) { fieldCentric = value; }

    public boolean isFieldCentric() { return fieldCentric;}

    public void toggleFieldCentric() { fieldCentric = !fieldCentric; }

    public void toggleFieldCentric(boolean wasButtonAction) {
        if (wasButtonAction) { toggleFieldCentric(); }
    }
    
    /**
     * Setter for {@link #slowMode}. Useful for accepting gamepad button state.
     *
     * @param value Represents if {@link #slowMode} is active.
     * @see #slowMode
     */
     public void setSlowMode(boolean value) { slowMode = value; }

    /**
     * Toggle for {@link #slowMode}. Useful for conditional statements in outside code.
     *
     * @see #toggleSlowMode(boolean)
     * @see #slowMode
     */
    public void toggleSlowMode() { slowMode = !slowMode; }

    /**
     * Toggle for {@link #slowMode}. Useful for accepting gamepad button presses or releases.
     * @param wasButtonAction  Gamepad value of buttonWasPressed or buttonWasReleased.
     * @see #toggleSlowMode()
     * @see #slowMode
     */
     public void toggleSlowMode(boolean wasButtonAction) {
        if (wasButtonAction) { toggleSlowMode(); }
     }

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

    public WheelPositions getWheelPositions() {
        currentPositions.frontLeft = frontLeftDrive.getCurrentPosition();
        currentPositions.frontRight = frontRightDrive.getCurrentPosition();
        currentPositions.rearLeft = rearLeftDrive.getCurrentPosition();
        currentPositions.rearRight = rearRightDrive.getCurrentPosition();

        return currentPositions;
    }

    /**
     * Setter method for the {@link #slowFactor}. Useful for creating dynamic slow mode options
     * for the drivetrain.
     *
     * @param value Double between 0 and 1 representing the new {@link #slowFactor}.
     * @see #slowFactor
     */
     public void setSlowFactor(double value) { slowFactor = Range.clip(value, 0.0, 1.0);}

    /**
     * Standardized {@link TelemetryReporter#reportTelemetry(RobotTelemetry) reportTelemetry} method
     * with class specific data.
     *
     * @param telemetry The {@link RobotTelemetry} instance used to log subsystem data.
     */
    @Override
    public void reportTelemetry(RobotTelemetry telemetry) {
        telemetry.addData("Drivetrain | Slow", "Mode",   slowMode)
            .addDebugData("Drivetrain | Slow", "Factor", slowFactor);

        getWheelPositions();

        telemetry.addDebugData("Drivetrain | frontLeftDrive", "Direction", frontLeftDrive.getDirection())
                 .addDebugData("Drivetrain | frontLeftDrive", "Power",     frontLeftDrive.getPower())
                 .addDebugData("Drivetrain | frontLeftDrive", "Position",  currentPositions.frontLeft);


        telemetry.addDebugData("Drivetrain | frontRightDrive", "Direction", frontRightDrive.getDirection())
                 .addDebugData("Drivetrain | frontRightDrive", "Power",     frontRightDrive.getPower())
                 .addDebugData("Drivetrain | frontRightDrive", "Position",  currentPositions.frontRight);


        telemetry.addDebugData("Drivetrain | rearLeftDrive", "Direction", rearLeftDrive.getDirection())
                 .addDebugData("Drivetrain | rearLeftDrive", "Power",     rearLeftDrive.getPower())
                 .addDebugData("Drivetrain | rearLeftDrive", "Position",  currentPositions.rearLeft);


        telemetry.addDebugData("Drivetrain | rearRightDrive", "Direction", rearRightDrive.getDirection())
                 .addDebugData("Drivetrain | rearRightDrive", "Power",     rearRightDrive.getPower())
                 .addDebugData("Drivetrain | rearRightDrive", "Position",  currentPositions.rearRight);


    }
}