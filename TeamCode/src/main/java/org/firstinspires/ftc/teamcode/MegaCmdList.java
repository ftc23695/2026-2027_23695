package org.firstinspires.ftc.teamcode;

import static com.pedropathing.ivy.commands.Commands.instant;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.gamepad1;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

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
    
    
    public Command initialize(String type) {
        if (Objects.equals(type, "pedroTele")) {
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
            });
        }
        else {
            return instant(() -> {
                telemetry.addLine("initialized failed; did you forget to add a type?");
            });
        }
    }
}
