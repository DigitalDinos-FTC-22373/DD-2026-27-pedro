package org.firstinspires.ftc.teamcode;
import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

@Config
public class GrandpaLongneckBot {

    // CONSTANTS
    public static int CATAPULT_DOWN_POS = -30;
    public static int CATAPULT_SHOOT_POS = 180;

    public static int CATAPULT_HIGH_POWER_SHOOT_POS = 170;

    public static int CATAPULT_LOW_POWER_SHOOT_POS = 190;
    public static int CATAPULT_BLOCK_POS = 250;
    public static int CATAPULT_FLOWER_POS = 240; //220
    public static double DEFAULT_P = 0.7;  // Lowering and blocking
    public static double DEFAULT_F = 300;
    public static double FAST_F = 400; // Shooting
    public static double FAST_P = 1.9;

    public static double HIGH_POWER_P = 1.7;
    public static double HIGH_POWER_F = 350;
    public static double LOW_POWER_P = 2;
    public static double LOW_POWER_F = 500;

    public static double SLOW_F = 550;  // Flower
    public static double SLOW_P = 0.15;
    public static double ARM_UP_POS = 0.96;
    public static double ARM_DOWN_POS = 0.39;
    public static int AUTON_DOWN_POS = -300;
    public static double FLOWER_F = 505;  // Flower 550
    public static double FLOWER_P = 0.12;

    // MEMBERS
    private DcMotor intake;
    private DcMotorEx catapult_left;
    private DcMotorEx catapult_right;
    private Servo flower_arm;


//     private VoltageSensor batteryVoltage;
    private int setPosition;
    private int setPosTolerance;
    private int setFlowerPos;
    private double setPower = 1.0;
    private double set_P;
    private double set_F;
    private boolean blocking;
    private boolean arm_is_up;
    private boolean flower_up;
    private boolean catapult_init = false;

    public void init(HardwareMap hardwareMap) {
        intake = hardwareMap.get(DcMotor.class, "intake");
        intake.setDirection(DcMotor.Direction.REVERSE);
        intake.setPower(0);

        flower_arm = hardwareMap.get(Servo.class, "flower_arm");
        flower_arm.setDirection(Servo.Direction.FORWARD);
        flower_arm.setPosition(0);

        //Vineeth made the change
        catapult_left = hardwareMap.get(DcMotorEx.class, "catapult_left");
        catapult_right = hardwareMap.get(DcMotorEx.class, "catapult_right");

//        batteryVoltage = hardwareMap.get(VoltageSensor.class, "Control Hub");

        catapult_left.setPower(1.0);
        catapult_left.setDirection(DcMotor.Direction.REVERSE);
        catapult_left.setTargetPosition(CATAPULT_DOWN_POS);
        catapult_left.setMode(DcMotor.RunMode.RUN_TO_POSITION);

        catapult_right.setPower(1.0);
        catapult_right.setDirection(DcMotor.Direction.FORWARD); // direrction good
        catapult_right.setTargetPosition(CATAPULT_DOWN_POS);
        catapult_right.setMode(DcMotor.RunMode.RUN_TO_POSITION);



        set_F = DEFAULT_F;
        set_P = DEFAULT_P;
        setPosition = CATAPULT_DOWN_POS;
    }

    public void start(){
        intake.setPower(0.6);
    }

    public void shoot() {
        set_F = FAST_F;
        set_P = FAST_P;
        setPosition = CATAPULT_SHOOT_POS;
        setPosTolerance = 10;
        intake.setPower(0);
        catapult_left.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        catapult_right.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        blocking = false;
    }

    public void highPowershoot(){
        set_F = HIGH_POWER_F;
        set_P = HIGH_POWER_P;
        setPosition = CATAPULT_HIGH_POWER_SHOOT_POS;
        setPosTolerance = 10;
        intake.setPower(0);
        catapult_left.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        catapult_right.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        blocking = false;
    }
    public void lowPowerShoot(){
        set_F = LOW_POWER_F;
        set_P = LOW_POWER_P;
        setPosition = CATAPULT_LOW_POWER_SHOOT_POS;
        setPosTolerance = 10;
        intake.setPower(0);
        catapult_left.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        catapult_right.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        blocking = false;
    }

    public void block() {
        set_F = DEFAULT_F;
        set_P = DEFAULT_P;
        setPosition = CATAPULT_BLOCK_POS;
        setPosTolerance = 5;
        intake.setPower(0);
        blocking = true;
    }

    public void toggleflower() {
        if (!flower_up) {
            set_F = FLOWER_F;
            set_P = FLOWER_P;
            setPosition = CATAPULT_FLOWER_POS;
            setPosTolerance = 2;
            intake.setPower(0);
            blocking = false;
            flower_up = true;
        } else {
            lower();
            flower_up = false;
        }
    }

    public void lower() {
        set_F = DEFAULT_F;
        set_P = DEFAULT_P;
        setPosition = CATAPULT_DOWN_POS;
        setPosTolerance = 2;
        intake.setPower(0.6);
        blocking = false;
    }

    public void arm_up(){
        flower_arm.setPosition(ARM_UP_POS);
        arm_is_up = true;
    }

    public void arm_down(){
        flower_arm.setPosition(ARM_DOWN_POS);
        arm_is_up = false;
    }

    public void toggle_arm(){
        if (arm_is_up){arm_down();}
        else {arm_up();}
    }



    public boolean isBlocking(){
        return blocking;
    }

    public void resetCatapultEncoders(){
        catapult_left.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        catapult_right.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
    }

    public void adjustCatapultpos(int increment){
        setPosition = setPosition + increment;
    }

    public void intakeOn(){
        intake.setPower(0.6);
    }
    public void intakeOut(){
        intake.setPower(-0.6);
    }
    public void intakeOff(){
        intake.setPower(0);
    }

    public void shooterPoweradjust(double inc){
        FAST_P +=inc;
    }
    public void shooterPosAdjust(int inc){
        CATAPULT_SHOOT_POS += inc;
    }
    public double getShooterPow(){
        return FAST_P;
    }

    public int getshootTargetpos(){
        return CATAPULT_SHOOT_POS;
    }

    public void setAutonDownPos(){
            if (catapult_init = false) {
                set_P = FAST_P;
                set_F = FAST_F;
                catapult_init = true;
            }
            else{
                catapult_left.setTargetPosition(AUTON_DOWN_POS);
                catapult_right.setTargetPosition(AUTON_DOWN_POS);

                catapult_left.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                catapult_right.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                catapult_init = false;
            }
    }

    public void catapultUpdate(){
        PIDFCoefficients pidfNew = new PIDFCoefficients(10.5, 0, 0, set_F);
        catapult_left.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfNew);
        catapult_right.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfNew);

        if (flower_up) {
            if (catapult_left.getCurrentPosition() > 0.5 * CATAPULT_FLOWER_POS) {
                if (set_P < 0.15) {
                    set_P = 0.18;
                }
            }
            if (catapult_left.getCurrentPosition() > 0.82 * CATAPULT_FLOWER_POS) {
                if (set_P < 0.25) {
                    set_P = 0.32;
                }
            }
        }

        catapult_left.setPositionPIDFCoefficients(set_P);
        catapult_right.setPositionPIDFCoefficients(set_P);

        catapult_left.setTargetPositionTolerance(setPosTolerance);
        catapult_right.setTargetPositionTolerance(setPosTolerance);

        catapult_left.setTargetPosition(setPosition);
        catapult_right.setTargetPosition(setPosition);

        catapult_left.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        catapult_right.setMode(DcMotor.RunMode.RUN_TO_POSITION);
    }

    public int getCatapultLPos(){
        return catapult_left.getCurrentPosition();
     }
    public int getCatapultRPos(){
        return catapult_right.getCurrentPosition();
    }
//    public double getVoltage(){
//        return batteryVoltage.getVoltage();
//    }

    public void getMotorCurrentTelemetry(Telemetry telemetry) {
        telemetry.addData("catL current", catapult_left.getCurrent(CurrentUnit.MILLIAMPS));
        telemetry.addData("catR current", catapult_right.getCurrent(CurrentUnit.MILLIAMPS));
    }
}

