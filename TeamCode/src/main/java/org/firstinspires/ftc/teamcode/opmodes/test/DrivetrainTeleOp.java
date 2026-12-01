package org.firstinspires.ftc.teamcode.opmodes.test;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.utils.controls.Controls;
import org.firstinspires.ftc.teamcode.utils.status.RobotStatus;

public class DrivetrainTeleOp extends OpMode {
    public Robot robot;
    public Controls controls;

    @Override
    public void init() {
        robot = new Robot(hardwareMap, telemetry);
        controls = new Controls(gamepad1);
    }

    @Override
    public void loop() {
        robot.lynxHubManager.clearBulkCache();
        robot.status.set(RobotStatus.INITIALIZED);

        robot.drivetrain.setSlowMode(controls.isSlowModeActive());

        robot.drivetrain.drive(
                controls.getDriveAxial(),
                controls.getDriveLateral(),
                controls.getDriveYaw()
        );

        robot.reportTelemetry();
    }
}
