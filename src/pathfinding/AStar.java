package pathfinding;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/** A* search on a 4-connected grid; cells with a value other than 0 are walls. */
public final class AStar {

    /** A grid cell; {@code x} is the column and {@code y} the row. */
    public record Cell(int x, int y) { }

    private static final int[][] DIRECTIONS = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};

    private record Entry(int x, int y, int g, int f) { }

    private AStar() { }

    /**
     * Finds a shortest path from the start to the target.
     *
     * @return the cells from start to target, both included, or an empty list
     *         when the target cannot be reached
     */
    public static List<Cell> findPath(int[][] grid, int startX, int startY,
                                      int targetX, int targetY) {
        int rows = grid.length;
        int cols = grid[0].length;
        if (!inside(startX, startY, cols, rows) || !inside(targetX, targetY, cols, rows)
                || grid[targetY][targetX] != 0) {
            return List.of();
        }

        int[][] cost = new int[rows][cols];
        for (int[] row : cost) {
            java.util.Arrays.fill(row, Integer.MAX_VALUE);
        }
        Cell[][] parent = new Cell[rows][cols];
        boolean[][] closed = new boolean[rows][cols];
        PriorityQueue<Entry> open = new PriorityQueue<>(
                (a, b) -> a.f() != b.f() ? Integer.compare(a.f(), b.f())
                                         : Integer.compare(b.g(), a.g()));

        cost[startY][startX] = 0;
        open.add(new Entry(startX, startY, 0, manhattan(startX, startY, targetX, targetY)));

        while (!open.isEmpty()) {
            Entry current = open.poll();
            if (closed[current.y()][current.x()]) {
                continue; // an outdated entry of a cell that was already expanded
            }
            closed[current.y()][current.x()] = true;

            if (current.x() == targetX && current.y() == targetY) {
                return buildPath(parent, new Cell(targetX, targetY));
            }

            for (int[] dir : DIRECTIONS) {
                int nx = current.x() + dir[0];
                int ny = current.y() + dir[1];
                if (!inside(nx, ny, cols, rows) || grid[ny][nx] != 0 || closed[ny][nx]) {
                    continue;
                }
                int newCost = current.g() + 1;
                if (newCost < cost[ny][nx]) {
                    cost[ny][nx] = newCost;
                    parent[ny][nx] = new Cell(current.x(), current.y());
                    open.add(new Entry(nx, ny, newCost,
                                       newCost + manhattan(nx, ny, targetX, targetY)));
                }
            }
        }
        return List.of();
    }

    private static boolean inside(int x, int y, int cols, int rows) {
        return x >= 0 && y >= 0 && x < cols && y < rows;
    }

    private static int manhattan(int x0, int y0, int x1, int y1) {
        return Math.abs(x0 - x1) + Math.abs(y0 - y1);
    }

    private static List<Cell> buildPath(Cell[][] parent, Cell target) {
        List<Cell> path = new ArrayList<>();
        for (Cell at = target; at != null; at = parent[at.y()][at.x()]) {
            path.add(at);
        }
        Collections.reverse(path);
        return path;
    }
}
