package com.yassine.mycity.world;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests für das Scoring System
 */
public class ScoringTest {

    private Board board;

    @BeforeEach
    public void setUp() {
        board = new Board(11, 11, -1);
    }

    // Test 1: Leeres Board
    @Test
    public void testEmptyBoardScore() {
        Board.ScoreTally tally = board.tallyScore();
        assertEquals(0, tally.trees);
        assertEquals(0, tally.rocks);
        assertEquals(121, tally.emptyGrass);
    }

    // Test 2: Ein Baum
    @Test
    public void testSingleTreeScore() {
        board.setOccupied(5, 5, true);
        board.setTree(5, 5, true);
        
        Board.ScoreTally tally = board.tallyScore();
        assertEquals(1, tally.trees);
        assertEquals(0, tally.rocks);
        assertEquals(120, tally.emptyGrass);
    }

    // Test 3: Ein Stein
    @Test
    public void testSingleRockScore() {
        board.setOccupied(5, 5, true);
        board.setRock(5, 5, true);
        
        Board.ScoreTally tally = board.tallyScore();
        assertEquals(0, tally.trees);
        assertEquals(1, tally.rocks);
        assertEquals(120, tally.emptyGrass);
    }

    // Test 4: Mehrere Objekte
    @Test
    public void testMixedScore() {
        board.setOccupied(0, 0, true);
        board.setTree(0, 0, true);
        
        board.setOccupied(1, 1, true);
        board.setRock(1, 1, true);
        
        Board.ScoreTally tally = board.tallyScore();
        assertEquals(1, tally.trees);
        assertEquals(1, tally.rocks);
        assertEquals(119, tally.emptyGrass);
    }

    // Test 5: Nicht-Gras Terrain ignoriert
    @Test
    public void testNonGrassTerrainIgnored() {
        board.setTerrain(5, 5, Terrain.MOUNTAIN);
        board.setOccupied(5, 5, true);
        board.setTree(5, 5, true);
        
        Board.ScoreTally tally = board.tallyScore();
        assertEquals(0, tally.trees);
        assertEquals(0, tally.rocks);
        assertEquals(120, tally.emptyGrass);  // 121 - 1 occupied (MOUNTAIN) = 120 GRASS unoccupied
    }
}
