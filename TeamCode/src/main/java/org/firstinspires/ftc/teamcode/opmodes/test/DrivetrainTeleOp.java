package org.firstinspires.ftc.teamcode.opmodes.test;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.opmodes.BaseTeleOp;
import org.firstinspires.ftc.teamcode.utils.controls.Controls;
import org.firstinspires.ftc.teamcode.utils.status.RobotStatus;

@TeleOp(name="Drivetrain OpMode", group="Test OpMode")
public class DrivetrainTeleOp extends BaseTeleOp {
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
