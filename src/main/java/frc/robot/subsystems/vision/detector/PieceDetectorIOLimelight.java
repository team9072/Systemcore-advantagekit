// Copyright (c) 2021-2025 Littleton Robotics
// http://github.com/Mechanical-Advantage
//
// Use of this source code is governed by a BSD
// license that can be found in the LICENSE file
// at the root directory of this project.

package frc.robot.subsystems.vision.detector;

import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Rotation3d;
import edu.wpi.first.math.geometry.Transform3d;
import edu.wpi.first.math.util.Units;
import edu.wpi.first.networktables.DoubleArrayPublisher;
import edu.wpi.first.networktables.DoubleArraySubscriber;
import edu.wpi.first.networktables.DoublePublisher;
import edu.wpi.first.networktables.DoubleSubscriber;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.wpilibj.RobotController;
import edu.wpi.first.wpilibj.RobotState;
import frc.robot.subsystems.vision.VisionConstants;
import frc.robot.subsystems.vision.VisionConstants.CameraConstants;
import frc.robot.subsystems.vision.apriltag.ApriltagIO.ApriltagIOInputs;
import frc.robot.subsystems.vision.apriltag.ApriltagIO.PoseObservation;
import frc.robot.subsystems.vision.apriltag.ApriltagIO.PoseObservationType;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

/** IO implementation for real Limelight hardware. */
public class PieceDetectorIOLimelight implements PieceDetectorIO {
  private final CameraConstants cameraConstants;

  private final DoublePublisher throttlePublisher;
  private final DoubleSubscriber latencySubscriber;

  /**
   * Creates a new VisionIOLimelight.
   *
   * @param cameraConstants The constants for the Limelight.
   */
  public PieceDetectorIOLimelight(CameraConstants cameraConstants) {
    var table = NetworkTableInstance.getDefault().getTable(cameraConstants.name());
    this.cameraConstants = cameraConstants;

    throttlePublisher = table.getDoubleTopic("throttle_set").publish();
    latencySubscriber = table.getDoubleTopic("tl").subscribe(0.0);
  }

  @Override
  public CameraConstants getCameraConstants() {
    return cameraConstants;
  }

  @Override
  public void updateInputs(PieceDetectorIOInputs inputs) {
    // Update connection status based on whether an update has been seen in the last 250ms
    inputs.connected =
        ((RobotController.getFPGATime() - latencySubscriber.getLastChange()) / 1000) < 250;

    // Throttle limelight while disabled to reduce temps
    throttlePublisher.accept(RobotState.isDisabled() ? VisionConstants.disabledThrottleFrames : 0);

    NetworkTableInstance.getDefault()
        .flush(); // Increases network traffic but recommended by Limelight

    // Read new piece detections from NetworkTables
    List<PieceDetection> pieceDetections = new LinkedList<>();
    for (var rawSample : megatag1Subscriber.readQueue()) {
      if (rawSample.value.length == 0) continue;
      pieceDetections.add(
          new PieceDetection(
              // Timestamp, based on server timestamp of publish and latency
              rawSample.timestamp * 1.0e-6 - rawSample.value[6] * 1.0e-3
              tx,
              ty));
    }
    
    // Save pose observations to inputs object
    inputs.pieceDetections = new PieceDetection[pieceDetections.size()];
    for (int i = 0; i < pieceDetections.size(); i++) {
      inputs.pieceDetections[i] = pieceDetections.get(i);
    }
  }
}
