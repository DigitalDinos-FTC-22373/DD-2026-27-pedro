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
    private boolean manual_exposure_set = false;
    private final PoseFactory p = PoseFactory.degrees();
    private final Pose startPose = p.of(60, 132, 90);
    private final Pose flowerPose = p.of(48, 130.5, 90);
    private final Pose flowerControlPose = p.of(59, 100, 0);
    private final Pose parkControlPose = p.of(60, 97, 0);
    private final Pose parkPose = p.of(11, 118, 90);

    private Path StartToFlower(){
        return curve(startPose, flowerControlPose, flowerPose).linear(startPose, flowerPose);
    }
    private Path FlowerToStart() {
        return curve(flowerPose, flowerControlPose, startPose).linear(flowerPose, startPose);
    }
    private Path StartToPark(){
        return curve(startPose, parkControlPose, parkPose).linear(startPose,parkPose);
    }

    Command shoot = sequential(
            instant(() -> {glb.intakeOff();}),
            waitMs(500),
            instant(() -> {glb.shoot();}),
            waitMs(1000),
            instant(() -> {glb.lower();})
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
                                instant(() -> {glb.arm_down();}),
                                instant(() -> {glb.intakeOn();}),
                                race(follow(follower, StartToFlower()), waitMs(2500)),
                                waitMs(2000),
                                parallel(
                                        race(follow(follower, FlowerToStart()), waitMs(2500)),
                                        instant(() -> {glb.arm_up();}),
                                        sequential(
                                                waitMs(600),
                                                instant(() ->glb.intakeOut()),
                                                waitMs(300),
                                                instant(() -> glb.intakeOff())
                                        )
                                ),
                                waitMs(2000),

                                conditional(
                                        ()-> aprilTag.hiveIsUp(false),
                                        shoot,
                                        waitMs(0)
                                )
                        ),
                        waitMs(0)
                ),
                follow(follower, StartToPark()),
                instant(() -> {glb.intakeOff();})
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
        telemetry.addLine("V6");
        telemetry.update();
    }

    @Override
    public void stop() {
        OpModeStorage.autonomousEndPose = follower.pose();
    }
}