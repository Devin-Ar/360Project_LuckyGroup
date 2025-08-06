package drippyspelunk.model.dungeon;

import java.util.Random;

/**
 * Generation logic for the dungeon's room layout.
 *
 * @author Devin Arroyo
 * @author Mark Malyshev
 * @version 1.4
 */
public class DungeonCrawlerLabyrinthGenerator {

    private static final int EMPTY_CELL = 0;
    private static final int HALLWAY = 1;
    private static final int BLANK_ROOM = 2;
    private static final int BLANK_ROOM_TO_PILLAR = 3;
    private static final int PILLAR_ROOM = 4;
    private static final int TRAP_ROOM = 5;
    private static final int POTION_ROOM = 6;
    private static final int BOMB_ROOM = 7;
    private static final int MONSTER_ROOM = 8;
    private static final int STARTING_ROOM = 9;
    private static final int ENDING_ROOM = 10;

    private final Random random = new Random();

    public int[][] generateGridPillars(int[][] theGrid, int theStartingPosX, int theStartingPosY, int thePillarAmount) {
        int startI = theStartingPosX;
        int startJ = theStartingPosY;


        generateGrid(theGrid, startI, startJ, -2);
        for (int p = 0; p < thePillarAmount; p++) {
            startI = random.nextInt((theGrid.length - 2) / 2) * 2; // random point
            startJ = random.nextInt((theGrid[1].length - 2) / 2) * 2; // random point


            theGrid[startI][startJ] = 4;
            generateGrid(theGrid, startI, startJ, 2);
            theGrid[startI][startJ] = 4;
        }


        return theGrid;
    }
    //Display the Dungeon as an array


    public void generateGrid(int[][] theGrid, int theStartingPosX, int theStartingPosY, int theGoalValue) {

        int i = theStartingPosX;
        int j = theStartingPosY;
        int ii = theStartingPosX;
        int jj = theStartingPosY;
        int prevI = i;
        int prevJ = j;

        while (true) {

            int direction = random.nextInt(4) + 1; // 1-4


            switch (direction) {
                case 1:
                    ii = i + 1;
                    i = ii + 1;
                    break;
                case 2:
                    jj = j + 1;
                    j = jj + 1;
                    break;
                case 3:
                    ii = i - 1;
                    i = ii - 1;
                    break;
                case 4:
                    jj = j - 1;
                    j = jj - 1;
                    break;
            }


            // Check boundaries
            if (i < 0 || i >= theGrid.length || j < 0 || j >= theGrid[0].length) { //Returns the iterator somewhere back to the path
                while (true) {
                    if (theGoalValue == -2) {
                        int backTrackI = random.nextInt(theGrid.length / 2) * 2;
                        int backTrackJ = random.nextInt(theGrid.length / 2) * 2;

                        i = backTrackI;
                        ii = backTrackI;
                        j = backTrackJ;
                        jj = backTrackJ;
                        if (theGrid[i][j] == 2) {
                            break;
                        }
                    } else {
                        i = prevI;
                        ii = prevI;
                        j = prevJ;
                        jj = prevJ;
                        break;
                    }
                }

                continue; // Try another direction
            }

            if (theGrid[i][j] == theGoalValue) {
                theGrid[ii][jj] = 1;
                break;
            } else {
                if (theGoalValue == -2) {
                    theGrid[ii][jj] = 1;
                    theGrid[i][j] = 2;
                } else {
                    theGrid[ii][jj] = 1;
                    theGrid[i][j] = 3;
                }

            }
            ii = i;
            jj = j;

            prevI = i;
            prevJ = j;
        }
    }


    public void populateRooms(int theTraps, int thePotions, int theBombs, int theMonsters, int[][] theGrid) {
        int[] types = {theTraps, thePotions, theBombs, theMonsters};
        int randI;
        int randJ;
        for (int t = 0; t < types.length; t++) {
            for (int r = 0; r < types[t]; r++) {
                do {
                    randI = random.nextInt(theGrid.length / 2) * 2;
                    randJ = random.nextInt(theGrid.length / 2) * 2;
                } while (theGrid[randI][randJ] != 2 && theGrid[randI][randJ] != 3);
                theGrid[randI][randJ] = t + 5;

            }
        }
    }

    //Display the Dungeon as ASCII art
    public void asciiGrid(int[][] Grid) {
        StringBuilder line1 = new StringBuilder();
        StringBuilder line2 = new StringBuilder();
        StringBuilder line3 = new StringBuilder();


        String Horizontal_Hallway = "═══";
        String Vertical_Hallway = "  ║  ";
        String Empty_Room = "     ";
        String Empty_Hallway = "   ";

        for (int i = 0; i < Grid.length; i++) { // Outer loop for rows

            //first row, rooms
            if (i % 2 == 0) {
                for (int j = 0; j < Grid[i].length; j++) { // Inner loop for columns
                    // even j means rooms
                    if (j % 2 == 0) {
                        if (Grid[i][j] == EMPTY_CELL) {
                            line1.append(Empty_Room);
                            line2.append(Empty_Room);
                            line3.append(Empty_Room);
                        }
                        if (Grid[i][j] == BLANK_ROOM) {
                            line1.append("┌───┐");
                            line2.append("│   │");
                            line3.append("└───┘");
                        }
                        if (Grid[i][j] == BLANK_ROOM_TO_PILLAR) {
                            line1.append("┌───┐");
                            line2.append("│ + │");
                            line3.append("└───┘");
                        }
                        if (Grid[i][j] == PILLAR_ROOM) {
                            line1.append("┌───┐");
                            line2.append("│ P │");
                            line3.append("└───┘");
                        }
                        if (Grid[i][j] == TRAP_ROOM) {
                            line1.append("┌───┐");
                            line2.append("│ T │");
                            line3.append("└───┘");
                        }
                        if (Grid[i][j] == POTION_ROOM) {
                            line1.append("┌───┐");
                            line2.append("│ Q │");
                            line3.append("└───┘");
                        }
                        if (Grid[i][j] == BOMB_ROOM) {
                            line1.append("┌───┐");
                            line2.append("│ B │");
                            line3.append("└───┘");
                        }
                        if (Grid[i][j] == MONSTER_ROOM) {
                            line1.append("┌───┐");
                            line2.append("│ M │");
                            line3.append("└───┘");
                        }
                        if (Grid[i][j] == STARTING_ROOM) {
                            line1.append("┌───┐");
                            line2.append("│ S │");
                            line3.append("└───┘");
                        }
                        if (Grid[i][j] == ENDING_ROOM) {
                            line1.append("┌───┐");
                            line2.append("│ E │");
                            line3.append("└───┘");
                        }


                    } else { //odd j means hallways
                        if (Grid[i][j] == 0) {
                            line1.append(Empty_Hallway);
                            line2.append(Empty_Hallway);
                            line3.append(Empty_Hallway);
                        } else {
                            line1.append(Empty_Hallway);
                            line2.append(Horizontal_Hallway);
                            line3.append(Empty_Hallway);
                        }
                    }
                }
                System.out.println(line1); // 3 lines in each row
                System.out.println(line2);
                System.out.println(line3);
                line1 = new StringBuilder();
                line2 = new StringBuilder();
                line3 = new StringBuilder();

            } else { // odd i - vertical will be empty room or a vertical hallway
                for (int j = 0; j < Grid[i].length; j++) { // Inner loop for columns
                    if (j % 2 == 1) { //room
                        line1.append(Empty_Hallway);
                        line2.append(Empty_Hallway);
                    } else { //hallway

                        if (Grid[i][j] == 1) {
                            line1.append(Vertical_Hallway);
                            line2.append(Vertical_Hallway);
                        } else {
                            line1.append(Empty_Room);
                            line2.append(Empty_Room);
                        }
                    }
                }


                System.out.println(line1);
                System.out.println(line2);
                line1 = new StringBuilder();
                line2 = new StringBuilder();
            }
        }


        System.out.println(line1); // 3 lines in each row
        System.out.println(line2);
        System.out.println(line3);
    }


    public int sumGrid(int[][] Grid) {
        int sum = 1;
        for (int[] ints : Grid) { // Outer loop for rows
            for (int anInt : ints) { // Inner loop for columns
                sum += anInt;
            }
        }
        return sum;
    }
}

