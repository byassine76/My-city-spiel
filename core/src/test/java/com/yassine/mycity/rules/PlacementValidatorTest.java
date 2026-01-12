package com.yassine.mycity.rules;

import com.yassine.mycity.world.Board;
import com.yassine.mycity.world.Terrain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test für PlacementValidator
 * Testet die Regeln für das platzieren von Gebäuden
 */
public class PlacementValidatorTest {

    private Board board;
    private Building testPiece;

    @BeforeEach
    public void setUp() {
        board = new Board(11, 11, -1);
        
        // 2x2 Testgebäude erstellen
        int[][] shape = {
            {0, 0},
            {1, 0},
            {0, 1},
            {1, 1}
        };
        testPiece = new Building("test", shape);
    }

    // Test 1: Gebäude außerhalb des Boards
    @Test
    public void testOutOfBounds() {
        PlacementValidator.Result result = PlacementValidator.validate(
            board, testPiece, -1, 0, Building.Rotation.R0, false, false
        );
        
        assertFalse(result.ok);
        assertEquals(PlacementValidator.FailReason.OUT_OF_BOUNDS, result.reason);
    }

    // Test 2: Gebäude auf bereits besetztem Feld
    @Test
    public void testOverlap() {
        board.setOccupied(3, 3, true);
        
        PlacementValidator.Result result = PlacementValidator.validate(
            board, testPiece, 3, 3, Building.Rotation.R0, false, false
        );
        
        assertFalse(result.ok);
        assertEquals(PlacementValidator.FailReason.OVERLAP, result.reason);
    }

    // Test 3: Gebäude nicht auf Gras
    @Test
    public void testNotOnGrass() {
        board.setTerrain(5, 5, Terrain.MOUNTAIN);
        
        PlacementValidator.Result result = PlacementValidator.validate(
            board, testPiece, 5, 5, Building.Rotation.R0, false, false
        );
        
        assertFalse(result.ok);
        assertEquals(PlacementValidator.FailReason.NOT_ON_GRASS, result.reason);
    }

    // Test 4: Erstes Gebäude muss Fluss berühren
    @Test
    public void testFirstPieceMustTouchRiver() {
        // Fluss-Linie erstellen: vertikale Linie bei x=5
        List<int[]> riverPath = new ArrayList<>();
        riverPath.add(new int[]{5, 0});
        riverPath.add(new int[]{5, 11});
        board.setRiverPath(riverPath);
        
        // Platzierung weit weg vom Fluss
        PlacementValidator.Result result = PlacementValidator.validate(
            board, testPiece, 8, 8, Building.Rotation.R0, false, true
        );
        
        assertFalse(result.ok);
        assertEquals(PlacementValidator.FailReason.MUST_TOUCH_RIVER_FIRST, result.reason);
    }

    // Test 5: Erstes Gebäude berührt Fluss erfolgreich
    @Test
    public void testFirstPieceTouchesRiverSuccessfully() {
        // Ffluss linie bei x=5
        List<int[]> riverPath = new ArrayList<>();
        riverPath.add(new int[]{5, 0});
        riverPath.add(new int[]{5, 11});
        board.setRiverPath(riverPath);
        
        // Platzieren direkt neben Fluss links vom Fluss bei x=3,4
        PlacementValidator.Result result = PlacementValidator.validate(
            board, testPiece, 3, 3, Building.Rotation.R0, false, true
        );
        
        assertTrue(result.ok);
    }


}
