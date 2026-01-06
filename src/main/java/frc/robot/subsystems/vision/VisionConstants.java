// Copyright (c) 2021-2025 Littleton Robotics
// http://github.com/Mechanical-Advantage
//
// Use of this source code is governed by a BSD
// license that can be found in the LICENSE file
// at the root directory of this project.

package frc.robot.subsystems.vision;

import static edu.wpi.first.units.Units.*;

import edu.wpi.first.apriltag.AprilTagFieldLayout;
import edu.wpi.first.apriltag.AprilTagFields;
import edu.wpi.first.math.geometry.Rotation3d;
import edu.wpi.first.math.geometry.Transform3d;

public class VisionConstants {
  public static enum CameraPipelines {
    AprilTag(0),
    Detection(1);

    public final int pipelineIndex;

    CameraPipelines(int pipelineIndex) {
      this.pipelineIndex = pipelineIndex;
    }
  }

  public static record CameraConstants(
      /** Camera name, must match name configured on coprocessor */
      String name,
      /** Robot to camera transforms */
      Transform3d robotToCamera,
      /**
       * Standard deviation multipliers for each camera (Adjust to trust some cameras more than
       * others)
       */
      double stdDevFactor) {
    public CameraConstants(String name, Transform3d robotToCamera) {
      this(name, robotToCamera, 1.0);
    }
  }

  // AprilTag layout
  public static AprilTagFieldLayout aprilTagLayout =
      AprilTagFieldLayout.loadField(AprilTagFields.kDefaultField);

  public static final CameraConstants limelightA =
      new CameraConstants(
          "limelight-a",
          new Transform3d(
              Inches.of(-4),
              Inches.of(1.5),
              Inches.of(17),
              new Rotation3d(Degrees.zero(), Degrees.of(10), Degrees.of(-18))));

  public static final CameraConstants limelightB =
      new CameraConstants(
          "limelight-b",
          new Transform3d(
              Inches.of(-4),
              Inches.of(-1.5),
              Inches.of(17),
              new Rotation3d(Degrees.zero(), Degrees.of(10), Degrees.of(18))));

  // Basic filtering thresholds
  public static double maxAmbiguity = 0.3;
  public static double maxZError = 0.75;

  // Standard deviation baselines, for 1 meter distance and 1 tag
  // (Adjusted automatically based on distance and # of tags)
  public static double linearStdDevBaseline = 0.02; // Meters
  public static double angularStdDevBaseline = 0.06; // Radians

  // Multipliers to apply for MegaTag 2 observations
  public static double linearStdDevMegatag2Factor = 0.5; // More stable than full 3D solve
  public static double angularStdDevMegatag2Factor =
      Double.POSITIVE_INFINITY; // No rotation data available

  // Number of frames to skip between each processed frame while robot is disabled
  // Reduces temperature rise on limelight cameras while disabled
  public static double disabledThrottleFrames = 100;
}
