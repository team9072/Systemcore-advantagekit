package frc.robot.util;

import edu.wpi.first.math.geometry.Transform3d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.math.util.Units;
import edu.wpi.first.units.measure.Distance;

public class CameraTagetToField {
  /**
   * 
   * @param tx Target x position relative to the camera (right positive degrees)
   * @param ty Target y position relative to the camera (up positive degrees)
   * @param robotToCamera Robot to camera transform
   * @return The target pose relative to the robot
   */
  public static Translation2d getRobotRelativeTargetPoseLimelight(double tx, double ty, Transform3d robotToCamera) {
    return getRobotRelativeTargetPose(Units.degreesToRadians(-tx), Units.degreesToRadians(-ty), robotToCamera);
  }

  /**
   * 
   * @param tx Target yaw relative to the camera (radians)
   * @param ty Target pitch relative to the camera (radians)
   * @param robotToCamera Robot to camera transform
   * @return The target pose relative to the robot
   */
  public static Translation2d getRobotRelativeTargetPose(double yaw, double pitch, Transform3d robotToCamera) {
    double targetYaw = robotToCamera.getRotation().getZ() + yaw;
    double targetPitch = robotToCamera.getRotation().getY() + pitch;
    Distance targetDistance = robotToCamera.getMeasureZ().div(Math.tan(targetPitch));

    Translation2d targetToCamera2d = new Translation2d(
      targetDistance.times(Math.cos(targetYaw)),
      targetDistance.times(Math.sin(targetYaw))
    );
    
    Translation2d robotToCamera2d = robotToCamera.getTranslation().toTranslation2d();
    return robotToCamera2d.plus(targetToCamera2d);
  }
}
