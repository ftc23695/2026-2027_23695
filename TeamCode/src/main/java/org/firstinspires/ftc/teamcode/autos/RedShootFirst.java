    package org.firstinspires.ftc.teamcode.autos;

    import static com.pedropathing.api.Paths.*;
    import com.pedropathing.api.Paths;

    import com.pedropathing.api.PoseFactory;
    import com.pedropathing.follower.Follower;
    import com.pedropathing.math.Pose;
    import com.pedropathing.paths.Path;
    import com.pedropathing.ivy.Command;
    import com.pedropathing.ivy.Scheduler;
    import static com.pedropathing.ivy.Scheduler.schedule;
    import static com.pedropathing.ivy.commands.Commands.*;
    import static com.pedropathing.ivy.groups.Groups.sequential;
    import static com.pedropathing.ivy.pedro.PedroCommands.follow;
    import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
    import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
    import com.qualcomm.robotcore.hardware.DcMotor;
    import com.qualcomm.robotcore.hardware.DcMotorEx;
    import com.qualcomm.robotcore.hardware.DcMotorSimple;
    import com.qualcomm.robotcore.hardware.Servo;

    import org.firstinspires.ftc.teamcode.OpModeStorage;
    import org.firstinspires.ftc.teamcode.TeleOp.shooter1;
    import org.firstinspires.ftc.teamcode.pedro.Constants;

    @Autonomous(name = "RedShootFirst", group = "Autonomous")
    public class RedShootFirst extends LinearOpMode {

        private DcMotor frontIntake = null;
        private DcMotor backIntake = null;
        private Servo blocker = null;
        private Servo frontBlocker = null;
        double restShooterVeloc = 1000;
        private Follower follower;

        private final PoseFactory poseFactory = PoseFactory.degrees();

        private final Pose start = poseFactory.of(59.0566, 10.2194, 90);
        private final Pose point1 = poseFactory.of(59.0567, 10.2195, 90);
        private final Pose point2Start = poseFactory.of(59.2634, 9.8149, 90);
        private final Pose point2 = poseFactory.of(30.6649, 10.2854, 180);
        private final Pose point2Control1 = poseFactory.of(38.488, 41.9678, 0);
        private final Pose point3Start = poseFactory.of(30.6649, 10.2854, 180);
        private final Pose point3 = poseFactory.of(11.6373, 10.0967, 180);
        private final Pose point4Start = poseFactory.of(9.6373, 10.0967, 180);
        private final Pose point4 = poseFactory.of(59.086, 9.6005, 90);
        private final Pose point4Control1 = poseFactory.of(32.7101, 37.1542, 0);
        private final Pose point5Start = poseFactory.of(59.086, 9.6005, 90);
        private final Pose point5 = poseFactory.of(13.3474, 92.403, 0);
        private final Pose point5Control1 = poseFactory.of(16.0533, 32.9673, 0);
        shooter1 pid = new shooter1();
        private boolean shooterOn = false;

        // Autonomous routine
        public Command autoRoutine() {
            return sequential(

                    follow(follower, path1()),
                    shoot(1500, 4000),
                    follow(follower, path2()),
                    intake(),
                    waitMs(1000),
                    follow(follower, path3()),
                    follow(follower, path4()),
                    shoot2(),
                    waitMs(4000),
                    follow(follower, path5()),
                    stopping()
            );

        }

        public Command shoot(int power, int pause) {
            return sequential(
                    instant(() -> shooterOn = true),
                    waitMs(pause / 2),
                    instant(() -> frontBlocker.setPosition(0.36)),
                    instant(() -> frontIntake.setPower(1)),
                    waitMs(pause / 2),
                    instant(() -> frontBlocker.setPosition(0)),
                    instant(() -> frontIntake.setPower(0)),
                    waitMs(pause),
                    instant(() -> blocker.setPosition(0)),

                    instant(() -> frontBlocker.setPosition(0))

            );
        }

        public Command intake() {
            return sequential(
                    instant(() -> frontBlocker.setPosition(0)),
                    instant(() -> frontIntake.setPower(1))




            );
        }


            public Command shoot2() {
                return sequential(


                        instant(() -> frontBlocker.setPosition(0.36)),
                        waitMs(4000 / 2),
                        instant(() -> frontIntake.setPower(1)),
                        waitMs(4000 / 2),

                        instant(() -> frontBlocker.setPosition(0)),
                        instant(() -> frontIntake.setPower(0)),
                        instant(() -> shooterOn = false)



                        );

        }

            public Command stopping() {
                return sequential (
                        instant(() -> OpModeStorage.autonomousEndPose = follower.pose())


                );
            }


            @Override
        public void runOpMode() {
            Scheduler.reset();

            Scheduler.reset();


            pid.init(hardwareMap);

            frontIntake = hardwareMap.get(DcMotor.class, "intakeForward");
            frontIntake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            frontIntake.setDirection(DcMotor.Direction.FORWARD);
            frontIntake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

            backIntake = hardwareMap.get(DcMotor.class, "intakeBack");
            backIntake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            backIntake.setDirection(DcMotor.Direction.FORWARD);
            backIntake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

            blocker = hardwareMap.get(Servo.class, "blocker");
            blocker.setDirection(Servo.Direction.FORWARD);

            frontBlocker = hardwareMap.get(Servo.class, "frontBlocker");
            frontBlocker.setDirection(Servo.Direction.FORWARD);
            follower = Constants.create(hardwareMap);
            follower.setPose(start);
            follower.update();

            waitForStart();
            schedule(autoRoutine());

            while (opModeIsActive()) {
                pid.update(shooterOn);
                follower.update();
                Scheduler.execute();

                telemetry.addData("x", follower.pose().x());
                telemetry.addData("y", follower.pose().y());
                telemetry.addData("heading", follower.pose().heading());
                telemetry.addData("velocity", pid.shooter.getVelocity());
                telemetry.addData("power", pid.shooter.getPower());
                if (follower.currentPath() != null) {
                    telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                    telemetry.addData("Path number", follower.pathIndex());
                }

                telemetry.update();
            }
        }

        public Path path1() {
            return Paths.line(start, point1).linear(start, point1);

        }

        public Path path2() {
            return Paths.curve(point2Start, point2Control1, point2).linear(point2Start, point2);
        }

        public Path path3() {
            return Paths.line(point3Start, point3).linear(point3Start, point3).with(
                    Constants.foresightConfig.maxPathSpeed.at(0.25)
            );
        }

        public Path path4() {
            return Paths.curve(point4Start, point4Control1, point4).linear(point4Start, point4);
        }

        public Path path5() {
            return Paths.curve(point5Start, point5Control1, point5).linear(point5Start, point5);
        }
    }

