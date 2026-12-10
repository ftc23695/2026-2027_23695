package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.robotcore.external.Telemetry;

@Config
@TeleOp
public class Pid extends OpMode {


    private DcMotorEx shooter = null;
    private DcMotor intakeFront = null;
    private double previous_time = 0;
    private double previous_error = 0;
    public static double NEW_P = 0.001;
    public static double NEW_D = 0.0000003;
    public static double NEW_F = 0.0004;

    double targetVelocity = 1500;
    double error = 0;
    FtcDashboard dashboard = FtcDashboard.getInstance();
    Telemetry dashboardTelemetry = dashboard.getTelemetry();

    @Override
    public void init(){
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        intakeFront = hardwareMap.get(DcMotor.class, "intakeForward");
        shooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        intakeFront.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        shooter.setDirection(DcMotorSimple.Direction.REVERSE);
        intakeFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        //shooter.setVelocityPIDFCoefficients(NEW_P,NEW_I,NEW_D,NEW_F);

    }
    @Override
    public void loop(){
        long currentTime = System.nanoTime();
        error = targetVelocity - shooter.getVelocity();
        double D = NEW_D * (error - previous_error) / (currentTime - previous_time);
        double power = NEW_P * error + NEW_F *  targetVelocity + D;

        dashboardTelemetry.addData("ShooterVelocity",shooter.getVelocity());
        dashboardTelemetry.addData("Error",error);
        dashboardTelemetry.addData("Power",power);


        dashboardTelemetry.update();

        if(power<0){
            shooter.setPower(0);
        }else{
            shooter.setPower(power);
        }


        if(gamepad1.a){
            intakeFront.setPower(1);
        }else {
            intakeFront.setPower(0);
        }

        previous_time = currentTime;
        previous_error = error;
    }
}
