package com.yassine.mycity.rules;

public final class Pieces {

    private Pieces() {}

    // 8 base shapes (placeholders) - replace later with exact My City shapes if you want
    private static final int[][] A = {{0,0},{1,0},{2,0},{3,0}};              // I4
    private static final int[][] B = {{0,0},{1,0},{0,1},{1,1}};              // O4
    private static final int[][] C = {{0,0},{1,0},{2,0},{1,1}};              // T4
    private static final int[][] D = {{0,0},{0,1}};              // L4
    private static final int[][] E = {{0,1},{1,1},{2,1},{2,0}};              // J4
    private static final int[][] F = {{0,1},{1,1},{1,0}};             // S4
    private static final int[][] G = {{0,1},{1,1},{1,0},{2,0}};              // Z4
    private static final int[][] H = {{0,0},{1,0},{1,1},{1,2},{0,2}};        // L5

    private static final int[][][] BASE_8 = { A, B, C, D, E, F, G, H };

    public static final Building[] YELLOW_8 = makeSet("Y", BASE_8);
    public static final Building[] RED_8    = makeSet("R", BASE_8);
    public static final Building[] BLUE_8   = makeSet("B", BASE_8);

    public static final Building[] ALL_24 = concat3(YELLOW_8, RED_8, BLUE_8);

    // ✅ Backward-compatibility so GameScreen keeps compiling:
    // Your UI uses Pieces.DECK.length. We keep it.
    public static final Building[] DECK = ALL_24;

    private static Building[] makeSet(String prefix, int[][][] base) {
        Building[] out = new Building[base.length];
        for (int i = 0; i < base.length; i++) {
            out[i] = new Building(prefix + (i + 1), base[i]);
        }
        return out;
    }

    private static Building[] concat3(Building[] a, Building[] b, Building[] c) {
        Building[] out = new Building[a.length + b.length + c.length];
        int k = 0;
        for (Building x : a) out[k++] = x;
        for (Building x : b) out[k++] = x;
        for (Building x : c) out[k++] = x;
        return out;
    }
}
