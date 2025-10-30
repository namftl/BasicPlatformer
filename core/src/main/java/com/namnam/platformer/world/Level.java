package com.namnam.platformer.world;

public class Level {
    public static final int TILE_EMPTY = 0;
    public static final int TILE_SOLID = 1;

    private int[][] tiles;
    private int width;
    private int height;

    public Level(int levelNumber) {
        // For now, hardcode 4 simple levels
        loadLevel(levelNumber);
    }

    private void loadLevel(int levelNumber) {
        switch (levelNumber) {
            case 1:
                loadLevel1();
                break;
            case 2:
                loadLevel2();
                break;
            case 3:
                loadLevel3();
                break;
            case 4:
                loadLevel4();
                break;
            default:
                loadLevel1();
        }
    }

    private void loadLevel1() {
        // Simple flat ground
        width = 30;
        height = 20;
        tiles = new int[width][height];

        // Ground floor
        for (int x = 0; x < width; x++) {
            tiles[x][0] = TILE_SOLID;
            tiles[x][1] = TILE_SOLID;
        }

        // A few platforms
        for (int x = 5; x < 10; x++) {
            tiles[x][5] = TILE_SOLID;
        }

        for (int x = 15; x < 20; x++) {
            tiles[x][8] = TILE_SOLID;
        }
    }

    private void loadLevel2() {
        // Stairs going up
        width = 30;
        height = 20;
        tiles = new int[width][height];

        for (int x = 0; x < width; x++) {
            tiles[x][0] = TILE_SOLID;
        }

        // Create stairs
        for (int i = 0; i < 10; i++) {
            for (int y = 0; y <= i; y++) {
                tiles[5 + i][3 + y] = TILE_SOLID;
            }
        }
    }

    private void loadLevel3() {
        // Wide platforms
        width = 40;
        height = 20;
        tiles = new int[width][height];

        for (int x = 0; x < width; x++) {
            tiles[x][0] = TILE_SOLID;
        }

        // Scattered platforms
        for (int x = 8; x < 15; x++) tiles[x][6] = TILE_SOLID;
        for (int x = 18; x < 23; x++) tiles[x][10] = TILE_SOLID;
        for (int x = 28; x < 35; x++) tiles[x][7] = TILE_SOLID;
    }

    private void loadLevel4() {
        // Long level to test camera
        width = 60;
        height = 20;
        tiles = new int[width][height];

        for (int x = 0; x < width; x++) {
            tiles[x][0] = TILE_SOLID;
        }

        // Random platforms throughout
        for (int x = 10; x < 50; x += 8) {
            for (int i = 0; i < 5; i++) {
                tiles[x + i][(x / 4) % 10 + 3] = TILE_SOLID;
            }
        }
    }

    public int getTile(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return TILE_EMPTY;
        }
        return tiles[x][y];
    }

    public boolean isSolid(int x, int y) {
        return getTile(x, y) == TILE_SOLID;
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
}
