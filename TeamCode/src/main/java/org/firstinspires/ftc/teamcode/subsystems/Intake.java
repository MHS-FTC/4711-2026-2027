package org.firstinspires.ftc.teamcode.subsystems;

import androidx.annotation.NonNull;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.utils.telemetry.RobotTelemetry;
import org.firstinspires.ftc.teamcode.utils.telemetry.TelemetryReporter;

/**
 * Subassembly that controls the robot intake.
 * Design being worked on—currently non-functional.
 */
public class Intake implements TelemetryReporter {
    /**
     * Main intake motor accessed only by class methods.
     */
    private DcMotorEx intakeMotor;

    /**
     * Minimal constructor with a default {@link DcMotorSimple.Direction} value of
     * {@link DcMotorSimple.Direction#FORWARD FORWARD}.
     *
     * @param hardwareMap   An instance of {@link HardwareMap} given by
     * {@link com.qualcomm.robotcore.eventloop.opmode.OpMode OpMode}.
     */
    public Intake(@NonNull HardwareMap hardwareMap) {
        this(hardwareMap, DcMotorSimple.Direction.FORWARD);
    }

    /**
     * Full constructor with no defaults.
     *
     * @param hardwareMap   An instance of {@link HardwareMap} given by
     * {@link com.qualcomm.robotcore.eventloop.opmode.OpMode OpMode}.
     * @param direction     Desired motor direction.
     */
    public Intake(@NonNull HardwareMap hardwareMap, DcMotorSimple.Direction direction) {
        basicMotorSetup(hardwareMap);
        basicMotorDirection(direction);
    }

    /**
     * Used by constructor to quickly set up motor objects without repeating code.
     *
     * @param hardwareMap   An instance of {@link HardwareMap} given by
     * {@link com.qualcomm.robotcore.eventloop.opmode.OpMode OpMode}.
     */
    private void basicMotorSetup(@NonNull HardwareMap hardwareMap) {
        intakeMotor = hardwareMap.get(DcMotorEx.class, "intakeMotor");
    }

    /**
     * Used by constructor to quickly set up motor direction without repeating code.
     *
     * @param direction Desired motor direction.
     */
    private void basicMotorDirection(@NonNull DcMotorSimple.Direction direction) {
        intakeMotor.setDirection(direction);
    }

    /**
     * Standardized {@link TelemetryReporter#reportTelemetry(RobotTelemetry) reportTelemetry} method
     * with class specific data.
     *
     * @param telemetry The {@link RobotTelemetry} instance used to log subassembly data.
     */
    @Override
    public void reportTelemetry(RobotTelemetry telemetry) {
        telemetry.addDebugData("Intake | Motor", "Direction", intakeMotor.getDirection());
    }
}
