// Copyright (c) 2021-2025 Littleton Robotics
// http://github.com/Mechanical-Advantage
//
// Use of this source code is governed by a BSD
// license that can be found in the LICENSE file
// at the root directory of this project.

package frc.robot.subsystems.vision.apriltag;

import static frc.robot.subsystems.vision.VisionConstants.*;

import edu.wpi.first.math.VecBuilder;
import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.wpilibj.Alert;
import edu.wpi.first.wpilibj.Alert.AlertType;
import frc.robot.subsystems.vision.ApriltagIOInputsAutoLogged;
import frc.robot.subsystems.vision.Vision.PoseUpdateConsumer;
import frc.robot.subsystems.vision.apriltag.ApriltagIO.PoseObservationType;

import java.util.LinkedList;
import java.util.List;
import org.littletonrobotics.junction.Logger;

public class ApriltagCameras {
  private final ApriltagIO[] apriltagCameraIo;
  private final ApriltagIOInputsAutoLogged[] inputs;
  private final Alert[] disconnectedAlerts;

  public ApriltagCameras(ApriltagIO... apriltagCameraIo) {
    this.apriltagCameraIo = apriltagCameraIo;

    // Initialize inputs
    this.inputs = new ApriltagIOInputsAutoLogged[apriltagCameraIo.length];
    for (int i = 0; i < inputs.length; i++) {
      inputs[i] = new ApriltagIOInputsAutoLogged();
    }

    // Initialize disconnected alerts
    this.disconnectedAlerts = new Alert[apriltagCameraIo.length];
    for (int i = 0; i < inputs.length; i++) {
      disconnectedAlerts[i] =
          new Alert(
              "Apriltag camera " + apriltagCameraIo[i].getCameraConstants().name() + " is disconnected.",
              AlertType.kWarning);
    }
  }

  public void updateApriltagCameras(PoseUpdateConsumer poseConsumer) {
    for (int i = 0; i < apriltagCameraIo.length; i++) {
      apriltagCameraIo[i].updateInputs(inputs[i]);
      Logger.processInputs("Apriltag/" + apriltagCameraIo[i].getCameraConstants().name(), inputs[i]);
    }

    // Initialize logging values
    List<Pose3d> allTagPoses = new LinkedList<>();
    List<Pose3d> allRobotPoses = new LinkedList<>();
    List<Pose3d> allRobotPosesAccepted = new LinkedList<>();
    List<Pose3d> allRobotPosesRejected = new LinkedList<>();

    // Loop over cameras
    for (int cameraIndex = 0; cameraIndex < apriltagCameraIo.length; cameraIndex++) {
      // Update disconnected alert
      disconnectedAlerts[cameraIndex].set(!inputs[cameraIndex].connected);

      // Initialize logging values
      List<Pose3d> tagPoses = new LinkedList<>();
      List<Pose3d> robotPoses = new LinkedList<>();
      List<Pose3d> robotPosesAccepted = new LinkedList<>();
      List<Pose3d> robotPosesRejected = new LinkedList<>();

      // Add tag poses
      for (int tagId : inputs[cameraIndex].tagIds) {
        var tagPose = aprilTagLayout.getTagPose(tagId);
        if (tagPose.isPresent()) {
          tagPoses.add(tagPose.get());
        }
      }

      // Loop over pose observations
      for (var observation : inputs[cameraIndex].poseObservations) {
        // Check whether to reject pose
        boolean rejectPose =
            observation.tagCount() == 0 // Must have at least one tag
                || (observation.tagCount() == 1
                    && observation.ambiguity() > maxAmbiguity) // Cannot be high ambiguity
                || Math.abs(observation.pose().getZ())
                    > maxZError // Must have realistic Z coordinate

                // Must be within the field boundaries
                || observation.pose().getX() < 0.0
                || observation.pose().getX() > aprilTagLayout.getFieldLength()
                || observation.pose().getY() < 0.0
                || observation.pose().getY() > aprilTagLayout.getFieldWidth();

        // Add pose to log
        robotPoses.add(observation.pose());
        if (rejectPose) {
          robotPosesRejected.add(observation.pose());
        } else {
          robotPosesAccepted.add(observation.pose());
        }

        // Skip if rejected
        if (rejectPose) {
          continue;
        }

        // Calculate standard deviations
        double stdDevFactor =
            Math.pow(observation.averageTagDistance(), 2.0) / observation.tagCount();
        double linearStdDev = linearStdDevBaseline * stdDevFactor;
        double angularStdDev = angularStdDevBaseline * stdDevFactor;
        if (observation.type() == PoseObservationType.MEGATAG_2) {
          linearStdDev *= linearStdDevMegatag2Factor;
          angularStdDev *= angularStdDevMegatag2Factor;
        }

        var cameraStdDevFactor = apriltagCameraIo[cameraIndex].getCameraConstants().stdDevFactor();

        linearStdDev *= cameraStdDevFactor;
        angularStdDev *= cameraStdDevFactor;

        // Send vision observation
        poseConsumer.accept(
            observation.pose().toPose2d(),
            observation.timestamp(),
            VecBuilder.fill(linearStdDev, linearStdDev, angularStdDev));
      }

      String cameraLogTableName = "Apriltag/" + apriltagCameraIo[cameraIndex].getCameraConstants().name();

      // Log camera datadata
      Logger.recordOutput(
          cameraLogTableName + "/TagPoses", tagPoses.toArray(new Pose3d[tagPoses.size()]));
      Logger.recordOutput(
          cameraLogTableName + "/RobotPoses", robotPoses.toArray(new Pose3d[robotPoses.size()]));
      Logger.recordOutput(
          cameraLogTableName + "/RobotPosesAccepted",
          robotPosesAccepted.toArray(new Pose3d[robotPosesAccepted.size()]));
      Logger.recordOutput(
          cameraLogTableName + "/RobotPosesRejected",
          robotPosesRejected.toArray(new Pose3d[robotPosesRejected.size()]));
      allTagPoses.addAll(tagPoses);
      allRobotPoses.addAll(robotPoses);
      allRobotPosesAccepted.addAll(robotPosesAccepted);
      allRobotPosesRejected.addAll(robotPosesRejected);
    }

    // Log summary data
    Logger.recordOutput(
        "Apriltag/Summary/TagPoses", allTagPoses.toArray(new Pose3d[allTagPoses.size()]));
    Logger.recordOutput(
        "Apriltag/Summary/RobotPoses", allRobotPoses.toArray(new Pose3d[allRobotPoses.size()]));
    Logger.recordOutput(
        "Apriltag/Summary/RobotPosesAccepted",
        allRobotPosesAccepted.toArray(new Pose3d[allRobotPosesAccepted.size()]));
    Logger.recordOutput(
        "Apriltag/Summary/RobotPosesRejected",
        allRobotPosesRejected.toArray(new Pose3d[allRobotPosesRejected.size()]));
  }
}
