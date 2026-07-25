package br.com.sudoku.ui;

import br.com.sudoku.model.Cell;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

public class SudokuCellPanel extends JPanel {
    private final JLabel valueLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel[] draftLabels = new JLabel[9];
    private final JPanel draftsPanel = new JPanel(new GridLayout(3, 3));

    public SudokuCellPanel(int row, int col) {
        setLayout(new BorderLayout());
        setOpaque(true);
        valueLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));

        for (int i = 0; i < 9; i++) {
            draftLabels[i] = new JLabel("", SwingConstants.CENTER);
            draftLabels[i].setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
            draftsPanel.add(draftLabels[i]);
        }
        draftsPanel.setOpaque(false);

        add(valueLabel, BorderLayout.CENTER);
        setCellBorder(row, col);
    }

    public void update(Cell cell, boolean conflict) {
        Integer value = cell.getValue();
        valueLabel.setText(value == null ? "" : String.valueOf(value));
        valueLabel.setForeground(cell.isFixed() ? new Color(25, 52, 110) : new Color(15, 15, 15));

        removeAll();
        if (value != null) {
            add(valueLabel, BorderLayout.CENTER);
        } else {
            for (int i = 1; i <= 9; i++) {
                draftLabels[i - 1].setText(cell.getDrafts().contains(i) ? String.valueOf(i) : "");
            }
            add(draftsPanel, BorderLayout.CENTER);
        }
        setBackground(conflict ? new Color(255, 205, 205) : (cell.isFixed() ? new Color(235, 242, 255) : Color.WHITE));
        revalidate();
        repaint();
    }

    private void setCellBorder(int row, int col) {
        int top = row % 3 == 0 ? 3 : 1;
        int left = col % 3 == 0 ? 3 : 1;
        int bottom = row == 8 ? 3 : 1;
        int right = col == 8 ? 3 : 1;
        setBorder(BorderFactory.createMatteBorder(top, left, bottom, right, new Color(45, 45, 45)));
    }
}
