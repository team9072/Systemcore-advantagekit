/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package frc.robot.util.robotidentifter;

import edu.wpi.first.wpilibj.DriverStation;
import frc.robot.Constants;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.littletonrobotics.junction.Logger;

/**
 * This class is used to identify which RoboRIO the code is currently being ran on. It accepts
 * anything as the value that gets stored in the internal map, but its recommended to use an enum
 * representing your robots.
 *
 * @param <T> the class used to represent all the robots that are known and what their MAC
 *     address(es) are
 */
public class RobotIdentifier<T extends RobotIdentification> {
  private final Map<String, T> macAddressMap = new HashMap<>();
  private final T defaultRobot;
  private final MacAddressIO macAddressIO;
  private final MacAddressIOInputsAutoLogged macAddressIOInputs =
      new MacAddressIOInputsAutoLogged();

  /**
   * Creates a {@link RobotIdentification} used to ID the robot that will use all possible enum
   * values. If the MAC address isn't found when {@link determineRobot} is called, the given {@code
   * defaultRobot} is used instead.
   *
   * @param defaultRobot the default robot value that is used if the MAC address doesn't match what
   *     is provided.
   * @return a {@link RobotIdentification} using all enum options
   * @param <E> The enum-based {@link RobotIdentification}
   */
  public static <E extends Enum<E> & RobotIdentification> RobotIdentifier<E> fromEnum(
      E defaultRobot) {
    return new RobotIdentifier<E>(defaultRobot, Arrays.asList(getEnumConstants(defaultRobot)));
  }

  /**
   * Creates a RobotIdentifier used to ID the robot. If the MAC address isn't found when {@link
   * determineRobot} is called, the given {@code defaultRobot} is used instead.
   *
   * @param defaultRobot the default robot value that is used if the MAC address doesn't match what
   *     is provided.
   * @param options the list of all possible robot options to search for.
   */
  public RobotIdentifier(T defaultRobot, List<T> options) {
    this.defaultRobot = defaultRobot;

    for (T option : options) {
      for (var macAddress : option.getMacAddresses()) {
        if (macAddressMap.containsKey(macAddress)) {
          DriverStation.reportError(
              "Duplicate MAC address \""
                  + macAddress
                  + "\" for RobotIdentifier! Using last specified.",
              false);
        }

        macAddressMap.put(macAddress.toUpperCase(), option);
      }
    }

    macAddressIO =
        switch (Constants.currentMode) {
          case REAL -> new MacAddressIOReal();
          case SIM -> new MacAddressIOSim<T>(defaultRobot);
          default -> new MacAddressIO() {};
        };

    macAddressIO.updateInputs(macAddressIOInputs);
    Logger.processInputs("RobotIdentifier", macAddressIOInputs);
  }

  /**
   * Checks all the network interfaces on the device the code is running on, and checks if there are
   * any matches. If there are no matches, the default robot is used. If there are multiple matches,
   * the first one found is used.
   *
   * @return the robot that first matches one of the MAC addresses, or the default robot if none is
   *     found
   */
  public T determineRobot() {
    String macAddress = macAddressIOInputs.macAddress;
    if (macAddress == null) {
      DriverStation.reportError("Could not determine MAC address! Using default.", false);
      return defaultRobot;
    }

    T identifier = macAddressMap.get(macAddress);
    if (identifier == null) {
      DriverStation.reportError(
          "No RobotIdentification mathed MAC address \"" + macAddress + "\" Using default.", false);
      return defaultRobot;
    }

    System.out.println("Robot Determined to be: " + identifier.toString());
    Logger.recordOutput("RobotIdentifier/RobotIdentification", identifier.toString());

    return identifier;
  }

  private static <T extends Enum<T>> T[] getEnumConstants(T sample) {
    @SuppressWarnings("unchecked")
    var c = (Class<T>) sample.getClass();
    return c.getEnumConstants();
  }
}
