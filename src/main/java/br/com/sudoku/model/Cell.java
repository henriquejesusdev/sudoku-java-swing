package br.com.sudoku.model;

import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

public class Cell {
    private Integer value;
    private final boolean fixed;
    private final Set<Integer> drafts = new TreeSet<>();

    public Cell(Integer value, boolean fixed) {
        this.value = value;
        this.fixed = fixed;
    }

    public Integer getValue() {
        return value;
    }

    public void setValue(Integer value) {
        if (fixed) {
            throw new IllegalStateException("Não é possível alterar um número fixo.");
        }
        this.value = value;
        if (value != null) {
            drafts.clear();
        }
    }

    public boolean isFixed() {
        return fixed;
    }

    public Set<Integer> getDrafts() {
        return Collections.unmodifiableSet(drafts);
    }

    public void toggleDraft(int number) {
        if (fixed || value != null) {
            throw new IllegalStateException("Rascunhos só podem ser usados em células vazias e não fixas.");
        }
        if (!drafts.add(number)) {
            drafts.remove(number);
        }
    }

    public void clearDrafts() {
        drafts.clear();
    }
}
