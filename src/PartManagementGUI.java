import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.HashMap;
import java.util.Map;
import java.io.*;
import java.nio.file.*;


public class PartManagementGUI extends JFrame {
    private Map<String, Part> parts = new HashMap<>();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField idField, nameField, categoryField, quantityField, priceField;

    public PartManagementGUI() {
        loadFromFile();
        setTitle("部品管理システム");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        String[] columns = {"ID", "部品名", "カテゴリ", "数量", "価格"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedPart();
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel inputPanel = new JPanel(new GridLayout(6, 2));
        inputPanel.add(new JLabel("ID:")); idField = new JTextField(); inputPanel.add(idField);
        inputPanel.add(new JLabel("部品名:")); nameField = new JTextField(); inputPanel.add(nameField);
        inputPanel.add(new JLabel("カテゴリ:")); categoryField = new JTextField(); inputPanel.add(categoryField);
        inputPanel.add(new JLabel("数量:")); quantityField = new JTextField(); inputPanel.add(quantityField);
        inputPanel.add(new JLabel("価格:")); priceField = new JTextField(); inputPanel.add(priceField);

        JPanel buttonPanel = new JPanel();
        JButton addBtn = new JButton("追加");
        JButton delBtn = new JButton("削除");
        JButton totalBtn = new JButton("合計金額");
        JButton saveBtn = new JButton("CSV保存");
        JButton loadBtn = new JButton("CSV読込");
        JButton saveFileBtn = new JButton("ファイル保存");
        addBtn.addActionListener(this::addPart);
        delBtn.addActionListener(this::deletePart);
        totalBtn.addActionListener(this::showTotal);
        saveBtn.addActionListener(this::saveCSV);
        loadBtn.addActionListener(this::loadCSV);
        saveFileBtn.addActionListener(this::saveToFile);
        buttonPanel.add(addBtn); buttonPanel.add(delBtn); buttonPanel.add(totalBtn);
        buttonPanel.add(saveBtn); buttonPanel.add(loadBtn); buttonPanel.add(saveFileBtn);
        inputPanel.add(buttonPanel);

        add(inputPanel, BorderLayout.SOUTH);
        setSize(600, 400);
        setLocationRelativeTo(null);
    }

    private void addPart(ActionEvent e) {
        try {
            String id = idField.getText();
            Part part = new Part(id, nameField.getText(), categoryField.getText(),
                    Integer.parseInt(quantityField.getText()), Double.parseDouble(priceField.getText()));
            parts.put(id, part);
            tableModel.addRow(part.toTableRow());
            clearFields();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "入力エラー");
        }
    }

    private void showTotal(ActionEvent e) {
        double total = 0;
        for (Part part : parts.values()) {
            total += part.getPrice() * part.getQuantity();
        }
        JOptionPane.showMessageDialog(this, 
            String.format("合計金額: %.2f円", total),
            "合計金額", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deletePart(ActionEvent e) {
        String id = idField.getText();
        String keyToRemove = null;
        for (String key : parts.keySet()) {
            if (key == id) {  // Bug: should use equals()
                keyToRemove = key;
                break;
            }
        }
        if (keyToRemove != null) {
            parts.remove(keyToRemove);
            refreshTable();
            clearFields();
            JOptionPane.showMessageDialog(this, "ID: " + id + " の部品を削除しました");
        } else {
            JOptionPane.showMessageDialog(this, "ID: " + id + " の項目が見つからないので削除できません", "エラー", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        idField.setText(""); nameField.setText(""); categoryField.setText("");
        quantityField.setText(""); priceField.setText("");
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Part part : parts.values()) {
            tableModel.addRow(part.toTableRow());
        }
    }

    private void loadSelectedPart() {
        try {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String id = (String) tableModel.getValueAt(row, 0);
                Part part = parts.get(id);
                // Bug: part might be null, no null check
                idField.setText(part.getId());
                nameField.setText(part.getName());
                categoryField.setText(part.getCategory());
                quantityField.setText(String.valueOf(part.getQuantity()));
                priceField.setText(String.valueOf(part.getPrice()));
            }
        } catch (NullPointerException ex) {
            JOptionPane.showMessageDialog(this, 
                "エラー発生!\n" +
                "エラー種類: NullPointerException\n" +
                "原因: テーブルとデータが不一致しています\n" +
                "場所: loadSelectedPartメソッド",
                "バグ発生", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveCSV(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV Files", "csv"));
        fileChooser.setSelectedFile(new File("parts.csv"));
        int result = fileChooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            File selectedFile = fileChooser.getSelectedFile();
            if (!selectedFile.getName().toLowerCase().endsWith(".csv")) {
                selectedFile = new File(selectedFile.getAbsolutePath() + ".csv");
            }
            StringBuilder csv = new StringBuilder("ID,部品名,カテゴリ,数量,価格\n");
            for (Part part : parts.values()) {
                csv.append(part.getId()).append(",")
                   .append(part.getName()).append(",")
                   .append(part.getCategory()).append(",")
                   .append(part.getQuantity()).append(",")
                   .append(part.getPrice()).append("\n");
            }
            Files.write(selectedFile.toPath(), csv.toString().getBytes());
            JOptionPane.showMessageDialog(this, "CSVファイルを保存しました: " + selectedFile.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "保存エラー: " + ex.getMessage());
        }
    }

    private void loadCSV(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV Files", "csv"));
        int result = fileChooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            parts.clear();
            String[] lines = Files.readAllLines(fileChooser.getSelectedFile().toPath()).toArray(new String[0]);
            for (int i = 1; i <= lines.length; i++) { 
                String[] data = lines[i].split(",");
                if (data.length == 5) {
                    Part part = new Part(data[0], data[1], data[2], 
                                       Integer.parseInt(data[3]), Double.parseDouble(data[4]));
                    parts.put(data[0], part);
                }
            }
            refreshTable();
            JOptionPane.showMessageDialog(this, "CSVファイルを読み込みました");
        } catch (ArrayIndexOutOfBoundsException ex) {
            JOptionPane.showMessageDialog(this, 
                "エラー発生!\n" +
                "エラー種類: ArrayIndexOutOfBoundsException\n" +
                "原因: 配列の範囲外アクセス (Off-by-oneエラー)\n" +
                "場所: loadCSVメソッド\n" +
                "詳細: " + ex.getMessage(),
                "バグ発生", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "読込エラー: " + ex.getMessage());
        }
    }

    private void saveToFile(ActionEvent e) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("parts.dat"))) {
            oos.writeObject(new HashMap<>(parts));
            JOptionPane.showMessageDialog(this, "ファイルに保存しました");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "保存エラー");
        }
    }

    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("parts.dat"))) {
            parts = (HashMap<String, Part>) ois.readObject();
            refreshTable();
        } catch (Exception e) {
            // 初回起動時はファイルが存在しないため無視
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PartManagementGUI().setVisible(true));
    }
}