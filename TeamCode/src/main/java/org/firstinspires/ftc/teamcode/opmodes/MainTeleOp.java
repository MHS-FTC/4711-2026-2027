package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name="Main TeleOp", group="Teleop OpMode")
public class MainTeleOp extends BaseTeleOp {
    @Override
    public void loop_teleop() {
        robot.drivetrain.setSlowMode(controls.isSlowModeActive());

        robot.drivetrain.toggleFieldCentric(controls.wasHeadingTogglePressed());
        robot.drivetrain.driveToggleable(
                controls.getDriveAxial(),
                controls.getDriveLateral(),
                controls.getDriveYaw(),
                robot.imu.getHeadingRadians(),
                robot.imu.isClockwisePositive
        );
    }
}
