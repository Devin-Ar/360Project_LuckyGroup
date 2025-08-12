package drippyspelunk.model.dungeon;

import java.awt.Point;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

/**
 * Handles the logic for determining visible and visited rooms on the minimap.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.0
 */
public class MiniMapLogic {

    private final DungeonCrawlerLogic myLogic;
    private final Set<Integer> myVisitedRooms;
    private final Set<Integer> myVisibleRooms;
    private int[][] myDungeonGrid;
    private int myGridWidth;
    private int myGridHeight;
    private Point myCurrentRoomGridPosition;

    public MiniMapLogic(final DungeonCrawlerLogic theLogic) {
        myLogic = theLogic;
        myVisitedRooms = new HashSet<>();
        myVisibleRooms = new HashSet<>();
        myCurrentRoomGridPosition = new Point(-1, -1);
    }

    public void setDungeonGrid(final int[][] theGrid) {
        if (theGrid != null && theGrid.length > 0) {
            myDungeonGrid = theGrid;
            myGridHeight = theGrid.length;
            myGridWidth = theGrid[0].length;
        }
    }

    public void updateVisibility() {
        myVisibleRooms.clear();

        if (myLogic.getPlayer() == null || myLogic.getCurrentRoom() == null || myDungeonGrid == null) {
            return;
        }

        final int visionRange = myLogic.getPlayer().getVisionRange();
        final int currentRoomId = myLogic.getCurrentRoom().getRoomID();

        updateCurrentRoomPosition(currentRoomId);

        myVisitedRooms.add(currentRoomId);
        myVisibleRooms.add(currentRoomId);

        if (myCurrentRoomGridPosition.x != -1) {
            findConnectedRoomsWithinVision(myCurrentRoomGridPosition, visionRange);
        }
    }

    private void updateCurrentRoomPosition(final int theRoomId) {
        final Point position = findRoomPositionById(theRoomId);
        if (position != null) {
            myCurrentRoomGridPosition = position;
        }
    }

    private void findConnectedRoomsWithinVision(final Point theStartPos, final int theVisionRange) {
        final Queue<Point> queue = new LinkedList<>();
        final Set<Point> visited = new HashSet<>();
        final Queue<Integer> distanceQueue = new LinkedList<>();

        queue.add(theStartPos);
        distanceQueue.add(0);
        visited.add(theStartPos);

        while (!queue.isEmpty()) {
            final Point current = queue.poll();
            final int currentDistance = distanceQueue.poll();

            if (isRoom(current.x, current.y) && currentDistance <= theVisionRange) {
                if (currentDistance > 0) {
                    final int roomId = current.y * myGridWidth + current.x;
                    myVisibleRooms.add(roomId);
                }
            }

            if (currentDistance >= theVisionRange) {
                continue;
            }

            final int[][] directions = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};

            for (final int[] dir : directions) {
                final int newX = current.x + dir[0];
                final int newY = current.y + dir[1];
                final Point newPos = new Point(newX, newY);

                if (newX < 0 || newX >= myGridWidth || newY < 0 || newY >= myGridHeight || visited.contains(newPos)) {
                    continue;
                }

                if (myDungeonGrid[newY][newX] >= 1) { // Hallways and rooms
                    visited.add(newPos);
                    queue.add(newPos);

                    final int newDistance;
                    if (isRoom(newX, newY) && !isRoom(current.x, current.y)) {
                        newDistance = currentDistance + 1;
                    } else {
                        newDistance = currentDistance;
                    }

                    distanceQueue.add(newDistance);
                }
            }
        }
    }

    public boolean isHallwayLeadingToVisibleRoom(final int theX, final int theY) {
        final int[][] directions = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};

        for (final int[] dir : directions) {
            final int checkX = theX + dir[0];
            final int checkY = theY + dir[1];

            if (checkX >= 0 && checkX < myGridWidth && checkY >= 0 && checkY < myGridHeight) {
                if (isRoom(checkX, checkY)) {
                    final int roomId = checkY * myGridWidth + checkX;
                    if (myVisibleRooms.contains(roomId) || myVisitedRooms.contains(roomId)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public Point findRoomPositionById(final int theRoomId) {
        if (myDungeonGrid == null) {
            return null;
        }
        for (int y = 0; y < myGridHeight; y++) {
            for (int x = 0; x < myGridWidth; x++) {
                if (isRoom(x, y)) {
                    if (y * myGridWidth + x == theRoomId) {
                        return new Point(x, y);
                    }
                }
            }
        }
        return null;
    }

    public boolean isRoom(final int theX, final int theY) {
        return theX >= 0 && theX < myGridWidth && theY >= 0 && theY < myGridHeight && myDungeonGrid[theY][theX] >= 2;
    }

    public Set<Integer> getVisibleRooms() {
        return new HashSet<>(myVisibleRooms);
    }

    public Set<Integer> getVisitedRooms() {
        return new HashSet<>(myVisitedRooms);
    }

    public int[][] getDungeonGrid() {
        return myDungeonGrid;
    }

    public int getGridWidth() {
        return myGridWidth;
    }

    public int getGridHeight() {
        return myGridHeight;
    }

    public Point getCurrentRoomGridPosition() {
        return myCurrentRoomGridPosition;
    }
}