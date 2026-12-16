package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous(name = "Active Motor Test", group = "Test")
public class REVStarterBotJavaAuto2026 extends LinearOpMode {

  // ============================================================
// QUICK TEST SETTINGS (ADJUST BEFORE MEETING IF NEEDED)
// ============================================================

  private DcMotor leftDrive;
  private DcMotor rightDrive;
  private DcMotor intakeMotor;
  private DcMotor flywheel;

  private static final boolean RUN_THERMAL_TEST = true;
  private static final double BASIC_TEST_POWER = 0.25;
  private static final double THERMAL_TEST_POWER = 0.30;
  private static final long THERMAL_CYCLE_MS = 3000; // 3s on per step
  private static final long THERMAL_REST_MS = 1000; // 1s rest between steps
  private static final int THERMAL_CYCLES = 5; // 5 cycles (~20s active per motor)

  @Override
  public void runOpMode() {
// ============================================================
// HARDWARE MAPPING:
// Links code variable names to the names configured
// on the REV Control Hub / Driver Station.
// ============================================================
    leftDrive = hardwareMap.get(DcMotor.class, "leftDrive");
    rightDrive = hardwareMap.get(DcMotor.class, "rightDrive");
    flywheel = hardwareMap.get(DcMotor.class, "flywheel");
    intakeMotor = hardwareMap.get(DcMotor.class, "intakeMotor");

// Invert rightDrive so both sides drive forward together when given positive power
// (Confirm actual wheel direction on a stand before driving on the floor)
    rightDrive.setDirection(DcMotor.Direction.REVERSE);

    leftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    rightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

// Enable encoder velocity regulation for the flywheel motor
// (Make sure the flywheel encoder cable is plugged into its matching port)
    flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

    telemetry.addData("Status", "Initialized - press Play for basic hardware check");
    telemetry.addData("Thermal Test Enabled", RUN_THERMAL_TEST);
    telemetry.update();

    waitForStart();
    if (isStopRequested()) {
      return;
    }

    try {
// ============================================================
// 1. INDIVIDUAL DRIVE WHEELS (FORWARD & BACK)
// ============================================================
      runMotorFwdRev("leftDrive", leftDrive, BASIC_TEST_POWER, 800, 400, 800);
      pauseMotors(700, leftDrive, rightDrive, flywheel, intakeMotor);

      runMotorFwdRev("rightDrive", rightDrive, BASIC_TEST_POWER, 800, 400, 800);
      pauseMotors(800, leftDrive, rightDrive, flywheel, intakeMotor);

// ============================================================
// 2. BOTH DRIVE WHEELS TOGETHER (FORWARD & BACK)
// ============================================================
      runBothDriveFwdRev(leftDrive, rightDrive, BASIC_TEST_POWER, 1000, 500, 1000);
      pauseMotors(900, leftDrive, rightDrive, flywheel, intakeMotor);

// ============================================================
// 3. COLLECTION (INTAKE) & FLYWHEEL MOTORS
// ============================================================
      runMotorFwdRev("intakeMotor (Collection)", intakeMotor, BASIC_TEST_POWER, 900, 400, 900);
      pauseMotors(700, leftDrive, rightDrive, flywheel, intakeMotor);

      runMotorFwdRev("flywheel", flywheel, BASIC_TEST_POWER, 1000, 400, 1000);
      pauseMotors(700, leftDrive, rightDrive, flywheel, intakeMotor);

// Run collection + flywheel together to verify combined operation
      runCollectionAndFlywheel(intakeMotor, flywheel, BASIC_TEST_POWER, BASIC_TEST_POWER, 1500);
      pauseMotors(1000, leftDrive, rightDrive, flywheel, intakeMotor);

// ============================================================
// 4. DEDICATED MOTOR WARMTH / ENDURANCE CHECK
// ============================================================
      if (RUN_THERMAL_TEST && opModeIsActive()) {
        runMotorWarmthCheck(
                leftDrive, rightDrive, intakeMotor, flywheel,
                THERMAL_TEST_POWER, THERMAL_CYCLE_MS, THERMAL_REST_MS, THERMAL_CYCLES
        );
      }

      telemetry.addData("Status", "All tests complete! Check motor warmth safely.");
      telemetry.update();

      ElapsedTime holdTimer = new ElapsedTime();
      while (opModeIsActive() && holdTimer.milliseconds() < 4000) {
        idle();
      }
    } finally {
// ============================================================
// SAFETY CLEANUP: Always stop every motor on exit/stop/error
// ============================================================
      stopAll(leftDrive, rightDrive, flywheel, intakeMotor);
    }
  }

  private void runMotorFwdRev(String label, DcMotor motor, double power,
                              long fwdMs, long pauseMs, long revMs) {
    if (!opModeIsActive()) return;

    motor.setPower(power);
    runTimedSingleTelemetry(fwdMs, label + " -> FORWARD", motor);

    motor.setPower(0.0);
    runTimedSingleTelemetry(pauseMs, label + " -> PAUSE", motor);

    motor.setPower(-power);
    runTimedSingleTelemetry(revMs, label + " -> REVERSE", motor);

    motor.setPower(0.0);
  }

  private void runBothDriveFwdRev(DcMotor left, DcMotor right, double power,
                                  long fwdMs, long pauseMs, long revMs) {
    if (!opModeIsActive()) return;

    left.setPower(power);
    right.setPower(power);
    runTimedDualTelemetry(fwdMs, "Both Drive -> FORWARD", left, right);

    left.setPower(0.0);
    right.setPower(0.0);
    runTimedDualTelemetry(pauseMs, "Both Drive -> PAUSE", left, right);

    left.setPower(-power);
    right.setPower(-power);
    runTimedDualTelemetry(revMs, "Both Drive -> REVERSE", left, right);

    left.setPower(0.0);
    right.setPower(0.0);
  }

  private void runCollectionAndFlywheel(DcMotor intake, DcMotor fwy,
                                        double intakePower, double fwyPower, long durationMs) {
    if (!opModeIsActive()) return;

    intake.setPower(intakePower);
    fwy.setPower(fwyPower);

    ElapsedTime timer = new ElapsedTime();
    while (opModeIsActive() && timer.milliseconds() < durationMs) {
      telemetry.addData("Test", "Collection + Flywheel Together");
      telemetry.addData("Intake Ticks", intake.getCurrentPosition());
      telemetry.addData("Flywheel Ticks", fwy.getCurrentPosition());
      telemetry.update();
    }

    intake.setPower(0.0);
    fwy.setPower(0.0);
  }

  /**
   * Runs each motor in short cycles with brief rests so you can observe
   * whether any motor gets unusually warm without overheating hardware.
   */
  private void runMotorWarmthCheck(DcMotor left, DcMotor right, DcMotor intake, DcMotor fwy,
                                   double power, long runMs, long restMs, int cycles) {
    DcMotor[] motors = {left, right, intake, fwy};
    String[] names = {"leftDrive", "rightDrive", "intakeMotor", "flywheel"};

    for (int i = 0; i < motors.length; i++) {
      if (!opModeIsActive()) return;

      for (int cycle = 1; cycle <= cycles; cycle++) {
        if (!opModeIsActive()) return;

        motors[i].setPower(power);
        ElapsedTime runTimer = new ElapsedTime();
        while (opModeIsActive() && runTimer.milliseconds() < runMs) {
          telemetry.addData("Thermal Test", "%s (Cycle %d/%d)", names[i], cycle, cycles);
          telemetry.addData("Ticks", motors[i].getCurrentPosition());
          telemetry.addData("Tip", "Hit Stop anytime if motor feels hot/stalled");
          telemetry.update();
        }

        motors[i].setPower(0.0);
        ElapsedTime restTimer = new ElapsedTime();
        while (opModeIsActive() && restTimer.milliseconds() < restMs) {
          idle();
        }
      }
    }
  }

  private void runTimedSingleTelemetry(long durationMs, String phaseLabel, DcMotor motor) {
    ElapsedTime timer = new ElapsedTime();
    while (opModeIsActive() && timer.milliseconds() < durationMs) {
      telemetry.addData("Phase", phaseLabel);
      telemetry.addData("Encoder Ticks", motor.getCurrentPosition());
      telemetry.update();
    }
  }

  private void runTimedDualTelemetry(long durationMs, String phaseLabel, DcMotor left, DcMotor right) {
    ElapsedTime timer = new ElapsedTime();
    while (opModeIsActive() && timer.milliseconds() < durationMs) {
      telemetry.addData("Phase", phaseLabel);
      telemetry.addData("Left / Right Ticks", "%d / %d",
              left.getCurrentPosition(), right.getCurrentPosition());
      telemetry.update();
    }
  }

  private void pauseMotors(long durationMs, DcMotor... motors) {
    stopAll(motors);
    ElapsedTime timer = new ElapsedTime();
    while (opModeIsActive() && timer.milliseconds() < durationMs) {
      idle();
    }
  }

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