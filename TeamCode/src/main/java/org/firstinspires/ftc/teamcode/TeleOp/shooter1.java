package org.firstinspires.ftc.teamcode.TeleOp;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class shooter1 {
    public DcMotorEx shooter = null;
    private double previous_time = 0;
    private double previous_error = 0;
    public static double NEW_P = 0.001;
    public static double NEW_D = 0.0000003;
    public static double NEW_F = 0.0004;

    double targetVelocity = 1500;
    double error = 0;

    public void init(HardwareMap hardwareMap){
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        shooter.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
        shooter.setDirection(DcMotorEx.Direction.REVERSE);



    }
    public void update(boolean run){
        long currentTime = System.nanoTime();
        error = targetVelocity - shooter.getVelocity();
        double D = NEW_D * (error - previous_error) / (currentTime - previous_time);
        double power = NEW_P * error + NEW_F *  targetVelocity + D;


        if(run){
            shooter.setPower(power);
        }

        if(power<0) {
            shooter.setPower(0);
        }
        previous_time = currentTime;
        previous_error = error;
    }

}