package frc.robot.subsystems.vision.detector;

import java.util.ArrayList;

import edu.wpi.first.math.geometry.Pose2d;

public class PieceDetector {
  public static record TrackedPiece(Pose2d fieldLocation, double timestamp) {
  }

  private final ArrayList<TrackedPiece> pieces = new ArrayList<>();
  private final int maxPieces = 20;
  private final double pieceMemorySeconds = 0.2;

  private void addPiece(Pose2d fieldLocation, double pieceTimestamp) {
    pieces.add(new TrackedPiece(fieldLocation, pieceTimestamp));
  }

  private void getClosestPiece() {
    for (TrackedPiece piece: pieces) {

    }
  }

  private void update(double currentTimestamp) {
    pieces.removeIf((piece) -> currentTimestamp - piece.timestamp > pieceMemorySeconds);

    while (pieces.size() > maxPieces) {
      pieces.remove(0);
    }
  }
}
