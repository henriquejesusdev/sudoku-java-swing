package br.com.sudoku.model;

import java.util.ArrayList;
import java.util.List;

public class Board {
    public static final int SIZE = 9;
    private final Cell[][] cells = new Cell[SIZE][SIZE];
    private boolean started;

    public Board(int[][] initialValues) {
        load(initialValues);
    }

    public void load(int[][] initialValues) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                int value = initialValues[row][col];
                cells[row][col] = new Cell(value == 0 ? null : value, value != 0);
            }
        }
        started = false;
    }

    public Cell getCell(int row, int col) {
        validatePosition(row, col);
        return cells[row][col];
    }

    public void start() {
        started = true;
    }

    public boolean isStarted() {
        return started;
    }

    public void placeNumber(int row, int col, int number) {
        validateNumber(number);
        Cell cell = getCell(row, col);
        if (cell.getValue() != null) {
            throw new IllegalStateException("A posição já está preenchida.");
        }
        cell.setValue(number);
        started = true;
    }

    public void removeNumber(int row, int col) {
        Cell cell = getCell(row, col);
        if (cell.isFixed()) {
            throw new IllegalStateException("O número é fixo e não pode ser removido.");
        }
        if (cell.getValue() == null) {
            throw new IllegalStateException("A posição já está vazia.");
        }
        cell.setValue(null);
    }

    public void toggleDraft(int row, int col, int number) {
        validateNumber(number);
        getCell(row, col).toggleDraft(number);
        started = true;
    }

    public void clearUserEntries() {
        for (Cell[] row : cells) {
            for (Cell cell : row) {
                if (!cell.isFixed()) {
                    if (cell.getValue() != null) {
                        cell.setValue(null);
                    }
                    cell.clearDrafts();
                }
            }
        }
    }

    public boolean isComplete() {
        for (Cell[] row : cells) {
            for (Cell cell : row) {
                if (cell.getValue() == null) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean hasUserEntries() {
        for (Cell[] row : cells) {
            for (Cell cell : row) {
                if (!cell.isFixed() && (cell.getValue() != null || !cell.getDrafts().isEmpty())) {
                    return true;
                }
            }
        }
        return false;
    }

    public List<int[]> getConflictingPositions() {
        List<int[]> conflicts = new ArrayList<>();
        boolean[][] marked = new boolean[SIZE][SIZE];

        for (int row = 0; row < SIZE; row++) {
            markDuplicatesInRow(row, marked);
        }
        for (int col = 0; col < SIZE; col++) {
            markDuplicatesInColumn(col, marked);
        }
        for (int boxRow = 0; boxRow < SIZE; boxRow += 3) {
            for (int boxCol = 0; boxCol < SIZE; boxCol += 3) {
                markDuplicatesInBox(boxRow, boxCol, marked);
            }
        }

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (marked[row][col]) {
                    conflicts.add(new int[]{row, col});
                }
            }
        }
        return conflicts;
    }

    private void markDuplicatesInRow(int row, boolean[][] marked) {
        for (int col = 0; col < SIZE; col++) {
            Integer value = cells[row][col].getValue();
            if (value == null) continue;
            for (int other = col + 1; other < SIZE; other++) {
                if (value.equals(cells[row][other].getValue())) {
                    marked[row][col] = true;
                    marked[row][other] = true;
                }
            }
        }
    }

    private void markDuplicatesInColumn(int col, boolean[][] marked) {
        for (int row = 0; row < SIZE; row++) {
            Integer value = cells[row][col].getValue();
            if (value == null) continue;
            for (int other = row + 1; other < SIZE; other++) {
                if (value.equals(cells[other][col].getValue())) {
                    marked[row][col] = true;
                    marked[other][col] = true;
                }
            }
        }
    }

    private void markDuplicatesInBox(int startRow, int startCol, boolean[][] marked) {
        for (int index = 0; index < 9; index++) {
            int row = startRow + index / 3;
            int col = startCol + index % 3;
            Integer value = cells[row][col].getValue();
            if (value == null) continue;
            for (int other = index + 1; other < 9; other++) {
                int otherRow = startRow + other / 3;
                int otherCol = startCol + other % 3;
                if (value.equals(cells[otherRow][otherCol].getValue())) {
                    marked[row][col] = true;
                    marked[otherRow][otherCol] = true;
                }
            }
        }
    }

    private void validatePosition(int row, int col) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) {
            throw new IllegalArgumentException("Linha e coluna devem estar entre 1 e 9.");
        }
    }

    private void validateNumber(int number) {
        if (number < 1 || number > 9) {
            throw new IllegalArgumentException("O número deve estar entre 1 e 9.");
        }
    }
}
