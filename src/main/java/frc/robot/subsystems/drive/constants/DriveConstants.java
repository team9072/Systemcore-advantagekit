/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package frc.robot.subsystems.drive.constants;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.configs.CANcoderConfiguration;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.swerve.SwerveDrivetrainConstants;
import com.ctre.phoenix6.swerve.SwerveModuleConstants;
import edu.wpi.first.units.measure.LinearVelocity;
import edu.wpi.first.units.measure.Mass;
import edu.wpi.first.units.measure.MomentOfInertia;

public abstract class DriveConstants {
  public abstract LinearVelocity getSpeedAt12Volts();

  public abstract CANBus getCanBus();

  public abstract SwerveModuleConstants<
          TalonFXConfiguration, TalonFXConfiguration, CANcoderConfiguration>
      getFrontRight();

  public abstract SwerveModuleConstants<
          TalonFXConfiguration, TalonFXConfiguration, CANcoderConfiguration>
      getFrontLeft();

  public abstract SwerveModuleConstants<
          TalonFXConfiguration, TalonFXConfiguration, CANcoderConfiguration>
      getBackLeft();

  public abstract SwerveModuleConstants<
          TalonFXConfiguration, TalonFXConfiguration, CANcoderConfiguration>
      getBackRight();

      public abstract SwerveDrivetrainConstants getDrivetrain();

  public double getOdometryFrequency() {
    return getCanBus().isNetworkFD() ? 250.0 : 100.0;
  }

  public double getDriveBaseRadius() {
    return Math.max(
        Math.max(
            Math.hypot(getFrontLeft().LocationX, getFrontLeft().LocationY),
            Math.hypot(getFrontRight().LocationX, getFrontRight().LocationY)),
        Math.max(
            Math.hypot(getBackLeft().LocationX, getBackLeft().LocationY),
            Math.hypot(getBackRight().LocationX, getBackRight().LocationY)));
  }

  public abstract Mass getRobotMass();

  public abstract MomentOfInertia getRobotMoi();

  public abstract double getWheelCof();
}
