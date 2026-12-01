package org.firstinspires.ftc.teamcode;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.onInterrupt;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous  (preselectTeleOp = "DDTeleop")
public class DDFlowerAuton extends OpMode {
    private Follower follower;
    private GrandpaLongneckBot glb;

    private DDAprilTag aprilTag;
    private final PoseFactory p = PoseFactory.degrees();
    private boolean manual_exposure_set= false;
    private final Pose startPose = p.of(60, 132, 90);
    private final Pose startControlPose = p.of(70, 97, 0);
    private final Pose UpPose = p.of(59, 124, 90);
    private final Pose flowerPose = p.of(48, 131.5, 90);
    private final Pose flowerControlPose = p.of(59, 100, 0);
    private final Pose parkControlPose = p.of(50, 97, 0);
    private final Pose parkPose = p.of(7, 113, 90);
    private Path StartToShoot() {
        return line(startPose, UpPose).linear(startPose, UpPose);
    }
    private Path UpToFlower() {
        return curve(UpPose, flowerControlPose, flowerPose).linear(UpPose, flowerPose);
    }

    private Path FlowerToUp() {
        return curve(flowerPose, flowerControlPose, UpPose).linear(flowerPose, UpPose);
    }
    private Path UpToPark() {
        return curve(UpPose, parkControlPose, parkPose).linear(UpPose, parkPose);
    }

    private Path StartToPark(){
        return curve(startPose, startControlPose, parkPose).linear(startPose,parkPose);
    }

    private Path StartToUp(){
        return line(startPose,UpPose).linear(startPose,UpPose);
    }
    Command shoot = sequential(
            instant(() -> {
                glb.intakeOff();}),
            waitMs(500),
            instant(() -> {
                glb.shoot();}),
            waitMs(1000),
            instant(() -> {
                glb.lower();})
    );
    Command waitForHive = waitUntil(() -> aprilTag.hiveIsUp(false));
    private Command autoRoutine() {
        return sequential(
                race(waitForHive, waitMs(20000)),
                conditional(
                        ()-> aprilTag.hiveIsUp(false),
                        sequential(
                                waitMs(1000),
                                shoot,
                                follow(follower, StartToUp()),
                                instant(() -> {glb.arm_down();}),
                                instant(() -> {glb.intakeOn();}),
                                race(follow(follower, UpToFlower()), waitMs(3000)),
                                waitMs(5000),
                                parallel(
                                        race(follow(follower, FlowerToUp()), waitMs(1000)),
                                        instant(() -> {glb.arm_up();})
                                ),
                                conditional(
                                        ()-> aprilTag.hiveIsUp(false),
                                        shoot,
                                        waitMs(0)
                                ),
                                follow(follower, UpToPark())
                        ),
                        follow(follower, StartToPark()))
        );
    }

    @Override
    public void init() {
        glb = new GrandpaLongneckBot();
        glb.init(hardwareMap);
        aprilTag = new DDAprilTag();
        aprilTag.initAprilTag(hardwareMap);
        telemetry.addData("FLOWER HIVE IS UP",aprilTag.hiveIsUp(false));
        glb.arm_up();
        glb.resetCatapultEncoders();
        Scheduler.reset();


        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);
        follower.update();
        telemetry.addLine("Init Complete. Good Luck Drivers!!");
        telemetry.update();
    }

    @Override
    public void init_loop() {
        glb.catapultUpdate();
        if (!manual_exposure_set) {
            manual_exposure_set = aprilTag.setManualExposure(2, 225, telemetry);
        } else {
            aprilTag.detectionAprilTag(telemetry);
            telemetry.addData("FLOWER HIVE IS UP",aprilTag.hiveIsUp(false));
            telemetry.addData("GARDEN HIVE IS UP",aprilTag.hiveIsUp(true));

        }
        telemetry.update();
    }

    @Override
    public void start() {schedule(autoRoutine());}

    @Override
    public void loop() {
        follower.update();
        glb.catapultUpdate();
        Scheduler.execute();

        telemetry.addData("X", follower.pose().x());
        telemetry.addData("Y", follower.pose().y());
        telemetry.addData("Heading", Math.toDegrees(follower.pose().heading()));
        telemetry.addData("Follower Mode", follower.mode());
        telemetry.addLine("V5");
        telemetry.update();
    }

    @Override
    public void stop() {
        OpModeStorage.autonomousEndPose = follower.pose();
    }
}