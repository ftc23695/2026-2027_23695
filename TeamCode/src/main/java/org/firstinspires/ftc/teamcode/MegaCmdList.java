package org.firstinspires.ftc.teamcode;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.gamepad1;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.gamepad2;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.Objects;

public class MegaCmdList {
    
    public DcMotor leftFrontDrive = null;
    public DcMotor leftBackDrive = null;
    public DcMotor rightFrontDrive = null;
    public DcMotor rightBackDrive = null;
    public DcMotor intakeForward = null;
    public DcMotor intakeBack = null;
    public DcMotorEx shooter = null;
    public Servo blocker = null;
    public Servo blockerFront = null;

    public Follower follower;
    boolean blue = false;
    int shooterRestVeloc = 0;
    double shooterVelocity = 0;
    boolean isReversed = false;
    double intakeMainSpeed = 0.0;
    double intakeAltSpeed = 0.0;
    boolean dPadDown = (gamepad1.dpad_down | gamepad2.dpad_down);
    boolean leftBumper = (gamepad1.left_bumper | gamepad2.left_bumper);
    boolean rightBumper = (gamepad1.right_bumper | gamepad2.right_bumper);
    double leftFrontPower;
    double rightFrontPower;
    double leftBackPower;
    double rightBackPower;

    
    public Command initialize(String type) {
        if (Objects.equals(type, "Pedro")) {
            return sequential (instant(() -> {
                leftFrontDrive = hardwareMap.get(DcMotor.class, "left_front");
                rightFrontDrive = hardwareMap.get(DcMotor.class, "right_front");
                leftBackDrive = hardwareMap.get(DcMotor.class, "left_back");
                rightBackDrive = hardwareMap.get(DcMotor.class, "right_back");
                intakeForward = hardwareMap.get(DcMotor.class, "intakeForward");
                intakeBack = hardwareMap.get(DcMotor.class, "intakeBack");
                shooter = hardwareMap.get(DcMotorEx.class, "shooter");
                blockerFront = hardwareMap.get(Servo.class, "frontBlocker");
                blocker = hardwareMap.get(Servo.class, "blocker");


                // Dictates whether the given motor runs using an encoder.
                // As a refresher, an encoder is an additional cable that supplies the hub with data on what the motor is doing.
                leftFrontDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                leftBackDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                rightFrontDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                rightBackDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                intakeForward.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                intakeBack.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                shooter.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);


                // Dictates what direction a motor will spin.
                // IF YOU NEED TO SWAP A MOTORS DIRECTION, DO IT HERE, NOT ANYWHERE ELSE!!!!!!
                leftFrontDrive.setDirection(DcMotor.Direction.FORWARD);
                rightFrontDrive.setDirection(DcMotor.Direction.FORWARD);
                leftBackDrive.setDirection(DcMotor.Direction.REVERSE);
                rightBackDrive.setDirection(DcMotor.Direction.FORWARD);
                intakeForward.setDirection(DcMotor.Direction.FORWARD);
                intakeBack.setDirection(DcMotorSimple.Direction.FORWARD);
                shooter.setDirection(DcMotorEx.Direction.FORWARD);
                blockerFront.setDirection(Servo.Direction.FORWARD);
                blocker.setDirection(Servo.Direction.FORWARD);


                // Dictates if a motor will use the "Brake" function to slow down when not given any power. In general, recommended.
                leftFrontDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                rightFrontDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                leftBackDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                rightBackDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                intakeForward.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                intakeBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                shooter.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
                telemetry.addData("status", "Awaiting input...");
                follower = Constants.create(hardwareMap);
                while (!gamepad1.a && !gamepad1.b) {
                    if (gamepad1.a) {
                        follower.setPose(OpModeStorage.autonomousEndPose);
                        follower.update();
                    }
                    if (gamepad1.b) {
                        follower.setPose(OpModeStorage.defaultStart);
                        follower.update();
                    }
                    telemetry.addLine("Press A to use ending pose from auto, B to use default start pose");
                    telemetry.update();
                }
                telemetry.clear();
                telemetry.addData("status", "Awaiting input...");
                while (!gamepad1.dpad_up && !gamepad1.dpad_down) {
                    if (gamepad1.dpad_up) {
                        blue = true;
                    }
                    if (gamepad1.dpad_down) {
                        blue = false;
                    }
                    telemetry.addLine("D-Pad up if on blue, D-Pad Down if on Red");
                    telemetry.update();
                }
                telemetry.clear();



                // Adds telemetry data to inform the driver of the robots status as Initialized.
                telemetry.addData("status", "Initialized");
                telemetry.update();
            }));
        }
        else if (Objects.equals(type, "basic")){
            return instant(() -> {
                leftFrontDrive = hardwareMap.get(DcMotor.class, "left_front");
                rightFrontDrive = hardwareMap.get(DcMotor.class, "right_front");
                leftBackDrive = hardwareMap.get(DcMotor.class, "left_back");
                rightBackDrive = hardwareMap.get(DcMotor.class, "right_back");
                intakeForward = hardwareMap.get(DcMotor.class, "intakeForward");
                intakeBack = hardwareMap.get(DcMotor.class, "intakeBack");
                shooter = hardwareMap.get(DcMotorEx.class, "shooter");
                blockerFront = hardwareMap.get(Servo.class, "frontBlocker");
                blocker = hardwareMap.get(Servo.class, "blocker");


                // Dictates whether the given motor runs using an encoder.
                // As a refresher, an encoder is an additional cable that supplies the hub with data on what the motor is doing.
                leftFrontDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                leftBackDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                rightFrontDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                rightBackDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                intakeForward.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                intakeBack.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                shooter.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);


                // Dictates what direction a motor will spin.
                // IF YOU NEED TO SWAP A MOTORS DIRECTION, DO IT HERE, NOT ANYWHERE ELSE!!!!!!
                leftFrontDrive.setDirection(DcMotor.Direction.FORWARD);
                rightFrontDrive.setDirection(DcMotor.Direction.FORWARD);
                leftBackDrive.setDirection(DcMotor.Direction.REVERSE);
                rightBackDrive.setDirection(DcMotor.Direction.FORWARD);
                intakeForward.setDirection(DcMotor.Direction.FORWARD);
                intakeBack.setDirection(DcMotorSimple.Direction.FORWARD);
                shooter.setDirection(DcMotorEx.Direction.FORWARD);
                blockerFront.setDirection(Servo.Direction.FORWARD);
                blocker.setDirection(Servo.Direction.FORWARD);


                // Dictates if a motor will use the "Brake" function to slow down when not given any power. In general, recommended.
                leftFrontDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                rightFrontDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                leftBackDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                rightBackDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                intakeForward.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                intakeBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                shooter.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
                follower = Constants.create(hardwareMap);
                telemetry.addData("status", "Initialized");
            });
        }
        else if (Objects.equals(type, "drive")){
            return instant(() -> {
                leftFrontDrive = hardwareMap.get(DcMotor.class, "left_front");
                rightFrontDrive = hardwareMap.get(DcMotor.class, "right_front");
                leftBackDrive = hardwareMap.get(DcMotor.class, "left_back");
                rightBackDrive = hardwareMap.get(DcMotor.class, "right_back");



                // Dictates whether the given motor runs using an encoder.
                // As a refresher, an encoder is an additional cable that supplies the hub with data on what the motor is doing.
                leftFrontDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                leftBackDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                rightFrontDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                rightBackDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);



                // Dictates what direction a motor will spin.
                // IF YOU NEED TO SWAP A MOTORS DIRECTION, DO IT HERE, NOT ANYWHERE ELSE!!!!!!
                leftFrontDrive.setDirection(DcMotor.Direction.FORWARD);
                rightFrontDrive.setDirection(DcMotor.Direction.FORWARD);
                leftBackDrive.setDirection(DcMotor.Direction.REVERSE);
                rightBackDrive.setDirection(DcMotor.Direction.FORWARD);



                // Dictates if a motor will use the "Brake" function to slow down when not given any power. In general, recommended.
                leftFrontDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                rightFrontDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                leftBackDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                rightBackDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

                follower = Constants.create(hardwareMap);
                telemetry.addData("status", "Initialized");
            });
        }
        else if (Objects.equals(type, "shoot")){
            return instant(() -> {

                intakeForward = hardwareMap.get(DcMotor.class, "intakeForward");
                intakeBack = hardwareMap.get(DcMotor.class, "intakeBack");
                shooter = hardwareMap.get(DcMotorEx.class, "shooter");
                blockerFront = hardwareMap.get(Servo.class, "frontBlocker");
                blocker = hardwareMap.get(Servo.class, "blocker");


                // Dictates whether the given motor runs using an encoder.
                // As a refresher, an encoder is an additional cable that supplies the hub with data on what the motor is doing.

                intakeForward.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                intakeBack.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                shooter.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);


                // Dictates what direction a motor will spin.
                // IF YOU NEED TO SWAP A MOTORS DIRECTION, DO IT HERE, NOT ANYWHERE ELSE!!!!!!

                intakeForward.setDirection(DcMotor.Direction.FORWARD);
                intakeBack.setDirection(DcMotorSimple.Direction.FORWARD);
                shooter.setDirection(DcMotorEx.Direction.FORWARD);
                blockerFront.setDirection(Servo.Direction.FORWARD);
                blocker.setDirection(Servo.Direction.FORWARD);


                // Dictates if a motor will use the "Brake" function to slow down when not given any power. In general, recommended.

                intakeForward.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                intakeBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                shooter.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
                follower = Constants.create(hardwareMap);
                telemetry.addData("status", "Initialized");
            });
        }
        else {
            return
                instant(() -> telemetry.addLine("initialized failed; did you forget to add a type?"));
        }
    }
    public Command shoot(int power, double pause, double warmup, boolean duel){
        if (duel) {
            return sequential (instant(() -> {
                shooter.setVelocity(power);
                waitMs(warmup);
                blockerFront.setPosition(0.36);
                waitMs(100);
                intakeForward.setPower(0.75);
                waitMs(pause);
                intakeForward.setPower(0);
                blockerFront.setPosition(0);
                blocker.setPosition(0.36);
                waitMs(100);
                intakeBack.setPower(0.75);
                waitMs(pause);
                blocker.setPosition(0);
                shooter.setVelocity(shooterRestVeloc);
                blockerFront.setPosition(0);
            }));
        }
        else {
            return sequential(instant(() -> {
                shooter.setVelocity(power);
                waitMs(warmup);
                blockerFront.setPosition(0.36);
                waitMs(100);
                intakeForward.setPower(0.75);
                waitMs(pause);
                intakeForward.setPower(0);
                blockerFront.setPosition(0);
                shooter.setVelocity(shooterRestVeloc);
            }));
        }
    }
    public Command teleOpOperations() {
        return sequential (instant (() -> {
            if (leftBumper || gamepad2.left_trigger > 0.5 && shooter.getVelocity() > 1500){
                intakeMainSpeed =1;
            }else if(dPadDown){
                intakeMainSpeed =-1;
            } else {
                intakeMainSpeed =0;

            }

            //Back Intake Code
            if (rightBumper || gamepad2.right_trigger > 0.5 && shooter.getVelocity()>1500){
                intakeAltSpeed =1;
            } else if (dPadDown) {
                intakeAltSpeed =-1;
            } else {
                intakeAltSpeed =0;
            }
            //Shooter Code
            if(gamepad2.left_trigger > 0.5){
                shooterVelocity=1600;
                if(shooter.getVelocity()>1390){
                    blockerFront.setPosition(0.36);
                }
            } else if (gamepad2.right_trigger > 0.5) {
                shooterVelocity=1600;
                if(shooter.getVelocity()>1390){
                    blocker.setPosition(0.36);
                }
            } else if (gamepad2.a) {
                shooterVelocity=1600;
            } else {
                shooterVelocity=0;
                blockerFront.setPosition(0);
                blocker.setPosition(0);
            }
        }));
    }
    public Command powerSetting(boolean Pedro) {
        if (Pedro) {
            return sequential (instant(() -> {
                shooter.setVelocity(shooterVelocity);
                if (isReversed) {
                    intakeForward.setPower(intakeAltSpeed);
                    intakeBack.setPower(intakeMainSpeed);
                } else {
                    intakeForward.setPower(intakeMainSpeed);
                    intakeBack.setPower(intakeAltSpeed);
                }
            }));
        }
        else {
            return sequential (instant (() -> {
                leftFrontDrive.setPower(leftFrontPower);
                rightFrontDrive.setPower(rightFrontPower);
                leftBackDrive.setPower(leftBackPower);
                rightBackDrive.setPower(rightBackPower);
                shooter.setVelocity(shooterVelocity);
                if (isReversed) {
                    intakeForward.setPower(intakeAltSpeed);
                    intakeBack.setPower(intakeMainSpeed);
                } else {
                    intakeForward.setPower(intakeMainSpeed);
                    intakeBack.setPower(intakeAltSpeed);
                }
            }));
        }
    }
    public Command drive(boolean Pedro) {
        if (Pedro) {
            return sequential (instant(() -> {
                if (gamepad1.bWasPressed()) {
                    isReversed = !isReversed;
                }
                DrivePowers powers;
                if (isReversed) {
                    powers = ManualDrive.fieldCentric(
                            gamepad1.left_stick_y,
                            -gamepad1.left_stick_x,
                            gamepad1.right_stick_x,
                            follower.pose().heading()

                    );
                } else {
                    powers = ManualDrive.fieldCentric(
                            -gamepad1.left_stick_y,
                            gamepad1.left_stick_x,
                            gamepad1.right_stick_x,
                            follower.pose().heading()
                    );
                }
                follower.manual(powers);
                follower.update();
            }));

        }
        else {
            return sequential (instant (() -> {
                double drive = -gamepad1.left_stick_y;
                double strafe = gamepad1.left_stick_x;
                double turn = gamepad1.right_stick_x;

                if (gamepad1.bWasPressed()){
                    isReversed=!isReversed;
                }
                if (isReversed){
                    drive=-drive;
                    strafe = -strafe;
                }

                // Here, the number given is \/ after this.     The minimum \/       \/ and the maximum are after their respective labels.
                leftFrontPower = Range.clip(drive + turn + strafe, -1, 1);
                rightFrontPower = Range.clip(drive - turn - strafe, -1, 1);
                leftBackPower = Range.clip(drive + turn - strafe, -1, 1);
                rightBackPower = Range.clip(drive - turn + strafe, -1, 1);

            }));
        }
    }
}
