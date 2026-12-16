package pathfinding;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/** The square that walks along the path, one tile at a time. */
public class Player {

    private static final int SPEED = 4; // pixels per frame; divides the tile size

    private final GamePanel panel;
    private int x;
    private int y;
    private int nextX;
    private int nextY;
    private boolean moving;
    private List<AStar.Cell> path = new ArrayList<>();

    public Player(GamePanel panel) {
        this.panel = panel;
    }

    public int tileX() {
        return (moving ? nextX : x) / panel.tileSize;
    }

    public int tileY() {
        return (moving ? nextY : y) / panel.tileSize;
    }

    /** Plans a path to the clicked pixel; ignores walls and clicks outside the map. */
    public void setTarget(int pixelX, int pixelY, int[][] grid) {
        int targetX = pixelX / panel.tileSize;
        int targetY = pixelY / panel.tileSize;
        if (targetX < 0 || targetX >= panel.maxScreenCol
                || targetY < 0 || targetY >= panel.maxScreenRow
                || grid[targetY][targetX] != 0) {
            return;
        }
        // While stepping, plan from the tile being entered so the walk stays on the grid.
        path = new ArrayList<>(AStar.findPath(grid, tileX(), tileY(), targetX, targetY));
    }

    public void clearPath() {
        path.clear();
    }

    public void update() {
        if (!moving && path.size() > 1) {
            path.remove(0);
            AStar.Cell next = path.get(0);
            nextX = next.x() * panel.tileSize;
            nextY = next.y() * panel.tileSize;
            moving = true;
        }
        if (moving) {
            x += Integer.signum(nextX - x) * SPEED;
            y += Integer.signum(nextY - y) * SPEED;
            if (x == nextX && y == nextY) {
                moving = false;
            }
        }
    }

    public void drawPath(Graphics2D g2) {
        g2.setColor(Color.YELLOW);
        int quarter = panel.tileSize / 4;
        for (AStar.Cell cell : path) {
            g2.fillRect(cell.x() * panel.tileSize + quarter, cell.y() * panel.tileSize + quarter,
                        panel.tileSize / 2, panel.tileSize / 2);
        }
    }

    public void draw(Graphics2D g2) {
        g2.setColor(Color.WHITE);
        g2.fillRect(x, y, panel.tileSize, panel.tileSize);
    }
}
