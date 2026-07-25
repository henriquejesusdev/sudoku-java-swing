package br.com.sudoku.model;

public enum GameStatus {
    NAO_INICIADO("Não iniciado"),
    INCOMPLETO("Incompleto"),
    COMPLETO("Completo");

    private final String descricao;

    GameStatus(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
