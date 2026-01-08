// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.InstantCommand;
//import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

import java.io.Console;

import com.ctre.phoenix6.configs.CANrangeConfiguration;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.DutyCycleOut;
import com.ctre.phoenix6.controls.MotionMagicVoltage;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.FeedbackSensorSourceValue;
import com.ctre.phoenix6.signals.GravityTypeValue;
import com.ctre.phoenix6.signals.InvertedValue;

public class Intake extends SubsystemBase {
  /** Creates a new Intake. */
  private final TalonFX m_rollerMotor = new TalonFX(42, "CANivore");
  private final TalonFX m_pivotMotor = new TalonFX(41, "CANivore");
  
  public Intake() {
    var pivotMotorConfigs = new TalonFXConfiguration();

    var motionMagicConfigs = pivotMotorConfigs.MotionMagic;
    motionMagicConfigs.MotionMagicCruiseVelocity = 0; // Target cruise velocity of 80 rps
    motionMagicConfigs.MotionMagicAcceleration = 0; // Target acceleration of 160 rps/s (0.5 seconds)
    motionMagicConfigs.MotionMagicJerk = 0.0; // Target jerk of 1600 rps/s/s (0.1 seconds)

    var slot0Configs = pivotMotorConfigs.Slot0;
    slot0Configs.kG = 0.0; // 
    slot0Configs.kS = 0.0; // Add 0.25 V output to overcome static friction
    slot0Configs.kV = 0; // A velocity target of 1 rps results in 0.12 V output
    slot0Configs.kA = 0.0; // An acceleration of 1 rps/s requires 0.01 V output
    slot0Configs.kP = 0; // A positio n error of 2.5 rotations results in 12 V output
    slot0Configs.kI = 0.0; // no output for integrated error
    slot0Configs.kD = 0.0; // A velocity error of 1 rps results in 0.1 V output
    slot0Configs.GravityType = GravityTypeValue.Arm_Cosine;

    var intakeCANRangeConfigs = new CANrangeConfiguration();

    intakeCANRangeConfigs.ProximityParams.ProximityThreshold = 0.3;

    pivotMotorConfigs.MotorOutput.Inverted = InvertedValue.Clockwise_Positive;
    pivotMotorConfigs.Feedback.FeedbackSensorSource = FeedbackSensorSourceValue.RotorSensor;
    pivotMotorConfigs.Feedback.SensorToMechanismRatio = 0;
    pivotMotorConfigs.CurrentLimits.SupplyCurrentLimit = 0;
    pivotMotorConfigs.CurrentLimits.StatorCurrentLimit = 0;

    pivotMotorConfigs.CurrentLimits.StatorCurrentLimitEnable = true;
    pivotMotorConfigs.CurrentLimits.StatorCurrentLimit = 0;

    pivotMotorConfigs.CurrentLimits.SupplyCurrentLimitEnable = true;
    pivotMotorConfigs.CurrentLimits.SupplyCurrentLimit = 0;

    m_pivotMotor.getConfigurator().apply(motionMagicConfigs);
  }

  public void setRollerMotorPercentOutput(double outputPercent) {
    m_rollerMotor.setControl(new DutyCycleOut(outputPercent));
  }

  public Command setRollerMotorPercentOutputAndThenTo0Command(double power) {
    
    return runEnd(
      () -> setRollerMotorPercentOutput(power),
      () -> setRollerMotorPercentOutput(0)
    ); 

  }

  double angle1 = 0;
  double angle2 = -0.243;

  public Command setMotorUpAndDownCommand() {
    return runOnce(
      () -> goToAngle(angle1)
    );
  }
int i=0;
  public void goToAngle (double angle) {
    final MotionMagicVoltage m_request = new MotionMagicVoltage(angle);
    SmartDashboard.putNumber("Denug", i++);
    m_pivotMotor.setControl(m_request.withPosition(angle));
  }

  public Command commandoToAngle (double angle) {
    return new InstantCommand(()-> goToAngle(angle), this);

  }

  
  @Override
  public void periodic() {
    // This method will be called once per scheduler run
  }

  public Command printepic() {
    return new InstantCommand(()-> SmartDashboard.putString("hello", "1"), this);
  } 
}
