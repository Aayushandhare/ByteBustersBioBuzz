package org.firstinspires.ftc.teamcode.BioBuzzTeleOp;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

//import org.firstinspires.ftc.teamcode.Mechanisms.ByteBustersBee;
import org.firstinspires.ftc.teamcode.Mechanisms.MecanumDrive;
import org.firstinspires.ftc.teamcode.Mechanisms.Intake;

@TeleOp
public class BioBuzzTeleOp extends OpMode
{
    //   ByteBustersBee byteBustersBee = new ByteBustersBee();
    MecanumDrive drive = new MecanumDrive();
    Intake intake = new Intake();
    double forward, strafe, rotate;

    @Override
    public void init()
    {
        //byteBustersBee.init(hardwareMap);
        drive.init(hardwareMap);

        intake.init(hardwareMap);

        // Field-relative driving needs to know which way is "forward".
        // The IMU remembers its old heading between OpMode runs, so we reset it here:
        // whatever way the robot faces during INIT becomes "forward".
        drive.resetYaw();
    }

    public void loop() {
        int a = 1;

        //set intake servo and motor speed
        intake.setNectarServoSpeed( a);
        intake.setPollenServoSpeed(a);
        intake.setbackIntakeMotorSpeed(-1 * a);
        intake.setFrontIntakeMotorSpeed(-1 * a);

        // reverse if a button pressed
        if (gamepad1.a)
        {
            a *= -1;

        }

        telemetry.addData("Gamepad1.leftStick Y:", gamepad1.left_stick_y);
        //set Drive controls
        forward = gamepad1.left_stick_y;
        strafe = - gamepad1.left_stick_x;
        rotate = -gamepad1.right_stick_x;

        telemetry.addData("Gamepad1.leftStick X:", gamepad1.left_stick_x);

        drive.driveFieldRelative(forward, strafe, rotate);

        // Back button: make the direction the robot faces right now the new "forward".
        if (gamepad1.backWasPressed()) {
            drive.resetYaw();
        }
        telemetry.addData("Heading (deg)", "%.1f", drive.getHeadingDegrees());


    }
}




