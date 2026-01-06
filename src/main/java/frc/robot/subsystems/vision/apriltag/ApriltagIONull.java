package frc.robot.subsystems.vision.apriltag;

import frc.robot.subsystems.vision.VisionConstants.CameraConstants;

public class ApriltagIONull implements ApriltagIO {
  private final CameraConstants cameraConstants;

  public ApriltagIONull(CameraConstants cameraConstants) {
    this.cameraConstants = cameraConstants;
  }

  @Override
  public CameraConstants getCameraConstants() {
    return this.cameraConstants;
  }
}
