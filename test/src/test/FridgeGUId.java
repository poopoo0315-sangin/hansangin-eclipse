package test;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;

public class FridgeGUId extends JFrame {

    private JTextField nameField;
    private JComboBox<String> categoryBox;
    private JComboBox<Integer> yearBox;
    private JComboBox<Integer> monthBox;
    private JComboBox<Integer> dayBox;
    private JTextField searchField;
    private DefaultTableModel model;
    private JTable table;

    public FridgeGUId() {

        setTitle("냉장고 엑셀 관리 시스템");
        setSize(900, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ================= 상단 =================
        JPanel top = new JPanel();

        nameField = new JTextField(8);

        categoryBox = new JComboBox<>(new String[]{"채소", "육류", "유제품", "기타"});

        yearBox = new JComboBox<>();
        monthBox = new JComboBox<>();
        dayBox = new JComboBox<>();

        // 년도 (2024~2035)
        for (int i = 2024; i <= 2035; i++) {
            yearBox.addItem(i);
        }

        // 월
        for (int i = 1; i <= 12; i++) {
            monthBox.addItem(i);
        }

        updateDays(1);

        monthBox.addActionListener(e -> updateDays((int) monthBox.getSelectedItem()));

        JButton addBtn = new JButton("추가");
        JButton delBtn = new JButton("삭제");
        JButton editBtn = new JButton("수정");
        JButton warnBtn = new JButton("임박확인");

        top.add(new JLabel("재료"));
        top.add(nameField);
        top.add(new JLabel("카테고리"));
        top.add(categoryBox);
        top.add(new JLabel("년"));
        top.add(yearBox);
        top.add(new JLabel("월"));
        top.add(monthBox);
        top.add(new JLabel("일"));
        top.add(dayBox);
        top.add(addBtn);
        top.add(delBtn);
        top.add(editBtn);
        top.add(warnBtn);

        // ================= 테이블 =================
        model = new DefaultTableModel(new String[]{"재료", "카테고리", "유통기한"}, 0);
        table = new JTable(model);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(center);
        }

        JScrollPane scroll = new JScrollPane(table);

        // ================= 아래 패널 (검색 이동) =================
        JPanel bottom = new JPanel();

        searchField = new JTextField(15);

        JButton searchBtn = new JButton("재료 검색");
        JButton resetBtn = new JButton("전체");

        bottom.add(new JLabel("검색"));
        bottom.add(searchField);
        bottom.add(searchBtn);
        bottom.add(resetBtn);

        // ================= 추가 =================
        addBtn.addActionListener(e -> {

            String name = nameField.getText();
            String category = (String) categoryBox.getSelectedItem();

            int y = (int) yearBox.getSelectedItem();
            int m = (int) monthBox.getSelectedItem();
            int d = (int) dayBox.getSelectedItem();

            String date = String.format("%04d-%02d-%02d", y, m, d);

            model.addRow(new Object[]{name, category, date});

            nameField.setText("");
        });

        // ================= 삭제 =================
        delBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) model.removeRow(row);
        });

        // ================= 수정 =================
        editBtn.addActionListener(e -> {

            int row = table.getSelectedRow();
            if (row == -1) return;

            String name = nameField.getText();
            String category = (String) categoryBox.getSelectedItem();

            int y = (int) yearBox.getSelectedItem();
            int m = (int) monthBox.getSelectedItem();
            int d = (int) dayBox.getSelectedItem();

            String date = String.format("%04d-%02d-%02d", y, m, d);

            model.setValueAt(name, row, 0);
            model.setValueAt(category, row, 1);
            model.setValueAt(date, row, 2);
        });

        // ================= 검색 =================
        searchBtn.addActionListener(e -> {

            String keyword = searchField.getText();

            TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
            table.setRowSorter(sorter);

            sorter.setRowFilter(RowFilter.regexFilter(keyword));
        });

        // ================= 전체 =================
        resetBtn.addActionListener(e -> table.setRowSorter(null));

        // ================= 임박 =================
        warnBtn.addActionListener(e -> checkExpire());

        // ================= 배치 =================
        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        setVisible(true);
    }

    // ================= 일 자동 변경 =================
    private void updateDays(int month) {

        dayBox.removeAllItems();

        int max;

        switch (month) {
            case 2 -> max = 28;
            case 4, 6, 9, 11 -> max = 30;
            default -> max = 31;
        }

        for (int i = 1; i <= max; i++) {
            dayBox.addItem(i);
        }
    }

    // ================= 임박 체크 =================
    private void checkExpire() {

        StringBuilder sb = new StringBuilder();

        LocalDate today = LocalDate.now();

        for (int i = 0; i < model.getRowCount(); i++) {

            try {
                String name = model.getValueAt(i, 0).toString();
                String dateStr = model.getValueAt(i, 2).toString();

                LocalDate date = LocalDate.parse(dateStr);

                long diff = java.time.temporal.ChronoUnit.DAYS.between(today, date);

                if (diff <= 3) {
                    sb.append(name).append("\n");
                }

            } catch (Exception ignored) {}
        }

        JOptionPane.showMessageDialog(this,
                sb.length() == 0 ? "임박 없음" : sb.toString());
    }

    public static void main(String[] args) {
        new FridgeGUId();
    }
}