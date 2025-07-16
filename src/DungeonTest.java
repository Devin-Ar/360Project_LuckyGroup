import java.util.Random;

public class DungeonTest {
    final private Random random = new Random();


    public int[][] generateGridPillars(int[][] Grid, int starting_pos_x, int starting_pos_y, int pillar_amount) {
        int startI = starting_pos_x; //must be even
        int startJ = starting_pos_y; //must be even

        int[] Is = {20, 40, 4, 20};
        int[] Js = {4, 4, 20, 40};

        this.generateGrid(Grid,startI,startJ,-2);
        for(int p = 0; p < pillar_amount; p++) {
            this.printGrid(Grid);
            startI = random.nextInt((Grid.length-2)/2) *2; // random point
            startJ = random.nextInt((Grid[1].length-2)/2) *2; // random point
            //startI = Is[p];
            //startJ = Js[p];

            Grid[startI][startJ] = 5;
            this.generateGrid(Grid, startI, startJ, 2);
            Grid[startI][startJ] = 5;
        }

        return Grid;
    }
    //Display the Dungeon as an array


    public int[][] generateGrid(int[][] Grid, int starting_pos_x, int starting_pos_y, int goal_value) {
        int startI = starting_pos_x; //must be even
        int startJ = starting_pos_y; //must be even

        int i = startI;
        int j = startJ;
        int ii = startI;
        int jj = startJ;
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
            if (i < 0 || i >= Grid.length || j < 0 || j >= Grid[0].length) { //Returns the iterator somewhere back to the path
                while (true) {
                    if(goal_value == -2) {
                        int backTrackI = random.nextInt(Grid.length / 2) * 2;
                        int backTrackJ = random.nextInt(Grid.length / 2) * 2;

                        i = backTrackI;
                        ii = backTrackI;
                        j = backTrackJ;
                        jj = backTrackJ;
                        if (Grid[i][j] == 2) {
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

            if (Grid[i][j] == goal_value){
                Grid[ii][jj] = 1;
                break;
            } else {
                if(goal_value == -2) {
                    Grid[ii][jj] = 1;
                    Grid[i][j] = 2;
                } else{
                    Grid[ii][jj] = 1;
                    Grid[i][j] = 3;
                }

            }
            ii = i;
            jj = j;

            prevI = i;
            prevJ = j;
        }


        return Grid;
    }

    //Display the Dungeon as an array
    public void printGrid(int[][] Grid) {
        for (int i = 0; i < Grid.length; i++) { // Outer loop for rows
            for (int j = 0; j < Grid[i].length; j++) { // Inner loop for columns
                System.out.print(Grid[i][j] + " "); // Print element and a space
            }
            System.out.println(); // Newline after each row
        }
    }

    //Display the Dungeon as ASCII art
    public void asciiGrid(int[][] Grid) {
        StringBuilder line1 = new StringBuilder("");
        StringBuilder line2 = new StringBuilder("");
        StringBuilder line3 = new StringBuilder("");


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
                        if (Grid[i][j] == 0) {
                            line1.append(Empty_Room);
                            line2.append(Empty_Room);
                            line3.append(Empty_Room);
                        }
                        if (Grid[i][j] == 2) {
                            line1.append("┌───┐");
                            line2.append("│   │");
                            line3.append("└───┘");
                        }
                        if (Grid[i][j] == 3) {
                            line1.append("┌───┐");
                            line2.append("│ + │");
                            line3.append("└───┘");
                        }
                        if (Grid[i][j] == 8) {  //Starting Room
                            line1.append("┌───┐");
                            line2.append("│ S │");
                            line3.append("└───┘");
                        }
                        if (Grid[i][j] == 9) {  //Ending Room
                            line1.append("┌───┐");
                            line2.append("│ E │");
                            line3.append("└───┘");
                        }
                        if (Grid[i][j] == 5) {  //Ending Room
                            line1.append("┌───┐");
                            line2.append("│ P │");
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
                line1 = new StringBuilder("");
                line2 = new StringBuilder("");
                line3 = new StringBuilder("");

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
                line1 = new StringBuilder("");
                line2 = new StringBuilder("");
            }
        }


        System.out.println(line1); // 3 lines in each row
        System.out.println(line2);
        System.out.println(line3);
        line1 = new StringBuilder("");
        line2 = new StringBuilder("");
        line3 = new StringBuilder("");
    }


    public int sumGrid(int[][] Grid){
    int sum = 1;
        for (int i = 0; i < Grid.length; i++) { // Outer loop for rows
            for (int j = 0; j < Grid[i].length; j++) { // Inner loop for columns
                sum += Grid[i][j];
            }
        }
        return sum;
    }

}



//Generate a Dungeon

//Parameters:
// - amount of rooms
// - amount of mobs
// - amount of items
// - amount of pillars
// - amount of Traps?


//Constants
// Always have an entrance and an exit
// Always have a complete path to every room, to entrance or exit.