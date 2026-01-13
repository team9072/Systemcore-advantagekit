package frc.robot.subsystems.drive.constants;

import static edu.wpi.first.units.Units.*;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.configs.*;
import com.ctre.phoenix6.swerve.*;
import edu.wpi.first.units.measure.*;
import frc.robot.generated.systemcorechassis.TunerConstantsSystemcoreChassis;

public class SystemcoreChassisDriveConstants extends DriveConstants {
  @Override
  public CANBus getCanBus() {
    return TunerConstantsSystemcoreChassis.kCANBus;
  }

  @Override
  public LinearVelocity getSpeedAt12Volts() {
    return TunerConstantsSystemcoreChassis.kSpeedAt12Volts;
  }

  @Override
  public SwerveModuleConstants<TalonFXConfiguration, TalonFXConfiguration, CANcoderConfiguration>
      getFrontRight() {
    return TunerConstantsSystemcoreChassis.FrontLeft;
  }

  @Override
  public SwerveModuleConstants<TalonFXConfiguration, TalonFXConfiguration, CANcoderConfiguration>
      getFrontLeft() {
    return TunerConstantsSystemcoreChassis.FrontRight;
  }

  @Override
  public SwerveModuleConstants<TalonFXConfiguration, TalonFXConfiguration, CANcoderConfiguration>
      getBackLeft() {
    return TunerConstantsSystemcoreChassis.BackLeft;
  }

  @Override
  public SwerveModuleConstants<TalonFXConfiguration, TalonFXConfiguration, CANcoderConfiguration>
      getBackRight() {
    return TunerConstantsSystemcoreChassis.BackRight;
  }

  private static final Mass kRobotMass = Kilograms.of(75);
  private static final MomentOfInertia kRobotMoi = KilogramSquareMeters.of(6.883);
  private static final double kWheelCof = 1.2;

  @Override
  public Mass getRobotMass() {
    return kRobotMass;
  }

  @Override
  public MomentOfInertia getRobotMoi() {
    return kRobotMoi;
  }

  @Override
  public double getWheelCof() {
    return kWheelCof;
  }
}
