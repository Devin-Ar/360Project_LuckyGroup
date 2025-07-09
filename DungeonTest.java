import java.util.Random;

public class DungeonTest {
    final private Random random = new Random();


    public int[][] generateGrid(int[][] Grid){
        int i =6;
        int j =6;
        int ii =6;
        int jj =6;


        while(true){

            int direction = random.nextInt(4) + 1; // 1-4

            switch (direction){
                case 1:
                    ii=i+1;
                    i=ii+1;
                    break;
                case 2:
                    jj=j+1;
                    j=jj+1;
                    break;
                case 3:
                    ii=i-1;
                    i = ii-1;
                    break;
                case 4:
                    jj=j-1;
                    j=jj-1;
                    break;
            }
            // Check boundaries
            if (i < 0 || i >= Grid.length || j < 0 || j >= Grid[0].length) {
                i = 6;
                ii=6;
                j=6;
                jj=6;
                continue; // Try another direction
            }
            this.printGrid(Grid);
            System.out.println(); // Newline after each Grid



            if(Grid[i][j] <-1){
                Grid[ii][jj] = 1;
                break;
            }else{
                Grid[ii][jj] = 1;
                Grid[i][j] = 2  ;
            }
            ii = i;
            jj = j;
        }


        return Grid;
    }
    //Display the Dungeon

    public void printGrid(int[][] Grid){
        for (int i = 0; i <Grid.length; i++) { // Outer loop for rows
            for (int j = 0; j < Grid[i].length; j++) { // Inner loop for columns
                System.out.print(Grid[i][j] + " "); // Print element and a space
            }
            System.out.println(); // Newline after each row
        }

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