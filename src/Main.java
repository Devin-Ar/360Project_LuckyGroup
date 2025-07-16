public class Main {

    public static void main(String[] args){
        DungeonTest DT = new DungeonTest();
        int grid_size_i = 50;
        int grid_size_j = 50;

        int starting_pos_x = 10;
        int starting_pos_y = 10;  //must be both even
        int ending_pos_x = 40;
        int ending_pos_y = 40;   //must be both even

        double room_percent = 0.4;  // between 1 and 0.01
        double dead_end_percent = 0.015; // between 1 and 0.01

        int pillar_amount = 10;

        int[][] Grid = new int[grid_size_i][grid_size_j];
        // Starting position
        Grid[ending_pos_x][ending_pos_y] = -2;

        // Map generated
        while(true) { //Generates maps until a relatively empty one appears
            Grid = new int[grid_size_i][grid_size_j];
            Grid[ending_pos_x][ending_pos_y] = -2;
            Grid = DT.generateGridPillars(Grid, starting_pos_x, starting_pos_y, pillar_amount);
            //DT.printGrid(Grid);
            System.out.println(DT.sumGrid(Grid));
            if (DT.sumGrid(Grid) <= grid_size_i * grid_size_j * room_percent) {
                break;
            }
        }
        // starting position relabeled
        Grid[ending_pos_x][ending_pos_y] = 9;
        // Ending Position
        Grid[starting_pos_x][starting_pos_y] = 8;
        //Prints the grid as an array of ints
      DT.printGrid(Grid);
      System.out.println("Maze complete");

      // Print the grid as an ASCII representation
      DT.asciiGrid(Grid);


    }
}
