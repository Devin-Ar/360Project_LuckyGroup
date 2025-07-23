package Z_Other;

public class Main {

    public static void main(String[] args){
        DungeonTest DT = new DungeonTest();
        int grid_size_i = 20;
        int grid_size_j = 20;

        int starting_pos_x = 2;
        int starting_pos_y = 2;  //must be both even
        int ending_pos_x = 18;
        int ending_pos_y = 18;   //must be both even

        double room_percent = 0.8;  // between 1 and 0.01
        double dead_end_percent = 0.015; // between 1 and 0.01

        int traps = 3;
        int potions = 4;
        int bombs = 3;
        int monsters = 7;

        int pillar_amount = 4;

        int[][] Grid = new int[grid_size_i][grid_size_j];
        // Starting position
        Grid[ending_pos_x][ending_pos_y] = -2;

        // Map generated
        while(true) { //Generates maps until a relatively empty one appears
            Grid = new int[grid_size_i][grid_size_j];
            Grid[ending_pos_x][ending_pos_y] = -2;
            Grid = DT.generateGridPillars(Grid, starting_pos_x, starting_pos_y, pillar_amount);
            //DT.printGrid(Grid);
            //System.out.println(DT.sumGrid(Grid));
            if (DT.sumGrid(Grid) <= grid_size_i * grid_size_j * room_percent) {
                break;
            }
        }
        DT.populateRooms(traps, potions, bombs, monsters, Grid);
        // starting position relabeled
        Grid[ending_pos_x][ending_pos_y] = 10;
        // Ending Position
        Grid[starting_pos_x][starting_pos_y] = 9;
        //Prints the grid as an array of ints
      DT.printGrid(Grid);
      System.out.println("Maze complete");

      // Print the grid as an ASCII representation
      DT.asciiGrid(Grid);


    }
}
