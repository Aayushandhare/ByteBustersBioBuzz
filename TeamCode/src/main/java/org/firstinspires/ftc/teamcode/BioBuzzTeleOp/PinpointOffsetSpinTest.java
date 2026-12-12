package org.firstinspires.ftc.teamcode.BioBuzzTeleOp;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.Mechanisms.MecanumDrive;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.ArrayList;
import java.util.List;

/*
 * Pinpoint Offset Spin Test
 *
 * Measures the Pinpoint pod offsets (xPodOffset, yPodOffset) by spinning the robot
 * about 180 degrees IN PLACE USING THE MOTORS, several times, and averaging the results.
 * Motors spin the robot much more steadily than hands, so the results repeat better.
 *
 * This OpMode only SHOWS numbers on the Driver Station. It does NOT change Constants.java.
 *
 * HOW IT WORKS (the idea, for judges):
 *   We tell the Pinpoint its pods are at the robot's center (offsets = 0). If they really are
 *   somewhere else, then when the robot spins in place the Pinpoint thinks the robot MOVED.
 *   How far and which way it "moved" depends on where the pods really are, so we can work
 *   the offsets backwards from it. We use the robot's actual turn angle (not assuming exactly
 *   180 degrees), so stopping a little early or late doesn't matter.
 *
 * HOW TO USE:
 *   1. Set X_POD_DIRECTION and Y_POD_DIRECTION below to match your pods.
 *   2. Put the robot on the field with room to spin. Press INIT and DON'T TOUCH IT
 *      (the Pinpoint's gyro sets itself up during INIT).
 *   3. Direction check (still in INIT): push the robot FORWARD, X should go UP.
 *      Push it LEFT, Y should go UP. If not, flip that direction below and re-deploy.
 *      Put the robot back and wait a second before pressing START.
 *   4. Press START. The robot spins ~180 degrees, stops, then spins back, NUMBER_OF_SPINS times.
 *   5. Read the AVERAGE offsets. Press A to do more spins.
 */
@TeleOp(name = "Pinpoint Offset Spin Test", group = "Test")
public class PinpointOffsetSpinTest extends OpMode {

    // ---- Settings you may need to change ----
    // Pod directions. These must be right, or the offsets come out wrong.
    static final GoBildaPinpointDriver.EncoderDirection X_POD_DIRECTION = GoBildaPinpointDriver.EncoderDirection.FORWARD;
    static final GoBildaPinpointDriver.EncoderDirection Y_POD_DIRECTION = GoBildaPinpointDriver.EncoderDirection.FORWARD;
    // Which goBILDA pods the robot has.
    static final GoBildaPinpointDriver.GoBildaOdometryPods POD_TYPE = GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD;
    static final double SPIN_POWER = 0.3;          // slow and steady spins slide less
    static final double SPIN_DEGREES = 175;        // stop the motors here; the robot coasts the last few degrees
    static final double SETTLE_SECONDS = 1.0;      // wait for the robot to stop completely before measuring
    static final int NUMBER_OF_SPINS = 4;          // spins per press (half one way, half back)

    MecanumDrive drive = new MecanumDrive();
    GoBildaPinpointDriver pinpoint;

    // The steps the OpMode goes through, one at a time.
    enum Step { SPINNING, SETTLING, IDLE }
    Step step = Step.IDLE;

    ElapsedTime timer = new ElapsedTime();
    double totalTurnRadians = 0;   // how far the robot has turned during this spin (can go past 180)
    double lastHeading = 0;        // heading from the previous loop, used to add up the turn
    double spinSign = 1;           // +1 = spin one way, -1 = spin back the other way
    int spinsLeft = 0;

    // Results from every spin, so we can show the average.
    List<Double> xOffsets = new ArrayList<>();
    List<Double> yOffsets = new ArrayList<>();

    @Override
    public void init() {
        drive.init(hardwareMap);   // just to spin the wheels (uses the TeleOp motor setup)

        // Use the same Pinpoint name as Pedro's Constants, so the two never disagree.
      //  pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, Constants.localizerConfig.name.get());
        pinpoint.setOffsets(0, 0, DistanceUnit.INCH);   // pretend the pods are at the center (see top)
        pinpoint.setEncoderResolution(POD_TYPE);
        pinpoint.setEncoderDirections(X_POD_DIRECTION, Y_POD_DIRECTION);
        pinpoint.resetPosAndIMU();                      // robot must be still for this
    }

    @Override
    public void init_loop() {
        // Live readings so the team can check the pod directions before starting.
        pinpoint.update();
        telemetry.addLine("Direction check: push FORWARD -> X goes UP, push LEFT -> Y goes UP.");
        telemetry.addLine("Then put the robot back, keep hands off, press START.");
        telemetry.addData("X (in)", "%.2f", pinpoint.getPosX(DistanceUnit.INCH));
        telemetry.addData("Y (in)", "%.2f", pinpoint.getPosY(DistanceUnit.INCH));
        telemetry.addData("Heading (deg)", "%.1f", pinpoint.getHeading(AngleUnit.DEGREES));
    }

    @Override
    public void start() {
        spinsLeft = NUMBER_OF_SPINS;
        startSpin();
    }

    @Override
    public void loop() {
        pinpoint.update();

        // Add up how far we've turned. The Pinpoint heading jumps from +180 to -180,
        // so we add the small change each loop instead of reading the heading directly.
        double heading = pinpoint.getHeading(AngleUnit.RADIANS);
        totalTurnRadians += AngleUnit.normalizeRadians(heading - lastHeading);
        lastHeading = heading;

        if (step == Step.SPINNING) {
            drive.drive(0, 0, spinSign * SPIN_POWER);
            if (Math.abs(totalTurnRadians) >= Math.toRadians(SPIN_DEGREES)) {
                drive.drive(0, 0, 0);      // stop (motors are set to BRAKE)
                timer.reset();
                step = Step.SETTLING;
            }
        } else if (step == Step.SETTLING) {
            drive.drive(0, 0, 0);
            if (timer.seconds() >= SETTLE_SECONDS) {
                recordResult();
                spinsLeft--;
                if (spinsLeft > 0) {
                    spinSign = -spinSign;  // next spin goes back the other way
                    startSpin();
                } else {
                    step = Step.IDLE;
                }
            }
        } else {
            drive.drive(0, 0, 0);
            // A = do another set of spins.
            if (gamepad1.aWasPressed()) {
                spinsLeft = NUMBER_OF_SPINS;
                startSpin();
            }
        }

        showResults();
    }

    @Override
    public void stop() {
        drive.drive(0, 0, 0);
    }

    // Start a new spin: zero the Pinpoint's position and heading, so we measure only this spin.
    void startSpin() {
        pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.RADIANS, 0));
        pinpoint.update();
        lastHeading = pinpoint.getHeading(AngleUnit.RADIANS);
        totalTurnRadians = 0;
        step = Step.SPINNING;
    }

    // Work out the offsets from how far the Pinpoint thinks the robot "moved" while spinning.
    void recordResult() {
        double px = pinpoint.getPosX(DistanceUnit.INCH);
        double py = pinpoint.getPosY(DistanceUnit.INCH);
        double c = Math.cos(totalTurnRadians);
        double s = Math.sin(totalTurnRadians);

        // Math: spinning by angle t about the robot's center moves the tracking point by
        // (R(t) - I) * o, where o is where the tracking point is on the robot. We solve for o.
        // (At exactly 180 degrees this is just o = -movement / 2, same as the Pedro tuner.)
        double det = (c - 1) * (c - 1) + s * s;
        double ox = ((c - 1) * px + s * py) / det;   // how far FORWARD the tracking point is
        double oy = (-s * px + (c - 1) * py) / det;  // how far LEFT the tracking point is

        // Pinpoint naming: xPodOffset = sideways position of the forward pod (left +),
        //                  yPodOffset = forward position of the strafe pod (forward +).
        xOffsets.add(oy);
        yOffsets.add(ox);
    }

    void showResults() {
        telemetry.addData("Step", step == Step.IDLE ? "Done - press A for more spins" : step.toString());
        telemetry.addData("Turned this spin (deg)", "%.1f", Math.toDegrees(totalTurnRadians));
        telemetry.addLine();
        for (int i = 0; i < xOffsets.size(); i++) {
            telemetry.addData("Spin " + (i + 1), "xPodOffset %.2f   yPodOffset %.2f", xOffsets.get(i), yOffsets.get(i));
        }
        if (!xOffsets.isEmpty()) {
            telemetry.addLine();
            telemetry.addData("AVERAGE xPodOffset (in)", "%.2f", average(xOffsets));
            telemetry.addData("AVERAGE yPodOffset (in)", "%.2f", average(yOffsets));
            // Spread = biggest minus smallest. Under about 0.3 inch means the spins agree well.
            telemetry.addData("Spread x / y (in)", "%.2f / %.2f", spread(xOffsets), spread(yOffsets));
        }
    }

    double average(List<Double> values) {
        double sum = 0;
        for (double v : values) sum += v;
        return sum / values.size();
    }

    double spread(List<Double> values) {
        double min = values.get(0), max = values.get(0);
        for (double v : values) {
            min = Math.min(min, v);
            max = Math.max(max, v);
        }
        return max - min;
    }
}
