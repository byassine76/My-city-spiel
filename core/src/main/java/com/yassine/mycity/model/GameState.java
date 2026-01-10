package com.yassine.mycity.model;

import com.yassine.mycity.rules.Building;
import com.yassine.mycity.rules.Pieces;
import com.yassine.mycity.rules.PlacementValidator;
import com.yassine.mycity.world.Board;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GameState {

    public enum Phase { PLAYING, ROUND_SUMMARY }

    public final Board board;

    // Round deck (24 pieces shuffled each round)
    public final List<Building> roundDeck = new ArrayList<>();
    public int deckIdx = 0;

    public Building current;
    public Building.Rotation rotation = Building.Rotation.R0;
    public boolean mirror = false;

    // Hover and last validation
    public int hoverX = -1;
    public int hoverY = -1;
    public PlacementValidator.Result lastCheck =
        new PlacementValidator.Result(false, PlacementValidator.FailReason.OK);

    // Meta
    public boolean firstPlacement = true;
    public int piecesPlaced = 0;
    public int score = 0;
    public int round = 1;
    public Phase phase = Phase.PLAYING;

    // Summary
    public Board.ScoreTally lastTally = null;

    public GameState(Board board) {
        this.board = board;
        startNewRound(42L);
    }

    public void startNewRound(long seed) {
        roundDeck.clear();
        Collections.addAll(roundDeck, Pieces.ALL_24);

        Random rnd = (seed == -1 ? new Random() : new Random(seed + round));
        Collections.shuffle(roundDeck, rnd);

        deckIdx = 0;
        current = roundDeck.get(0);

        rotation = Building.Rotation.R0;
        mirror = false;

        firstPlacement = true;
        piecesPlaced = 0;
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
}
