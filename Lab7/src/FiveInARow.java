import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class FiveInARow extends JFrame {
    private static final int SIZE = 10;
    private static final int CELL_SIZE = 35;
    private static final int WIN_COUNT = 5;
    private static final char EMPTY = '.';
    private static final char PLAYER = 'X';
    private static final char COMPUTER = 'O';

    private char[][] board = new char[SIZE][SIZE];
    private boolean isPlayerTurn = true;
    private JButton[][] buttons = new JButton[SIZE][SIZE];
    private JLabel statusLabel;

    public FiveInARow() {
        setTitle("5 в ряд — Гравець vs Комп'ютер");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null); // Absolute positioning for simplicity
        setResizable(false);

        initializeBoard();
        createBoard();

        setSize(20 * 2 + SIZE * CELL_SIZE + 20, 60 + SIZE * CELL_SIZE + 100 + 20);
        setVisible(true);
    }

    private void initializeBoard() {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                board[i][j] = EMPTY;
            }
        }
    }

    private void createBoard() {
        int offsetX = 20, offsetY = 60;

        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                JButton btn = new JButton();
                btn.setBounds(offsetX + j * CELL_SIZE, offsetY + i * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                btn.setFont(new Font("Arial", Font.BOLD, 16));
                btn.setBackground(Color.LIGHT_GRAY);
                btn.setFocusPainted(false);
                btn.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
                final int row = i, col = j;
                btn.addActionListener(e -> cellClicked(row, col));
                buttons[i][j] = btn;
                add(btn);
            }
        }

        // Кнопка "Нова гра"
        JButton newGameBtn = new JButton("Нова гра");
        newGameBtn.setBounds(offsetX, offsetY + SIZE * CELL_SIZE + 20, 120, 40);
        newGameBtn.setFont(new Font("Arial", Font.BOLD, 12));
        newGameBtn.addActionListener(e -> restartGame());
        add(newGameBtn);

        // Статус
        statusLabel = new JLabel("");
        statusLabel.setBounds(offsetX + 140, offsetY + SIZE * CELL_SIZE + 30, 300, 25);
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        add(statusLabel);

        updateStatus();
    }

    private void cellClicked(int row, int col) {
        if (!isPlayerTurn || board[row][col] != EMPTY) return;

        makeMove(row, col, PLAYER);
        buttons[row][col].setText("X");
        buttons[row][col].setBackground(Color.BLUE);
        buttons[row][col].setEnabled(false);

        if (checkWin(PLAYER)) {
            JOptionPane.showMessageDialog(this, "Ви виграли!", "Перемога!", JOptionPane.INFORMATION_MESSAGE);
            disableBoard();
            return;
        }

        if (isBoardFull()) {
            JOptionPane.showMessageDialog(this, "Нічия!", "Гра закінчена", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        isPlayerTurn = false;
        updateStatus();
        repaint();

        // Пауза перед ходом комп'ютера
        Timer pause = new Timer(300, e -> computerMove());
        pause.setRepeats(false);
        pause.start();
    }

    private void computerMove() {
        statusLabel.setText("Комп'ютер думає...");
        repaint();

        int bestScore = Integer.MIN_VALUE;
        int bestRow = -1, bestCol = -1;

        // Спроба центру
        int center = SIZE / 2;
        if (board[center][center] == EMPTY) {
            bestRow = center;
            bestCol = center;
        } else {
            // Мінімакс
            for (int i = 0; i < SIZE; i++) {
                for (int j = 0; j < SIZE; j++) {
                    if (board[i][j] == EMPTY) {
                        board[i][j] = COMPUTER;
                        int score = minimax(board, 0, false, Integer.MIN_VALUE, Integer.MAX_VALUE);
                        board[i][j] = EMPTY;
                        if (score > bestScore) {
                            bestScore = score;
                            bestRow = i;
                            bestCol = j;
                        }
                    }
                }
            }
        }

        if (bestRow != -1 && bestCol != -1) {
            makeMove(bestRow, bestCol, COMPUTER);
            JButton btn = buttons[bestRow][bestCol];
            btn.setText("O");
            btn.setBackground(Color.RED);
            btn.setEnabled(false);

            if (checkWin(COMPUTER)) {
                JOptionPane.showMessageDialog(this, "Комп'ютер виграв!", "Поразка", JOptionPane.WARNING_MESSAGE);
                disableBoard();
            } else if (isBoardFull()) {
                JOptionPane.showMessageDialog(this, "Нічия!", "Гра закінчена", JOptionPane.INFORMATION_MESSAGE);
            }
        }

        isPlayerTurn = true;
        updateStatus();
    }

    private void makeMove(int row, int col, char player) {
        board[row][col] = player;
    }

    private int minimax(char[][] state, int depth, boolean isMaximizing, int alpha, int beta) {
        if (checkWin(COMPUTER)) return 1000 - depth;
        if (checkWin(PLAYER)) return -1000 + depth;
        if (isBoardFull() || depth >= 3) return 0;

        if (isMaximizing) {
            int maxEval = Integer.MIN_VALUE;
            for (int i = 0; i < SIZE; i++) {
                for (int j = 0; j < SIZE; j++) {
                    if (state[i][j] == EMPTY) {
                        state[i][j] = COMPUTER;
                        int eval = minimax(state, depth + 1, false, alpha, beta);
                        state[i][j] = EMPTY;
                        maxEval = Math.max(maxEval, eval);
                        alpha = Math.max(alpha, eval);
                        if (beta <= alpha) return maxEval;
                    }
                }
            }
            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            for (int i = 0; i < SIZE; i++) {
                for (int j = 0; j < SIZE; j++) {
                    if (state[i][j] == EMPTY) {
                        state[i][j] = PLAYER;
                        int eval = minimax(state, depth + 1, true, alpha, beta);
                        state[i][j] = EMPTY;
                        minEval = Math.min(minEval, eval);
                        beta = Math.min(beta, eval);
                        if (beta <= alpha) return minEval;
                    }
                }
            }
            return minEval;
        }
    }

    private boolean checkWin(char player) {
        // Горизонталі та вертикалі
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j <= SIZE - WIN_COUNT; j++) {
                boolean h = true, v = true;
                for (int k = 0; k < WIN_COUNT; k++) {
                    if (board[i][j + k] != player) h = false;
                    if (board[j + k][i] != player) v = false;
                }
                if (h || v) return true;
            }
        }

        // Діагоналі
        for (int i = 0; i <= SIZE - WIN_COUNT; i++) {
            for (int j = 0; j <= SIZE - WIN_COUNT; j++) {
                boolean d1 = true, d2 = true;
                for (int k = 0; k < WIN_COUNT; k++) {
                    if (board[i + k][j + k] != player) d1 = false;
                    if (board[i + k][j + WIN_COUNT - 1 - k] != player) d2 = false;
                }
                if (d1 || d2) return true;
            }
        }
        return false;
    }

    private boolean isBoardFull() {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (board[i][j] == EMPTY) return false;
            }
        }
        return true;
    }

    private void updateStatus() {
        statusLabel.setText(isPlayerTurn ? "Ваш хід (X)" : "Хід комп'ютера (O)");
    }

    private void disableBoard() {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                buttons[i][j].setEnabled(false);
            }
        }
    }

    private void restartGame() {
        initializeBoard();
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                buttons[i][j].setText("");
                buttons[i][j].setEnabled(true);
                buttons[i][j].setBackground(Color.LIGHT_GRAY);
            }
        }
        isPlayerTurn = true;
        updateStatus();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new FiveInARow();
        });
    }
}