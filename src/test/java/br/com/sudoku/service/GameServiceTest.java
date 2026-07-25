package br.com.sudoku.service;

import br.com.sudoku.model.Board;
import br.com.sudoku.model.GameStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameServiceTest {

    @Test
    void deveComecarComoNaoIniciado() {
        GameService service = new GameService(new Board(new int[9][9]));
        assertEquals(GameStatus.NAO_INICIADO, service.getStatus());
        assertFalse(service.hasErrors());
    }

    @Test
    void deveDetectarConflitoNaLinha() {
        Board board = new Board(new int[9][9]);
        board.placeNumber(0, 0, 5);
        board.placeNumber(0, 1, 5);
        GameService service = new GameService(board);
        assertTrue(service.hasErrors());
    }

    @Test
    void naoDeveRemoverNumeroFixo() {
        int[][] values = new int[9][9];
        values[0][0] = 9;
        Board board = new Board(values);
        assertThrows(IllegalStateException.class, () -> board.removeNumber(0, 0));
    }

    @Test
    void limparDeveManterFixosERemoverEntradasDoUsuario() {
        int[][] values = new int[9][9];
        values[0][0] = 9;
        Board board = new Board(values);
        board.placeNumber(0, 1, 3);
        board.toggleDraft(0, 2, 4);

        board.clearUserEntries();

        assertEquals(9, board.getCell(0, 0).getValue());
        assertNull(board.getCell(0, 1).getValue());
        assertTrue(board.getCell(0, 2).getDrafts().isEmpty());
    }

    @Test
    void novoJogoAleatorioDeveGerarTabuleiroIncompletoSemConflitos() {
        GameService service = new GameService(new Board(new int[9][9]));

        service.startNewGame();

        assertEquals(GameStatus.INCOMPLETO, service.getStatus());
        assertFalse(service.hasErrors());
        assertFalse(service.getBoard().isComplete());
    }
}
