package frc.robot.util.robotidentifter;

public class MacAddressIOSim<T extends RobotIdentification> implements MacAddressIO {
  private final String macAddress;

  public MacAddressIOSim(T simRobot) {
    var macAddresses = simRobot.getMacAddresses();

    if (!macAddresses.isEmpty()) {
      macAddress = macAddresses.getFirst();
    } else {
      macAddress = null;
    }
  }

  @Override
  public void updateInputs(MacAddressIOInputs inputs) {
    inputs.macAddress = macAddress;
  }
}
