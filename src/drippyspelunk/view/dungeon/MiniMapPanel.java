package drippyspelunk.view.dungeon;

import drippyspelunk.model.dungeon.DungeonCrawlerLogic;
import drippyspelunk.model.dungeon.Room;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Set;
import java.util.HashSet;
import java.util.Queue;
import java.util.LinkedList;

/**
 * Minimap panel that shows only connected rooms within vision range.
 * Uses pathfinding to determine which rooms are reachable within vision distance.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 2.0
 */
public class MiniMapPanel extends JPanel implements PropertyChangeListener {

    private final DungeonCrawlerLogic myLogic;
    private final Set<Integer> myVisitedRooms;
    private final Set<Integer> myVisibleRooms;
    private int[][] myDungeonGrid;
    private int myGridWidth;
    private int myGridHeight;

    // Track current room position for minimap
    private Point myCurrentRoomGridPosition;

    // Visual constants
    private static final int CELL_SIZE = 8;
    private static final int MARGIN = 2;

    // Colors
    private static final Color BACKGROUND_COLOR = new Color(20, 20, 30);
    private static final Color UNKNOWN_COLOR = new Color(40, 40, 50);
    private static final Color WALL_COLOR = new Color(80, 80, 90);
    private static final Color ROOM_COLOR = new Color(120, 120, 140);
    private static final Color CURRENT_ROOM_COLOR = new Color(255, 255, 100);
    private static final Color VISITED_ROOM_COLOR = new Color(160, 160, 180);
    private static final Color HALLWAY_COLOR = new Color(100, 100, 120);
    private static final Color PLAYER_COLOR = new Color(255, 50, 50);
    private static final Color STARTING_ROOM_COLOR = new Color(50, 255, 50);
    private static final Color ENDING_ROOM_COLOR = new Color(255, 50, 255);
    private static final Color PILLAR_ROOM_COLOR = new Color(150, 100, 200);

    public MiniMapPanel(int theWidth, int theHeight, DungeonCrawlerLogic theLogic) {
        myLogic = theLogic;
        myVisitedRooms = new HashSet<>();
        myVisibleRooms = new HashSet<>();
        myCurrentRoomGridPosition = new Point(20, 20);

        setPreferredSize(new Dimension(theWidth, theHeight));
        setBackground(BACKGROUND_COLOR);

        // Listen for room changes and player movement
        myLogic.addPropertyChangeListener(DungeonCrawlerLogic.CURRENT_ROOM_PROPERTY, this);
        myLogic.addPropertyChangeListener(DungeonCrawlerLogic.PLAYER_POSITION_PROPERTY, this);

        // Initialize the grid
        initializeGrid();
    }

    private void initializeGrid() {
        myGridWidth = 40;
        myGridHeight = 40;
        myDungeonGrid = new int[myGridHeight][myGridWidth];
    }

    /**
     * Sets the dungeon grid data from the generator
     */
    public void setDungeonGrid(int[][] grid) {
        if (grid != null && grid.length > 0 && grid[0].length > 0) {
            myDungeonGrid = grid;
            myGridHeight = grid.length;
            myGridWidth = grid[0].length;
            updateRoomVisibility();
            repaint();
        }
    }

    /**
     * Updates which rooms are visible based on player's vision stat and actual connections
     */
    private void updateRoomVisibility() {
        myVisibleRooms.clear();

        if (myLogic.getPlayer() == null || myLogic.getCurrentRoom() == null) {
            return;
        }

        int visionRange = myLogic.getPlayer().getVisionRange();
        int currentRoomId = myLogic.getCurrentRoom().getRoomID();

        // Update current room position
        updateCurrentRoomPosition(currentRoomId);

        // Add current room to visited and visible
        myVisitedRooms.add(currentRoomId);
        myVisibleRooms.add(currentRoomId);

        // Find connected rooms within vision range using BFS
        findConnectedRoomsWithinVision(myCurrentRoomGridPosition, visionRange);
    }

    /**
     * Updates the current room position based on the room ID
     */
    private void updateCurrentRoomPosition(int roomId) {
        Point position = findRoomPositionById(roomId);
        if (position != null) {
            myCurrentRoomGridPosition = position;
        }
    }

    /**
     * Finds the grid position of a room by its ID
     */
    private Point findRoomPositionById(int roomId) {
        // Try the standard calculation: roomID = y * gridWidth + x
        for (int y = 0; y < myGridHeight; y += 2) {
            for (int x = 0; x < myGridWidth; x += 2) {
                int calculatedId = y * myGridWidth + x;
                if (calculatedId == roomId && isRoom(x, y)) {
                    return new Point(x, y);
                }
            }
        }

        // Fallback: search all positions
        for (int y = 0; y < myGridHeight; y++) {
            for (int x = 0; x < myGridWidth; x++) {
                if (isRoom(x, y)) {
                    int calculatedId = y * myGridWidth + x;
                    if (calculatedId == roomId) {
                        return new Point(x, y);
                    }
                }
            }
        }

        return myCurrentRoomGridPosition;
    }

    /**
     * Checks if there's a room at the given position
     */
    private boolean isRoom(int x, int y) {
        if (x < 0 || x >= myGridWidth || y < 0 || y >= myGridHeight) {
            return false;
        }
        return myDungeonGrid[y][x] >= 2; // Values 2+ indicate rooms
    }

    /**
     * Checks if a hallway leads TO a visible room (but not beyond visible rooms)
     * This ensures we only show connections that lead to rooms within vision range,
     * not hallways that extend beyond the farthest visible rooms.
     */
    private boolean isHallwayLeadingToVisibleRoom(int x, int y) {
        // Check adjacent positions for visible/visited rooms
        int[][] directions = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};
        boolean connectsToVisibleRoom = false;
        boolean connectsToUnknownArea = false;

        for (int[] dir : directions) {
            int checkX = x + dir[0];
            int checkY = y + dir[1];

            if (checkX >= 0 && checkX < myGridWidth && checkY >= 0 && checkY < myGridHeight) {
                int cellValue = myDungeonGrid[checkY][checkX];

                if (isRoom(checkX, checkY)) {
                    int roomId = checkY * myGridWidth + checkX;

                    // Check if this room is visible or visited
                    if (myVisibleRooms.contains(roomId) || myVisitedRooms.contains(roomId)) {
                        connectsToVisibleRoom = true;
                    } else {
                        // This hallway connects to a room beyond our vision
                        connectsToUnknownArea = true;
                    }
                }
                // Check if hallway continues beyond (which might lead to unknown rooms)
                else if (cellValue == 1) {
                    // This is another hallway - check if it eventually leads to unknown areas
                    if (hallwayLeadsBeyondVision(checkX, checkY, x, y)) {
                        connectsToUnknownArea = true;
                    }
                }
            }
        }

        // Only show hallway if it connects to a visible room AND doesn't extend beyond vision
        return connectsToVisibleRoom && !connectsToUnknownArea;
    }

    /**
     * Checks if a hallway segment leads to areas beyond our vision range
     */
    private boolean hallwayLeadsBeyondVision(int x, int y, int fromX, int fromY) {
        // Simple check: if this hallway connects to rooms not in our visible set
        int[][] directions = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};

        for (int[] dir : directions) {
            int checkX = x + dir[0];
            int checkY = y + dir[1];

            // Don't check the direction we came from
            if (checkX == fromX && checkY == fromY) {
                continue;
            }

            if (checkX >= 0 && checkX < myGridWidth && checkY >= 0 && checkY < myGridHeight) {
                if (isRoom(checkX, checkY)) {
                    int roomId = checkY * myGridWidth + checkX;
                    // If this connects to a room not in our visible/visited set, it goes beyond vision
                    if (!myVisibleRooms.contains(roomId) && !myVisitedRooms.contains(roomId)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    /**
     * Finds all connected rooms within vision range using breadth-first search
     */
    private void findConnectedRoomsWithinVision(Point startPos, int visionRange) {
        if (startPos == null || myDungeonGrid == null) return;

        // BFS to find all reachable rooms within vision range
        Queue<Point> queue = new LinkedList<>();
        Set<Point> visited = new HashSet<>();
        Set<Point> roomsAtDistance = new HashSet<>();

        // Track distance from start
        Queue<Integer> distanceQueue = new LinkedList<>();

        queue.add(startPos);
        distanceQueue.add(0);
        visited.add(startPos);

        while (!queue.isEmpty()) {
            Point current = queue.poll();
            int currentDistance = distanceQueue.poll();

            // If this is a room and within vision range, add it
            if (isRoom(current.x, current.y) && currentDistance <= visionRange) {
                if (currentDistance > 0) { // Don't re-add starting room
                    int roomId = current.y * myGridWidth + current.x;
                    myVisibleRooms.add(roomId);
                }
                roomsAtDistance.add(current);
            }

            // Don't expand beyond vision range
            if (currentDistance >= visionRange) {
                continue;
            }

            // Check all 4 directions
            int[][] directions = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};

            for (int[] dir : directions) {
                int newX = current.x + dir[0];
                int newY = current.y + dir[1];
                Point newPos = new Point(newX, newY);

                // Skip if out of bounds or already visited
                if (newX < 0 || newX >= myGridWidth || newY < 0 || newY >= myGridHeight || visited.contains(newPos)) {
                    continue;
                }

                int cellValue = myDungeonGrid[newY][newX];

                // Can move through hallways (1) and rooms (2+)
                if (cellValue >= 1) {
                    visited.add(newPos);
                    queue.add(newPos);

                    // Calculate distance: rooms are 2 steps apart, so count room-to-room distance
                    int newDistance = currentDistance;
                    if (isRoom(newX, newY) && !isRoom(current.x, current.y)) {
                        newDistance = currentDistance + 1; // Entering a new room
                    } else if (isRoom(newX, newY) && isRoom(current.x, current.y)) {
                        newDistance = currentDistance + 1; // Moving between rooms
                    }

                    distanceQueue.add(newDistance);
                }
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (myDungeonGrid == null || myLogic.getCurrentRoom() == null || myCurrentRoomGridPosition == null) {
            return;
        }

        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Calculate display area based on vision
        int visionRange = myLogic.getPlayer().getVisionRange();
        int displayRange = Math.max(7, visionRange * 3 + 3);

        // Center view on player position
        int centerX = myCurrentRoomGridPosition.x;
        int centerY = myCurrentRoomGridPosition.y;
        int halfSize = displayRange / 2;

        // Calculate visible area bounds
        int startGridX = Math.max(0, centerX - halfSize);
        int endGridX = Math.min(myGridWidth, centerX + halfSize + 1);
        int startGridY = Math.max(0, centerY - halfSize);
        int endGridY = Math.min(myGridHeight, centerY + halfSize + 1);

        // Adjust bounds for consistent view size
        int actualWidth = endGridX - startGridX;
        int actualHeight = endGridY - startGridY;

        if (actualWidth < displayRange && endGridX < myGridWidth) {
            endGridX = Math.min(myGridWidth, startGridX + displayRange);
        }
        if (actualWidth < displayRange && startGridX > 0) {
            startGridX = Math.max(0, endGridX - displayRange);
        }
        if (actualHeight < displayRange && endGridY < myGridHeight) {
            endGridY = Math.min(myGridHeight, startGridY + displayRange);
        }
        if (actualHeight < displayRange && startGridY > 0) {
            startGridY = Math.max(0, endGridY - displayRange);
        }

        int visibleWidth = endGridX - startGridX;
        int visibleHeight = endGridY - startGridY;

        // Calculate cell size
        int availableWidth = getWidth() - 2 * MARGIN;
        int availableHeight = getHeight() - 2 * MARGIN;
        int cellSize = Math.min(availableWidth / visibleWidth, availableHeight / visibleHeight);
        cellSize = Math.max(3, cellSize);

        int startX = MARGIN + (availableWidth - visibleWidth * cellSize) / 2;
        int startY = MARGIN + (availableHeight - visibleHeight * cellSize) / 2;

        int currentRoomId = myLogic.getCurrentRoom().getRoomID();

        // Draw the minimap grid
        for (int y = startGridY; y < endGridY; y++) {
            for (int x = startGridX; x < endGridX; x++) {
                int cellX = startX + (x - startGridX) * cellSize;
                int cellY = startY + (y - startGridY) * cellSize;

                int cellValue = myDungeonGrid[y][x];
                int roomId = y * myGridWidth + x;

                boolean isCurrent = roomId == currentRoomId;
                boolean isVisited = myVisitedRooms.contains(roomId);
                boolean isVisible = myVisibleRooms.contains(roomId);

                // Show rooms and their connecting hallways (but not hallways beyond vision)
                Color cellColor = UNKNOWN_COLOR;

                // Show current room always
                if (isCurrent) {
                    cellColor = getRoomColor(cellValue, true, isVisited, isVisible);
                }
                // Show visible rooms
                else if (isVisible && cellValue >= 2) {
                    cellColor = getRoomColor(cellValue, false, isVisited, true);
                }
                // Show visited rooms
                else if (isVisited && cellValue >= 2) {
                    cellColor = getRoomColor(cellValue, false, true, false);
                }
                // Show hallways that connect TO visible/visited rooms (but not beyond them)
                else if (cellValue == 1 && isHallwayLeadingToVisibleRoom(x, y)) {
                    cellColor = HALLWAY_COLOR;
                }

                g2d.setColor(cellColor);
                g2d.fillRect(cellX, cellY, cellSize, cellSize);

                // Draw border for visible rooms
                if (cellValue >= 2 && (isVisited || isVisible || isCurrent)) {
                    g2d.setColor(isCurrent ? Color.YELLOW : Color.WHITE);
                    g2d.drawRect(cellX, cellY, cellSize, cellSize);
                }
            }
        }

        // Draw player position
        if (myCurrentRoomGridPosition.x >= startGridX && myCurrentRoomGridPosition.x < endGridX &&
                myCurrentRoomGridPosition.y >= startGridY && myCurrentRoomGridPosition.y < endGridY) {

            int playerCellX = startX + (myCurrentRoomGridPosition.x - startGridX) * cellSize;
            int playerCellY = startY + (myCurrentRoomGridPosition.y - startGridY) * cellSize;

            int playerSize = Math.max(4, cellSize / 2);
            int playerX = playerCellX + (cellSize - playerSize) / 2;
            int playerY = playerCellY + (cellSize - playerSize) / 2;

            // Draw player
            g2d.setColor(PLAYER_COLOR);
            g2d.fillOval(playerX, playerY, playerSize, playerSize);
            g2d.setColor(Color.WHITE);
            g2d.drawOval(playerX, playerY, playerSize, playerSize);

            // Crosshair
            g2d.setColor(new Color(255, 255, 255, 150));
            int centerPlayerX = playerX + playerSize / 2;
            int centerPlayerY = playerY + playerSize / 2;
            g2d.drawLine(centerPlayerX - 3, centerPlayerY, centerPlayerX + 3, centerPlayerY);
            g2d.drawLine(centerPlayerX, centerPlayerY - 3, centerPlayerX, centerPlayerY + 3);
        }

        g2d.dispose();
    }



    /**
     * Gets the appropriate color for a room based on its type and status
     */
    private Color getRoomColor(int cellValue, boolean isCurrent, boolean isVisited, boolean isVisible) {
        if (isCurrent) {
            return CURRENT_ROOM_COLOR;
        }

        Color baseColor;
        switch (cellValue) {
            case 0: // Empty
                return BACKGROUND_COLOR;
            case 1: // Hallway
                return HALLWAY_COLOR;
            case 2: // Regular room
                baseColor = ROOM_COLOR;
                break;
            case 9: // Starting room
                return STARTING_ROOM_COLOR;
            case 10: // Ending room
                return ENDING_ROOM_COLOR;
            case 13: case 14: case 15: case 16: // Pillar rooms
                baseColor = PILLAR_ROOM_COLOR;
                break;
            default:
                baseColor = cellValue >= 2 ? ROOM_COLOR : WALL_COLOR;
                break;
        }

        // Dim color if only visible but not visited
        if (isVisible && !isVisited) {
            return new Color(
                    Math.max(0, baseColor.getRed() - 60),
                    Math.max(0, baseColor.getGreen() - 60),
                    Math.max(0, baseColor.getBlue() - 60)
            );
        }

        return baseColor;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        String propertyName = evt.getPropertyName();

        if (DungeonCrawlerLogic.CURRENT_ROOM_PROPERTY.equals(propertyName)) {
            // Room changed - update visibility
            updateRoomVisibility();
            repaint();
        } else if (DungeonCrawlerLogic.PLAYER_POSITION_PROPERTY.equals(propertyName)) {
            // Player moved within room - just repaint
            repaint();
        }
    }
}