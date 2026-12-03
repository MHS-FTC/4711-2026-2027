package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.utils.controls.Controls;
import org.firstinspires.ftc.teamcode.utils.status.RobotStatus;

@TeleOp(name="TeleOp OpMode", group="Iterative OpMode")
public class MainTeleOp extends OpMode {
    public Robot robot;
    public Controls controls;

    @Override
    public void init() {
        robot = new Robot(hardwareMap, telemetry);
        controls = new Controls(gamepad1, gamepad2);

        robot.status.set(RobotStatus.INITIALIZED);
    }

    @Override
    public void start() {
        robot.status.set(RobotStatus.RUNNING);
    }

    @Override
    public void loop() {
        robot.lynxHubManager.clearBulkCache();
        robot.toggleDebug(controls.debugToggle());

        robot.drivetrain.setSlowMode(controls.isSlowModeActive());

        robot.drivetrain.drive(
                controls.getDriveAxial(),
                controls.getDriveLateral(),
                controls.getDriveYaw()
        );

        robot.reportTelemetry();
    }
}
