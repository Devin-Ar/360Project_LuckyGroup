public class Main {

    public static void main(String[] args){
        DungeonTest DT = new DungeonTest();
        int grid_size_i = 30;
        int grid_size_j = 30;

        int starting_pos_x = 2;
        int starting_pos_y = 2;  //must be both even
        int ending_pos_x = 22;
        int ending_pos_y = 22;   //must be both even

        int[][] Grid = new int[grid_size_i][grid_size_j];
        // Starting position
        Grid[ending_pos_x][ending_pos_y] = -2;

        // Map generated
        while(true) { //Generates maps until a relatively empty one appears
            Grid = new int[grid_size_i][grid_size_j];
            Grid[ending_pos_x][ending_pos_y] = -2;
            Grid = DT.generateGrid(Grid, starting_pos_x, starting_pos_y);
            DT.printGrid(Grid);
            System.out.println(DT.sumGrid(Grid));
            if (DT.sumGrid(Grid) <= grid_size_i * grid_size_j/2) {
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
