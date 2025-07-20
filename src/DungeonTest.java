import java.util.Random;

/**
 * Generates and manipulates dungeon grids with various room types and pathways.
 * Uses a coordinate system where rooms are placed at even indices and hallways at odd indices.
 *
 * <p><b>Grid Value Legend:</b>
 * <ul>
 *   <li>-2 = Temporary end point marker (converted to 10 later)</li>
 *   <li>0 = Empty cell</li>
 *   <li>1 = Hallway</li>
 *   <li>2 = Vacant room</li>
 *   <li>3 = Vacant room on path to pillar</li>
 *   <li>4 = Pillar room</li>
 *   <li>5 = Trap room</li>
 *   <li>6 = Potion room</li>
 *   <li>7 = Bomb room</li>
 *   <li>8 = Monster room</li>
 *   <li>9 = Starting room</li>
 *   <li>10 = Ending room</li>
 * </ul>
 */
public class DungeonTest {
    /** Shared random number generator for procedural generation */
    final private Random random = new Random();

    /**
     * Generates a dungeon grid with pillars and connecting pathways.
     *
     * @param Grid The 2D grid to modify (must be properly initialized)
     * @param starting_pos_x Starting x-coordinate (must be even)
     * @param starting_pos_y Starting y-coordinate (must be even)
     * @param pillar_amount Number of pillars to place
     * @return Modified grid with pillars and pathways
     *
     * @implNote Execution flow:
     * 1. Creates initial pathways from start to temporary end point (-2)
     * 2. Places specified number of pillars at random even coordinates
     * 3. Generates paths from main pathway to each pillar
     * 4. Preserves pillar rooms (value 4) after path generation
     */
    public int[][] generateGridPillars(int[][] Grid, int starting_pos_x, int starting_pos_y, int pillar_amount) {
        int startI = starting_pos_x; //must be even
        int startJ = starting_pos_y; //must be even

        // Generate initial pathways from start to temporary end point
        this.generateGrid(Grid, startI, startJ, -2);

        // Place each pillar and connect to main pathway
        for (int p = 0; p < pillar_amount; p++) {
            this.printGrid(Grid);
            // Random even coordinates within safe bounds
            startI = random.nextInt((Grid.length - 2) / 2) * 2;
            startJ = random.nextInt((Grid[1].length - 2) / 2) * 2;

            // Set pillar and generate connecting paths
            Grid[startI][startJ] = 4;
            this.generateGrid(Grid, startI, startJ, 2);
            // Reset to pillar after path generation
            Grid[startI][startJ] = 4;
        }

        return Grid;
    }

    /**
     * Generates pathways using random walk algorithm from start to target value.
     *
     * @param Grid The 2D grid to modify
     * @param starting_pos_x Starting x-coordinate (must be even)
     * @param starting_pos_y Starting y-coordinate (must be even)
     * @param goal_value Target value to find (-2 for special end point behavior)
     * @return Modified grid with generated pathways
     *
     * @implNote Movement rules:
     * - Always moves 2 cells at a time (room-to-room)
     * - Marks intermediate cell as hallway (value 1)
     * - When goal_value is -2: marks rooms as 2 (Vacant)
     * - Otherwise marks rooms as 3 (path to pillar)
     */
    public int[][] generateGrid(int[][] Grid, int starting_pos_x, int starting_pos_y, int goal_value) {
        int startI = starting_pos_x; //must be even
        int startJ = starting_pos_y; //must be even

        // Current and intermediate positions
        int i = startI;
        int j = startJ;
        int ii = startI;
        int jj = startJ;

        // Previous position for backtracking
        int prevI = i;
        int prevJ = j;

        while (true) {
            // Random direction (1=right, 2=down, 3=left, 4=up)
            int direction = random.nextInt(4) + 1;

            // Calculate new positions (2 steps in direction)
            switch (direction) {
                case 1: // Right
                    ii = i + 1; // Hallway position
                    i = ii + 1; // Next room position
                    break;
                case 2: // Down
                    jj = j + 1;
                    j = jj + 1;
                    break;
                case 3: // Left
                    ii = i - 1;
                    i = ii - 1;
                    break;
                case 4: // Up
                    jj = j - 1;
                    j = jj - 1;
                    break;
            }

            // Boundary check - reset position if out of bounds
            if (i < 0 || i >= Grid.length || j < 0 || j >= Grid[0].length) {
                if (goal_value == -2) {
                    // For end point generation, jump to random valid vacant room
                    while (true) {
                        int backTrackI = random.nextInt(Grid.length / 2) * 2;
                        int backTrackJ = random.nextInt(Grid.length / 2) * 2;

                        i = backTrackI;
                        ii = backTrackI;
                        j = backTrackJ;
                        jj = backTrackJ;
                        if (Grid[i][j] == 2) {
                            break;
                        }
                    }
                } else {
                    // Otherwise backtrack to previous position
                    i = prevI;
                    ii = prevI;
                    j = prevJ;
                    jj = prevJ;
                }
                continue; // Try another direction
            }

            // Check if reached goal
            if (Grid[i][j] == goal_value) {
                Grid[ii][jj] = 1; // Mark hallway
                break;
            } else {
                // Mark pathway based on goal type
                Grid[ii][jj] = 1; // Hallway
                Grid[i][j] = (goal_value == -2) ? 2 : 3; // Room type
            }

            // Update tracking variables
            ii = i;
            jj = j;
            prevI = i;
            prevJ = j;
        }

        return Grid;
    }

    /**
     * Populates a dungeon grid with specified quantities of special rooms (traps, potions, bombs, monsters).
     * Rooms are placed randomly in valid empty room spaces (marked as 2 or 3 in the grid).
     *
     * <p><b>Room Type Mapping:</b>
     * <ul>
     *   <li>Traps → Value 5</li>
     *   <li>Potions → Value 6</li>
     *   <li>Bombs → Value 7</li>
     *   <li>Monsters → Value 8</li>
     * </ul>
     *
     * @param traps    Number of trap rooms to place (must be ≥ 0)
     * @param potions  Number of potion rooms to place (must be ≥ 0)
     * @param bombs    Number of bomb rooms to place (must be ≥ 0)
     * @param monsters Number of monster rooms to place (must be ≥ 0)
     * @param Grid     The 2D dungeon grid to populate (modified in-place)
     * @return The modified grid (same reference as input Grid)
     *
     * @implNote Placement algorithm:
     * 1. Only places rooms at even indices (room locations)
     * 2. Requires rooms to be marked as 2 (empty) or 3 (empty with pillar marker)
     * 3. Uses random sampling with replacement until valid location found
     */
    public int[][] populateRooms(int traps, int potions, int bombs, int monsters, int[][] Grid) {
        // Bundle all room type counts into an array for unified processing
        int[] types = {traps, potions, bombs, monsters};

        // Variables for random room coordinates
        int randI;
        int randJ;

        // Process each room type (t=0:traps, t=1:potions, etc.)
        for (int t = 0; t < types.length; t++) {
            // Place the specified quantity of current room type
            for (int r = 0; r < types[t]; r++) {
                // Keep searching until valid room location found
                while (true) {
                    // Generate random even indices (room locations only)
                    // Grid.length/2 ensures we stay within bounds for even indices
                    randI = random.nextInt(Grid.length / 2) * 2;
                    randJ = random.nextInt(Grid[0].length / 2) * 2;

                    // Check if location is valid empty room (2) or empty with pillar marker (3)
                    if (Grid[randI][randJ] == 2 || Grid[randI][randJ] == 3) {
                        break;  // Exit infinite loop when valid spot found
                    }
                }

                // Assign room type (5-8 maps to trap-potion-bomb-monster)
                Grid[randI][randJ] = t + 5;
            }
        }

        return Grid;  // Return modified grid (same reference as input)
    }

    /**
     * Prints a 2D grid in a human-readable matrix format to standard output.
     * Each element is followed by a space, and each row is printed on a new line.
     *
     * <p>Example Output for grid {{1,2},{3,4}}:
     * <pre>
     * 1 2
     * 3 4
     * </pre>
     *
     * @param Grid The 2D integer array to be printed.
     *             Null-safe (will throw NullPointerException if null).
     *             Handles jagged arrays (rows with varying lengths).
     */
    public void printGrid(int[][] Grid) {
        // Iterate through each row of the grid
        for (int i = 0; i < Grid.length; i++) { // Outer loop for rows

            // Iterate through each column in the current row
            for (int j = 0; j < Grid[i].length; j++) { // Inner loop for columns

                // Print current element followed by space
                System.out.print(Grid[i][j] + " ");
            }

            // Move to new line after completing each row
            System.out.println();
        }
    }

    /**
     * Renders a dungeon grid as ASCII art. The method interprets a 2D integer array
     * representing dungeon rooms and hallways, converting each cell into a 3-line
     * ASCII representation. Rooms are represented at even row/column indices, while
     * hallways are represented at odd indices.
     *
     * <p>The grid follows these conventions:
     * <ul>
     *   <li>Rows with even indices (0, 2, 4...) render horizontal room/hallway lines</li>
     *   <li>Rows with odd indices (1, 3, 5...) render vertical hallway connections</li>
     *   <li>Columns follow the same even/room, odd/hallway pattern within each row</li>
     * </ul>
     *
     * <p>Room type interpretation based on grid values:
     * <pre>
     *   0: Empty space         2: Empty room       3: Room with pillar marker
     *   4: Pillar room         5: Trap room        6: Potion room (Q)
     *   7: Bomb room (B)       8: Monster room (M) 9: Starting room (S)
     *   10: Ending room (E)    1: Vertical hallway (only in odd rows)
     * </pre>
     *
     * <p>Output consists of multiple lines building a grid where:
     * <ul>
     *   <li>Each even-indexed row generates 3 output lines</li>
     *   <li>Each odd-indexed row generates 2 output lines</li>
     *   <li>Hallways are represented as horizontal ("═══") or vertical ("  ║  ") connections</li>
     * </ul>
     *
     * Example output snippet:
     * <pre>
     * ┌───┐   ┌───┐
     * │ S │═══│   │
     * └───┘   └───┘
     *   ║       ║
     *   ║       ║
     * </pre>
     *
     * @param Grid 2D integer array representing dungeon layout where:
     *             - First dimension: Row index (0-based)
     *             - Second dimension: Column index (0-based)
     *             - Values must follow the encoding specified above
     */
    public void asciiGrid(int[][] Grid) {
        // Create three StringBuilders to construct the three lines needed for each row of rooms
        StringBuilder line1 = new StringBuilder("");
        StringBuilder line2 = new StringBuilder("");
        StringBuilder line3 = new StringBuilder("");


        // Define ASCII art elements for dungeon components:
        String Horizontal_Hallway = "═══";  // Horizontal hallway connection
        String Vertical_Hallway = "  ║  ";  // Vertical hallway connection
        String Empty_Room = "     ";        // Empty space where no room exists
        String Empty_Hallway = "   ";       // Empty space for missing hallway


        // Iterate through each row of the grid (outer loop)
        for (int i = 0; i < Grid.length; i++) { // Outer loop for rows

            // Handle even-indexed rows (actual room rows with potential horizontal hallways)
            if (i % 2 == 0) {
                // Process each column in current row
                for (int j = 0; j < Grid[i].length; j++) { // Inner loop for columns
                    // Even columns represent rooms (0,2,4,...)
                    if (j % 2 == 0) {
                        // Handle different room types based on grid value:
                        if (Grid[i][j] == 0) { // Empty space
                            line1.append(Empty_Room);
                            line2.append(Empty_Room);
                            line3.append(Empty_Room);
                        }
                        if (Grid[i][j] == 2) { // Vacant room
                            line1.append("┌───┐");
                            line2.append("│   │");
                            line3.append("└───┘");
                        }
                        if (Grid[i][j] == 3) { // Vacant room ont the path to pillar
                            line1.append("┌───┐");
                            line2.append("│ + │");
                            line3.append("└───┘");
                        }
                        if (Grid[i][j] == 4) { // Pillar room
                            line1.append("┌───┐");
                            line2.append("│ P │");
                            line3.append("└───┘");
                        }
                        if (Grid[i][j] == 5) { // Trap room
                            line1.append("┌───┐");
                            line2.append("│ T │");
                            line3.append("└───┘");
                        }
                        if (Grid[i][j] == 6) { // Potion room
                            line1.append("┌───┐");
                            line2.append("│ Q │");
                            line3.append("└───┘");
                        }
                        if (Grid[i][j] == 7) { // Bomb room
                            line1.append("┌───┐");
                            line2.append("│ B │");
                            line3.append("└───┘");
                        }
                        if (Grid[i][j] == 8) {  // Monster Room
                            line1.append("┌───┐");
                            line2.append("│ M │");
                            line3.append("└───┘");
                        }
                        if (Grid[i][j] == 9) {  //Starting Room
                            line1.append("┌───┐");
                            line2.append("│ S │");
                            line3.append("└───┘");
                        }
                        if (Grid[i][j] == 10) {  //Ending Room
                            line1.append("┌───┐");
                            line2.append("│ E │");
                            line3.append("└───┘");
                        }


                    } else { /// Odd columns represent horizontal hallways between rooms
                        if (Grid[i][j] == 0) { // No hallway connection
                            line1.append(Empty_Hallway);
                            line2.append(Empty_Hallway);
                            line3.append(Empty_Hallway);
                        } else { // Active horizontal hallway
                            line1.append(Empty_Hallway);      // Blank space above hallway
                            line2.append(Horizontal_Hallway); // Actual hallway
                            line3.append(Empty_Hallway);      // Blank space below hallway
                        }
                    }
                }
                // Print the three accumulated lines for this room row
                System.out.println(line1);
                System.out.println(line2);
                System.out.println(line3);

                // Reset builders for next row
                line1 = new StringBuilder("");
                line2 = new StringBuilder("");
                line3 = new StringBuilder("");

            } else { // Handle odd-indexed rows (vertical hallway connections between room rows)
                for (int j = 0; j < Grid[i].length; j++) { // Process each column
                    if (j % 2 == 1) { // Room positions (not used in vertical connection rows)
                        // Add empty spaces since rooms aren't rendered in these rows
                        line1.append(Empty_Hallway);
                        line2.append(Empty_Hallway);
                    } else { // Hallway positions for vertical connections

                        if (Grid[i][j] == 1) { // Active vertical hallway
                            line1.append(Vertical_Hallway);
                            line2.append(Vertical_Hallway);
                        } else { // No vertical connection
                            line1.append(Empty_Room);
                            line2.append(Empty_Room);
                        }
                    }
                }

                // Print the two accumulated lines for vertical connections
                System.out.println(line1);
                System.out.println(line2);

                // Reset builders for next row
                line1 = new StringBuilder("");
                line2 = new StringBuilder("");
            }
        }
        // Final print for any remaining data (typically empty but ensures completeness)
        System.out.println(line1);
        System.out.println(line2);
        System.out.println(line3);
        // Do we need this redundant row of line clears/?
        line1 = new StringBuilder("");
        line2 = new StringBuilder("");
        line3 = new StringBuilder("");
    }

    /**
     * Calculates the sum of all elements in a 2D grid. The initial sum starts at 1,
     * then adds the value of every element in the grid. This means the returned sum
     * will always be at least 1 (even for empty grids) and increases based on grid values.
     *
     * <p>Example: For grid [[1,2],[3,4]], calculation is 1 + 1 + 2 + 3 + 4 = 11
     *
     * @param Grid  2D integer array to be summed. Null-safe (will throw NullPointerException if null).
     * @return Total sum starting from 1 plus all grid elements. Returns 1 for empty grids.
     */
    public int sumGrid(int[][] Grid) {
        // Initialize sum to 1 (base value)
        int sum = 1;

        // Iterate through each row in the grid
        for (int i = 0; i < Grid.length; i++) { // Outer loop for rows

            // Iterate through each column in the current row
            for (int j = 0; j < Grid[i].length; j++) { // Inner loop for columns

                // Add current grid element's value to running total
                sum += Grid[i][j];
            }
        }

        // Return final calculated sum (base 1 + all elements)
        return sum;
    }
}