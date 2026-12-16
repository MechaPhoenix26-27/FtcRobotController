package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "REV Starter Bot TeleOp", group = "TeleOp")
public class REVStarterBotJava2026 extends LinearOpMode {

  // Active hardware declarations (servos removed for now)
  private DcMotor intakeMotor;
  private DcMotor flywheel;
  private DcMotor rightDrive;
  private DcMotor leftDrive;

  private int targetVelocity;

  @Override
  public void runOpMode() {
    // ============================================================
    // HARDWARE MAPPING: Link variables to Control Hub configuration
    // ============================================================
    intakeMotor = hardwareMap.get(DcMotor.class, "intakeMotor");
    flywheel = hardwareMap.get(DcMotor.class, "flywheel");
    rightDrive = hardwareMap.get(DcMotor.class, "rightDrive");
    leftDrive = hardwareMap.get(DcMotor.class, "leftDrive");

    // Motor directions and running modes
    rightDrive.setDirection(DcMotor.Direction.REVERSE);
    flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    targetVelocity = 1160;

    telemetry.addData("Status", "Initialized - Waiting for Start");
    telemetry.update();

    waitForStart();

    if (opModeIsActive()) {
      // Main driver control loop
      while (opModeIsActive()) {
        intakeControls();
        arcadeDrive();
        flywheelControls();

        // Live telemetry feedback for the driver station
        telemetry.addData("Flywheel Velocity", ((DcMotorEx) flywheel).getVelocity());
        telemetry.addData("Target Velocity", targetVelocity);
        telemetry.update();
      }
    }
  }

  // ============================================================
  // SUBSYSTEM CONTROL METHODS
  // ============================================================

  /**
   * Intake Controls: Right bumper runs intake in, right trigger runs it out.
   */
  private void intakeControls() {
    if (gamepad1.right_bumper) {
      intakeMotor.setPower(1.0);
    } else if (gamepad1.right_trigger > 0.2) {
      intakeMotor.setPower(-1.0);
    } else {
      intakeMotor.setPower(0.0);
    }
  }

  /**
   * Arcade Drive Controls: Left stick Y drives forward/back, Left stick X turns.
   */
  private void arcadeDrive() {
    float x = gamepad1.left_stick_x;
    float y = -gamepad1.left_stick_y; // Inverted so pushing up goes forward

    leftDrive.setPower(y + x);
    rightDrive.setPower(y - x);
  }

  /**
   * Flywheel Controls: Manual velocity control or reverse.
   */
  private void flywheelControls() {
    if (gamepad1.triangle) {
      // Manual velocity control for flywheel
      ((DcMotorEx) flywheel).setVelocity(targetVelocity);
    } else if (gamepad1.square) {
      // Reverse flywheel manually
      flywheel.setPower(-0.55);
    } else {
      // Stop flywheel when no control buttons are pressed
      flywheel.setPower(0.0);
    }
  }
}


/*
 ============================================================================
 ARCHIVED / OLD TELEOP CODE (PREVIOUS VERSION)
 ============================================================================

package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp
public class REVStarterBotJava2026 extends LinearOpMode {

  private DcMotor intakeMotor;
  private DcMotor flywheel;
  private CRServo crServo;
  private DcMotor rightDrive;
  private Servo pollenServo;
  private DcMotor leftDrive;

  int targetVelocity;

  @Override
  public void runOpMode() {
    intakeMotor = hardwareMap.get(DcMotor.class, "intakeMotor");
    flywheel = hardwareMap.get(DcMotor.class, "flywheel");
    crServo = hardwareMap.get(CRServo.class, "crServo");
    rightDrive = hardwareMap.get(DcMotor.class, "rightDrive");
    pollenServo = hardwareMap.get(Servo.class, "pollenServo");
    leftDrive = hardwareMap.get(DcMotor.class, "leftDrive");

    rightDrive.setDirection(DcMotor.Direction.REVERSE);
    flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    targetVelocity = 1160;
    waitForStart();
    if (opModeIsActive()) {
      pollenServo.setPosition(1);
      while (opModeIsActive()) {
        intakeControls();
        pollenPoker();
        arcadeDrive();
        flywheelControls();
        telemetry.addData("Flywheel Velocity", ((DcMotorEx) flywheel).getVelocity());
        telemetry.update();
      }
    }
  }

  private void intakeControls() {
    if (gamepad1.right_bumper) {
      intakeMotor.setPower(1);
    } else if (gamepad1.right_trigger_pressed) {
      intakeMotor.setPower(-1);
    } else {
      intakeMotor.setPower(0);
    }
  }

  private void pollenPoker() {
    if (gamepad1.crossWasPressed()) {
      pollenServo.setPosition(0);
    } else if (gamepad1.circleWasPressed()) {
      pollenServo.setPosition(1);
    }
  }

  private void arcadeDrive() {
    float x;
    float y;

    x = gamepad1.left_stick_x;
    y = -gamepad1.left_stick_y;
    leftDrive.setPower(y + x);
    rightDrive.setPower(y - x);
  }

  private void flywheelControls() {
    if (gamepad1.triangle) {
      ((DcMotorEx) flywheel).setVelocity(targetVelocity);
    } else if (gamepad1.square) {
      flywheel.setPower(-0.55);
    } else if (gamepad1.left_bumper) {
      ((DcMotorEx) flywheel).setVelocity(targetVelocity);
      if (((DcMotorEx) flywheel).getVelocity() >= targetVelocity - 20 && ((DcMotorEx) flywheel).getVelocity() <= targetVelocity + 20) {
        crServo.setPower(1);
      }
    } else if (gamepad1.dpad_up) {
      crServo.setPower(1);
    } else if (gamepad1.dpad_down) {
      crServo.setPower(-1);
    } else {
      flywheel.setPower(0);
      crServo.setPower(0);
    }
  }
}

 ============================================================================
 END OF ARCHIVED CODE
 ============================================================================
 */