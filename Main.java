public class Main {

    public static void main(String[] args){
        DungeonTest DT = new DungeonTest();
        int[][] Grid = new int[10][10];
        Grid[0][0] = -2;
        Grid = DT.generateGrid(Grid);
        Grid[0][0] = 9;
        Grid[6][6] = 8;
      DT.printGrid(Grid);
      System.out.println("Maze complete");

    }
}
