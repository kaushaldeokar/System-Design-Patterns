package com.api.snakeLadder;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

interface Dice {
    int roll();
    boolean maxRoll(int num);
}

class FairDice implements Dice {
    private final int maxRoll;

    public FairDice(int maxRoll) {
        this.maxRoll = maxRoll;
    }

    public int roll() {
        return getRandomNumberUsingNextInt(1, maxRoll + 1);
    }

    public boolean maxRoll(int num) {
        return maxRoll == num;
    }

    protected int getRandomNumberUsingNextInt(int min, int max) {
        return ThreadLocalRandom.current().nextInt(min, max);
    }
}

abstract class GameElement {
    protected final int start, end;

    public GameElement(int start, int end) {
        this.start = start;
        this.end = end;
    }

    public int getDestination() { return 0; }
    public int getStart()       { return 0; }
}

class Snake extends GameElement {
    public Snake(int start, int end) {
        super(start, end);
    }

    public int getDestination() { return Math.min(super.end, super.start); }
    public int getStart()       { return Math.max(super.end, super.start); }
}

class Ladder extends GameElement {
    public Ladder(int start, int end) {
        super(start, end);
    }

    public int getDestination() { return Math.max(super.end, super.start); }
    public int getStart()       { return Math.min(super.end, super.start); }
}

class Player {
    private final String name;
    private int coordinates;

    public Player(String name) {
        this.name = name;
        this.coordinates = 0;
    }

    public void setCoordinates(int x) { this.coordinates = x; }
    public int getCoordinates()       { return this.coordinates; }
    public String getName()           { return this.name; }
}

enum State { INIT, PROGRESS, WIN }

interface Win {
    boolean isWin(int size, int num);
}

class ExactWin implements Win {
    public boolean isWin(int size, int num) {
        return (num == size);
    }
}

class Game {
    private final int boardSize;
    private final List<Player> players;
    private final Dice dice;
    private final Map<Integer, GameElement> gameElements;

    private Player winner = null;
    private State state = State.INIT;
    private Win win;

    public Game(int size, List<GameElement> elements, Dice dice, List<Player> players, Win win) {
        this.gameElements = new ConcurrentHashMap<>();
        this.players = new ArrayList<>(players);
        this.boardSize = size;
        this.dice = dice;
        this.win = win;
        addGameElements(elements);
        init();
    }

    public void run() {
        init();
        state = State.PROGRESS;

        System.out.println("========================================");
        System.out.println("  SNAKE AND LADDER - GAME START");
        System.out.println("  Board size : " + boardSize);
        System.out.println("  Players    : " + players.size());
        System.out.println("  Elements   : " + gameElements.size());
        System.out.println("========================================");

        int turn = 0;
        while (state.equals(State.PROGRESS)) {
            Player player = players.get(turn);
            System.out.println();
            System.out.println("----------------------------------------");
            System.out.println("Turn: " + player.getName()
                    + " | position=" + player.getCoordinates());
            System.out.println("----------------------------------------");

            int rollNum = dice.roll();
            System.out.println("  Dice rolled: " + rollNum);

            int newIdx = player.getCoordinates() + rollNum;
            System.out.println("  Move: " + player.getCoordinates()
                    + " + " + rollNum + " = " + newIdx);

            if (gameElements.containsKey(newIdx)) {
                GameElement element = gameElements.get(newIdx);
                int destination = element.getDestination();
                System.out.println("  Hit " + element.getClass().getSimpleName()
                        + " at " + newIdx + " -> " + destination);
                newIdx = destination;
            }

            player.setCoordinates(newIdx);
            System.out.println("  New position: " + player.getName()
                    + " = " + newIdx);

            if (win.isWin(boardSize, newIdx)) {
                state = State.WIN;
                winner = player;
                System.out.println();
                System.out.println("========================================");
                System.out.println("  WINNER: " + player.getName()
                        + " at position " + newIdx);
                System.out.println("========================================");
                break;
            }

            if (dice.maxRoll(rollNum)) {
                System.out.println("  Rolled max -> Turn Continues: "
                        + player.getName());
                continue;
            }

            turn = (turn + 1) % players.size();
        }
    }

    public void init() {
        state = State.INIT;
    }

    public void addGameElements(List<GameElement> elements) {
        for (GameElement element : elements) {
            this.gameElements.put(element.getStart(), element);
        }
    }

    public void addPlayers(List<Player> players) {
        this.players.addAll(players);
    }
}

public class Main {
    public static void main(String[] args) {
        List<GameElement> elements = new ArrayList<>();

        elements.add(new Snake(17, 7));
        elements.add(new Snake(54, 34));
        elements.add(new Snake(62, 19));
        elements.add(new Snake(64, 60));
        elements.add(new Snake(87, 36));
        elements.add(new Snake(93, 73));
        elements.add(new Snake(95, 75));
        elements.add(new Snake(98, 79));

        elements.add(new Ladder(1, 38));
        elements.add(new Ladder(4, 14));
        elements.add(new Ladder(9, 31));
        elements.add(new Ladder(21, 42));
        elements.add(new Ladder(28, 84));
        elements.add(new Ladder(51, 67));
        elements.add(new Ladder(72, 91));
        elements.add(new Ladder(80, 100));

        List<Player> players = new ArrayList<>();
        players.add(new Player("A"));
        players.add(new Player("B"));

        Dice dice = new FairDice(6);
        Win win = new ExactWin();

        Game game = new Game(100, elements, dice, players, win);
        game.run();
    }
}