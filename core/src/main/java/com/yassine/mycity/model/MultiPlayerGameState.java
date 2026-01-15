package com.yassine.mycity.model;

import com.yassine.mycity.rules.Building;
import com.yassine.mycity.rules.Pieces;
import com.yassine.mycity.rules.PlacementValidator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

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
    public boolean firstPlacement = true;
    public int piecesPlaced = 0;
    public int round = 1;
    public Phase phase = Phase.PLAYING;

    // Summary
    public List<Player> lastTallyPlayers = new ArrayList<>();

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

        firstPlacement = true;
        piecesPlaced = 0;
        currentPlayerIndex = 0;

        // Alle platzierte Gebäude zurücksetzen
        allPlacedBuildings.clear();
        for (Player player : players) {
            player.board.clearOccupied();
        }

        // ID mit Getter zugreifen statt direkt
        System.out.println("New round started. First piece: " + current.getId());
        System.out.println("Deck shuffled with seed: " + (seed == -1 ? "RANDOM" : seed));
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
    }

    // Zum nächsten Spieler wechseln
    public void nextPlayer() {
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        firstPlacement = true;

        System.out.println("Switched to player: " + currentPlayerIndex +
            " (" + players.get(currentPlayerIndex).name + ")");
    }

    // Prüfen ob Runde vorbei ist
    public boolean isRoundOver() {
        return deckIdx >= roundDeck.size();
    }
}
