package com.yassine.mycity.world;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

//Unit Tests für die Board Klasse
//mit hilfe von Lisa K.I!
public class BoardTest {

    private Board board;

    // Vor jedem Test wird ein neues Board erstellt
    @BeforeEach
    public void setUp() {
        board = new Board(10, 10, -1);
    }

    // Test 1: Überprüfe, dass das Board mit den richtigen Dimensionen erstellt wird
    @Test
    public void testBoardInitialization() {
        assertEquals(10, board.cols);
        assertEquals(10, board.rows);
    }

    // Test 2: Überprüfe, dass alle Felder am Anfang Gras sind
    @Test
    public void testDefaultTerrainIsGrass() {
        assertEquals(Terrain.GRASS, board.getTerrain(0, 0));
        assertEquals(Terrain.GRASS, board.getTerrain(5, 5));
        assertEquals(Terrain.GRASS, board.getTerrain(9, 9));
    }

    // Test 3: Überprüfe, ob Positionen korrekt validiert werden
    @Test
    public void testIsInside() {
        assertTrue(board.isInside(0, 0));
        assertTrue(board.isInside(5, 5));
        assertFalse(board.isInside(-1, 0)); //should return false
        assertFalse(board.isInside(10, 0));
    }

    // Test 4: Überprüfe Baum-Funktionen
    @Test
    public void testSetTree() {
        board.setTree(2, 3, true);
        assertTrue(board.hasTree(2, 3));
    }

    // Test 5: Überprüfe Stein-Funktionen
    @Test
    public void testSetRock() {
        board.setRock(4, 5, true);
        assertTrue(board.hasRock(4, 5));
    }

    // Test 6: Baum und Stein können nicht gleichzeitig auf einem Feld sein
    @Test
    public void testTreeAndRockMutualExclusion() {
        board.setTree(2, 2, true);
        board.setRock(2, 2, true);
        
        assertFalse(board.hasTree(2, 2)); // Baum sollte entfernt sein
        assertTrue(board.hasRock(2, 2));  // Stein sollte da sein
        
        board.setTree(2, 2, true);
        assertTrue(board.hasTree(2, 2));  // Baum sollte da sein
        assertFalse(board.hasRock(2, 2)); // Stein sollte entfernt sein
    }

    // Test 7: Terrain ändern
    @Test
    public void testSetTerrain() {
        board.setTerrain(3, 3, Terrain.MOUNTAIN);
        assertEquals(Terrain.MOUNTAIN, board.getTerrain(3, 3));
        
        board.setTerrain(3, 3, Terrain.FOREST);
        assertEquals(Terrain.FOREST, board.getTerrain(3, 3));
    }

     // Test 8: Occupied Funktionen
    @Test
    public void testOccupied() {
        assertFalse(board.isOccupied(5, 5));
        
        board.setOccupied(5, 5, true);
        assertTrue(board.isOccupied(5, 5));
        
        board.setOccupied(5, 5, false);
        assertFalse(board.isOccupied(5, 5));
    }

    // Test 9: Clear Occupied
    @Test
    public void testClearOccupied() {
        board.setOccupied(1, 1, true);
        board.setOccupied(2, 2, true);
        board.setOccupied(3, 3, true);
        
        board.clearOccupied();
        
        assertFalse(board.isOccupied(1, 1));
        assertFalse(board.isOccupied(2, 2));
        assertFalse(board.isOccupied(3, 3));
    }

    // Test 10: River Path setzen und abrufen
    @Test
    public void testRiverPath() {
        java.util.List<int[]> path = new java.util.ArrayList<>();
        path.add(new int[]{5, 0});
        path.add(new int[]{5, 11});
        
        board.setRiverPath(path);
        
        assertNotNull(board.getRiverPath());
        assertEquals(2, board.getRiverPath().size());
    }

    // Test 11: Score Tally - nur Bäume
    @Test
    public void testScoreTallyTrees() {
        board.setTree(1, 1, true);
        board.setTree(2, 2, true);
        board.setTree(3, 3, true);
        
        board.setOccupied(1, 1, true);
        board.setOccupied(2, 2, true);
        board.setOccupied(3, 3, true);
        
        Board.ScoreTally tally = board.tallyScore();
        assertEquals(3, tally.trees);
    }

    // Test 12: Score Tally - nur Steine
    @Test
    public void testScoreTallyRocks() {
        board.setRock(1, 1, true);
        board.setRock(2, 2, true);
        
        board.setOccupied(1, 1, true);
        board.setOccupied(2, 2, true);
        
        Board.ScoreTally tally = board.tallyScore();
        assertEquals(2, tally.rocks);
    }

}
