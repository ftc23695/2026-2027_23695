package org.firstinspires.ftc.teamcode.autos;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.OpModeStorage;
import org.firstinspires.ftc.teamcode.TeleOp.shooter1;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "AutoWithGladius ", group = "Autonomous")
public class AutoWithGladius extends LinearOpMode {
    private DcMotor frontIntake = null;
    private Servo blocker = null;
    private Servo frontBlocker = null;
    int restShooterVeloc = 1000;
    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(59.6357, 131.616, 270);
    private final Pose path1 = poseFactory.of(59.6357000001, 131.6160001, 270);
    private final Pose point2Start = poseFactory.of(60.0288, 131.4142, 270);
    private final Pose point2 = poseFactory.of(60.4968, 33.843, 270);
    private final Pose point3Start = poseFactory.of(60.4968, 33.843, 270);
    private final Pose point3 = poseFactory.of(10.1183, 94.5654, 0);

    private final Pose point3Control1 = poseFactory.of(31.8148, 6.0175, 0);

    shooter1 pid = new shooter1();
    private boolean shooterOn = false;
    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                shoot(1600, 8000),
                follow(follower, path1()),
                follow(follower, path2()),
                follow(follower, path3()),
                stopping()
        );
    }
    public Command shoot(int power, int pause) {
        return sequential(
                instant(() -> shooterOn = true),
                waitMs(pause / 2),
                instant(() -> frontBlocker.setPosition(0.36)),
                waitMs(pause/2),
                instant(() -> frontIntake.setPower(1)),
                waitMs(pause),
                instant(() -> frontIntake.setPower(0)),

                instant(() -> frontBlocker.setPosition(0))
        );
    }
    public Command stopping() {
        return sequential (
                instant(() -> OpModeStorage.autonomousEndPose = follower.pose()),
                instant(() -> shooterOn = false)

                );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        pid.init(hardwareMap);


        frontIntake = hardwareMap.get(DcMotor.class, "intakeForward");
        frontIntake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        frontIntake.setDirection(DcMotor.Direction.FORWARD);
        frontIntake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        blocker = hardwareMap.get(Servo.class, "blocker");
        blocker.setDirection(Servo.Direction.FORWARD);

        frontBlocker = hardwareMap.get(Servo.class, "frontBlocker");
        frontBlocker.setDirection(Servo.Direction.FORWARD);

        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        waitForStart();

        frontBlocker.setPosition(0);
        schedule(autoRoutine());

        while (opModeIsActive()) {
            pid.update(shooterOn);
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {

                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }
    public Path path1() {
        return Paths.line(start, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.line(point2Start, point2).linear(point2Start, point2);
    }

    public Path path3() {
        return Paths.curve(point3Start, point3Control1, point3).linear(point3Start, point3);
    }
}
