package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.utils.controls.Controls;
import org.firstinspires.ftc.teamcode.utils.status.RobotStatus;

/**
 * Base class for user-defined iterative TeleOp {@link OpMode}s.
 * <p>
 * Automatically handles {@link Robot} initialization, control mapping, Lynx hub bulk-cache
 * clearing, status tracking, and telemetry reporting. Subclasses should implement
 * {@link #loop_teleop()} and override the optional lifecycle hooks rather than overriding
 * standard {@link OpMode} methods directly.
 * <p>
 * Subclasses must be annotated with {@code @TeleOp(name = "...")} to appear on the
 * Driver Station. Each subclass should use a unique name; if multiple OpModes share
 * the same name, only one will be available.
 */
public abstract class BaseTeleOp extends OpMode {
    /**
     * The robot hardware and subsystem container, initialized during {@link #init()}.
     */
    protected Robot robot;
    /**
     * The driver gamepad mappings, initialized during {@link #init()}.
     */
    protected Controls controls;

    /**
     * Controls the robot configuration of the new robot. By default, creates a robot with
     * a default initial status, bulk caching mode, debug state, and active subsystems.
     *
     * @return the new {@link Robot} instance with defined configurations.
     */
    protected Robot createRobot() {
        return new Robot(hardwareMap, telemetry);
    }

    /**
     * Controls what user controls are mapped. By default, maps a
     * {@link org.firstinspires.ftc.teamcode.utils.Constants.ControlProfile#SOLO_DRIVER() SOLO_DRIVER}
     * profile.
     *
     * @return the new {@link Controls} instance with the configured mapping.
     */
    protected Controls mapControls() {
        return new Controls(gamepad1);
    }

    /**
     * Controls how the {@link Robot} debug state is used, either setting or toggling debug.
     * By default, debug is set.
     */
    protected void updateDebug() {
        robot.setDebug(controls.debugToggle());
    }

    /**
     * User-defined init method
     * <p>
     * This method will be called once, when the INIT button is pressed.
     */
    public void init_teleop() {
    }

    /**
     * User-defined init_loop method
     * <p>
     * This method will be called repeatedly during the period between when
     * the init button is pressed and when the play button is pressed (or the
     * OpMode is stopped).
     * <p>
     * This method is optional. By default, this method takes no action.
     */
    public void init_loop_teleop() {
    }

    /**
     * User-defined start method
     * <p>
     * This method will be called once, when the play button is pressed.
     * <p>
     * This method is optional. By default, this method takes no action.
     * <p>
     * Example usage: Starting another thread.
     */
    public void start_teleop() {
    }

    /**
     * User-defined loop method
     * <p>
     * This method will be called repeatedly during the period between when
     * the play button is pressed and when the OpMode is stopped.
     */
    abstract public void loop_teleop();

    /**
     * User-defined stop method
     * <p>
     * This method will be called once, when this OpMode is stopped.
     * <p>
     * Your ability to control hardware from this method will be limited.
     * <p>
     * This method is optional. By default, this method takes no action.
     */
    public void stop_teleop() {
    }

    @Override
    public void init() {
        robot = createRobot();
        controls = mapControls();
        init_teleop();
        robot.status.set(RobotStatus.INITIALIZED);
    }

    @Override
    public void init_loop() {
        init_loop_teleop();
    }

    @Override
    public void start() {
        start_teleop();
        robot.status.set(RobotStatus.RUNNING);
    }

    @Override
    public void loop() {
        robot.lynxHubManager.clearBulkCache();
        updateDebug();
        loop_teleop();
        robot.reportTelemetry();
    }

    @Override
    public void stop() {
        stop_teleop();
    }
}
