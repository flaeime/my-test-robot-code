// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import static edu.wpi.first.units.Units.Meters;
import static edu.wpi.first.units.Units.MetersPerSecond;

import edu.wpi.first.units.measure.Distance;
import edu.wpi.first.wpilibj.AddressableLED;
import edu.wpi.first.wpilibj.AddressableLEDBuffer;
import edu.wpi.first.wpilibj.AddressableLEDBufferView;
import edu.wpi.first.wpilibj.LEDPattern;
import edu.wpi.first.wpilibj.util.Color;
import edu.wpi.first.wpilibj2.command.Command;
//import edu.wpi.first.wpilibj.RobotBase;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
//import frc.robot.Robot;

public class LED extends SubsystemBase {
  /** Creates a new LED. */
  AddressableLED m_led = new AddressableLED(9);
  AddressableLEDBuffer m_ledBuffer = new AddressableLEDBuffer(60);
  AddressableLEDBufferView m_left = m_ledBuffer.createView(0, 59);
  AddressableLEDBufferView m_right = m_ledBuffer.createView(0, 59).reversed();
  final LEDPattern m_rainbow = LEDPattern.rainbow(255, 128);

  final Distance kLedSpacing = Meters.of(1 / 50.0);
  boolean yes = true;

  final LEDPattern m_scrollingRainbow =
    m_rainbow.scrollAtAbsoluteSpeed(MetersPerSecond.of(1), kLedSpacing);

  public LED() {
    m_led.setLength(m_ledBuffer.getLength());

    // Set the data
    m_led.setData(m_ledBuffer);
    m_led.start();
  }

  public void setColor(Color colorSelected) {
    yes = false;
    LEDPattern color = LEDPattern.solid(colorSelected);
    color.applyTo(m_ledBuffer);
    m_led.setData(m_ledBuffer);
  }
  public void yes() {
    yes = true;
  }
  public Command actuallyblink() {
    return runEnd(
      () -> setColor(Color.kRed),
      () -> setColor(Color.kWhite)
    ); 
  }

  public Command blink() {
    System.out.println("check");
    return runEnd(
      () -> actuallyblink(),
      () -> yes()
    ); 
  }

  @Override
  public void periodic() {
    if (yes == true) {
      m_scrollingRainbow.applyTo(m_ledBuffer);
      m_led.setData(m_ledBuffer);
    }
  }
}
