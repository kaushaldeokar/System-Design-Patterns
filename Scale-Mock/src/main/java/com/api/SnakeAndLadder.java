package com.api;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

// ---------------------------------------------------------------------------
// Player
// ---------------------------------------------------------------------------
class User {
    private final String name;
    private int position; // 0 = start

    public User(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name must not be null or blank");
        }
        this.name = name;
        this.position = 0;
    }

    public String getName() {
        return name;
    }

    public int getPosition() {
        return position;
    }

    void setPosition(int position) {
        this.position = position;
    }
}

// ---------------------------------------------------------------------------
// Dice: behavior as an interface, not an enum
// ---------------------------------------------------------------------------
interface Dice {
    int roll();
    int maxRoll();
}

class FairDice implements Dice {
    private final int sides;

    public FairDice(int sides) {
        if (sides < 2) {
            throw new IllegalArgumentException("Dice must have at least 2 sides, got " + sides);
        }
        this.sides = sides;
    }

    @Override
    public int roll() {
        return ThreadLocalRandom.current().nextInt(1, sides + 1);
    }

    @Override
    public int maxRoll() {
        return sides;
    }
}

/**
 * Deterministic die for tests or "loaded" scenarios.
 * Rolls are consumed in the order provided.
 */
class FixedDice implements Dice {
    private final int sides;
    private final Deque<Integer> scripted;

    public FixedDice(int sides, Integer... rolls) {
        if (sides < 2) {
            throw new IllegalArgumentException("Dice must have at least 2 sides, got " + sides);
        }
        this.sides = sides;
        this.scripted = new ArrayDeque<>(Arrays.asList(rolls));
    }

    @Override
    public int roll() {
        if (scripted.isEmpty()) {
            throw new IllegalStateException("No scripted rolls left");
        }
        return scripted.poll();
    }

    @Override
    public int maxRoll() {
        return sides;
    }
}

/**
 * Rolls multiple dice and sums them (e.g., 2d6).
 */
class MultiDice implements Dice {
    private final List<Dice> dice;

    public MultiDice(Dice... dice) {
        if (dice == null || dice.length == 0) {
            throw new IllegalArgumentException("MultiDice needs at least one die");
        }
        this.dice = List.of(dice);
    }

    @Override
    public int roll() {
        int sum = 0;
        for (Dice d : dice) {
            sum += d.roll();
        }
        return sum;
    }

    @Override
    public int maxRoll() {
        int sum = 0;
        for (Dice d : dice) {
            sum += d.maxRoll();
        }
        return sum;
    }
}

// ---------------------------------------------------------------------------
// Game elements: plain int positions (no Coordinates wrapper)
// ---------------------------------------------------------------------------
class GameElement {
    private final int start;
    private final int end;

    public GameElement(int start, int end) {
        this.start = start;
        this.end = end;
    }

    public int getStart() {
        return start;
    }

    public int getEnd() {
        return end;
    }
}

class Snake extends GameElement {
    public Snake(int start, int end) {
        super(start, end);
    }
}

class Ladder extends GameElement {
    public Ladder(int start, int end) {
        super(start, end);
    }
}

// ---------------------------------------------------------------------------
// Game state
// ---------------------------------------------------------------------------
enum State {
    INIT,
    IN_PROGRESS,
    WIN
}

class WinnerStrategy {
    /**
     * Exact-landing rule: player wins only when they land exactly on boardSize.
     */
    public boolean isWin(int position, int boardSize) {
        return position == boardSize;
    }
}

// ---------------------------------------------------------------------------
// Game
// ---------------------------------------------------------------------------
class SnakeAndLadderGame {
    private final int boardSize;
    private final Map<Integer, Integer> snakeMap = new HashMap<>();
    private final Map<Integer, Integer> ladderMap = new HashMap<>();
    private final List<User> players;
    private final Dice dice;
    private final WinnerStrategy winnerStrategy = new WinnerStrategy();

    private State gameState = State.INIT;
    private User winner;

    public SnakeAndLadderGame(int boardSize,
                              List<User> players,
                              List<Snake> snakes,
                              List<Ladder> ladders,
                              Dice dice) {
        // ---- Board ----
        if (boardSize < 2) {
            throw new IllegalArgumentException("boardSize must be >= 2, got " + boardSize);
        }
        this.boardSize = boardSize;

        // ---- Dice ----
        if (dice == null) {
            throw new IllegalArgumentException("dice is required");
        }
        this.dice = dice;

        // ---- Players ----
        if (players == null || players.isEmpty()) {
            throw new IllegalArgumentException("At least one player is required");
        }
        Set<String> names = new HashSet<>();
        for (User p : players) {
            if (p == null) {
                throw new IllegalArgumentException("Player list contains null");
            }
            if (!names.add(p.getName())) {
                throw new IllegalArgumentException("Duplicate player name: " + p.getName());
            }
        }
        this.players = new ArrayList<>(players);

        // ---- Snakes & Ladders ----
        Set<Integer> occupiedStarts = new HashSet<>();

        if (snakes != null) {
            for (Snake s : snakes) {
                validateElement(s, "Snake", occupiedStarts);
                if (s.getStart() <= s.getEnd()) {
                    throw new IllegalArgumentException(
                            "Snake must go down: start=" + s.getStart() + " end=" + s.getEnd());
                }
                snakeMap.put(s.getStart(), s.getEnd());
            }
        }

        if (ladders != null) {
            for (Ladder l : ladders) {
                validateElement(l, "Ladder", occupiedStarts);
                if (l.getStart() >= l.getEnd()) {
                    throw new IllegalArgumentException(
                            "Ladder must go up: start=" + l.getStart() + " end=" + l.getEnd());
                }
                ladderMap.put(l.getStart(), l.getEnd());
            }
        }
    }

    private void validateElement(GameElement e, String kind, Set<Integer> occupiedStarts) {
        int start = e.getStart();
        int end = e.getEnd();

        if (start <= 0 || start > boardSize) {
            throw new IllegalArgumentException(
                    kind + " start out of range [1," + boardSize + "]: " + start);
        }
        if (end <= 0 || end > boardSize) {
            throw new IllegalArgumentException(
                    kind + " end out of range [1," + boardSize + "]: " + end);
        }
        if (!occupiedStarts.add(start)) {
            throw new IllegalArgumentException(
                    kind + " start collides with another element at " + start);
        }
    }

    public void initGame() {
        for (User p : players) {
            p.setPosition(0);
        }
        winner = null;
        gameState = State.INIT;
    }

    public void startGame() {
        initGame();
        gameState = State.IN_PROGRESS;
        run();
    }

    private int applySnakeOrLadder(int position) {
        if (snakeMap.containsKey(position)) {
            int end = snakeMap.get(position);
            System.out.println("  🐍 Bitten at " + position + " → " + end);
            return end;
        }
        if (ladderMap.containsKey(position)) {
            int end = ladderMap.get(position);
            System.out.println("  🪜 Climbed at " + position + " → " + end);
            return end;
        }
        return position;
    }

    private void run() {
        int turn = 0;

        while (winner == null) {
            User player = players.get(turn);
            System.out.println("\nTurn: " + player.getName()
                    + " (pos=" + player.getPosition() + ")");

            int roll = dice.roll();
            int current = player.getPosition();
            int next = current + roll;

            // Exact-landing rule: overshoot means no move
            if (next > boardSize) {
                System.out.println("  Rolled " + roll + " → overshoot, stay at " + current);
            } else {
                System.out.println("  Rolled " + roll + " → " + current + " → " + next);
                next = applySnakeOrLadder(next);
                player.setPosition(next);
                System.out.println("  New position: " + next);

                if (winnerStrategy.isWin(next, boardSize)) {
                    winner = player;
                    break;
                }

                // Extra turn on rolling a 6 (use dice.maxRoll() if not standard d6)
                if (roll == dice.maxRoll()) {
                    System.out.println("  Rolled max → extra turn");
                    continue;
                }
            }

            turn = (turn + 1) % players.size();
        }

        gameState = State.WIN;
        System.out.println("\n🏆 Winner: " + winner.getName());
    }
}

// ---------------------------------------------------------------------------
// Entry point
// ---------------------------------------------------------------------------
//public class Main {
//    public static void main(String[] args) {
//        List<Snake> snakes = List.of(
//                new Snake(17, 7),
//                new Snake(54, 34),
//                new Snake(62, 19),
//                new Snake(64, 60),
//                new Snake(87, 36),
//                new Snake(93, 73),
//                new Snake(95, 75),
//                new Snake(98, 79)
//        );
//
//        List<Ladder> ladders = List.of(
//                new Ladder(1, 38),
//                new Ladder(4, 14),
//                new Ladder(9, 31),
//                new Ladder(21, 42),
//                new Ladder(28, 84),
//                new Ladder(51, 67),
//                new Ladder(72, 91),
//                new Ladder(80, 100)
//        );
//
//        List<User> players = List.of(new User("A"), new User("B"));
//
//        SnakeAndLadderGame game = new SnakeAndLadderGame(
//                100,
//                players,
//                snakes,
//                ladders,
//                new FairDice(6)
//        );
//
//        game.startGame();
//    }
//}