package com.yassine.mycity.controller;

import com.yassine.mycity.model.GameState;
import com.yassine.mycity.rules.Building;
import com.yassine.mycity.rules.Pieces;
import com.yassine.mycity.rules.PlacementValidator;
import com.yassine.mycity.world.Board;

/**
 * Handles input actions and game flow.
 * No LibGDX rendering here.
 */
public class GameController {






    private final GameState state;


    public GameController(GameState state) {
        this.state = state;
    }

    // ----------------- Input-style actions -----------------

    public void rotateCW() {
        if (state.phase != GameState.Phase.PLAYING) return;
        state.rotation = nextCW(state.rotation);
        refreshCheck();
    }

    public void rotateCCW() {
        if (state.phase != GameState.Phase.PLAYING) return;
        state.rotation = nextCCW(state.rotation);
        refreshCheck();
    }

    public void toggleMirror() {
        if (state.phase != GameState.Phase.PLAYING) return;
        state.mirror = !state.mirror;
        refreshCheck();
    }

    public void nextPiece() {
        if (state.phase != GameState.Phase.PLAYING) return;

        state.deckIdx++;

        if (state.deckIdx >= Pieces.DECK.length) {
            state.deckIdx = Pieces.DECK.length - 1;
            state.current = null; // No more pieces
            endRound();
            return;
        }

        state.current = Pieces.DECK[state.deckIdx];
        state.rotation = Building.Rotation.R0;
        state.mirror = false;
        refreshCheck();
    }

    public void pass() {
        if (state.phase != GameState.Phase.PLAYING) return;
        state.score -= 1;
        nextPiece();
    }

    /** Called when mouse moves over a grid cell. */
    public void updateHover(int gx, int gy) {
        if (!state.board.isInside(gx, gy)) {
            state.hoverX = -1;
            state.hoverY = -1;
            state.lastCheck = new PlacementValidator.Result(false, PlacementValidator.FailReason.OK);
            return;
        }

        state.hoverX = gx;
        state.hoverY = gy;
        refreshCheck();
    }

    /** Called when player clicks to place current piece. */
    public boolean tryPlaceAtHover() {
        if (state.phase != GameState.Phase.PLAYING) return false;
        if (state.hoverX < 0 || state.hoverY < 0) return false;
        if (!state.lastCheck.ok) return false;

        PlacementValidator.commit(
            state.board,
            state.current,
            state.hoverX, state.hoverY,
            state.rotation,
            state.mirror
        );

        state.firstPlacement = false;
        state.piecesPlaced++;
        nextPiece();
        return true;
    }

    /** Called when ENTER pressed on summary screen. */
    public void continueAfterSummary() {
        if (state.phase != GameState.Phase.ROUND_SUMMARY) return;

        state.round++;
        state.phase = GameState.Phase.PLAYING;
        state.lastTally = null;

        // keep score cumulative, reset placement stats per round if you want:
        // state.piecesPlaced = 0;
        // state.firstPlacement = true;

        state.resetDeck();
        refreshCheck();
    }

    // ----------------- Internal helpers -----------------

    private void refreshCheck() {
        if (state.current == null) {
            state.lastCheck = new PlacementValidator.Result(false, PlacementValidator.FailReason.OK);
            return;
        }
        if (state.hoverX >= 0 && state.hoverY >= 0) {
            state.lastCheck = PlacementValidator.validate(
                state.board,
                state.current,
                state.hoverX, state.hoverY,
                state.rotation,
                state.mirror,
                state.firstPlacement
            );
        }
    }

    private void endRound() {
        Board.ScoreTally tally = state.board.tallyScore();
        state.lastTally = tally;
        state.score += tally.total();
        state.phase = GameState.Phase.ROUND_SUMMARY;
    }

    private static Building.Rotation nextCW(Building.Rotation r) {
        switch (r) {
            case R0:   return Building.Rotation.R90;
            case R90:  return Building.Rotation.R180;
            case R180: return Building.Rotation.R270;
            case R270: return Building.Rotation.R0;
        }
        return Building.Rotation.R0;
    }

    private static Building.Rotation nextCCW(Building.Rotation r) {
        switch (r) {
            case R0:   return Building.Rotation.R270;
            case R270: return Building.Rotation.R180;
            case R180: return Building.Rotation.R90;
            case R90:  return Building.Rotation.R0;
        }
        return Building.Rotation.R0;
    }
}
