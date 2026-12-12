package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.CoaxialPodConfig;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;


public class Constants {

    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("motor_fl");
        c.frontRightName.set("motor_fr");
        c.backLeftName.set("motor_bl");
        c.backRightName.set("motor_br");
        c.frontLeftDirection.set(DcMotorSimple.Direction.FORWARD);
        c.frontRightDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backLeftDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backRightDirection.set(DcMotorSimple.Direction.REVERSE);
    });
public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
    c.name.set("Pinpoint");
    c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
    c.xPodOffset.set(-4.226640415942575);
    c.yPodOffset.set(-4.309001381941668);
    c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
    c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
    c.globalDistanceUnit.set(DistanceUnit.INCH);
    c.offsetUnits.set(DistanceUnit.INCH);
});


  //  public static ForesightConfig foresightConfig = new ForesightConfig(
  //          c -> {
//                Controller primaryTranslationalForward = Controller.proportional(0.3);
//                Controller secondaryTranslationalForward = Controller.proportional(0.1);
//                Controller primaryTranslationalLateral = Controller.proportional(0.3);
//                Controller secondaryTranslationalLateral = Controller.proportional(0.1);
//                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
//                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));
//                c.coast.set(Controller.proportionalFeedforward(0.010978350889324107));
//                c.brake.set(Controller.proportionalFeedforward(0.008731598255925491));
//                c.headingFeedback.set(Controller.proportional(5.258721785960744));
//                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.05642143125655298, 0.0063829525363003695));
//                c.linearBrakeCoefficients.set(Matrix.diag(0.10605894992901523, 0.08719146175596092));
//                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0014663966976606565, 0.0013837064502458813));
//                c.maxAchievableForwardVelocity.set(72.72923108818539);
//                c.maxAchievableStrafeVelocity.set(52.34323936525474);
//                c.naturalForwardDeceleration.set(85.01144677379789);
//                c.naturalStrafeDeceleration.set(104.49787535782846);
   //         }
 //   );

//    public static Follower create(HardwareMap h) {
//        return new Follower(
//                new PinpointLocalizer(h, localizerConfig),
//                new Mecanum(h, drivetrainConfig),
//                new Foresight(foresightConfig)
//        );
//    }

   /* public static SwerveConfig driveConfig = new SwerveConfig(
            c -> {
                c.zeroPowerBehavior.set(SwerveConfig.ZeroPowerBehavior.IGNORE_ANGLE_CHANGES);
                c.manualBrakeMode.set(true);
                c.voltageCompensation.set(false);
            }
    ); */

//    public static CoaxialPodConfig rightBack = new CoaxialPodConfig(
//            c -> {
//                c.name.set("rightBack");
//                c.motorName.set("rb");
//                c.servoName.set("rbTurn");
//                c.servoEncoderName.set("rbTurnEncoder");
//                c.turnController.set(Controller.pid(0.3, 0, 0.005)
//                        .plus(Controller.proportionalFeedforward(0)));
//                c.driveDirection.set(DcMotorSimple.Direction.FORWARD);
//                c.servoDirection.set(DcMotorSimple.Direction.FORWARD);
//            }
//    );

//    public static CoaxialPodConfig leftFront = new CoaxialPodConfig(
//            c -> {
//                c.name.set("leftFront");
//                c.motorName.set("lf");
//                c.servoName.set("lfTurn");
//                c.servoEncoderName.set("lfTurnEncoder");
//                c.turnController.set(Controller.pid(0.3, 0, 0.005)
//                        .plus(Controller.proportionalFeedforward(0)));
//                c.driveDirection.set(DcMotorSimple.Direction.FORWARD);
//                c.servoDirection.set(DcMotorSimple.Direction.FORWARD);
//            }
//    );
//
//    public static CoaxialPodConfig rightFront = new CoaxialPodConfig(
//            c -> {
//                c.name.set("rightFront");
//                c.motorName.set("rf");
//                c.servoName.set("rfTurn");
//                c.servoEncoderName.set("rfTurnEncoder");
//                c.turnController.set(Controller.pid(0.3, 0, 0.005)
//                        .plus(Controller.proportionalFeedforward(0)));
//                c.driveDirection.set(DcMotorSimple.Direction.FORWARD);
//                c.servoDirection.set(DcMotorSimple.Direction.FORWARD);
//            }
//    );
//
//    public static CoaxialPodConfig leftBack = new CoaxialPodConfig(
//            c -> {
//                c.name.set("leftBack");
//                c.motorName.set("lb");
//                c.servoName.set("lbTurn");
//                c.servoEncoderName.set("lbTurnEncoder");
//                c.turnController.set(Controller.pid(0.3, 0, 0.0086)
//                        .plus(Controller.proportionalFeedforward(0)));
//                c.driveDirection.set(DcMotorSimple.Direction.FORWARD);
//                c.servoDirection.set(DcMotorSimple.Direction.FORWARD);
//            }
//    );

}