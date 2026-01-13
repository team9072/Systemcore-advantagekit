package frc.robot.util.robotidentifter;

import org.littletonrobotics.junction.AutoLog;

public interface MacAddressIO {
  @AutoLog
  public static class MacAddressIOInputs {
    String macAddress;
  }

  public default void updateInputs(MacAddressIOInputs inputs) {}
}
