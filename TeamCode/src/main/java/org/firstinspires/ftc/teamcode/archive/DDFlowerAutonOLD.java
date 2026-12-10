package org.firstinspires.ftc.teamcode.archive;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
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
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.GrandpaLongneckBot;
import org.firstinspires.ftc.teamcode.OpModeStorage;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Disabled
@Autonomous
public class DDFlowerAutonOLD extends OpMode {
    private Follower follower;
    private GrandpaLongneckBot glb;
    private final PoseFactory p = PoseFactory.degrees();

    private final Pose startPose = p.of(59, 136, 90);
    private final Pose upPose = p.of(59, 124, 90);
    private final Pose flowerPose = p.of(48, 131.5, 90);
    private final Pose flowerControlPose = p.of(59, 100, 0);

    private final Pose parkControlPose = p.of(50, 97, 0);
    private final Pose parkPose = p.of(9, 120, 0);
    private Path StartToShoot() {
        return line(startPose, upPose).linear(startPose, upPose);
    }
    private Path ShootToFlower() {
        return curve(upPose, flowerControlPose, flowerPose).linear(upPose, flowerPose);
    }

    private Path FlowerToShoot() {
        return curve(flowerPose, flowerControlPose, upPose).linear(flowerPose, upPose);
    }
    private Path ShootToPark() {
        return curve(upPose, parkControlPose, parkPose).linear(upPose, parkPose);
    }

    Command shoot = sequential(
            instant(() -> {
                glb.intakeOff();}),
            waitMs(500),
            instant(() -> {
                glb.shoot();}),
            waitMs(1000),
            instant(() -> {
                glb.lower();}),
            instant(() -> {
                glb.intakeOff();})

    );


    private Command autoRoutine() {
        return sequential(
                shoot,
                instant(() -> {
                    glb.intakeOn();}),
                instant(() -> {
                    glb.arm_down();}),
                race(follow(follower, ShootToFlower()),
                        waitMs(3000)),
                waitMs(3000),
                instant(() -> {
                    glb.intakeOff();}),
                race(follow(follower, FlowerToShoot()),
                        waitMs(3000)),
                instant(() -> {
                    glb.arm_up();}),
                shoot,
                follow(follower, ShootToPark())
        );
    }

    @Override
    public void init() {
        glb = new GrandpaLongneckBot();
        glb.init(hardwareMap);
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
        telemetry.update();
    }

    @Override
    public void stop() {
        OpModeStorage.autonomousEndPose = follower.pose();
    }
}