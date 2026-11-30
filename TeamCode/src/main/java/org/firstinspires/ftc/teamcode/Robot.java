package org.firstinspires.ftc.teamcode;

import androidx.annotation.NonNull;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.utils.status.RobotStatus;
import org.firstinspires.ftc.teamcode.utils.status.Status;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.utils.telemetry.RobotTelemetry;

public class Robot {
    private boolean debug;
    private final RobotTelemetry robotTelemetry;
    public Status status;
    public Drivetrain drivetrain;
    public Intake intake;
    public Robot(@NonNull HardwareMap hardwareMap, @NonNull Telemetry telemetry) {
        this(hardwareMap, telemetry, RobotStatus.INIT, false);
    }
    public Robot(@NonNull HardwareMap hardwareMap, @NonNull Telemetry telemetry, @NonNull RobotStatus initialStatus) {
        this(hardwareMap, telemetry, initialStatus, false);
    }
    public Robot(@NonNull HardwareMap hardwareMap, @NonNull Telemetry telemetry, boolean debug) {
        this(hardwareMap, telemetry, RobotStatus.INIT, debug);
    }
    public Robot(@NonNull HardwareMap hardwareMap, @NonNull Telemetry telemetry, @NonNull RobotStatus initialStatus, boolean debug) {
        this.debug = debug;
        robotTelemetry  = new RobotTelemetry(telemetry, debug);
        status          = new Status(initialStatus);
        drivetrain      = new Drivetrain(hardwareMap);
        intake          = new Intake(hardwareMap);

    }

    public void reportTelemetry() {
        if (!robotTelemetry.shouldUpdate()) { return; }

        status.reportTelemetry(robotTelemetry);
        drivetrain.reportTelemetry(robotTelemetry);
        intake.reportTelemetry(robotTelemetry);
    }

    public void toggleDebug() {
        debug = !debug;
        robotTelemetry.toggleDebug();
    }
    public void setDebug(boolean value) {
        debug = value;
        robotTelemetry.setDebug(value);
    }

    public boolean getDebug() { return debug; }
}
