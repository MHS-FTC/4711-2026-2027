package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.utils.controls.Controls;
import org.firstinspires.ftc.teamcode.utils.status.RobotStatus;

public abstract class BaseTeleOp extends OpMode {
    protected Robot robot;
    protected Controls controls;

    protected Robot createRobot() {
        return new Robot(hardwareMap, telemetry);
    }

    protected Controls mapControls() {
        return new Controls(gamepad1);
    }

    protected void updateDebug() { robot.setDebug(controls.debugToggle()); }

    public void init_teleop() {}
    public void init_loop_teleop() {}
    public void start_teleop() {}
    abstract public void loop_teleop();
    public void stop_teleop() {}

    @Override
    public void init() {
        robot.status.set(RobotStatus.INIT);
        robot = createRobot();
        controls = mapControls();
        init_teleop();
        robot.status.set(RobotStatus.INITIALIZED);
    }

    @Override
    public void init_loop() { init_loop_teleop(); }

    @Override public void start() {
        start_teleop();
        robot.status.set(RobotStatus.RUNNING);
    }

    @Override public void loop() {
        robot.lynxHubManager.clearBulkCache();
        updateDebug();
        loop_teleop();
        robot.reportTelemetry();
    }

    @Override
    public void stop() { stop_teleop(); }
}
