package com.yassine.mycity.world;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Einfache Unit Tests für die Board Klasse
//mit hilfe Lisa K.I!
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


}
