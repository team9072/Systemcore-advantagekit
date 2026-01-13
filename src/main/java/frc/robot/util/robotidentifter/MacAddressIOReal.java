package frc.robot.util.robotidentifter;

import edu.wpi.first.wpilibj.DriverStation;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;

public class MacAddressIOReal implements MacAddressIO {
  @Override
  public void updateInputs(MacAddressIOInputs inputs) {
    inputs.macAddress = getMacAddress();
  }

  private static String getMacAddress() {
    try {
      Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
      while (networkInterfaces.hasMoreElements()) {
        NetworkInterface ni = networkInterfaces.nextElement();
        byte[] hardwareAddress = ni.getHardwareAddress();

        if (hardwareAddress != null) {
          String[] hexadecimalFormat = new String[hardwareAddress.length];

          for (int i = 0; i < hardwareAddress.length; i++) {
            hexadecimalFormat[i] = String.format("%02X", hardwareAddress[i]);
          }

          var address = String.join("-", hexadecimalFormat).toUpperCase();
          System.out.println("Found MAC Address: " + address);
          return address;
        }
      }
    } catch (SocketException e) {
      DriverStation.reportError("Error determining MAC Addresses", true);
    }

    return null;
  }
}
