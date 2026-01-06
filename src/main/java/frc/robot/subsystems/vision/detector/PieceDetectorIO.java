package frc.robot.subsystems.vision.detector;

import frc.robot.subsystems.vision.VisionConstants.CameraConstants;
import org.littletonrobotics.junction.AutoLog;

public interface PieceDetectorIO {
  @AutoLog
  public static class PieceDetectorIOInputs {
    public boolean connected = false;
    public PieceDetection[] pieceDetections = new PieceDetection[0];
  }

  /** Represents a robot pose sample used for pose estimation. */
  public static record PieceDetection(
      double timestamp,
      double tx,
      double ty) {}

  public CameraConstants getCameraConstants();

  public default void updateInputs(PieceDetectorIOInputs inputs) {}
}
