package view;

public class Room {

    private String contents; //so far this is an int, maybe this should continue to be an int;

    private Room northNeighbor;
    private Room eastNeighbor;
    private Room southNeighbor;
    private Room westNeighbor;

    private boolean isExplored;


    private Room(){
        this.contents = "";
        this.northNeighbor = null;
        this.southNeighbor = null;
        this.eastNeighbor = null;
        this.westNeighbor = null;
        this.isExplored = false;

    }



}
