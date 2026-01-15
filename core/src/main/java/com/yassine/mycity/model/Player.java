package com.yassine.mycity.model;

import com.yassine.mycity.world.Board;
import com.yassine.mycity.world.BoardPatterns;

public class Player {
    public final String name;
    public final String color;
    public final Board board;
    public int score = 10;

    public Player(String name, String color) {
        this.name = name;
        this.color = color;
        this.board = new Board(11, 11, -1);
        BoardPatterns.paintClassic(board, 42L);
    }
}
