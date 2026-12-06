package org.firstinspires.ftc.teamcode.Mechanisms;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

//push to repo
public class Intake {
    private DcMotor frontIntake,backIntake;
    // The shooters are DcMotorEx (a "bigger" DcMotor) because only DcMotorEx has
    // setVelocity() and getVelocity(), which use the motor's encoder.
    private DcMotorEx pollenShooter,nectarShooter;
    private CRServo pollenServo, nectarServo;
    private Servo pollenSwitch,nectarSwitch,frontSorter,backSorter;
    private DigitalChannel distanceNectar, distancePollen;
    private Servo ledShooterReady;

    public void init(HardwareMap hwMap)
        {
            //Motors
            frontIntake = hwMap.get(DcMotor.class, "motor_intake_front");
            backIntake = hwMap.get(DcMotor.class, "motor_intake_back");
            pollenShooter = hwMap.get(DcMotorEx.class, "motor_shooter_pollen");
            nectarShooter = hwMap.get(DcMotorEx.class, "motor_shooter_nectar");
            //Shooter directions. Both shooters had their red/black power wires swapped,
            //so the encoder counted the opposite way from the power and velocity control
            //maxed out. We fixed the wires, which flipped the spin, so we flipped both
            //directions here to get the correct (launching) spin back:
            //  pollen: was REVERSE, now FORWARD
            //  nectar: was FORWARD (the default), now REVERSE
            //setDirection() flips the power AND the encoder reading together, so a
            //positive velocity spins the correct way and getVelocity() reads positive.
            pollenShooter.setDirection(DcMotor.Direction.FORWARD);
            nectarShooter.setDirection(DcMotor.Direction.REVERSE);

            //CRServos
            nectarServo = hwMap.get(CRServo.class,"servo_lift_nectar");
            pollenServo = hwMap.get(CRServo.class, "servo_lift_pollen");

            //Servo
            pollenSwitch = hwMap.get(Servo.class, "switch_pollen");
            nectarSwitch = hwMap.get(Servo.class, "switch_nectar");
            frontSorter = hwMap.get(Servo.class, "front_sorter");
            backSorter = hwMap.get(Servo.class, "back_sorter");
            //The front sorter is mounted facing the other way, so REVERSE it.
            //Now setPosition(1) moves it the opposite way from the back sorter
            //(the SDK turns position p into 1 - p for us).
            frontSorter.setDirection(Servo.Direction.REVERSE);

            //LED - goBILDA RGB Indicator Light, configured as a "Servo" on a servo port
            ledShooterReady = hwMap.get(Servo.class, "shooter_ready");

            //Sensors - these are plugged into DIGITAL ports, so they only report
            //on/off ("something there" or "nothing there"), not a distance.
            distanceNectar = hwMap.get(DigitalChannel.class, "distance_nectar");
            distancePollen = hwMap.get(DigitalChannel.class, "distance_pollen");
            //INPUT means we read from the sensor (we don't send it signals).
            distanceNectar.setMode(DigitalChannel.Mode.INPUT);
            distancePollen.setMode(DigitalChannel.Mode.INPUT);

        }


        public void setPollenServoSpeed(double speed)
        {
            pollenServo.setPower(speed);
        }
        public void setNectarServoSpeed(double speed)
        {
            nectarServo.setPower(speed);
        }
        public void setFrontIntakeMotorSpeed(double speed)
        {
            //accepts values from -1.0 to 1.0
            frontIntake.setPower(speed);
        }
        public void setbackIntakeMotorSpeed(double speed)
        {
            //accepts values from -1.0 to 1.0
            backIntake.setPower(speed);
        }
    public void setNectarShooterSpeed(double speed)
    {
        //accepts values from -1.0 to 1.0
        nectarShooter.setPower(speed);
    }
    public void setPollenShooterSpeed(double speed)
    {
        //accepts values from -1.0 to 1.0
        pollenShooter.setPower(speed);
    }

    // ---------------- Shooter velocity control (needs encoder wires) ----------------
    // goBILDA 6000 RPM motor (1:1, no gearbox): the encoder counts 28 "ticks" per turn.
    // Top speed = 28 ticks x 6000 turns per minute / 60 seconds = about 2800 ticks per second.
    public static final double SHOOTER_TICKS_PER_REV = 28;
    public static final double SHOOTER_MAX_TICKS_PER_SEC = 2800;

    // Call this ONCE in init() of an OpMode that wants velocity control.
    // RUN_USING_ENCODER tells the hub to read the encoder and keep adjusting
    // power so the wheel stays at the speed we ask for.
    // Only call it if the encoder wires are plugged in! Without an encoder the hub
    // thinks the wheel is stopped and pushes it to full power.
    public void useShooterEncoders()
    {
        pollenShooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        nectarShooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }

    // Set both shooters to a speed in encoder ticks per second (0 to about 2800).
    public void setShooterVelocity(double ticksPerSecond)
    {
        pollenShooter.setVelocity(ticksPerSecond);
        nectarShooter.setVelocity(ticksPerSecond);
    }

    // Set ONE shooter's speed, so the two shooters can run at different speeds.
    public void setPollenShooterVelocity(double ticksPerSecond)
    {
        pollenShooter.setVelocity(ticksPerSecond);
    }
    public void setNectarShooterVelocity(double ticksPerSecond)
    {
        nectarShooter.setVelocity(ticksPerSecond);
    }

    // Read the actual speed (ticks per second) so we can show it on telemetry.
    public double getPollenShooterVelocity()
    {
        return pollenShooter.getVelocity();
    }
    public double getNectarShooterVelocity()
    {
        return nectarShooter.getVelocity();
    }

    // ---------------- Shooter troubleshooting info ----------------
    // These only READ values, they don't change anything. We show them on telemetry
    // to figure out why a shooter is not holding its target speed.

    // The power the hub is actually sending (0 to 1). In velocity mode the hub picks this
    // by itself. If it says 1.0 while the speed is above the target, the speed control isn't working.
    public double getPollenShooterPower()
    {
        return pollenShooter.getPower();
    }
    public double getNectarShooterPower()
    {
        return nectarShooter.getPower();
    }

    // The run mode the motor is really in. For speed control it should say RUN_USING_ENCODER.
    public String getPollenShooterMode()
    {
        return pollenShooter.getMode().toString();
    }
    public String getNectarShooterMode()
    {
        return nectarShooter.getMode().toString();
    }

    // The P, I, D, F numbers the hub uses to hold the speed. They depend on the
    // motor TYPE picked in the Robot Configuration on the Driver Station.
    public String getPollenShooterPIDF()
    {
        return pollenShooter.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER).toString();
    }
    public String getNectarShooterPIDF()
    {
        return nectarShooter.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER).toString();
    }

    // ---------------- Switch and sorter servos ----------------
    // These are normal (positional) servos, so the value is a position from 0.0 to 1.0,
    // not a speed. Both servos in each pair always move together.
    public void setSwitchPosition(double position)
    {
        pollenSwitch.setPosition(position);
        nectarSwitch.setPosition(position);
    }
    // Move ONE switch servo, so the two switches can go to different positions.
    public void setPollenSwitchPosition(double position)
    {
        pollenSwitch.setPosition(position);
    }
    public void setNectarSwitchPosition(double position)
    {
        nectarSwitch.setPosition(position);
    }
    public void setSorterPosition(double position)
    {
        frontSorter.setPosition(position);
        backSorter.setPosition(position);
    }

    // ---------------- Distance sensors (digital) ----------------
    // We use goBILDA Laser Distance Sensors (1m range) in DIGITAL mode.
    // getState() gives true (high voltage) or false (low voltage).
    // goBILDA says the output is HIGH when an object is closer than the threshold,
    // and LOW (0V) when nothing is there, so DETECTED_WHEN_LOW is false.
    // The threshold (about 25-264 mm) is set with the small knob (potentiometer) on the sensor,
    // NOT in code. Turning the knob all the way clockwise puts it in analog mode, which this code doesn't use.
    public static final boolean DETECTED_WHEN_LOW = false;

    public boolean isNectarDetected()
    {
        return distanceNectar.getState() != DETECTED_WHEN_LOW;
    }
    public boolean isPollenDetected()
    {
        return distancePollen.getState() != DETECTED_WHEN_LOW;
    }
    // Raw signals straight from the digital ports (true = high voltage, false = 0V).
    // Shown on telemetry to help find wiring/config/mode problems.
    public boolean getNectarRawState()
    {
        return distanceNectar.getState();
    }
    public boolean getPollenRawState()
    {
        return distancePollen.getState();
    }
    // True when EITHER sensor sees something.
    public boolean isAnythingDetected()
    {
        return isNectarDetected() || isPollenDetected();
    }

    // ---------------- LED ----------------
    // We use the goBILDA RGB Indicator Light (PWM). It is controlled like a SERVO:
    // the "position" picks the color. Values from goBILDA's chart:
    //   0.0 = off, 0.277 = red, 0.333 = orange, 0.388 = yellow, 0.444 = sage,
    //   0.500 = green, 0.555 = azure, 0.611 = blue, 0.666 = indigo, 0.722 = violet, 1.0 = white
    public static final double LED_RED = 0.277;
    public static final double LED_GREEN = 0.500;

    public void setLedGreen()
    {
        ledShooterReady.setPosition(LED_GREEN);
    }
    public void setLedRed()
    {
        ledShooterReady.setPosition(LED_RED);
    }







}
