package br.com.sudoku.service;

import br.com.sudoku.model.Board;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class PuzzleGenerator {
    private static final int CELLS_TO_REMOVE = 45;

    private PuzzleGenerator() {
    }

    public static int[][] randomPuzzle() {
        int[][] puzzle = copy(createSolvedBoard());
        List<Integer> positions = new ArrayList<>();

        for (int i = 0; i < Board.SIZE * Board.SIZE; i++) {
            positions.add(i);
        }
        Collections.shuffle(positions);

        for (int i = 0; i < CELLS_TO_REMOVE; i++) {
            int position = positions.get(i);
            puzzle[position / Board.SIZE][position % Board.SIZE] = 0;
        }

        return puzzle;
    }

    private static int[][] createSolvedBoard() {
        List<Integer> rows = shuffledIndexes();
        List<Integer> cols = shuffledIndexes();
        List<Integer> numbers = shuffledNumbers();
        int[][] board = new int[Board.SIZE][Board.SIZE];

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                int pattern = (rows.get(row) * 3 + rows.get(row) / 3 + cols.get(col)) % Board.SIZE;
                board[row][col] = numbers.get(pattern);
            }
        }

        return board;
    }

    private static List<Integer> shuffledIndexes() {
        List<Integer> groups = shuffledGroupIndexes();
        List<Integer> indexes = new ArrayList<>();

        for (Integer group : groups) {
            List<Integer> inner = shuffledGroupIndexes();
            for (Integer index : inner) {
                indexes.add(group * 3 + index);
            }
        }

        return indexes;
    }

    private static List<Integer> shuffledGroupIndexes() {
        List<Integer> indexes = new ArrayList<>(List.of(0, 1, 2));
        Collections.shuffle(indexes);
        return indexes;
    }

    private static List<Integer> shuffledNumbers() {
        List<Integer> numbers = new ArrayList<>();
        for (int number = 1; number <= Board.SIZE; number++) {
            numbers.add(number);
        }
        Collections.shuffle(numbers, ThreadLocalRandom.current());
        return numbers;
    }

    private static int[][] copy(int[][] source) {
        int[][] copy = new int[Board.SIZE][Board.SIZE];
        for (int row = 0; row < Board.SIZE; row++) {
            System.arraycopy(source[row], 0, copy[row], 0, Board.SIZE);
        }
        return copy;
    }
}
