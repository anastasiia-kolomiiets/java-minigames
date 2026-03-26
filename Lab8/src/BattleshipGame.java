import java.util.*;

public class BattleshipGame {
    private static final int SIZE = 10;
    private static final char EMPTY = '.';
    private static final char SHIP = 'S';
    private static final char HIT = 'X';
    private static final char MISS = 'O';
    private static final char SUNK = '#';

    private char[][] playerBoard = new char[SIZE][SIZE];   // кораблі гравця
    private char[][] playerShots = new char[SIZE][SIZE];   // постріли гравця по комп'ютеру
    private char[][] computerBoard = new char[SIZE][SIZE]; // кораблі комп'ютера
    private char[][] computerShots = new char[SIZE][SIZE]; // постріли комп'ютера по гравцю

    private boolean playerTurn;
    private Scanner scanner = new Scanner(System.in);
    private Random random = new Random();

    // Для "добивання" корабля комп'ютером
    private Queue<int[]> huntQueue = new LinkedList<>();

    public BattleshipGame() {
        initializeBoards();
        placePlayerShipsManually();  // ручне розміщення
        placeShips(computerBoard);   // автоматичне для комп'ютера
        playerTurn = random.nextBoolean();
        System.out.println("Хто ходить першим: " + (playerTurn ? "ГРАВЕЦЬ" : "КОМП'ЮТЕР"));
        System.out.println();
    }

    private void initializeBoards() {
        for (char[][] b : new char[][][]{playerBoard, playerShots, computerBoard, computerShots}) {
            for (char[] row : b) Arrays.fill(row, EMPTY);
        }
    }

    // ─── РУЧНЕ РОЗМІЩЕННЯ КОРАБЛІВ ГРАВЦЕМ ───
    private void placePlayerShipsManually() {
        System.out.println("=== РОЗМІЩЕННЯ ВАШИХ КОРАБЛІВ ===");
        printPlayerBoardFull();

        int[] lengths = {4, 3, 3, 2, 2, 2, 1, 1, 1, 1};
        String[] names = {"лінкор (4)", "крейсер (3)", "крейсер (3)", "есмінець (2)", "есмінець (2)", "есмінець (2)",
                "човен (1)", "човен (1)", "човен (1)", "човен (1)"};

        for (int i = 0; i < lengths.length; i++) {
            int len = lengths[i];
            String name = names[i];
            boolean placed = false;

            while (!placed) {
                System.out.printf("\nРозмістіть %s (довжина %d):\n", name, len);
                System.out.print("Формат: A1 H (або V)  > ");
                String input = scanner.nextLine().trim().toUpperCase();

                String[] parts = input.split("\\s+");
                if (parts.length != 2) {
                    System.out.println("Некоректний формат.");
                    continue;
                }

                String pos = parts[0];
                char colChar = pos.charAt(0);
                int row = Integer.parseInt(pos.substring(1)) - 1;
                int col = colChar - 'A';
                boolean horizontal = parts[1].equals("H") || parts[1].equals("HORIZONTAL");

                if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) {
                    System.out.println("Поза межами.");
                    continue;
                }

                if (canPlaceShip(playerBoard, row, col, len, horizontal)) {
                    placeShip(playerBoard, row, col, len, horizontal);
                    placed = true;
                    printPlayerBoardFull();
                } else {
                    System.out.println("Не можна розмістити (перетин або торкання).");
                }
            }
        }
        System.out.println("\nРозстановка завершена!");
    }

    private void printPlayerBoardFull() {
        System.out.println("   A B C D E F G H I J");
        for (int i = 0; i < SIZE; i++) {
            System.out.printf("%2d ", i + 1);
            for (int j = 0; j < SIZE; j++) {
                System.out.print((playerBoard[i][j] == SHIP ? "S " : ". "));
            }
            System.out.println();
        }
    }

    // ─── АВТОМАТИЧНЕ РОЗМІЩЕННЯ ДЛЯ КОМП'ЮТЕРА ───
    private void placeShips(char[][] board) {
        int[] lengths = {4, 3, 3, 2, 2, 2, 1, 1, 1, 1};
        for (int len : lengths) {
            boolean placed = false;
            while (!placed) {
                int r = random.nextInt(SIZE), c = random.nextInt(SIZE);
                boolean h = random.nextBoolean();
                if (canPlaceShip(board, r, c, len, h)) {
                    placeShip(board, r, c, len, h);
                    placed = true;
                }
            }
        }
    }

    private boolean canPlaceShip(char[][] board, int row, int col, int len, boolean horizontal) {
        for (int i = 0; i < len; i++) {
            int r = horizontal ? row : row + i;
            int c = horizontal ? col + i : col;
            if (r >= SIZE || c >= SIZE || board[r][c] != EMPTY) return false;
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    int nr = r + dr, nc = c + dc;
                    if (nr >= 0 && nr < SIZE && nc >= 0 && nc < SIZE && board[nr][nc] == SHIP) return false;
                }
            }
        }
        return true;
    }

    private void placeShip(char[][] board, int row, int col, int len, boolean horizontal) {
        for (int i = 0; i < len; i++) {
            int r = horizontal ? row : row + i;
            int c = horizontal ? col + i : col;
            board[r][c] = SHIP;
        }
    }

    // ─── ГРА ───
    public void play() {
        printPlayerView();

        while (true) {
            if (playerTurn) playerMove();
            else computerMove();

            if (isAllSunk(playerBoard)) {
                System.out.println("\nКомп'ютер переміг!");
                break;
            }
            if (isAllSunk(computerBoard)) {
                System.out.println("\nВи перемогли!");
                break;
            }

            playerTurn = !playerTurn;
        }
    }

    private void playerMove() {
        System.out.print("Ваш хід (A5): ");
        String in = scanner.nextLine().trim().toUpperCase();
        if (in.length() < 2) { playerMove(); return; }

        int col = in.charAt(0) - 'A';
        int row = Integer.parseInt(in.substring(1)) - 1;

        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE || playerShots[row][col] != EMPTY) {
            System.out.println("Некоректно або вже стріляли.");
            playerMove(); return;
        }

        char res = shoot(computerBoard, playerShots, row, col); // додали shotsBoard
        playerShots[row][col] = res;
        printPlayerView();

        if (res == HIT || res == SUNK) {
            System.out.println(res == HIT ? "Влучив!" : "Потопив!");
            playerMove(); // ще хід
        } else {
            System.out.println("Мимо.");
        }
    }

    private void computerMove() {
        int row, col;
        if (!huntQueue.isEmpty()) {
            int[] p = huntQueue.poll();
            row = p[0]; col = p[1];
        } else {
            do { row = random.nextInt(SIZE); col = random.nextInt(SIZE); } while (computerShots[row][col] != EMPTY);
        }

        char res = shoot(playerBoard, computerShots, row, col); // додали shotsBoard
        computerShots[row][col] = res;

        System.out.printf("Комп'ютер: %c%d → %s\n", (char)('A'+col), row+1, res == HIT ? "Влучив" : res == SUNK ? "Потопив" : "Мимо");

        if (res == HIT || res == SUNK) {
            addAdjacentToHunt(row, col);
            computerMove(); // ще хід
        }
    }

    private char shoot(char[][] target, char[][] shots, int r, int c) {
        if (target[r][c] == SHIP) {
            target[r][c] = HIT;
            if (isShipSunk(target, r, c)) {
                markSurrounding(target, shots, r, c); // позначаємо сусідні як '#'
                return HIT;
            }
            return HIT;
        }
        return MISS;
    }

    private boolean isShipSunk(char[][] board, int r, int c) {
        boolean[][] visited = new boolean[SIZE][SIZE];
        return !hasAlivePart(board, r, c, visited);
    }

    private boolean hasAlivePart(char[][] board, int r, int c, boolean[][] visited) {
        if (r < 0 || r >= SIZE || c < 0 || c >= SIZE) return false;
        if (visited[r][c]) return false;
        if (board[r][c] == EMPTY || board[r][c] == MISS || board[r][c] == SUNK) return false;

        visited[r][c] = true;

        if (board[r][c] == SHIP) return true;

        return hasAlivePart(board, r - 1, c, visited)
                || hasAlivePart(board, r + 1, c, visited)
                || hasAlivePart(board, r, c - 1, visited)
                || hasAlivePart(board, r, c + 1, visited);
    }

    private void markSurrounding(char[][] board, char[][] shots, int r, int c) {
        boolean[][] visited = new boolean[SIZE][SIZE];
        markAround(board, shots, r, c, visited);
    }

    private void markAround(char[][] board, char[][] shots, int r, int c, boolean[][] visited) {
        if (r < 0 || r >= SIZE || c < 0 || c >= SIZE) return;
        if (visited[r][c]) return;
        if (board[r][c] != HIT) return;

        visited[r][c] = true;

        int[][] dirs = {
                {-1,-1},{-1,0},{-1,1},
                {0,-1},        {0,1},
                {1,-1},{1,0},{1,1}
        };

        for (int[] d : dirs) {
            int nr = r + d[0], nc = c + d[1];
            if (nr >= 0 && nr < SIZE && nc >= 0 && nc < SIZE) {
                if (board[nr][nc] == EMPTY) {
                    board[nr][nc] = SUNK;
                    shots[nr][nc] = SUNK;
                }
            }
        }

        markAround(board, shots, r - 1, c, visited);
        markAround(board, shots, r + 1, c, visited);
        markAround(board, shots, r, c - 1, visited);
        markAround(board, shots, r, c + 1, visited);
    }

    private void addAdjacentToHunt(int r, int c) {
        int[][] d = {{-1,0}, {1,0}, {0,-1}, {0,1}};
        for (int[] dir : d) {
            int nr = r + dir[0], nc = c + dir[1];
            if (nr >= 0 && nr < SIZE && nc >= 0 && nc < SIZE && computerShots[nr][nc] == EMPTY) {
                huntQueue.add(new int[]{nr, nc});
            }
        }
    }

    private boolean isAllSunk(char[][] board) {
        for (int i = 0; i < SIZE; i++) for (int j = 0; j < SIZE; j++) if (board[i][j] == SHIP) return false;
        return true;
    }

    private void printPlayerView() {
        System.out.println("   A B C D E F G H I J");
        for (int i = 0; i < SIZE; i++) {
            System.out.printf("%2d ", i + 1);
            for (int j = 0; j < SIZE; j++) {
                char c = playerShots[i][j];
                System.out.print((c == EMPTY ? ". " : c == HIT ? "X " : c == MISS ? "O " : "# "));
            }
            System.out.println();
        }
        System.out.println();
    }

    public static void main(String[] args) {
        System.out.println("=== МОРСЬКИЙ БІЙ ===\n");
        new BattleshipGame().play();
    }
}