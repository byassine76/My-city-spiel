package com.yassine.mycity.model;

import com.yassine.mycity.rules.Building;
import com.yassine.mycity.rules.Pieces;
import com.yassine.mycity.rules.PlacementValidator;
import com.yassine.mycity.world.Board;

/** Pure game state: no rendering, no LibGDX here. */
public class GameState {

    public final Board board;

    // current piece / deck
    public Building current;
    public int deckIdx;
    public Building.Rotation rotation;
    public boolean mirror;

    public boolean showHelp = true;

    // meta
    public boolean firstPlacement = true;
    public int score = 0;
    public int piecesPlaced = 0;
    public int round = 1;

    public enum Phase { PLAYING, ROUND_SUMMARY }
    public Phase phase = Phase.PLAYING;

    // summary breakdown
    public Board.ScoreTally lastTally = null;

    // hover + validation (View reads, Controller writes)
    public int hoverX = -1;
    public int hoverY = -1;
    public PlacementValidator.Result lastCheck =
        new PlacementValidator.Result(false, PlacementValidator.FailReason.OK);

    public GameState(Board board) {
        this.board = board;
        resetDeck();
    }

    public void resetDeck() {
        deckIdx = 0;
        current = Pieces.DECK[0];
        rotation = Building.Rotation.R0;
        mirror = false;
    }
}
