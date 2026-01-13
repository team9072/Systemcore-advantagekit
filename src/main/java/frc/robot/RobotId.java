package frc.robot;

import frc.robot.Robot.Subsystems;
import frc.robot.robots.RobotConfig;
import frc.robot.robots.SystemcoreChassisConfig;
import frc.robot.util.robotidentifter.RobotIdentification;
import java.util.List;

public enum RobotId implements RobotIdentification {
  CHASSIS(new SystemcoreChassisConfig());

  private final List<String> macAddresses;
  private final RobotConfig<Subsystems> robotConfig;

  private RobotId(RobotConfig<Subsystems> robotConfig, String... macAddresses) {
    this.macAddresses = List.of(macAddresses);
    this.robotConfig = robotConfig;
  }

  @Override
  public List<String> getMacAddresses() {
    return macAddresses;
  }

  public RobotConfig<Subsystems> getRobotConfig() {
    return this.robotConfig;
  }

  public static RobotId defaultRobot() {
    return CHASSIS;
  }
}
