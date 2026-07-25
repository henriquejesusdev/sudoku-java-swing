package br.com.sudoku.app;

public final class InitialBoardParser {
    private InitialBoardParser() {
    }

    public static int[][] parse(String[] args) {
        int[][] board = new int[9][9];
        if (args == null || args.length == 0) {
            return defaultPuzzle();
        }

        for (String arg : args) {
            String[] parts = arg.split("=");
            if (parts.length != 2) {
                throw new IllegalArgumentException("Argumento inválido: " + arg + ". Use linha,coluna=valor.");
            }
            String[] position = parts[0].split(",");
            if (position.length != 2) {
                throw new IllegalArgumentException("Posição inválida: " + parts[0]);
            }
            int row = Integer.parseInt(position[0].trim()) - 1;
            int col = Integer.parseInt(position[1].trim()) - 1;
            int value = Integer.parseInt(parts[1].trim());

            if (row < 0 || row > 8 || col < 0 || col > 8 || value < 1 || value > 9) {
                throw new IllegalArgumentException("Linha, coluna e valor devem estar entre 1 e 9: " + arg);
            }
            board[row][col] = value;
        }
        return board;
    }

    public static int[][] defaultPuzzle() {
        return new int[][]{
                {9, 5, 8, 0, 0, 0, 0, 2, 0},
                {0, 0, 0, 2, 5, 6, 0, 4, 0},
                {0, 0, 6, 0, 0, 0, 5, 1, 7},
                {6, 0, 0, 3, 7, 8, 0, 0, 0},
                {7, 8, 4, 0, 0, 0, 9, 3, 2},
                {0, 0, 0, 4, 2, 9, 0, 0, 8},
                {4, 9, 2, 0, 0, 0, 1, 0, 0},
                {0, 6, 0, 5, 8, 1, 0, 0, 0},
                {0, 1, 0, 0, 0, 0, 7, 6, 3}
        };
    }
}
