package br.com.sudoku.app;

import br.com.sudoku.model.Board;
import br.com.sudoku.service.GameService;
import br.com.sudoku.ui.SudokuFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class SudokuApplication {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        int[][] initialValues;
        try {
            initialValues = InitialBoardParser.parse(args);
        } catch (RuntimeException exception) {
            System.err.println("Erro ao carregar posições iniciais: " + exception.getMessage());
            System.err.println("O tabuleiro padrão será utilizado.");
            initialValues = InitialBoardParser.defaultPuzzle();
        }

        int[][] finalInitialValues = initialValues;
        SwingUtilities.invokeLater(() -> {
            Board board = new Board(finalInitialValues);
            GameService service = new GameService(board);
            new SudokuFrame(service).setVisible(true);
        });
    }
}
