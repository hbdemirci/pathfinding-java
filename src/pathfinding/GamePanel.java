package pathfinding;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * The grid, its walls and the game loop.
 *
 * Left click: walk to a tile.   R: new random walls.   C: clear all walls.
 */
@SuppressWarnings("serial") // never serialized
public final class GamePanel extends JPanel {

    public final int tileSize = 16 * 3;
    public final int maxScreenCol = 20;
    public final int maxScreenRow = 16;

    private static final int FPS = 60;
    private static final double WALL_SHARE = 0.25;

    private final int[][] grid = new int[maxScreenRow][maxScreenCol];
    private final Player player = new Player(this);
    private final Random random = new Random();
    private final Timer loop = new Timer(1000 / FPS, e -> {
        player.update();
        repaint();
    });

    public GamePanel() {
        setPreferredSize(new Dimension(tileSize * maxScreenCol, tileSize * maxScreenRow));
        setBackground(Color.BLACK);
        setDoubleBuffered(true);
        setFocusable(true);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                player.setTarget(e.getX(), e.getY(), grid);
            }
        });
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_R) {
                    randomWalls();
                    player.clearPath();
                } else if (e.getKeyCode() == KeyEvent.VK_C) {
                    for (int[] row : grid) {
                        Arrays.fill(row, 0);
                    }
                    player.clearPath();
                }
            }
        });
        randomWalls();
    }

    private void randomWalls() {
        for (int row = 0; row < maxScreenRow; row++) {
            for (int col = 0; col < maxScreenCol; col++) {
                grid[row][col] = random.nextDouble() < WALL_SHARE ? 1 : 0;
            }
        }
        grid[player.tileY()][player.tileX()] = 0; // never wall the player in place
    }

    /** Starts the 60 FPS loop; it runs on the Swing thread, like the input and painting. */
    public void start() {
        loop.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        int half = tileSize / 2;
        for (int row = 0; row < maxScreenRow; row++) {
            for (int col = 0; col < maxScreenCol; col++) {
                int px = col * tileSize;
                int py = row * tileSize;
                if (grid[row][col] == 0) {
                    g2.setColor(Color.DARK_GRAY);
                    g2.fillRect(px + half - 1, py + half - 1, 2, 2);
                } else {
                    g2.setColor(new Color(180, 50, 50));
                    g2.fillRect(px, py, tileSize, tileSize);
                }
            }
        }
        player.drawPath(g2);
        player.draw(g2);
    }
}
