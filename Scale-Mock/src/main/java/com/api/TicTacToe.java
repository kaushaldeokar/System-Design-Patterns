package com.api;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

// -------------------- Symbol --------------------
enum Symbol {
    X(0), O(1);

    private final int value;

    Symbol(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static Symbol fromValue(int v) {
        for (Symbol s : values()) {
            if (s.value == v) return s;
        }
        throw new IllegalArgumentException("Unknown symbol value: " + v);
    }
}

// -------------------- Piece --------------------
class Piece {
    private final Symbol symbol;

    public Piece(Symbol symbol) {
        this.symbol = symbol;
    }

    public Symbol getSymbol() {
        return symbol;
    }
}

// -------------------- GameBoard --------------------
class GameBoard {
    private final int n;
    private final int[][] grid;

    public GameBoard(int n) {
        if (n < 1) throw new IllegalArgumentException("Board size must be >= 1");
        this.n = n;
        this.grid = new int[n][n];
        reset();
    }

    public int size() {
        return n;
    }

    public int[][] getGrid() {
        return grid;
    }

    public boolean isInBounds(int i, int j) {
        return i >= 0 && i < n && j >= 0 && j < n;
    }

    public boolean isOccupied(int i, int j) {
        return grid[i][j] != -1;
    }

    public void mark(int i, int j, Symbol symbol) {
        if (!isInBounds(i, j))
            throw new IllegalArgumentException("Out of bounds: (" + i + "," + j + ")");
        if (isOccupied(i, j))
            throw new IllegalStateException("Cell already occupied: (" + i + "," + j + ")");
        grid[i][j] = symbol.getValue();
    }

    public void reset() {
        for (int[] row : grid) Arrays.fill(row, -1);
    }
}

// -------------------- Player --------------------
class Player {
    private final String name;
    private final Piece piece;

    public Player(Piece piece, String name) {
        this.piece = piece;
        this.name = name;
    }

    public Piece piece() {
        return piece;
    }

    public String getName() {
        return name;
    }

    public Symbol symbol() {
        return piece.getSymbol();
    }
}

// -------------------- WinStrategy (extensible) --------------------
interface WinStrategy {
    /**
     * Called once per move. Must return true iff the last move at (row, col)
     * by `symbol` completes a winning line.
     */
    boolean onMove(int row, int col, int symbolValue);
    void reset();
}

/**
 * O(1)-per-move win detector for classic N-in-a-row (rows, columns, both diagonals).
 * Maintains:
 *   rows[r]   = count of consecutive marks by the "row owner" symbol
 *   cols[c]   = count for column owner
 *   diag      = count for main diagonal owner
 *   antiDiag  = count for anti-diagonal owner
 *
 * A 0 count means the line is empty; a positive count with symbol 0 means X owns it,
 * with symbol 1 means O owns it. This uses the well-known trick:
 *   rows[r] += (symbolValue == 0 ? 1 : -1)
 * so rows[r] == n  -> X wins, rows[r] == -n -> O wins.
 */
class NInARowWinStrategy implements WinStrategy {
    private final int n;
    private final int[] rows;
    private final int[] cols;
    private int diag;      // main diagonal (top-left -> bottom-right)
    private int antiDiag;  // anti diagonal (top-right -> bottom-left)

    public NInARowWinStrategy(int n) {
        this.n = n;
        this.rows = new int[n];
        this.cols = new int[n];
        this.diag = 0;
        this.antiDiag = 0;
    }

    @Override
    public boolean onMove(int row, int col, int symbolValue) {
        int delta = (symbolValue == 0) ? 1 : -1;
        int target = (symbolValue == 0) ? n : -n;

        rows[row] += delta;
        cols[col] += delta;

        if (row == col) diag += delta;
        if (row + col == n - 1) antiDiag += delta;

        return rows[row] == target
                || cols[col] == target
                || (row == col && diag == target)
                || (row + col == n - 1 && antiDiag == target);
    }

    @Override
    public void reset() {
        Arrays.fill(rows, 0);
        Arrays.fill(cols, 0);
        diag = 0;
        antiDiag = 0;
    }
}

// -------------------- WinStrategyFactory --------------------
class WinStrategyFactory {
    private final Map<String, WinStrategy> map = new ConcurrentHashMap<>();

    public WinStrategyFactory(int n) {
        map.put("N_IN_A_ROW", new NInARowWinStrategy(n));
    }

    public WinStrategy get(String type) {
        WinStrategy s = map.get(type);
        if (s == null) throw new IllegalArgumentException("Unknown strategy: " + type);
        return s;
    }
}

// -------------------- Game result --------------------
enum GameResult { WIN, DRAW, IN_PROGRESS }

// -------------------- TicTacToe --------------------
class TicTacToe {
    private final GameBoard board;
    private final Map<String, Player> players = new LinkedHashMap<>();
    private final WinStrategyFactory strategyFactory;
    private final WinStrategy winStrategy;
    private final Scanner scanner;
    private int movesMade;
    private Player winner;

    public TicTacToe(int n, Scanner scanner) {
        this.board = new GameBoard(n);
        this.strategyFactory = new WinStrategyFactory(n);
        this.winStrategy = strategyFactory.get("N_IN_A_ROW");
        this.scanner = scanner;
        this.movesMade = 0;
        this.winner = null;
    }

    public void addPlayer(Player player) {
        if (players.size() >= 2)
            throw new IllegalStateException("This game supports exactly two players");
        if (players.containsKey(player.getName()))
            throw new IllegalArgumentException("Duplicate player name: " + player.getName());
        // Ensure unique symbols
        for (Player p : players.values()) {
            if (p.symbol() == player.symbol())
                throw new IllegalArgumentException("Duplicate symbol: " + player.symbol());
        }
        players.put(player.getName(), player);
    }

    public void resetGame() {
        board.reset();
        winStrategy.reset();
        movesMade = 0;
        winner = null;
    }

    public void startGame() {
        if (players.size() != 2)
            throw new IllegalStateException("Need exactly two players to start");

        List<Player> order = new ArrayList<>(players.values());
        int turn = 0;

        while (winner == null && movesMade < board.size() * board.size()) {
            Player current = order.get(turn % order.size());
            turn++;

            System.out.println("Turn: " + current.getName() + " (" + current.symbol() + ")");

            int[] move = readMove(current);
            if (move == null) {
                System.out.println("Invalid input. Try again.");
                turn--; // give same player another chance
                continue;
            }

            int r = move[0], c = move[1];
            board.mark(r, c, current.symbol());
            movesMade++;

            if (winStrategy.onMove(r, c, current.symbol().getValue())) {
                winner = current;
                System.out.println(current.getName() + " WINS!");
                printBoard();
                return;
            }
            printBoard();
        }

        if (winner == null) {
            System.out.println("It's a DRAW!");
            printBoard();
        }
    }

    /**
     * Reads a move from stdin with full validation.
     * Returns null if the input was invalid and the player should retry.
     */
    private int[] readMove(Player player) {
        try {
            System.out.print("Enter row: ");
            if (!scanner.hasNextLine()) return null;
            int r = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Enter column: ");
            if (!scanner.hasNextLine()) return null;
            int c = Integer.parseInt(scanner.nextLine().trim());

            if (!board.isInBounds(r, c)) {
                System.out.println("Out of bounds. Board is " + board.size() + "x" + board.size());
                return null;
            }
            if (board.isOccupied(r, c)) {
                System.out.println("Cell (" + r + "," + c + ") is already occupied.");
                return null;
            }
            return new int[]{r, c};
        } catch (NumberFormatException e) {
            System.out.println("Coordinates must be integers.");
            return null;
        }
    }

    private void printBoard() {
        int n = board.size();
        int[][] g = board.getGrid();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                sb.append(g[i][j] == -1 ? "." : Symbol.fromValue(g[i][j]).name());
                if (j < n - 1) sb.append(" ");
            }
            sb.append("\n");
        }
        System.out.println(sb);
    }
}

// -------------------- Main --------------------
//public class Main {
//    public static void main(String[] args) {
//        Scanner scanner = new Scanner(System.in);
//        try {
//            TicTacToe game = new TicTacToe(3, scanner);
//
//            game.addPlayer(new Player(new Piece(Symbol.X), "Kaushal"));
//            game.addPlayer(new Player(new Piece(Symbol.O), "B"));
//
//            game.startGame();
//        } finally {
//            scanner.close();
//        }
//    }
//}