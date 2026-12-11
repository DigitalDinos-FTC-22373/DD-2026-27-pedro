package org.firstinspires.ftc.teamcode;
import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.pedropathing.controllers.PIDController;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.ManualDrive;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import com.seattlesolvers.solverslib.geometry.Pose2d;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp
public class DDTeleop extends OpMode {
    //CONSTANTS
    private static Pose2d NORTH_HIVE_POS = new Pose2d(59,94,0);
    private static Pose2d SOUTH_HIVE_POS = new Pose2d(59,50,0);

    private static Pose2d NORTH_HIVE_POS_OPP = new Pose2d(85,94,0);
    private static Pose2d SOUTH_HIVE_POS_OPP = new Pose2d(85,50,0);
    private Follower follower;
    private GrandpaLongneckBot glb;

//    private DDAprilTag aprilTag;
    double locked_heading;
    private boolean heading_locked;
    private boolean auto_aim;

//    private boolean manual_exposure_set= false;
    private final PIDController headingController = new PIDController(1.0, 0.0, 0.2);

//    private boolean tag_bearing_receieved = false;

//    private double aprilTagBearing = 555;

    private double targetHeading = 1000;
//    private String batteryLevel;

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        glb = new GrandpaLongneckBot();
        glb.init(hardwareMap);

        glb.arm_up();

//        aprilTag = new DDAprilTag();
//        aprilTag.initAprilTag(hardwareMap);
    }

    @Override
    public void init_loop() {
        glb.catapultUpdate();
//        if (!manual_exposure_set) {
//            manual_exposure_set = aprilTag.setManualExposure(2, 225, telemetry);
//        } else {
//            aprilTag.detectionAprilTag(telemetry);
//            telemetry.addData("FLOWER HIVE IS UP",aprilTag.hiveIsUp(false));
//            telemetry.addData("GARDEN HIVE IS UP",aprilTag.hiveIsUp(true));
//            aprilTag.stopStreaming();
//        }
        telemetry.addLine("v12");
        telemetry.update();
    }



    @Override
    public void start(){
        glb.start();
        follower.setPose(OpModeStorage.autonomousEndPose);
        follower.update();
    }


    @Override
    public void loop() {

        targetHeading = 0;
        Pose2d targetHivePos;
        if (follower.pose().y() < 72) {
            targetHivePos = SOUTH_HIVE_POS;
        } else {
            targetHivePos = NORTH_HIVE_POS;
        }
//        if (!tag_bearing_receieved) {
            targetHeading = Math.atan2(targetHivePos.getY() - follower.pose().y(),
                    targetHivePos.getX() - follower.pose().x()) + Math.PI;
//        }

        if (glb.isBlocking()) {
            if (follower.pose().y() < 72) {
                targetHivePos = SOUTH_HIVE_POS_OPP;
            } else {
                targetHivePos = NORTH_HIVE_POS_OPP;
            }
            targetHeading = Math.atan2(targetHivePos.getY() - follower.pose().y(),
                    targetHivePos.getX() - follower.pose().x());
        }

//        if (!tag_bearing_receieved) {
//            aprilTagBearing = aprilTag.nearestTagBearing();
//            if (aprilTagBearing < 90) {
//                //            targetHeading = follower.pose().heading() + aprilTagBearing;
//                aprilTag.stopStreaming();
//                tag_bearing_receieved = true;
//            }
//        }

        if (Math.hypot(gamepad1.right_stick_x, gamepad1.right_stick_y) > 0.4) {
            targetHeading = Math.atan2(-gamepad1.right_stick_x, -gamepad1.right_stick_y);
        }

        if (heading_locked){
            targetHeading = locked_heading;
        }

        DrivePowers powers = new DrivePowers(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x);

        if (auto_aim) {
            powers = ManualDrive.headingLock(follower, headingController, powers, targetHeading);
        }
        powers = ManualDrive.fieldCentric(
                powers,
                follower.pose().heading()
        );

        follower.manual(powers);
        follower.update();

//        if (gamepad2.right_stick_y > 0.5){glb.shooterPoweradjust(-0.01);}
//        if (gamepad2.right_stick_y < -0.5 ){glb.shooterPoweradjust(0.01);}
//
//        if (gamepad2.left_stick_y > 0.5){glb.shooterPosAdjust(-1);}
//        if (gamepad2.left_stick_y < -0.5 ){glb.shooterPosAdjust(1);}

        if (gamepad1.rightTriggerWasPressed()){
//            double voltage = glb.getVoltage();
//            if (voltage <= 13.00 && voltage > 11.00) {
//                glb.shoot();
//                batteryLevel = "normal";
//            }
//            if (voltage <= 11.00 ){
//                glb.highPowershoot();
//                batteryLevel = "low";
//            }
//            if (voltage > 13.00){
//                glb.lowPowerShoot();
//                batteryLevel = "high";
//            }
            glb.shoot();
        }
        if (gamepad1.rightTriggerWasReleased()) {glb.lower();}
        if (gamepad1.bWasPressed()) {glb.block();}
        if (gamepad1.bWasReleased()) {glb.lower();}

        if (gamepad1.left_trigger > 0.5) {
            auto_aim = true;
//            aprilTag.startStreaming();
//            tag_bearing_receieved = false;
        }
        else {
            auto_aim = false;
//            aprilTag.stopStreaming();
        }

        if (gamepad1.xWasPressed()){glb.toggleflower();}

        if (gamepad1.dpadDownWasPressed() || gamepad2.dpadDownWasPressed()) {
            glb.intakeOn();}
        if (gamepad1.dpadUpWasPressed() || gamepad2.dpadUpWasPressed()) {
            glb.intakeOut();}
        if (gamepad1.dpadRightWasPressed() || gamepad2.dpadRightWasPressed()) {
            glb.intakeOff();}
        if (gamepad1.dpadLeftWasPressed() || gamepad2.dpadLeftWasPressed()) {
            glb.intakeOff();}

        if (gamepad1.right_bumper || gamepad2.right_bumper){
            glb.adjustCatapultpos(2);}
        if (gamepad1.left_bumper || gamepad2.left_bumper){
            glb.adjustCatapultpos(-2);}

        if(gamepad1.backWasPressed() || gamepad2.backWasPressed()){follower.setHeading(0);}

        if (gamepad1.yWasPressed() || gamepad2.yWasPressed()){glb.toggle_arm();}

        if (gamepad1.startWasPressed() || gamepad2.startWasPressed()){glb.resetCatapultEncoders();}

        // resets the robot's x and y position when against wall
        if (gamepad2.xWasPressed()){
            follower.setPose(new Pose(follower.pose().x(),135, follower.pose().heading()));}
        if (gamepad2.aWasPressed()){
            follower.setPose(new Pose(9,follower.pose().y(), follower.pose().heading()));}
        if (gamepad2.bWasPressed()){
            follower.setPose(new Pose(follower.pose().x(),9, follower.pose().heading()));}

        glb.catapultUpdate();

//        FtcDashboard dashboard = FtcDashboard.getInstance();
//        Telemetry dashboardTelemetry = dashboard.getTelemetry();
//
//        dashboardTelemetry.addData("catapult position", glb.getCatapultLPos());
//        glb.getMotorCurrentTelemetry(dashboardTelemetry);
//        dashboardTelemetry.update();
//
//        telemetry.addData("catapult Left Position", glb.getCatapultLPos());
//        telemetry.addData("catapult Right Position", glb.getCatapultRPos());
        telemetry.addData("Follower X", follower.pose().x());
        telemetry.addData("Follower Y", follower.pose().y());
        telemetry.addData("Heading", follower.pose().heading());
//        telemetry.addData("Heading locked", heading_locked);
        telemetry.addData("shooter Power", glb.getShooterPow());
        telemetry.addData("shooter target position",glb.getshootTargetpos());
//        telemetry.addData("april tag bearing", aprilTagBearing);
        telemetry.addData("target heading", targetHeading);
//        telemetry.addData("battery level", batteryLevel);
        telemetry.update();
    }
}
