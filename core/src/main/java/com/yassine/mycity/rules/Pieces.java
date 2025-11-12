package com.yassine.mycity.rules;

import java.util.Arrays;

public class Pieces {
    public static final Building O = new Building(Arrays.asList(
        new Cell(0,0), new Cell(1,0), new Cell(0,1), new Cell(1,1)
    ));
    public static final Building L = new Building(Arrays.asList(
        new Cell(0,0), new Cell(1,0), new Cell(2,0), new Cell(2,1)
    ));
    public static final Building I3 = new Building(Arrays.asList(
        new Cell(0,0), new Cell(1,0), new Cell(2,0)
    ));
    public static final Building T = new Building(Arrays.asList(
        new Cell(0,0), new Cell(1,0), new Cell(2,0), new Cell(1,1)
    ));

    public static final Building[] DECK = new Building[] { O, L, I3, T, L, O, I3, T };
}
