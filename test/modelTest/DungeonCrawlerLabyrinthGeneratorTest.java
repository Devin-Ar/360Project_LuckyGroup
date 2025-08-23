package modelTest;

import drippyspelunk.model.dungeon.DungeonCrawlerLabyrinthGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Simple tests for DungeonCrawlerLabyrinthGenerator methods.
 * Each test is intentionally small and checks a single behavior/property.
 */
class DungeonCrawlerLabyrinthGeneratorTest {

    private DungeonCrawlerLabyrinthGenerator generator;

    @BeforeEach
    void setUp() {
        generator = new DungeonCrawlerLabyrinthGenerator();
    }

    @Test
    void testSumGridAndInnerSumGrid() {
        // sumGrid initializes sum to 1 then adds every cell: expected = 1 + (1+2+3+4) = 11
        int[][] grid = {
                {1, 2},
                {3, 4}
        };
        assertEquals(11, generator.sumGrid(grid), "sumGrid should add all cells (plus 1)");
        // innerSumGrid only adds values equal to 2 (starts at 1): expected = 1 + 2 = 3
        assertEquals(3, generator.innerSumGrid(grid), "innerSumGrid should add only cells == 2 (plus 1)");
    }

    @Test
    void testInsertArrayCentersSmallGrid() {
        int[][] small = {
                {1, 2},
                {3, 4}
        };
        int bigSize = 6;
        int[][] big = generator.insertArray(small, bigSize);

        // verify dimensions and that small grid appears centered in the big grid
        assertEquals(bigSize, big.length);
        assertEquals(bigSize, big[0].length);

        int rowOffset = (bigSize - small.length) / 2;
        int colOffset = (bigSize - small[0].length) / 2;

        assertEquals(1, big[rowOffset][colOffset]);
        assertEquals(2, big[rowOffset][colOffset + 1]);
        assertEquals(3, big[rowOffset + 1][colOffset]);
        assertEquals(4, big[rowOffset + 1][colOffset + 1]);

        // check some outside cells remain default (0)
        assertEquals(0, big[0][0], "cells not part of small grid should remain 0");
        assertEquals(0, big[0][5], "cells not part of small grid should remain 0");
        assertEquals(0, big[5][0], "cells not part of small grid should remain 0");
        assertEquals(0, big[5][5], "cells not part of small grid should remain 0");

    }


    @Test
    void testAsciiGridMatchesExpected() {
        int[][] grid = {
                {9, 1, 2, 1, 2, 0},
                {0, 0, 1, 0, 1, 0},
                {10, 1, 3, 1, 4, 0},
                {0, 0, 1, 0, 1, 0},
                {13, 1, 5, 1, 6, 0},
                {0, 0, 0, 0, 0, 0}
        };

        String expected =
                        "┌───┐   ┌───┐   ┌───┐   \r\n" +
                        "│ S │═══│   │═══│   │   \r\n" +
                        "└───┘   └───┘   └───┘   \r\n" +
                        "          ║       ║     \r\n" +
                        "          ║       ║     \r\n" +
                        "┌───┐   ┌───┐   ┌───┐   \r\n" +
                        "│ E │═══│ 3 │═══│ 4 │   \r\n" +
                        "└───┘   └───┘   └───┘   \r\n" +
                        "          ║       ║     \r\n" +
                        "          ║       ║     \r\n" +
                        "┌───┐   ┌───┐   ┌───┐   \r\n" +
                        "│ P │═══│ 5 │═══│ 6 │   \r\n" +
                        "└───┘   └───┘   └───┘   \r\n" +
                        "                        \r\n" +
                        "                        \r\n" +
                        "\r\n" +
                        "\r\n" +
                        "\r\n";

        // Capture System.out
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        try {
            DungeonCrawlerLabyrinthGenerator generator = new DungeonCrawlerLabyrinthGenerator();
            generator.asciiGrid(grid);
        } finally {
            System.setOut(originalOut); // Always restore
        }

        assertEquals(expected, outContent.toString(), "Mismatch:\nExpected:\n" + expected + "\nActual:\n" + outContent.toString());
    }

    @Test
    void testGenerateGridCreatesHallwayAndRooms() {
        // generateGrid will mark hallway cells as 1 and room cells that are set to 2 when theGoalValue == -2.
        int size = 7;
        int[][] grid = new int[size][size];

        // Start in the center of the small grid
        int start = 2;
        grid[size-1][size-1] =-2;
        generator.generateGrid(grid, start, start, -2, 0);

        boolean foundHallway = false;
        boolean foundBlankRoom = false;

        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                if (grid[i][j] == 1) foundHallway = true;
                if (grid[i][j] == 2) foundBlankRoom = true;
            }
        }

        assertTrue(foundHallway, "generateGrid should produce at least one hallway cell (1)");
        assertTrue(foundBlankRoom, "generateGrid should produce at least one blank room cell (2)");
    }

    @Test
    void testGenerateGridPillarsSetsPillars() {
        // Use a small 8x8 grid. generateGridPillars will insert it into a big grid and place pillars
        int smallSize = 8;
        int[][] small = new int[smallSize][smallSize];
        int startPos = smallSize / 2; // 4

        small[smallSize/2][smallSize/2] = -2;
        int pillarAmount = 4;
        int bigSize = 16; // must be > smallSize and large enough for pillar positions

        int[][] result = generator.generateGridPillars(small, startPos, startPos, pillarAmount, bigSize,1);

        // Pillar locations are fixed in the method:
        // pillar_starts_I = {4,4, bigSize-4, bigSize-4}
        // pillar_starts_J = {4, bigSize-4, 4, bigSize-4}

        assertEquals(13, result[4][4], "first pillar should be labeled 13");
        assertEquals(14, result[4][bigSize - 4], "second pillar should be labeled 14");
        assertEquals(15, result[bigSize - 4][4], "third pillar should be labeled 15");
        assertEquals(16, result[bigSize - 4][bigSize - 4], "fourth pillar should be labeled 16");
        assertEquals(bigSize, result.length, "result grid should be of requested big size");
        assertEquals(bigSize, result[0].length);
    }
}
