package org.firstinspires.ftc.teamcode.BioBuzzTeleOp;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Mechanisms.Intake;
import org.firstinspires.ftc.teamcode.Mechanisms.MecanumDrive;

/*
 * Full driver-controlled mode: omni (mecanum) driving plus all intake controls.
 *
 * Gamepad 1 controls:
 *   Left stick      - drive forward/back and strafe left/right (field-relative)
 *   Right stick X   - turn
 *   A (tap)         - flip the direction of the intakes and lift servos
 *   Right bumper    - hold: both switch servos go to their 0 limit, release: both back to 1
 *   B               - hold: sorter servos go to 1, release: back to 0
 *   Back            - reset the IMU heading (do this while the robot faces away from you)
 *
 * Shooter motors: always held at their target speeds (encoder ticks per second) while running:
 *   nectar = NECTAR_SHOOTER_VELOCITY, pollen = POLLEN_SHOOTER_VELOCITY.
 *
 * LED: green when either distance sensor sees something, red when neither does.
 */
@TeleOp(name = "BioBuzz Full TeleOp")
public class BioBuzzFullTeleOp extends OpMode {

    MecanumDrive drive = new MecanumDrive();
    Intake intake = new Intake();

    // Starting speeds. Lift servos run at 1, intakes at -1.
    // These are FIELDS (outside loop()), so they keep their value between loops.
    // If they were declared inside loop() they would reset every time and A would never flip them.
    double liftServoSpeed = 1.0;
    double intakeSpeed = -1.0;

    // Target speed for each shooter motor, in encoder ticks per second.
    // Full speed for a goBILDA 6000 RPM motor is about 2800 ticks per second.
    // "final" means it never changes while the OpMode runs. Change these numbers to tune each shooter.
    static final double NECTAR_SHOOTER_VELOCITY = 1960; // 70% of full speed
    static final double POLLEN_SHOOTER_VELOCITY = 1550; // about 55% of full speed (was 1400)

    // Servo position for the middle of the switch servos' travel (0 = one limit, 1 = the other).
    // If "center" isn't quite right on the robot, nudge this number (for example 0.45 or 0.55).
    // Not used right now (RB sends both switches to their limit); kept for easy switching back.
    static final double SWITCH_CENTER = 0.5;

    @Override
    public void init() {
        // drive.init() sets the motor directions and initializes the IMU
        // with the hub's orienta
        // tion (logo UP, USB FORWARD).
        drive.init(hardwareMap);
        intake.init(hardwareMap);
        // Shooters hold a set SPEED using their encoders (the encoder wires must be plugged in).
        intake.useShooterEncoders();

        // Make the direction the robot faces right now count as "forward".
        drive.resetYaw();

        // Put the servos in their "not pressed" positions before the match starts.
        intake.setSwitchPosition(0);
        intake.setSorterPosition(0);

        telemetry.addLine("Initialized. Face the robot away from you before pressing START.");
    }

    @Override
    public void loop() {
        // ---------------- Drive ----------------
        // On the gamepad, pushing a stick UP gives a NEGATIVE y value, so we flip it
        // to make "stick up" mean "drive forward".
        double forward = gamepad1.left_stick_y;
        double strafe =-gamepad1.left_stick_x;
        double rotate =-gamepad1.right_stick_x;
        drive.driveFieldRelative(forward, strafe, rotate);

        // Back button: reset heading if field-relative driving gets turned around.
        if (gamepad1.backWasPressed()) {
            drive.resetYaw();
        }

        // ---------------- Intake direction (A toggles) ----------------
        // aWasPressed() is true for only ONE loop per tap, so holding A flips once, not over and over.
        // Multiplying by -1 flips the direction: 1 becomes -1, -1 becomes 1.
        if (gamepad1.aWasPressed()) {
            liftServoSpeed *= -1;
            intakeSpeed *= -1;
        }
        intake.setNectarServoSpeed(liftServoSpeed);
        intake.setPollenServoSpeed(liftServoSpeed);
        intake.setFrontIntakeMotorSpeed(intakeSpeed);
        intake.setbackIntakeMotorSpeed(intakeSpeed);

        // ---------------- Shooters ----------------
        // Each shooter holds its own target speed the whole time the OpMode is running.
        // The hub adds power by itself when a shot or a low battery slows the wheel down.
        intake.setNectarShooterVelocity(NECTAR_SHOOTER_VELOCITY);
        intake.setPollenShooterVelocity(POLLEN_SHOOTER_VELOCITY);

        // ---------------- Switch servos (right bumper) ----------------
        // Holding RB moves BOTH switch servos all the way to their 0 limit.
        // Letting go sends BOTH back to the 1 limit.
        // (To send the nectar switch to its center instead, put SWITCH_CENTER
        //  in place of 0 on the nectar line.)
        if (gamepad1.right_bumper) {
            intake.setNectarSwitchPosition(0);
            intake.setPollenSwitchPosition(0);
        } else {
            intake.setSwitchPosition(1);
        }

        // ---------------- Sorter servos (B) ----------------

        if (gamepad1.b) {
            intake.setSorterPosition(1);
        } else {
            intake.setSorterPosition(0);
        }

        // ---------------- LED from distance sensors ----------------
        if (intake.isAnythingDetected()) {
            intake.setLedGreen();
        }
        else  {
            intake.setLedRed();
        }


        // ---------------- Telemetry (shows on the Driver Station) ----------------
        telemetry.addData("Heading (deg)", "%.1f", drive.getHeadingDegrees());
        telemetry.addData("Lift servo speed", liftServoSpeed);
        telemetry.addData("Intake speed", intakeSpeed);
        // Compare the real shooter speeds to the target. They should be close.
        telemetry.addData("Nectar shooter target", NECTAR_SHOOTER_VELOCITY);
        telemetry.addData("Nectar shooter actual", "%.0f", intake.getNectarShooterVelocity());
        telemetry.addData("Pollen shooter target", POLLEN_SHOOTER_VELOCITY);
        telemetry.addData("Pollen shooter actual", "%.0f", intake.getPollenShooterVelocity());
        // Troubleshooting: why won't the shooters hold their target speed?
        telemetry.addData("Nectar shooter power", "%.2f", intake.getNectarShooterPower());
        telemetry.addData("Pollen shooter power", "%.2f", intake.getPollenShooterPower());
        telemetry.addData("Nectar shooter mode", intake.getNectarShooterMode());
        telemetry.addData("Pollen shooter mode", intake.getPollenShooterMode());
        telemetry.addData("Nectar shooter PIDF", intake.getNectarShooterPIDF());
        telemetry.addData("Pollen shooter PIDF", intake.getPollenShooterPIDF());
        telemetry.addData("Nectar sensor detects", intake.isNectarDetected());
        telemetry.addData("Pollen sensor detects", intake.isPollenDetected());
        telemetry.addData("Something detected", intake.isAnythingDetected());

        // Raw sensor signals, for troubleshooting.
        // A digital port only reads on/off, so code can't tell analog mode from digital mode.
        // Check the light on the sensor itself: red/green = digital mode, blue = analog mode.
        telemetry.addData("Nectar raw signal", intake.getNectarRawState() ? "HIGH" : "LOW (0V)");
        telemetry.addData("Pollen raw signal", intake.getPollenRawState() ? "HIGH" : "LOW (0V)");
        telemetry.addLine("Sensor mode: check the light ON the sensor - red/green = digital, blue = analog");
    }
}
