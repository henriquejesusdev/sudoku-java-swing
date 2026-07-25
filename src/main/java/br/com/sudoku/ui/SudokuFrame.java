package br.com.sudoku.ui;

import br.com.sudoku.model.Board;
import br.com.sudoku.model.Cell;
import br.com.sudoku.service.GameService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.Set;

public class SudokuFrame extends JFrame {
    private final GameService service;
    private final SudokuCellPanel[][] cellPanels = new SudokuCellPanel[9][9];
    private final JLabel statusLabel = new JLabel("Status: Não iniciado | Sem erros", SwingConstants.CENTER);
    private int selectedRow = -1;
    private int selectedCol = -1;

    public SudokuFrame(GameService service) {
        super("Jogo Sudoku - Java Swing");
        this.service = service;
        configureWindow();
        buildScreen();
        refreshBoard();
    }

    private void configureWindow() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 680);
        setMinimumSize(new Dimension(820, 620));
        setLocationRelativeTo(null);
    }

    private void buildScreen() {
        setLayout(new BorderLayout(12, 12));
        add(createHeader(), BorderLayout.NORTH);
        add(createBoardPanel(), BorderLayout.CENTER);
        add(createMenuPanel(), BorderLayout.EAST);
        add(statusLabel, BorderLayout.SOUTH);
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel title = new JLabel("SUDOKU", SwingConstants.CENTER);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 30));
        JLabel subtitle = new JLabel("Selecione uma célula ou use as opções do menu", SwingConstants.CENTER);
        panel.add(title, BorderLayout.CENTER);
        panel.add(subtitle, BorderLayout.SOUTH);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        return panel;
    }

    private JPanel createBoardPanel() {
        JPanel boardPanel = new JPanel(new GridLayout(9, 9));
        boardPanel.setPreferredSize(new Dimension(570, 570));
        boardPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 0));

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                SudokuCellPanel cellPanel = new SudokuCellPanel(row, col);
                int selectedR = row;
                int selectedC = col;
                cellPanel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        selectedRow = selectedR;
                        selectedCol = selectedC;
                        Cell cell = service.getBoard().getCell(selectedR, selectedC);
                        JOptionPane.showMessageDialog(SudokuFrame.this,
                                "Célula selecionada: linha " + (selectedR + 1) + ", coluna " + (selectedC + 1)
                                        + (cell.isFixed() ? " (número fixo)" : ""));
                    }
                });
                cellPanels[row][col] = cellPanel;
                boardPanel.add(cellPanel);
            }
        }
        return boardPanel;
    }

    private JPanel createMenuPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Menu interativo"));
        panel.setPreferredSize(new Dimension(260, 0));

        panel.add(createButton("1. Iniciar novo jogo", this::startGame));
        panel.add(Box.createVerticalStrut(8));
        panel.add(createButton("2. Colocar número", this::placeNumber));
        panel.add(Box.createVerticalStrut(8));
        panel.add(createButton("3. Remover número", this::removeNumber));
        panel.add(Box.createVerticalStrut(8));
        panel.add(createButton("4. Verificar jogo", this::verifyGame));
        panel.add(Box.createVerticalStrut(8));
        panel.add(createButton("5. Verificar status", this::showStatus));
        panel.add(Box.createVerticalStrut(8));
        panel.add(createButton("6. Limpar", this::clearBoard));
        panel.add(Box.createVerticalStrut(8));
        panel.add(createButton("7. Finalizar jogo", this::finishGame));
        panel.add(Box.createVerticalStrut(18));
        panel.add(createButton("Rascunho", this::toggleDraft));
        panel.add(Box.createVerticalStrut(8));
        panel.add(createButton("Sair", this::dispose));

        return panel;
    }

    private JButton createButton(String text, Runnable action) {
        JButton button = new JButton(text);
        button.setAlignmentX(CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(230, 38));
        button.addActionListener(event -> action.run());
        return button;
    }

    private void startGame() {
        service.startNewGame();
        selectedRow = -1;
        selectedCol = -1;
        refreshBoard();
        JOptionPane.showMessageDialog(this, "Novo jogo aleatório iniciado com os números fixos.");
    }

    private void placeNumber() {
        PositionInput input = requestPositionAndNumber("Colocar número");
        if (input == null) return;
        runSafely(() -> service.getBoard().placeNumber(input.row, input.col, input.number));
    }

    private void removeNumber() {
        int[] position = requestPosition("Remover número");
        if (position == null) return;
        runSafely(() -> service.getBoard().removeNumber(position[0], position[1]));
    }

    private void toggleDraft() {
        PositionInput input = requestPositionAndNumber("Adicionar/remover número de rascunho");
        if (input == null) return;
        runSafely(() -> service.getBoard().toggleDraft(input.row, input.col, input.number));
    }

    private void verifyGame() {
        refreshBoard();
        int errors = service.getBoard().getConflictingPositions().size();
        JOptionPane.showMessageDialog(this,
                errors == 0 ? "Situação atual exibida. Nenhum conflito encontrado."
                        : "Situação atual exibida. Foram destacadas " + errors + " células em conflito.");
    }

    private void showStatus() {
        refreshBoard();
        JOptionPane.showMessageDialog(this, service.getStatusMessage());
    }

    private void clearBoard() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Remover todos os números e rascunhos informados pelo jogador?",
                "Limpar jogo", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            service.getBoard().clearUserEntries();
            refreshBoard();
        }
    }

    private void finishGame() {
        refreshBoard();
        if (service.canFinish()) {
            JOptionPane.showMessageDialog(this, "Parabéns! O Sudoku foi concluído corretamente.");
            dispose();
        } else if (!service.getBoard().isComplete()) {
            JOptionPane.showMessageDialog(this,
                    "O jogo ainda não pode ser finalizado. Preencha todos os espaços.");
        } else {
            JOptionPane.showMessageDialog(this,
                    "O tabuleiro está completo, mas contém números conflitantes.");
        }
    }

    private PositionInput requestPositionAndNumber(String title) {
        JComboBox<Integer> row = createNumberCombo();
        JComboBox<Integer> col = createNumberCombo();
        JComboBox<Integer> number = createNumberCombo();
        preselect(row, col);

        Object[] fields = {"Linha (vertical):", row, "Coluna (horizontal):", col, "Número:", number};
        int result = JOptionPane.showConfirmDialog(this, fields, title, JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return null;
        return new PositionInput((Integer) row.getSelectedItem() - 1,
                (Integer) col.getSelectedItem() - 1,
                (Integer) number.getSelectedItem());
    }

    private int[] requestPosition(String title) {
        JComboBox<Integer> row = createNumberCombo();
        JComboBox<Integer> col = createNumberCombo();
        preselect(row, col);
        Object[] fields = {"Linha (vertical):", row, "Coluna (horizontal):", col};
        int result = JOptionPane.showConfirmDialog(this, fields, title, JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return null;
        return new int[]{(Integer) row.getSelectedItem() - 1, (Integer) col.getSelectedItem() - 1};
    }

    private JComboBox<Integer> createNumberCombo() {
        return new JComboBox<>(new Integer[]{1, 2, 3, 4, 5, 6, 7, 8, 9});
    }

    private void preselect(JComboBox<Integer> row, JComboBox<Integer> col) {
        if (selectedRow >= 0 && selectedCol >= 0) {
            row.setSelectedItem(selectedRow + 1);
            col.setSelectedItem(selectedCol + 1);
        }
    }

    private void runSafely(Runnable action) {
        try {
            action.run();
            refreshBoard();
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(), "Ação não permitida",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void refreshBoard() {
        Set<String> conflicts = new HashSet<>();
        for (int[] position : service.getBoard().getConflictingPositions()) {
            conflicts.add(position[0] + ":" + position[1]);
        }
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                cellPanels[row][col].update(service.getBoard().getCell(row, col),
                        conflicts.contains(row + ":" + col));
            }
        }
        statusLabel.setText(service.getStatusMessage());
    }

    private record PositionInput(int row, int col, int number) {
    }
}
