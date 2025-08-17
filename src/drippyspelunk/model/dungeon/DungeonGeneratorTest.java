package drippyspelunk.model.dungeon;

public class DungeonGeneratorTest{

    public static void main(String[] args) {


        DungeonCrawlerLabyrinthGenerator DT = new DungeonCrawlerLabyrinthGenerator();

        int[][] testGrid = {
                { 9, 1, 2, 1, 2, 0 },
                { 0, 0, 1, 0, 1, 0 },
                {10, 1, 3, 1, 4, 0 },
                { 0, 0, 1, 0, 1, 0 },
                {13, 1, 5, 1, 6, 0 },
                { 0, 0, 0, 0, 0, 0 }
        };

        DT.asciiGrid(testGrid);


        //This information will later be defined by the Difficulty setting
        int small_grid_size_i = 100;
        int small_grid_size_j = 100;
        int big_grid_size = 200;


        int starting_pos_x = 4; // will be random
        int starting_pos_y = 4;  //must be both even
        int ending_pos_x = 90;  //will be random
        int ending_pos_y = 90;   //must be both even
        double room_percent_inner = 0.2;  // between 1 and 0.01
        double room_percent = .4;  // between 1 and 0.3


        int pillar_amount = 4;
        for (int iter = 0; iter < 10; iter++) {
            int[][] Grid = new int[small_grid_size_i][small_grid_size_j];
            // Starting position
            Grid[ending_pos_x][ending_pos_y] = -2;

            // Map generated
            do { //Generates maps until a relatively empty one appears
                Grid = new int[small_grid_size_i][small_grid_size_j];
                Grid[ending_pos_x][ending_pos_y] = -2;
                Grid = DT.generateGridPillars(Grid, starting_pos_x, starting_pos_y, pillar_amount, big_grid_size, 1);
                Grid[ending_pos_x + 100][ending_pos_y + 100] = 10; //change this +10 to be the difference between small and big, divided by 2
                // Ending Position
                Grid[starting_pos_x + 100][starting_pos_y + 100] = 9;
                DT.asciiGrid(Grid);

            } while (!(DT.innerSumGrid(Grid) <= small_grid_size_i * small_grid_size_j * room_percent_inner &&
                    DT.sumGrid(Grid) <= big_grid_size * big_grid_size * room_percent));

            // starting position relabeled
            Grid[ending_pos_x + 100][ending_pos_y + 100] = 10; //change this +10 to be the difference between small and big, divided by 2
            // Ending Position
            Grid[starting_pos_x + 100][starting_pos_y + 100] = 9;
            //Grid = DT.insertArray(Grid, 40);
            DT.asciiGrid(Grid);
        }
    }


}
