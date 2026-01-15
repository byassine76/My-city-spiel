package com.yassine.mycity.model;

import com.yassine.mycity.rules.Building;
import com.yassine.mycity.rules.Pieces;
import com.yassine.mycity.rules.PlacementValidator;

import java.util.*;

public class MultiPlayerGameState {

    public enum Phase { PLAYING, ROUND_SUMMARY }

    public final List<Player> players = new ArrayList<>();
    public int currentPlayerIndex = 0;

    // Round deck (24 pieces shuffled each round, shared by all players)
    public final List<Building> roundDeck = new ArrayList<>();
    public int deckIdx = 0;

    public Building current;
    public Building.Rotation rotation = Building.Rotation.R0;
    public boolean mirror = false;

    // Hover and last validation for current player
    public int hoverX = -1;
    public int hoverY = -1;
    public PlacementValidator.Result lastCheck =
        new PlacementValidator.Result(false, PlacementValidator.FailReason.OK);

    // Meta
    public int piecesPlaced = 0;
    public int round = 1;
    public Phase phase = Phase.PLAYING;

    // Summary
    public List<Player> lastTallyPlayers = new ArrayList<>();

    // Track building placements per player
    private Map<Player, Integer> piecesPlacedByPlayer = new HashMap<>();
    private boolean[] hasPlacedCurrentPiece;

    // Platzierte Gebäude speichern - jetzt pro Spieler
    public static class PlacedBuilding {
        public final Building building;
        public final int x;
        public final int y;
        public final Building.Rotation rotation;
        public final boolean mirror;
        public final String playerColor;

        public PlacedBuilding(Building building, int x, int y,
                              Building.Rotation rotation, boolean mirror, String playerColor) {
            this.building = building;
            this.x = x;
            this.y = y;
            this.rotation = rotation;
            this.mirror = mirror;
            this.playerColor = playerColor;
        }
    }

    public final List<PlacedBuilding> allPlacedBuildings = new ArrayList<>();

    public MultiPlayerGameState(List<Player> players) {
        this.players.addAll(players);
        this.hasPlacedCurrentPiece = new boolean[players.size()];
        for (Player player : players) {
            piecesPlacedByPlayer.put(player, 0);
        }
        startNewRound(System.currentTimeMillis());
    }

    public void startNewRound(long seed) {
        roundDeck.clear();
        Collections.addAll(roundDeck, Pieces.ALL_24);

        // Echte Zufälligkeit
        Random rnd;
        if (seed == -1) {
            rnd = new Random();
        } else {
            rnd = new Random(seed + round);
        }
        Collections.shuffle(roundDeck, rnd);

        deckIdx = 0;
        current = roundDeck.get(0);

        rotation = Building.Rotation.R0;
        mirror = false;

        piecesPlaced = 0;
        currentPlayerIndex = 0;

        // Reset für alle Spieler
        Arrays.fill(hasPlacedCurrentPiece, false);
        for (Player player : players) {
            piecesPlacedByPlayer.put(player, 0);
        }

        // Alle platzierte Gebäude zurücksetzen
        allPlacedBuildings.clear();
        for (Player player : players) {
            player.board.clearOccupied();
        }

        // Phase auf PLAYING setzen
        phase = Phase.PLAYING;

        System.out.println("New round started. First piece: " + current.getId());
        System.out.println("Players placed reset to 0");
    }

    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }

    public boolean hasNextPiece() {
        return (deckIdx + 1) < roundDeck.size();
    }

    public Building nextPiecePreview() {
        if (!hasNextPiece()) return null;
        return roundDeck.get(deckIdx + 1);
    }

    public int deckSize() {
        return roundDeck.size();
    }

    // Gebäude als platziert speichern
    public void addPlacedBuilding(Building building, int x, int y,
                                  Building.Rotation rotation, boolean mirror, String playerColor) {
        allPlacedBuildings.add(new PlacedBuilding(building, x, y, rotation, mirror, playerColor));
        System.out.println("Building placed: " + building.getId() + " at (" + x + "," + y + ") for player " + playerColor);
    }

    // Zum nächsten Spieler wechseln
    public void nextPlayer() {
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();

        // Hover und Check zurücksetzen
        hoverX = hoverY = -1;
        lastCheck = new PlacementValidator.Result(false, PlacementValidator.FailReason.OK);

        System.out.println("Switched to player: " + currentPlayerIndex +
            " (" + players.get(currentPlayerIndex).name + ")");
    }

    // Mark player as having placed current piece
    public void markPlayerHasPlaced(Player player) {
        int playerIndex = players.indexOf(player);
        if (playerIndex >= 0) {
            hasPlacedCurrentPiece[playerIndex] = true;
            // Increment total pieces placed by this player
            piecesPlacedByPlayer.put(player, piecesPlacedByPlayer.get(player) + 1);
        }
    }

    // Check if all players have placed current piece
    public boolean haveAllPlayersPlacedCurrentPiece() {
        for (boolean placed : hasPlacedCurrentPiece) {
            if (!placed) return false;
        }
        return true;
    }

    // Reset placement tracking for new piece
    public void resetPlacementForNewPiece() {
        Arrays.fill(hasPlacedCurrentPiece, false);
    }

    // Check if this is first placement for current piece for this player
    public boolean isFirstPlacementForCurrentPiece(Player player) {
        int playerIndex = players.indexOf(player);
        return playerIndex >= 0 && !hasPlacedCurrentPiece[playerIndex];
    }

    // Check if player has placed ANY pieces in this round
    public boolean hasPlayerPlacedAnyPieces(Player player) {
        return piecesPlacedByPlayer.get(player) > 0;
    }

    // Prüfen ob Runde vorbei ist
    public boolean isRoundOver() {
        return deckIdx >= roundDeck.size();
    }
}
