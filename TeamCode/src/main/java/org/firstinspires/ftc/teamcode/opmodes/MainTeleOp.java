package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name="Main TeleOp", group="Teleop OpMode")
public class MainTeleOp extends BaseTeleOp {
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
