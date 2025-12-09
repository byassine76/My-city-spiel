package com.yassine.mycity.model;

import com.yassine.mycity.rules.Building;
import com.yassine.mycity.rules.Pieces;
import com.yassine.mycity.world.Board;

/** Pure game state: no rendering, no LibGDX here. */
public class GameState {

    public final Board board;

    // current piece / deck
    public Building current;
    public int deckIdx;
    public Building.Rotation rotation;
    public boolean mirror;

    // meta
    public boolean firstPlacement = true;
    public int score = 0;
    public int piecesPlaced = 0;
    public int round = 1;

    public enum Phase { PLAYING, ROUND_SUMMARY }
    public Phase phase = Phase.PLAYING;

    // last round breakdown (optional, used by summary overlay)
    public Board.ScoreTally lastTally = null;

    public GameState(Board board) {
        this.board = board;

        this.deckIdx   = 0;
        this.current   = Pieces.DECK[0];
        this.rotation  = Building.Rotation.R0;
        this.mirror    = false;
    }

    public void resetDeck() {
        deckIdx  = 0;
        current  = Pieces.DECK[0];
        rotation = Building.Rotation.R0;
        mirror   = false;
    }
}
