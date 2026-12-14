package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

@Autonomous(name = "Active Motor Test", group = "Test")
public class REVStarterBotJavaAuto2026 extends LinearOpMode {

  @Override
  public void runOpMode() {
    // ============================================================
    // HARDWARE MAPPING:
    // Links code variable names to the names configured
    // on the REV Control Hub web dashboard.
    // ============================================================
    DcMotor leftDrive = hardwareMap.get(DcMotor.class, "leftDrive");
    DcMotor rightDrive = hardwareMap.get(DcMotor.class, "rightDrive");
    DcMotor flywheel = hardwareMap.get(DcMotor.class, "flywheel");
    DcMotor intakeMotor = hardwareMap.get(DcMotor.class, "intakeMotor");

    // Invert rightDrive so both sides drive forward together when given positive power
    rightDrive.setDirection(DcMotor.Direction.REVERSE);

    // Enable encoder velocity regulation for the flywheel motor
    flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

    telemetry.addData("Status", "Initialized - press Play for full diagnostic sequence");
    telemetry.update();

    waitForStart();
    if (isStopRequested()) {
      return;
    }

    // ============================================================
    // FULL SYSTEM DIAGNOSTIC SEQUENCE
    // ============================================================

    // --- PART 1: INDIVIDUAL DRIVE WHEELS ---
    // 1A. Left Drive Only
    runSingleMotorTest("leftDrive", leftDrive, 0.25, 800, 400, 800);
    sleep(800);

    // 1B. Right Drive Only
    runSingleMotorTest("rightDrive", rightDrive, 0.25, 800, 400, 800);
    sleep(800);

    // --- PART 2: DRIVETRAIN STRAIGHT (BOTH SIDES) ---
    // Drives both sides together: Forward -> Pause -> Reverse
    runDriveStraightTest(leftDrive, rightDrive, 0.25, 1000, 500, 1000);
    sleep(1000);

    // --- PART 3: TURNING (SPIN IN PLACE) ---
    // Spins right (Left FWD, Right REV) then spins left (Left REV, Right FWD)
    runTurnTest(leftDrive, rightDrive, 0.25, 800, 400, 800);
    sleep(1000);

    // --- PART 4: INDIVIDUAL MECHANISMS ---
    // 4A. Flywheel Test
    runSingleMotorTest("flywheel", flywheel, 0.25, 1000, 500, 1000);
    sleep(800);

    // 4B. Intake Motor Test
    runSingleMotorTest("intakeMotor", intakeMotor, 0.25, 1000, 500, 1000);
    sleep(800);

    // --- PART 5: COMBINED MECHANISMS ---
    // Runs flywheel and intake at the same time to check power distribution
    runCombinedMechanismsTest(flywheel, intakeMotor, 0.25, 0.30, 1500);

    // ============================================================
    // CLEANUP:
    // Ensure all motors are completely stopped when the test finishes.
    // ============================================================
    stopAll(leftDrive, rightDrive, flywheel, intakeMotor);
    telemetry.addData("Status", "Diagnostic Sequence Complete!");
    telemetry.update();

    // Hold telemetry visible for 4 seconds before ending the OpMode
    sleep(4000);
  }

  /**
   * Helper: Runs a single motor Forward -> Pause -> Reverse -> Stop
   */
  private void runSingleMotorTest(String name, DcMotor motor, double power,
                                  long forwardMs, long pauseMs, long reverseMs) {
    if (!opModeIsActive()) return;

    // Forwards
    motor.setPower(power);
    runTimedLoop(forwardMs, name + " (FWD)", motor);

    // Pause
    motor.setPower(0.0);
    runTimedLoop(pauseMs, name + " (PAUSE)", motor);

    // Reverse
    motor.setPower(-power);
    runTimedLoop(reverseMs, name + " (REV)", motor);

    // Stop
    motor.setPower(0.0);
  }

  /**
   * Helper: Drives both drivetrain sides together Forward -> Pause -> Reverse
   */
  private void runDriveStraightTest(DcMotor left, DcMotor right, double power,
                                    long forwardMs, long pauseMs, long reverseMs) {
    if (!opModeIsActive()) return;

    // Straight Forward
    left.setPower(power);
    right.setPower(power);
    runTimedLoop(forwardMs, "Drivetrain Straight (FWD)", left);

    // Pause
    left.setPower(0.0);
    right.setPower(0.0);
    runTimedLoop(pauseMs, "Drivetrain (PAUSE)", left);

    // Straight Reverse
    left.setPower(-power);
    right.setPower(-power);
    runTimedLoop(reverseMs, "Drivetrain Straight (REV)", left);

    // Stop
    left.setPower(0.0);
    right.setPower(0.0);
  }

  /**
   * Helper: Tests turning by spinning wheels in opposite directions
   */
  private void runTurnTest(DcMotor left, DcMotor right, double power,
                           long turnRightMs, long pauseMs, long turnLeftMs) {
    if (!opModeIsActive()) return;

    // Spin Right (Left FWD, Right REV)
    left.setPower(power);
    right.setPower(-power);
    runTimedLoop(turnRightMs, "Turn Right (Spin)", left);

    // Pause
    left.setPower(0.0);
    right.setPower(0.0);
    runTimedLoop(pauseMs, "Turn (PAUSE)", left);

    // Spin Left (Left REV, Right FWD)
    left.setPower(-power);
    right.setPower(power);
    runTimedLoop(turnLeftMs, "Turn Left (Spin)", left);

    // Stop
    left.setPower(0.0);
    right.setPower(0.0);
  }

  /**
   * Helper: Runs flywheel and intake simultaneously
   */
  private void runCombinedMechanismsTest(DcMotor fwy, DcMotor intake, double fwyPower, double intakePower, long durationMs) {
    if (!opModeIsActive()) return;

    fwy.setPower(fwyPower);
    intake.setPower(intakePower);

    long startTime = System.currentTimeMillis();
    while (opModeIsActive() && (System.currentTimeMillis() - startTime) < durationMs) {
      telemetry.addData("Combined Test", "Flywheel & Intake Running");
      telemetry.addData("Flywheel ticks", fwy.getCurrentPosition());
      telemetry.addData("Intake ticks", intake.getCurrentPosition());
      telemetry.update();
    }

    fwy.setPower(0.0);
    intake.setPower(0.0);
  }

  /**
   * Helper: Keeps a loop running for a specified duration while updating telemetry
   */
  private void runTimedLoop(long durationMs, String label, DcMotor monitorMotor) {
    long startTime = System.currentTimeMillis();
    while (opModeIsActive() && (System.currentTimeMillis() - startTime) < durationMs) {
      telemetry.addData("Test Phase", label);
      telemetry.addData("Encoder Ticks", monitorMotor.getCurrentPosition());
      telemetry.update();
    }
  }

  /**
   * Helper: Zero-out power across all active motors safely.
   */
  private void stopAll(DcMotor... motors) {
    for (DcMotor motor : motors) {
      if (motor != null) {
        motor.setPower(0.0);
      }
    }
  }
}


/*
- ============================================================================
- ARCHIVED / OLD AUTONOMOUS CODE (KEPT INTACT WITHOUT DELETION)
- ============================================================================

package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous
public class REVStarterBotJavaAuto2026 extends LinearOpMode {

  private DcMotor rightDrive;
  private DcMotor flywheel;
  private Servo pollenServo;
  private DcMotor leftDrive;
  private CRServo crServo;
  private DcMotor intakeMotor;


- This autonomous code will have the robot drive away from the wall then
- launch preloaded pollen. An optional delay is available if your team chooses
- to start on the far side!

@Override
public void runOpMode() {


  int targetVelocity;
  ElapsedTime autoTimer;

  rightDrive = hardwareMap.get(DcMotor.class, "rightDrive");
  flywheel = hardwareMap.get(DcMotor.class, "flywheel");
  pollenServo = hardwareMap.get(Servo.class, "pollenServo");
  leftDrive = hardwareMap.get(DcMotor.class, "leftDrive");
  crServo = hardwareMap.get(CRServo.class, "crServo");
  intakeMotor = hardwareMap.get(DcMotor.class, "intakeMotor");

  // Put initialization blocks here.
  rightDrive.setDirection(DcMotor.Direction.REVERSE);
  flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
  targetVelocity = 1160;
  autoTimer = new ElapsedTime();
  waitForStart();
  if (opModeIsActive()) {
    // Ensures the servo for the pollen poker is in the right position pointing up
    pollenServo.setPosition(1);

    // Enable the sleep call below (Line 51) to add a delay to the program starting
    // The default delay is 10 seconds so be sure to adjust based on your strategy!
    //sleep(10000);

    // Robot drives forward 700 milliseconds to no longer touch the wall
    autoTimer.reset();
    while (autoTimer.milliseconds() <= 700 && opModeIsActive()) {
      leftDrive.setPower(-0.25);
      rightDrive.setPower(-0.25);
    }

    // Turn off drivetrain motors to prevent extra movement
    leftDrive.setPower(0);
    rightDrive.setPower(0);

    // Flywheel begins launch sequence for the preloaded pollen
    autoTimer.reset();

    // The flywheel is set to spin for 15 seconds.
    while (autoTimer.seconds() <= 15 && opModeIsActive()) {
      ((DcMotorEx) flywheel).setVelocity(targetVelocity);

      // The flywheel must be within a specified range of the target velocity for the intake and feeder servo to activate!
      if (((DcMotorEx) flywheel).getVelocity() >= targetVelocity - 50 && ((DcMotorEx) flywheel).getVelocity() <= targetVelocity + 50) {
        crServo.setPower(1);
        intakeMotor.setPower(1);
      } else {

        // If the velocity is not within range, the intake and feeder servo turn off to prevent early feeding
        crServo.setPower(0);
        intakeMotor.setPower(0);
      }
    }
  }
 }
}

- ============================================================================
- END OF ARCHIVED CODE
- ============================================================================
 */