package org.firstinspires.ftc.teamcode.subsystems;

import androidx.annotation.NonNull;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.utils.telemetry.RobotTelemetry;
import org.firstinspires.ftc.teamcode.utils.telemetry.TelemetryReporter;

public class Drivetrain implements TelemetryReporter {
    private DcMotorEx frontLeftDrive;
    private DcMotorEx frontRightDrive;
    private DcMotorEx rearLeftDrive;
    private DcMotorEx rearRightDrive;
    private boolean slowMode = false;
    private double slowFactor = 0.5;

    public Drivetrain(@NonNull HardwareMap hardwareMap) {
        this(hardwareMap, DcMotor.ZeroPowerBehavior.FLOAT);
    }

    public Drivetrain(@NonNull HardwareMap hardwareMap, @NonNull DcMotor.ZeroPowerBehavior zeroPowerBehavior) {
        basicMotorSetup(hardwareMap);

        frontLeftDrive.setZeroPowerBehavior(zeroPowerBehavior);
        rearLeftDrive.setZeroPowerBehavior(zeroPowerBehavior);
        frontRightDrive.setZeroPowerBehavior(zeroPowerBehavior);
        rearRightDrive.setZeroPowerBehavior(zeroPowerBehavior);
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
    }
     public void drive(double axial, double lateral, double yaw) {
        double max;

        double leftFrontPower   = axial + lateral + yaw;
        double leftRearPower    = axial - lateral + yaw;
        double rightFrontPower  = axial - lateral - yaw;
        double rightRearPower   = axial + lateral - yaw;

        max = Math.max(Math.abs(leftFrontPower), Math.abs(leftRearPower));
        max = Math.max(max, Math.abs(rightFrontPower));
        max = Math.max(max, Math.abs(rightRearPower));

        if (max > 1.0) {
            max /= (slowMode) ? slowFactor : 1;

            leftFrontPower  /= max;
            leftRearPower   /= max;
            rightFrontPower /= max;
            rightRearPower  /= max;

        } else if (slowMode) {
            leftFrontPower  /= slowFactor;
            leftRearPower   /= slowFactor;
            rightFrontPower /= slowFactor;
            rightRearPower  /= slowFactor;
        }

        frontLeftDrive.setPower(leftFrontPower);
        rearLeftDrive.setPower(leftRearPower);
        frontRightDrive.setPower(rightFrontPower);
        rearRightDrive.setPower(rightRearPower);
     }

     public void setSlowMode(boolean value) { slowMode = value; }
     public void toggleSlowMode() { slowMode = !slowMode; }

     public void toggleSlowMode(boolean wasButtonPressed) {
        if (wasButtonPressed) { toggleSlowMode(); }
     }

     public void setSlowFactor(double value) { slowFactor = value;}

    @Override
    public void reportTelemetry(RobotTelemetry telemetry) {
        telemetry.addData("Drivetrain | SlowMode", slowMode);

        telemetry.addDebugData("Drivetrain | SlowFactor", slowFactor);
        telemetry.addDebugData("Drivetrain | leftFrontDrive", "Power", frontLeftDrive.getPower());
        telemetry.addDebugData("Drivetrain | leftRearDrive", "Power", rearLeftDrive.getPower());
        telemetry.addDebugData("Drivetrain | rightFrontDrive", "Power", frontRightDrive.getPower());
        telemetry.addDebugData("Drivetrain | rightRearDrive", "Power", rearRightDrive.getPower());
    }
}