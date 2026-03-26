import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GameOfLife extends JPanel implements ActionListener, MouseListener, KeyListener {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int CELL_SIZE = 10;

    private final int cols = WIDTH / CELL_SIZE;
    private final int rows = HEIGHT / CELL_SIZE;

    private boolean[][] grid;
    private boolean[][] nextGrid;

    private Timer timer;
    private boolean isRunning = false;

    private final int delay = 120; // ms між поколіннями (менше = швидше)

    public GameOfLife() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addMouseListener(this);
        addKeyListener(this);

        grid = new boolean[rows][cols];
        nextGrid = new boolean[rows][cols];

        randomizeGrid();

        timer = new Timer(delay, this);
        timer.setInitialDelay(0);
    }

    private void randomizeGrid() {
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                // ~20% шанс на живу клітину
                grid[y][x] = Math.random() < 0.20;
            }
        }
    }

    private void nextGeneration() {
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                int neighbors = countNeighbors(x, y);
                boolean alive = grid[y][x];

                if (alive) {
                    nextGrid[y][x] = (neighbors == 2 || neighbors == 3);
                } else {
                    nextGrid[y][x] = (neighbors == 3);
                }
            }
        }

        // Копіюємо nextGrid → grid
        boolean[][] temp = grid;
        grid = nextGrid;
        nextGrid = temp;
    }

    private int countNeighbors(int x, int y) {
        int count = 0;
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (dx == 0 && dy == 0) continue;

                int nx = (x + dx + cols) % cols; // реалізація замкнутої по краях сітки
                int ny = (y + dy + rows) % rows;

                if (grid[ny][nx]) count++;
            }
        }
        return count;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Малюємо живі клітини
        g.setColor(Color.WHITE);
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                if (grid[y][x]) {
                    g.fillRect(x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                }
            }
        }

        g.setColor(new Color(40, 40, 40));
        for (int x = 0; x <= WIDTH; x += CELL_SIZE) {
            g.drawLine(x, 0, x, HEIGHT);
        }
        for (int y = 0; y <= HEIGHT; y += CELL_SIZE) {
            g.drawLine(0, y, WIDTH, y);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (isRunning) {
            nextGeneration();
            repaint();
        }
    }

    // ─── Мишка ──────────────────────────────────────────────

    @Override
    public void mousePressed(MouseEvent e) {
        if (!isRunning) {  // дозволяємо змінювати тільки на паузі
            int x = e.getX() / CELL_SIZE;
            int y = e.getY() / CELL_SIZE;
            if (x >= 0 && x < cols && y >= 0 && y < rows) {
                grid[y][x] = !grid[y][x];
                repaint();
            }
        }
    }

    @Override public void mouseClicked(MouseEvent e) {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}

    // ─── Клавіші ─────────────────────────────────────────────

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_SPACE) {
            isRunning = !isRunning;
            if (isRunning) {
                timer.start();
            } else {
                timer.stop();
            }
            repaint(); // можна додати індикатор стану
        }
        else if (key == KeyEvent.VK_R) {
            randomizeGrid();
            isRunning = false;
            timer.stop();
            repaint();
        }
    }

    @Override public void keyTyped(KeyEvent e) {}
    @Override public void keyReleased(KeyEvent e) {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Гра Життя Конвея");
            GameOfLife game = new GameOfLife();

            frame.add(game);
            frame.pack();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.setResizable(false);
            frame.setVisible(true);

            // Підказка користувачу
            JOptionPane.showMessageDialog(frame,
                    "Правила:\n" +
                            "• Space — запуск / пауза\n" +
                            "• R — нова випадкова сітка\n" +
                            "• Клік мишкою — вмикнути/вимкнути клітину (на паузі)",
                    "Гра Життя Конвея",
                    JOptionPane.INFORMATION_MESSAGE);
        });
    }
}