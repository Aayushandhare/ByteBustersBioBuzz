package org.firstinspires.ftc.teamcode.BioBuzzTeleOp;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Mechanisms.MecanumDrive;
@TeleOp
public class MecanumFieldOrientedOpMode extends OpMode {

    MecanumDrive drive = new MecanumDrive();
    double forward, strafe, rotate;
@Override
    public void init()
    {
        drive.init(hardwareMap);

        // The IMU remembers its old heading between OpMode runs, so reset it:
        // whatever way the robot faces during INIT becomes "forward".
        drive.resetYaw();
    }

    @Override
    public void loop()
    {
        forward = gamepad1.left_stick_y;
        strafe = gamepad1.left_stick_x;
        rotate = gamepad1.right_stick_x;

        drive.driveFieldRelative(forward, strafe, rotate);

        // Back button: make the direction the robot faces right now the new "forward".
        if (gamepad1.backWasPressed()) {
            drive.resetYaw();
        }
        telemetry.addData("Heading (deg)", "%.1f", drive.getHeadingDegrees());

    }
}
