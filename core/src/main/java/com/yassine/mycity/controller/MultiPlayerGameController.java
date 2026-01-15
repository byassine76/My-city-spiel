package com.yassine.mycity.controller;

import com.yassine.mycity.model.MultiPlayerGameState;
import com.yassine.mycity.model.Player;
import com.yassine.mycity.rules.Building;
import com.yassine.mycity.rules.PlacementValidator;
import com.yassine.mycity.world.Board;

import java.util.ArrayList;

public class MultiPlayerGameController {

    private final MultiPlayerGameState state;

    public MultiPlayerGameController(MultiPlayerGameState state) {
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
        if (state.phase != MultiPlayerGameState.Phase.PLAYING) return;

        state.deckIdx++;

        if (state.deckIdx >= state.deckSize()) {
            endRound();
            return;
        }

        state.current = state.roundDeck.get(state.deckIdx);
        state.rotation = Building.Rotation.R0;
        state.mirror = false;

        // Reset placement tracking for new piece
        state.resetPlacementForNewPiece();

        refreshCheck();
    }

    public void pass() {
        if (state.phase != MultiPlayerGameState.Phase.PLAYING) return;

        Player currentPlayer = state.getCurrentPlayer();
        if (currentPlayer.score <= 0) {
            // Wichtig: Spieler als "behandelt" markieren, bevor er ausscheidet
            state.markPlayerHasPlaced(currentPlayer);
            endForPlayer();

            // Nach dem Ausscheiden prüfen, ob alle Spieler dieses Gebäude behandelt haben
            if (state.haveAllPlayersPlacedCurrentPiece()) {
                nextPiece();
            }
            return;
        }

        currentPlayer.score -= 1;

        // Mark player as having placed this piece
        state.markPlayerHasPlaced(currentPlayer);

        // Zum nächsten Spieler wechseln
        state.nextPlayer();

        // Prüfen, ob alle Spieler dieses Gebäude behandelt haben
        if (state.haveAllPlayersPlacedCurrentPiece()) {
            nextPiece();
        } else {
            refreshCheck();
        }

        System.out.println("Pass: Player switched to " + state.currentPlayerIndex);
    }

    public void endForPlayer() {
        if (state.phase != MultiPlayerGameState.Phase.PLAYING) return;

        state.nextPlayer();
        state.hoverX = state.hoverY = -1;
        state.lastCheck = new PlacementValidator.Result(false, PlacementValidator.FailReason.OK);

        System.out.println("EndForPlayer: Player switched to " + state.currentPlayerIndex);
    }

    public void updateHover(int gx, int gy) {
        Player currentPlayer = state.getCurrentPlayer();
        if (!currentPlayer.board.isInside(gx, gy)) {
            state.hoverX = state.hoverY = -1;
            state.lastCheck = new PlacementValidator.Result(false, PlacementValidator.FailReason.OK);
            return;
        }
        state.hoverX = gx;
        state.hoverY = gy;
        refreshCheck();
    }

    public boolean tryPlaceAtHover() {
        if (state.phase != MultiPlayerGameState.Phase.PLAYING) return false;
        if (state.hoverX < 0 || state.hoverY < 0) return false;
        if (!state.lastCheck.ok) return false;

        Player currentPlayer = state.getCurrentPlayer();

        PlacementValidator.commit(
            currentPlayer.board,
            state.current,
            state.hoverX, state.hoverY,
            state.rotation,
            state.mirror
        );

        state.addPlacedBuilding(
            state.current,
            state.hoverX, state.hoverY,
            state.rotation,
            state.mirror,
            currentPlayer.color
        );

        // Mark player as having placed this piece
        state.markPlayerHasPlaced(currentPlayer);
        state.piecesPlaced++;

        // Zum nächsten Spieler wechseln
        state.nextPlayer();

        // Wenn alle Spieler dieses Gebäude behandelt haben, nächstes Gebäude
        if (state.haveAllPlayersPlacedCurrentPiece()) {
            nextPiece();
        } else {
            refreshCheck();
        }

        System.out.println("Piece placed. Next player: " + state.currentPlayerIndex);
        return true;
    }

    public void continueAfterSummary() {
        if (state.phase != MultiPlayerGameState.Phase.ROUND_SUMMARY) return;

        state.round++;
        state.phase = MultiPlayerGameState.Phase.PLAYING;
        state.lastTallyPlayers.clear();

        state.startNewRound(42L);
        refreshCheck();
    }

    private void refreshCheck() {
        if (state.hoverX >= 0 && state.hoverY >= 0) {
            Player currentPlayer = state.getCurrentPlayer();

            // WICHTIG: RICHTIGE LOGIK HIER
            // Wenn der Spieler NOCH KEINE Gebäude in dieser Runde platziert hat, muss er am Wasser sein
            // Wenn er bereits Gebäude platziert hat, muss er an ein bestehendes Gebäude angrenzen
            boolean isFirstPlacementForThisPlayer = !state.hasPlayerPlacedAnyPieces(currentPlayer);

            state.lastCheck = PlacementValidator.validate(
                currentPlayer.board,
                state.current,
                state.hoverX, state.hoverY,
                state.rotation,
                state.mirror,
                isFirstPlacementForThisPlayer
            );

            // Debug-Ausgabe
            if (!state.lastCheck.ok) {
                System.out.println("Placement failed: " + state.lastCheck.reason +
                    " (First placement for player: " + isFirstPlacementForThisPlayer + ")");
            }
        }
    }

    private void endRound() {
        for (Player player : state.players) {
            Board.ScoreTally tally = player.board.tallyScore();
            player.score += tally.total();
            System.out.println(player.name + " scored " + tally.total() + " points. Total: " + player.score);
        }

        state.lastTallyPlayers = new ArrayList<>(state.players);
        state.phase = MultiPlayerGameState.Phase.ROUND_SUMMARY;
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
