package uni;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class TrithemiusCipherGUI extends JFrame {

    private JTextField alphabetField;
    private JTextField keyField;
    private JTextArea inputTextArea;
    private JTextArea outputTextArea;
    private JTable stepsTable;
    private DefaultTableModel stepsModel;
    private JTextArea descriptionArea;
    private JTable alphabetTable;
    private DefaultTableModel alphabetTableModel;

    private List<Step> steps = new ArrayList<>();
    private int currentStep = 0;

    private int highlightedRow = -1;
    private int highlightedColumn = -1;

    public TrithemiusCipherGUI() {
        setTitle("Trithemius method — encryption/decryption (key — word)");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setExtendedState(Frame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);

        JPanel main = new JPanel(new BorderLayout(10,8));
        main.setBorder(new EmptyBorder(10,10,10,10));
        setContentPane(main);

        // Top: alphabet + key
        JPanel topPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        JPanel alphabetPanel = initAlphabetPanel();
        JPanel keyPanel = initKeyPanel();
        topPanel.add(alphabetPanel);
        topPanel.add(keyPanel);
        main.add(topPanel, BorderLayout.NORTH);

        // Center: input/output text
        JPanel center = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6,6,2,6);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 0.5;
        gbc.weighty = 1;

        JPanel inputPanel = initInputPanel();
        gbc.gridx = 0;
        gbc.gridy = 0;
        center.add(inputPanel, gbc);

        JPanel outputPanel = initOutputPanel();
        gbc.gridx = 1;
        gbc.gridy = 0;
        center.add(outputPanel, gbc);

        JPanel actions = initActionsPanel();
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.weighty = 0;
        center.add(actions, gbc);

        // Bottom: tables + description
        JPanel bottom = new JPanel(new GridBagLayout());
        bottom.setBorder(BorderFactory.createTitledBorder("Method of applying the cipher (step-by-step)"));
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.BOTH;

        // Alphabet table
        JScrollPane alphabetScroll = initAlphabetScroll();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.9;
        gbc.weighty = 1.0;
        bottom.add(alphabetScroll, gbc);

        // Right panel: Steps table + controls
        JPanel rightPanel = new JPanel(new BorderLayout(5,5));

        JScrollPane stepsScroll = initStepsScroll();
        rightPanel.add(stepsScroll, BorderLayout.CENTER);
        JPanel controlPanel = initControlPanel();
        rightPanel.add(controlPanel, BorderLayout.SOUTH);
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.4;
        bottom.add(rightPanel, gbc);

        // Description area
        JScrollPane descriptionScroll = initDescriptionScroll();
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.weightx = 0.35;
        bottom.add(descriptionScroll, gbc);

        // Scaling Container
        JPanel content = new JPanel(new GridBagLayout());
        GridBagConstraints cgbc = new GridBagConstraints();
        cgbc.fill = GridBagConstraints.BOTH;
        cgbc.insets = new Insets(5,5,5,5);
        cgbc.gridx = 0;
        cgbc.gridy = 0;
        cgbc.weightx = 1.0;
        cgbc.weighty = 0.2;
        content.add(center, cgbc);
        cgbc.gridy = 1;
        cgbc.weighty = 0.8;
        content.add(bottom, cgbc);

        main.add(content, BorderLayout.CENTER);
    }

    private JPanel initAlphabetPanel() {
        JPanel alphabetPanel = new JPanel(new BorderLayout(5,5));
        alphabetPanel.setBorder(BorderFactory.createTitledBorder("Alphabet (sequence from unique symbols)"));
        alphabetField = new JTextField(getDefaultAlphabet());
        alphabetField.setFont(alphabetField.getFont().deriveFont(Font.PLAIN, 16f));
        alphabetPanel.add(alphabetField, BorderLayout.CENTER);
        JButton restoreDefault = new JButton("Restore by default");
        restoreDefault.addActionListener(e -> alphabetField.setText(getDefaultAlphabet()));
        alphabetPanel.add(restoreDefault, BorderLayout.EAST);

        return alphabetPanel;
    }

    private JPanel initKeyPanel() {
        JPanel keyPanel = new JPanel(new BorderLayout(5,5));
        keyPanel.setBorder(BorderFactory.createTitledBorder("Key"));
        keyField = new JTextField();
        keyField.setFont(keyField.getFont().deriveFont(Font.PLAIN, 16f));
        keyField.setBorder(BorderFactory.createCompoundBorder(
                keyField.getBorder(),
                new EmptyBorder(5,10,5,10)
        ));
        keyPanel.add(keyField, BorderLayout.CENTER);
        JLabel keyHint = new JLabel("Key has to contain alphabet symbols (others can be skipped).");
        keyHint.setFont(keyHint.getFont().deriveFont(Font.ITALIC, 11f));
        keyPanel.add(keyHint, BorderLayout.SOUTH);

        return keyPanel;
    }

    private JPanel initInputPanel() {
        JPanel inputPanel = new JPanel(new BorderLayout(5,5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Input text (type or load)"));
        inputTextArea = new JTextArea();
        inputTextArea.setLineWrap(true);
        inputTextArea.setWrapStyleWord(true);
        inputTextArea.setFont(inputTextArea.getFont().deriveFont(Font.PLAIN, 15f));
        inputTextArea.setPreferredSize(new Dimension(400,100));
        inputPanel.add(new JScrollPane(inputTextArea), BorderLayout.CENTER);
        JButton loadBtn = new JButton("Load from file...");
        loadBtn.addActionListener(e -> loadFromFile());
        inputPanel.add(loadBtn, BorderLayout.SOUTH);

        return inputPanel;
    }

    private JPanel initOutputPanel() {
        JPanel outputPanel = new JPanel(new BorderLayout(5,5));
        outputPanel.setBorder(BorderFactory.createTitledBorder("Result (encrypted/decrypted text)"));
        outputTextArea = new JTextArea();
        outputTextArea.setLineWrap(true);
        outputTextArea.setWrapStyleWord(true);
        outputTextArea.setFont(outputTextArea.getFont().deriveFont(Font.PLAIN, 15f));
        outputTextArea.setPreferredSize(new Dimension(400,100));
        outputTextArea.setEditable(false);
        outputPanel.add(new JScrollPane(outputTextArea), BorderLayout.CENTER);
        JButton saveBtn = new JButton("Save to file...");
        saveBtn.addActionListener(e -> saveToFile(outputTextArea.getText()));
        outputPanel.add(saveBtn, BorderLayout.SOUTH);

        return outputPanel;
    }

    private JPanel initActionsPanel() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
        JButton encryptBtn = new JButton("Encrypt");
        JButton decryptBtn = new JButton("Decrypt");
        JButton clearStepsBtn = new JButton("Clear steps");
        actions.add(encryptBtn);
        actions.add(decryptBtn);
        actions.add(clearStepsBtn);
        encryptBtn.addActionListener(e -> perform(true));
        decryptBtn.addActionListener(e -> perform(false));
        clearStepsBtn.addActionListener(e -> clearSteps());

        return actions;
    }

    private JScrollPane initAlphabetScroll() {
        alphabetTableModel = new DefaultTableModel();
        alphabetTable = new JTable(alphabetTableModel);
        alphabetTable.setEnabled(false);
        alphabetTable.getTableHeader().setResizingAllowed(false);
        alphabetTable.getTableHeader().setReorderingAllowed(false);


        String alphabet = alphabetField.getText();
        int n = alphabet.length();
        int cellSize = 500 / (n+1) + 2;

        alphabetTable.setRowHeight(cellSize);

        SwingUtilities.invokeLater(() -> {
            for (int i = 0; i < alphabetTable.getColumnModel().getColumnCount(); i++) {
                alphabetTable.getColumnModel().getColumn(i).setPreferredWidth(cellSize);
            }
        });

        JScrollPane alphabetScroll = new JScrollPane(alphabetTable);
        alphabetScroll.setPreferredSize(new Dimension(500,500));

        return alphabetScroll;
    }

    private JScrollPane initStepsScroll() {
        stepsModel = new DefaultTableModel(new Object[]{"#","Input symbol","Key symbol","Shift","Result"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        stepsTable = new JTable(stepsModel);
        stepsTable.setFillsViewportHeight(true);
        stepsTable.getColumnModel().getColumn(0).setMaxWidth(50);
        stepsTable.getTableHeader().setResizingAllowed(false);
        stepsTable.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer stepsRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setForeground(Color.BLACK);
                c.setBackground(Color.WHITE);

                if (row == currentStep - 1) {
                    if (column == 1) {
                        c.setBackground(new Color(47, 47, 227));
                    } else if (column == 2) {
                        c.setBackground(new Color(0, 200, 0));
                    } else if (column == 4) {
                        c.setBackground(Color.YELLOW);
                    }
                }

                return c;
            }
        };

        for (int i = 0; i < stepsTable.getColumnCount(); i++) {
            stepsTable.getColumnModel().getColumn(i).setCellRenderer(stepsRenderer);
        }

        return new JScrollPane(stepsTable);
    }

    private JPanel initControlPanel() {
        JPanel controlPanel = new JPanel(new GridLayout(0,1,5,5));
        JButton stepBtn = new JButton("Step");
        JButton autoBtn = new JButton("Auto");
        JSlider speedSlider = new JSlider(100,1000,500);
        speedSlider.setInverted(true);
        controlPanel.add(stepBtn);
        controlPanel.add(autoBtn);
        controlPanel.add(new JLabel("Auto crypt speed:"));
        controlPanel.add(speedSlider);

        stepBtn.addActionListener(e -> performStep());

        autoBtn.addActionListener(e -> {
            new Thread(() -> {
                while (currentStep < steps.size()) {
                    SwingUtilities.invokeLater(this::performStep);
                    try { Thread.sleep(speedSlider.getValue()); } catch (InterruptedException ignored) {}
                }
            }).start();
        });

        return controlPanel;
    }

    private JScrollPane initDescriptionScroll() {
        descriptionArea = new JTextArea();
        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setText(getAlgorithmDescription());
        descriptionArea.setFont(descriptionArea.getFont().deriveFont(13f));
        descriptionArea.setBackground(new Color(250,250,250));
        descriptionArea.setBorder(BorderFactory.createTitledBorder("Algorithm description"));
        return new JScrollPane(descriptionArea);
    }

    private void performStep() {
        if (currentStep < steps.size()) {
            Step s = steps.get(currentStep);
            stepsModel.addRow(new Object[]{s.index + 1, s.inputChar, s.keyChar, s.shiftStr(), s.resultChar});

            int lastRow = stepsModel.getRowCount() - 1;
            stepsTable.scrollRectToVisible(stepsTable.getCellRect(lastRow, 0, true));


            String alphabet = alphabetField.getText().toUpperCase();
            highlightedColumn = alphabet.indexOf(Character.toUpperCase(s.inputChar)) + 1;
            highlightedRow = s.keyChar == null ? -1 : alphabet.indexOf(s.keyChar);
            alphabetTable.repaint();
            alphabetTable.getTableHeader().revalidate();
            alphabetTable.getTableHeader().repaint();


            if (highlightedRow >= 0 && highlightedColumn >= 0) {
                Rectangle cellRect = alphabetTable.getCellRect(highlightedRow, highlightedColumn, true);
                alphabetTable.scrollRectToVisible(cellRect);
            }


            currentStep++;
            stepsTable.repaint();
        }
    }

    private void updateAlphabetTable(String alphabet) {
        alphabetTableModel.setColumnCount(0);
        alphabetTableModel.setRowCount(0);

        String[] chars = alphabet.split("");
        alphabetTableModel.addColumn("");
        for (String ch : chars) alphabetTableModel.addColumn(ch);

        for (int i = 0; i < chars.length; i++) {
            Object[] row = new Object[chars.length + 1];
            row[0] = chars[i];
            for (int j = 0; j < chars.length; j++) {
                row[j + 1] = chars[(i + j) % chars.length];
            }
            alphabetTableModel.addRow(row);
        }

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                c.setForeground(Color.BLACK);

                // Base color
                c.setBackground(Color.WHITE);

                // First column highlight
                if (column == 0) {
                    c.setBackground(new Color(230, 255, 230)); // light green
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                }

                if (highlightedRow >= 0 && highlightedColumn >= 0) {
                    if (row == highlightedRow && column > 0 && column < highlightedColumn) {
                        c.setBackground(new Color(220, 220, 220)); // light grey
                    }
                    if (row == highlightedRow && column == 0 && column < highlightedColumn) {
                        c.setBackground(new Color(0, 200, 0));
                    }
                    if (column == highlightedColumn && row >= 0 && row < highlightedRow) {
                        c.setBackground(new Color(220, 220, 220)); // light grey
                    }
                }

                if (row == highlightedRow && column == highlightedColumn) {
                    c.setBackground(Color.YELLOW);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                }

                return c;
            }
        };

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                c.setFont(c.getFont().deriveFont(Font.BOLD));
                setOpaque(true);

                if (column == highlightedColumn) {
                    c.setBackground(new Color(47, 47, 227));
                    c.setForeground(Color.BLACK);
                } else {
                    c.setBackground(new Color(200, 220, 255));
                    c.setForeground(Color.BLACK);
                }

                return c;
            }
        };

        alphabetTable.getTableHeader().setDefaultRenderer(headerRenderer);


        for (int i = 0; i < alphabetTable.getColumnModel().getColumnCount(); i++) {
            alphabetTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        alphabetTable.repaint();
        alphabetTable.getTableHeader().revalidate();
        alphabetTable.getTableHeader().repaint();

    }

    private String getDefaultAlphabet() {
        return "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    }

    private String getAlgorithmDescription() {
        return """
                Algorithm (Trithemius with keyword):
                1) The user specifies an alphabet - a sequence of unique letters (e.g., A..Z).
                2) The user enters a keyword (the key must consist of characters from this alphabet).
                3) During the processing of each plaintext symbol, if the symbol belongs to the alphabet, 
                the current key character is used (the key is cyclically repeated only for the characters being processed).
                    shift = position(key_symbol) in the alphabet (indexing from 0).
                    encrypted_symbol = alphabet[(position(input_symbol) + shift) mod N]
                    decryption: subtract shift (modulo N).
                4) Symbols not found in the alphabet (e.g. punctuation, spaces, numbers) remain unchanged and do not consume the key symbol.
                The table shows step-by-step for each processed character: the index, the input character, the key character, 
                the shift magnitude and the result. This helps to visualize the encryption/decryption process. An alphabet table is also provided.
                Note: ensure that the alphabet contains unique characters; if the key contains characters, 
                which are not in the alphabet — the program will report a warning.""";
    }

    private void loadFromFile() {
        JFileChooser chooser = new JFileChooser();
        int rc = chooser.showOpenDialog(this);
        if (rc == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line).append("\n");
                inputTextArea.setText(sb.toString());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error reading file:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void saveToFile(String text) {
        JFileChooser chooser = new JFileChooser();
        int rc = chooser.showSaveDialog(this);
        if (rc == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8))) {
                bw.write(text);
                JOptionPane.showMessageDialog(this, "File saved!", "Information", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error saving file:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearSteps() {
        stepsModel.setRowCount(0);
        currentStep = 0;
        highlightedRow = -1;
        highlightedColumn = -1;
        alphabetTable.repaint();
        alphabetTable.getTableHeader().revalidate();
        alphabetTable.getTableHeader().repaint();
    }

    private void perform(boolean encrypt) {
        clearSteps();

        String alphabet = alphabetField.getText();
        if (alphabet == null || alphabet.isBlank()) {
            JOptionPane.showMessageDialog(this, "Alphabet can't be empty.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        alphabet = alphabet.toUpperCase();
        alphabetField.setText(alphabet);

        if (!isUniqueChars(alphabet)) {
            JOptionPane.showMessageDialog(this, "Alphabet must contain unique alphabetical letters (no repeats).", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        updateAlphabetTable(alphabet);

        String key = keyField.getText();
        if (key == null || key.isBlank()) {
            JOptionPane.showMessageDialog(this, "Key can't be empty.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        key = key.toUpperCase();
        keyField.setText(key);

        for (char kc : key.toCharArray()) {
            if (alphabet.indexOf(kc) < 0) {
                int res = JOptionPane.showConfirmDialog(this,
                        "Key contains symbol '" + kc + "', which is not in alphabet.\n" +
                                "Continue and ignore it in key? (it will be cleared)",
                        "Warning", JOptionPane.YES_NO_OPTION);
                if (res != JOptionPane.YES_OPTION) {
                    return;
                } else {
                    break;
                }
            }
        }

        String input = inputTextArea.getText();
        if (input == null) input = "";

        CipherResult result = processTrithemius(input, alphabet, key, encrypt);
        outputTextArea.setText(result.output);
        steps = result.steps;
        currentStep = 0;
    }

    private CipherResult processTrithemius(String input, String alphabet, String key, boolean encrypt) {
        CipherResult res = TrithemiusLogic.process(input, alphabet, key, encrypt);

        if (res.cleanedKey == null || res.cleanedKey.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "After filtering, the key does not contain alphabet characters. Operation cancelled.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return new CipherResult(input, res.steps);
        }

        keyField.setText(res.cleanedKey);

        return res;
    }

    private boolean isUniqueChars(String s) {
        if (!s.chars().allMatch(Character::isLetter)) return false;

        long distinctCount = s.chars().distinct().count();
        return distinctCount == s.length();
    }
}
