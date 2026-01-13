package frc.robot.robots;

import frc.robot.Constants;
import frc.robot.Robot.Subsystems;
import frc.robot.generated.systemcorechassis.TunerConstantsSystemcoreChassis;
import frc.robot.subsystems.drive.Drive;
import frc.robot.subsystems.drive.GyroIO;
import frc.robot.subsystems.drive.GyroIOPigeon2;
import frc.robot.subsystems.drive.ModuleIO;
import frc.robot.subsystems.drive.ModuleIOSim;
import frc.robot.subsystems.drive.ModuleIOTalonFX;
import frc.robot.subsystems.drive.constants.DriveConstants;
import frc.robot.subsystems.drive.constants.SystemcoreChassisDriveConstants;
import frc.robot.subsystems.vision.Vision;
import frc.robot.subsystems.vision.VisionConstants;
import frc.robot.subsystems.vision.VisionIOLimelight;
import frc.robot.subsystems.vision.VisionIOPhotonVisionSim;
import frc.robot.subsystems.vision.VisionIOReplay;

public class SystemcoreChassisConfig extends RobotConfig<Subsystems> {
  @Override
  public Subsystems getSubsystems() {
    DriveConstants driveConstants = new SystemcoreChassisDriveConstants();

    Drive drive;
    Vision vision;
    switch (Constants.currentMode) {
      case REAL:
        // Real robot, instantiate hardware IO implementations
        drive =
            new Drive(
                driveConstants,
                new GyroIOPigeon2(driveConstants.getOdometryFrequency()),
                new ModuleIOTalonFX(
                    TunerConstantsSystemcoreChassis.FrontLeft,
                    driveConstants.getOdometryFrequency()),
                new ModuleIOTalonFX(driveConstants.getFrontLeft()),
                new ModuleIOTalonFX(TunerConstantsSystemcoreChassis.BackLeft),
                new ModuleIOTalonFX(TunerConstantsSystemcoreChassis.BackRight));

        vision =
            new Vision(
                drive::addVisionMeasurement,
                new VisionIOLimelight(VisionConstants.limelightA, drive::getRotation),
                new VisionIOLimelight(VisionConstants.limelightB, drive::getRotation));
        break;

      case SIM:
        // Sim robot, instantiate physics sim IO implementations
        drive =
            new Drive(
                new GyroIO() {},
                new ModuleIOSim(TunerConstantsSystemcoreChassis.FrontLeft),
                new ModuleIOSim(TunerConstantsSystemcoreChassis.FrontRight),
                new ModuleIOSim(TunerConstantsSystemcoreChassis.BackLeft),
                new ModuleIOSim(TunerConstantsSystemcoreChassis.BackRight));

        vision =
            new Vision(
                drive::addVisionMeasurement,
                new VisionIOPhotonVisionSim(VisionConstants.limelightA, drive::getPose),
                new VisionIOPhotonVisionSim(VisionConstants.limelightB, drive::getPose));
        break;

      default:
        // Replayed robot, disable IO implementations
        drive =
            new Drive(
                new GyroIO() {},
                new ModuleIO() {},
                new ModuleIO() {},
                new ModuleIO() {},
                new ModuleIO() {});

        vision =
            new Vision(
                drive::addVisionMeasurement,
                new VisionIOReplay(VisionConstants.limelightA),
                new VisionIOReplay(VisionConstants.limelightB));
        break;
    }
  }
}
