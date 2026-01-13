package frc.robot.util;

import frc.robot.Constants;
import frc.robot.subsystems.drive.Drive;
import frc.robot.subsystems.drive.GyroIO;
import frc.robot.subsystems.drive.GyroIOPigeon2;
import frc.robot.subsystems.drive.ModuleIO;
import frc.robot.subsystems.drive.ModuleIOSim;
import frc.robot.subsystems.drive.ModuleIOTalonFX;
import frc.robot.subsystems.drive.constants.DriveConstants;

public class CommonConfigs {
  public static Drive getStandardDrive(DriveConstants constants) {
    return switch (Constants.currentMode) {
      case REAL ->
        new Drive(
            constants,
            new GyroIOPigeon2(constants.getDrivetrain(), constants.getOdometryFrequency()),
            new ModuleIOTalonFX(constants.getFrontLeft(), constants.getOdometryFrequency()),
            new ModuleIOTalonFX(constants.getFrontRight(), constants.getOdometryFrequency()),
            new ModuleIOTalonFX(constants.getBackLeft(), constants.getOdometryFrequency()),
            new ModuleIOTalonFX(constants.getBackRight(), constants.getOdometryFrequency()));
      case SIM ->
        new Drive(
            constants,
            new GyroIO() {
            },
            new ModuleIOSim(
                constants.getFrontLeft()),
            new ModuleIOSim(
                constants.getFrontRight()),
            new ModuleIOSim(
                constants.getBackLeft()),
            new ModuleIOSim(
                constants.getBackRight()));

      default ->
        new Drive(
            constants,
            new GyroIO() {
            },
            new ModuleIO() {
            },
            new ModuleIO() {
            },
            new ModuleIO() {
            },
            new ModuleIO() {
            });
    };
  }
}
