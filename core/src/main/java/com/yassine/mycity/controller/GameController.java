package com.yassine.mycity.controller;

import com.yassine.mycity.model.GameState;
import com.yassine.mycity.rules.Building;
import com.yassine.mycity.rules.PlacementValidator;
import com.yassine.mycity.world.Board;

public class GameController {

    private final GameState state;

    public GameController(GameState state) {
        this.state = state;
    }

    public void rotateCW() {
        state.rotation = nextCW(state.rotation);
        refreshCheck();
    }

    public void rotateCCW() {
        state.rotation = nextCCW(state.rotation);
        refreshCheck();
    }

    public void toggleMirror() {
        state.mirror = !state.mirror;
        refreshCheck();
    }

    public void nextPiece() {
        if (state.phase != GameState.Phase.PLAYING) return;

        state.deckIdx++;

        if (state.deckIdx >= state.deckSize()) {
            endRound();
            return;
        }

        state.current = state.roundDeck.get(state.deckIdx);
        state.rotation = Building.Rotation.R0;
        state.mirror = false;
        refreshCheck();
    }

    public void pass() {
        if (state.phase != GameState.Phase.PLAYING) return;

        if (state.score <= 0) {
            endForPlayer();
            return;
        }

        state.score -= 1;
        nextPiece();
    }


    public void endForPlayer() {
        if (state.phase != GameState.Phase.PLAYING) return;

        endRound();
    }

    public void updateHover(int gx, int gy) {
        if (!state.board.isInside(gx, gy)) {
            state.hoverX = state.hoverY = -1;
            state.lastCheck = new PlacementValidator.Result(false, PlacementValidator.FailReason.OK);
            return;
        }
        state.hoverX = gx;
        state.hoverY = gy;
        refreshCheck();
    }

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

        // Gebäude in der Liste speichern
        state.addPlacedBuilding(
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

    public void continueAfterSummary() {
        if (state.phase != GameState.Phase.ROUND_SUMMARY) return;

        state.board.clearOccupied();

        state.round++;
        state.phase = GameState.Phase.PLAYING;
        state.lastTally = null;

        state.startNewRound(42L);
        refreshCheck();
    }

    private void refreshCheck() {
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
