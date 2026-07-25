package br.com.sudoku.service;

import br.com.sudoku.model.Board;
import br.com.sudoku.model.GameStatus;

public class GameService {
    private final Board board;

    public GameService(Board board) {
        this.board = board;
    }

    public Board getBoard() {
        return board;
    }

    public void startNewGame() {
        board.load(PuzzleGenerator.randomPuzzle());
        board.start();
    }

    public GameStatus getStatus() {
        if (!board.isStarted() && !board.hasUserEntries()) {
            return GameStatus.NAO_INICIADO;
        }
        return board.isComplete() ? GameStatus.COMPLETO : GameStatus.INCOMPLETO;
    }

    public boolean hasErrors() {
        return !board.getConflictingPositions().isEmpty();
    }

    public boolean canFinish() {
        return board.isComplete() && !hasErrors();
    }

    public String getStatusMessage() {
        GameStatus status = getStatus();
        if (status == GameStatus.NAO_INICIADO) {
            return "Status: Não iniciado | Sem erros";
        }
        return "Status: " + status.getDescricao() + " | " + (hasErrors() ? "Contém erros" : "Sem erros");
    }
}
