package org.firstinspires.ftc.teamcode.opmodes.test;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.opmodes.BaseTeleOp;

@TeleOp(name="Test Drivetrain", group="Test OpMode")
public class TestDrivetrain extends BaseTeleOp {
    @Override
    public Robot createRobot() {
        return new Robot(hardwareMap, telemetry, Robot.Subsystem.DRIVETRAIN);
    }
    @Override
    public void loop_teleop() {
        robot.drivetrain.setSlowMode(controls.isSlowModeActive());

        robot.drivetrain.drive(
                controls.getDriveAxial(),
                controls.getDriveLateral(),
                controls.getDriveYaw()
        );
    }
}
