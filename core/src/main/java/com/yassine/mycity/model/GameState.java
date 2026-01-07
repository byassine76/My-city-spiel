package com.yassine.mycity.model;

import com.yassine.mycity.rules.Building;
import com.yassine.mycity.rules.Pieces;
import com.yassine.mycity.rules.PlacementValidator;
import com.yassine.mycity.world.Board;

public class GameState {

    public enum Phase { PLAYING, ROUND_SUMMARY }

    public final Board board;

    // Deck and current piece
    public int deckIdx = 0;
    public Building current = Pieces.DECK[0];
    public Building.Rotation rotation = Building.Rotation.R0;
    public boolean mirror = false;

    // Hover and last validation (belongs to state so view can read)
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
    }

    public boolean hasNextPiece() {
        return (deckIdx + 1) < Pieces.DECK.length;
    }

    public Building nextPiecePreview() {
        if (!hasNextPiece()) return null;
        return Pieces.DECK[deckIdx + 1];
    }

    public void resetDeck() {
        deckIdx = 0;
        current = Pieces.DECK[0];
        rotation = Building.Rotation.R0;
        mirror = false;
    }
}
