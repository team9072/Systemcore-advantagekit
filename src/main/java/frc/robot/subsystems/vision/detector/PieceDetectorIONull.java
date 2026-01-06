package frc.robot.subsystems.vision.detector;

import frc.robot.subsystems.vision.VisionConstants.CameraConstants;

public class PieceDetectorIONull implements PieceDetectorIO {
  private final CameraConstants cameraConstants;

  public PieceDetectorIONull(CameraConstants cameraConstants) {
    this.cameraConstants = cameraConstants;
  }

  @Override
  public CameraConstants getCameraConstants() {
    return this.cameraConstants;
  }
}
