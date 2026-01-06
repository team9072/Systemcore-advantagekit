// Copyright (c) 2021-2025 Littleton Robotics
// http://github.com/Mechanical-Advantage
//
// Use of this source code is governed by a BSD
// license that can be found in the LICENSE file
// at the root directory of this project.

package frc.robot.subsystems.vision;

import static frc.robot.subsystems.vision.VisionConstants.*;

import edu.wpi.first.math.Matrix;
import edu.wpi.first.math.VecBuilder;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.numbers.N1;
import edu.wpi.first.math.numbers.N3;
import edu.wpi.first.wpilibj.Alert;
import edu.wpi.first.wpilibj.Alert.AlertType;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.subsystems.vision.apriltag.ApriltagCameras;
import frc.robot.subsystems.vision.apriltag.ApriltagIO;
import frc.robot.subsystems.vision.apriltag.ApriltagIO.PoseObservationType;

import java.util.LinkedList;
import java.util.List;
import org.littletonrobotics.junction.Logger;

public class Vision extends SubsystemBase {
  private final PoseUpdateConsumer poseConsumer;
  private final ApriltagCameras apriltagCameras;

  public Vision(ApriltagCameras apriltagCameras, PoseUpdateConsumer poseConsumer) {
    this.poseConsumer = poseConsumer;
    this.apriltagCameras = apriltagCameras;
  }

  @Override
  public void periodic() {
    apriltagCameras.updateApriltagCameras(poseConsumer);
  }

  @FunctionalInterface
  public static interface PoseUpdateConsumer {
    public void accept(
        Pose2d visionRobotPoseMeters,
        double timestampSeconds,
        Matrix<N3, N1> visionMeasurementStdDevs);
  }
}
