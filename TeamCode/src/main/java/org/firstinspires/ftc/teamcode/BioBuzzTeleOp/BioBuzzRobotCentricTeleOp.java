package org.firstinspires.ftc.teamcode.BioBuzzTeleOp;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Mechanisms.Intake;
import org.firstinspires.ftc.teamcode.Mechanisms.MecanumDrive;

/*
 * Full driver-controlled mode with ROBOT-RELATIVE driving, plus all intake controls.
 * This is a copy of BioBuzzFullTeleOp. The only difference is how the robot drives.
 *
 * Robot-relative means: stick UP always drives the way the robot's FRONT is pointing,
 * no matter which way the robot is turned on the field. The IMU (gyro) is not used for driving,
 * so the robot can't get "confused" about which way is forward.
 * (Field-relative, in BioBuzzFullTeleOp, means stick UP drives away from the driver instead.)
 *
 * Gamepad 1 controls:
 *   Left stick      - drive forward/back and strafe left/right (relative to the robot's front)
 *   Right stick X   - turn
 *   A (tap)         - flip the direction of the intakes and lift servos
 *   Right bumper    - hold: both switch servos go to their 0 limit, release: both back to 1
 *   B               - hold: sorter servos go to 1, release: back to 0
 *   D-pad up/down   - nectar shooter speed up/down by NECTAR_STEP (for tuning; shown on screen)
 *
 * Shooter motors: always held at their target speeds (encoder ticks per second) while running:
 *   nectar = nectarShooterVelocity (starts at NECTAR_SHOOTER_VELOCITY, D-pad changes it),
 *   pollen = POLLEN_SHOOTER_VELOCITY.
 *
 * LED: green when either distance sensor sees something, red when neither does.
 */
@TeleOp(name = "BioBuzz Robot-Centric TeleOp")
public class BioBuzzRobotCentricTeleOp extends OpMode {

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
    static final double NECTAR_SHOOTER_VELOCITY = 1750; // STARTING speed, about 62% of full (was 1800)
    static final double POLLEN_SHOOTER_VELOCITY = 1550; // about 55% of full speed (was 1400)

    // The nectar speed can be changed DURING a run with the D-pad, so we can tune it without rebuilding.
    // It is a normal field (not "final") because it changes. It starts at NECTAR_SHOOTER_VELOCITY.
    // Each D-pad tap adds or subtracts NECTAR_STEP. MAX_SHOOTER_VELOCITY is about full motor speed.
    // NOTE: this goes back to NECTAR_SHOOTER_VELOCITY every time the OpMode starts. When you find a
    // speed you like, copy the number from the screen into NECTAR_SHOOTER_VELOCITY above.
    double nectarShooterVelocity = NECTAR_SHOOTER_VELOCITY;
    static final double NECTAR_STEP = 25;
    static final double MAX_SHOOTER_VELOCITY = 2800;

    // Servo position for the middle of the switch servos' travel (0 = one limit, 1 = the other).
    // If "center" isn't quite right on the robot, nudge this number (for example 0.45 or 0.55).
    // Not used right now (RB sends both switches to their limit); kept for easy switching back.
    static final double SWITCH_CENTER = 0.5;

    @Override
    public void init() {
        // drive.init() sets the motor directions. (It also sets up the IMU,
        // but this OpMode doesn't use the IMU for driving.)
        drive.init(hardwareMap);
        intake.init(hardwareMap);
        // Shooters hold a set SPEED with OUR proportional control (see Intake.java), not the hub's.
        // The hub's control overshot the target after each shot. Encoder wires must be plugged in.
        intake.useShooterProportionalControl();

        // Put the servos in their "not pressed" positions before the match starts.
        intake.setSwitchPosition(0);
        intake.setSorterPosition(0);

        telemetry.addLine("Initialized. Robot-centric: stick UP = drive toward the robot's front.");
    }

    @Override
    public void loop() {
        // ---------------- Drive (robot-relative) ----------------
        // These are the same stick signs as BioBuzzFullTeleOp, which already drives forward
        // correctly when the robot faces away from the driver. Note: left_stick_y is NOT flipped
        // here even though stick UP reads negative; the motor directions in MecanumDrive make up for it.
        double forward = gamepad1.left_stick_y;
        double strafe = -gamepad1.left_stick_x;
        double rotate = -gamepad1.right_stick_x;

        // drive() sends power straight to the wheels without looking at the IMU,
        // so "forward" always means the robot's own front.
        drive.drive(forward, strafe, rotate);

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

        // ---------------- Nectar shooter speed (D-pad up/down) ----------------
        // dpadUpWasPressed() is true for only ONE loop per tap, so each tap changes the speed once.
        if (gamepad1.dpadUpWasPressed()) {
            nectarShooterVelocity += NECTAR_STEP;
        }
        if (gamepad1.dpadDownWasPressed()) {
            nectarShooterVelocity -= NECTAR_STEP;
        }
        // Keep the speed between 0 and full speed, so lots of taps can never ask for an impossible speed.
        nectarShooterVelocity = Math.max(0, Math.min(MAX_SHOOTER_VELOCITY, nectarShooterVelocity));

        // ---------------- Shooters ----------------
        // Each shooter holds its own target speed the whole time the OpMode is running.
        // These must run EVERY loop: each call checks the speed and adjusts the power.
        intake.updateNectarShooter(nectarShooterVelocity);
        intake.updatePollenShooter(POLLEN_SHOOTER_VELOCITY);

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
        telemetry.addData("Lift servo speed", liftServoSpeed);
        telemetry.addData("Intake speed", intakeSpeed);
        // Compare the real shooter speeds to the target. They should be close.
        telemetry.addData("Nectar shooter target (D-pad)", "%.0f", nectarShooterVelocity);
        telemetry.addData("Nectar shooter actual", "%.0f", intake.getNectarShooterVelocity());
        telemetry.addData("Pollen shooter target", POLLEN_SHOOTER_VELOCITY);
        telemetry.addData("Pollen shooter actual", "%.0f", intake.getPollenShooterVelocity());
        // Troubleshooting: why won't the shooters hold their target speed?
        telemetry.addData("Nectar shooter power", "%.2f", intake.getNectarShooterPower());
        telemetry.addData("Pollen shooter power", "%.2f", intake.getPollenShooterPower());
        telemetry.addData("Nectar shooter mode", intake.getNectarShooterMode());
        telemetry.addData("Pollen shooter mode", intake.getPollenShooterMode());
        // Error = target - actual. Positive = too slow, negative = too fast (overshoot).
        telemetry.addData("Nectar shooter error", "%.0f", nectarShooterVelocity - intake.getNectarShooterVelocity());
        telemetry.addData("Pollen shooter error", "%.0f", POLLEN_SHOOTER_VELOCITY - intake.getPollenShooterVelocity());
        telemetry.addData("Shooter kP / kF", "%.5f / %.6f", Intake.SHOOTER_KP, Intake.SHOOTER_KF);
        // Trim = the slow correction that removes the last bit of error (see Intake.java).
        telemetry.addData("Nectar / Pollen trim", "%.3f / %.3f", intake.getNectarTrim(), intake.getPollenTrim());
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
