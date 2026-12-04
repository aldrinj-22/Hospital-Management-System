package com.mycompany.hospitalmanagement;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class Reports extends JFrame implements ActionListener {

    private static final Color BG_COLOR = new Color(241, 245, 249);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color PRIMARY_COLOR = new Color(29, 78, 216);
    private static final Color PRIMARY_HOVER = new Color(30, 64, 175);
    private static final Color SUCCESS_COLOR = new Color(21, 128, 61);
    private static final Color SUCCESS_HOVER = new Color(22, 101, 52);
    private static final Color NEUTRAL_BG = new Color(226, 232, 240);
    private static final Color NEUTRAL_HOVER = new Color(203, 213, 225);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color BORDER_COLOR = new Color(203, 213, 225);

    private final AppointmentDataAccess appointmentDataAccess;
    private JTextArea summaryArea;
    private DefaultTableModel breakdownModel;
    private JButton refreshBtn, exportBtn, backBtn;

    public Reports() {
        appointmentDataAccess = new AppointmentDataAccess();

        setTitle("Reports");
        setSize(900, 640);
        setMinimumSize(new Dimension(760, 540));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout(0, 14));
        rootPanel.setBackground(BG_COLOR);
        rootPanel.setBorder(new EmptyBorder(20, 24, 20, 24));
        setContentPane(rootPanel);

        JPanel headerPanel = createCardPanel(new BorderLayout(0, 4), new EmptyBorder(14, 20, 14, 20));
        JLabel titleLabel = new JLabel("HOSPITAL MANAGEMENT SYSTEM - REPORTS");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(TEXT_DARK);

        JLabel subtitleLabel = new JLabel("Appointment status and urgency breakdown generated from current database records");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(TEXT_MUTED);

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);
        rootPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 14));
        centerPanel.setOpaque(false);

        JPanel tableCard = createCardPanel(new BorderLayout(0, 8), new EmptyBorder(14, 16, 14, 16));
        JLabel tableTitle = new JLabel("Category Breakdown");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tableTitle.setForeground(TEXT_DARK);
        tableCard.add(tableTitle, BorderLayout.NORTH);

        breakdownModel = new DefaultTableModel(new Object[]{"Category", "Group", "Count"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable breakdownTable = new JTable(breakdownModel);
        styleTable(breakdownTable);

        JScrollPane tableScroll = new JScrollPane(breakdownTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        tableScroll.getViewport().setBackground(Color.WHITE);
        tableScroll.setPreferredSize(new Dimension(0, 240));
        tableCard.add(tableScroll, BorderLayout.CENTER);

        JPanel summaryCard = createCardPanel(new BorderLayout(0, 8), new EmptyBorder(14, 16, 14, 16));
        JLabel summaryTitle = new JLabel("Formatted Report Preview");
        summaryTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        summaryTitle.setForeground(TEXT_DARK);
        summaryCard.add(summaryTitle, BorderLayout.NORTH);

        summaryArea = new JTextArea();
        summaryArea.setEditable(false);
        summaryArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        summaryArea.setForeground(TEXT_DARK);
        summaryArea.setBackground(new Color(248, 250, 252));
        summaryArea.setMargin(new Insets(10, 12, 10, 12));

        JScrollPane textScroll = new JScrollPane(summaryArea);
        textScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        summaryCard.add(textScroll, BorderLayout.CENTER);

        centerPanel.add(tableCard, BorderLayout.NORTH);
        centerPanel.add(summaryCard, BorderLayout.CENTER);
        rootPanel.add(centerPanel, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setOpaque(false);

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftActions.setOpaque(false);
        refreshBtn = createActionButton("Refresh Report", PRIMARY_COLOR, Color.WHITE, PRIMARY_HOVER, PRIMARY_COLOR, 150);
        exportBtn = createActionButton("Export TXT", SUCCESS_COLOR, Color.WHITE, SUCCESS_HOVER, SUCCESS_COLOR, 140);
        leftActions.add(refreshBtn);
        leftActions.add(exportBtn);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightActions.setOpaque(false);
        backBtn = createActionButton("Back", NEUTRAL_BG, TEXT_DARK, NEUTRAL_HOVER, NEUTRAL_BG, 130);
        rightActions.add(backBtn);

        footerPanel.add(leftActions, BorderLayout.WEST);
        footerPanel.add(rightActions, BorderLayout.EAST);
        rootPanel.add(footerPanel, BorderLayout.SOUTH);

        refreshBtn.addActionListener(this);
        exportBtn.addActionListener(this);
        backBtn.addActionListener(this);

        loadReportData();
    }

    private JPanel createCardPanel(LayoutManager layout, EmptyBorder padding) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                padding
        ));
        return panel;
    }

    private JButton createActionButton(String text, Color bg, Color fg, Color hoverBg, Color normalBg, int width) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(width, 36));
        btn.setHorizontalAlignment(SwingConstants.CENTER);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(hoverBg);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(normalBg);
            }
        });

        return btn;
    }

    private void styleTable(JTable tbl) {
        tbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tbl.setForeground(TEXT_DARK);
        tbl.setRowHeight(28);
        tbl.setGridColor(new Color(226, 232, 240));
        tbl.setShowHorizontalLines(true);
        tbl.setShowVerticalLines(false);
        tbl.setIntercellSpacing(new Dimension(0, 1));
        tbl.setSelectionBackground(new Color(219, 234, 254));
        tbl.setSelectionForeground(TEXT_DARK);
        tbl.setFillsViewportHeight(true);

        JTableHeader header = tbl.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(TEXT_DARK);
        header.setPreferredSize(new Dimension(header.getWidth(), 32));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        tbl.getColumnModel().getColumn(0).setPreferredWidth(160);
        tbl.getColumnModel().getColumn(1).setPreferredWidth(180);
        tbl.getColumnModel().getColumn(2).setPreferredWidth(100);
        tbl.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
    }

    private void loadReportData() {
        breakdownModel.setRowCount(0);

        int total = 0;
        int pending = 0;
        int confirmed = 0;
        int completed = 0;
        int cancelled = 0;
        int normal = 0;
        int urgent = 0;
        int critical = 0;

        try {
            List<String[]> rows = appointmentDataAccess.getAllAppointments();
            if (rows != null) {
                for (String[] row : rows) {
                    if (row == null || row.length < 6) {
                        continue;
                    }
                    total++;

                    String urgency = row[4] != null ? row[4].trim() : "";
                    if ("Normal".equalsIgnoreCase(urgency)) {
                        normal++;
                    } else if ("Urgent".equalsIgnoreCase(urgency)) {
                        urgent++;
                    } else if ("Critical".equalsIgnoreCase(urgency)) {
                        critical++;
                    }

                    String status = row[5] != null ? row[5].trim() : "";
                    if ("Pending".equalsIgnoreCase(status)) {
                        pending++;
                    } else if ("Confirmed".equalsIgnoreCase(status)) {
                        confirmed++;
                    } else if ("Completed".equalsIgnoreCase(status)) {
                        completed++;
                    } else if ("Cancelled".equalsIgnoreCase(status)) {
                        cancelled++;
                    }
                }
            }
        } catch (Exception ex) {
            summaryArea.setText("Unable to load appointment data:\n" + ex.getMessage());
            return;
        }

        breakdownModel.addRow(new Object[]{"Appointments", "Total", total});
        breakdownModel.addRow(new Object[]{"Status", "Pending", pending});
        breakdownModel.addRow(new Object[]{"Status", "Confirmed", confirmed});
        breakdownModel.addRow(new Object[]{"Status", "Completed", completed});
        breakdownModel.addRow(new Object[]{"Status", "Cancelled", cancelled});
        breakdownModel.addRow(new Object[]{"Urgency", "Normal", normal});
        breakdownModel.addRow(new Object[]{"Urgency", "Urgent", urgent});
        breakdownModel.addRow(new Object[]{"Urgency", "Critical", critical});

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String reportText = "HOSPITAL MANAGEMENT SYSTEM - SUMMARY REPORT\n"
                + "Generated: " + timestamp + "\n"
                + "============================================\n"
                + "APPOINTMENTS BY STATUS\n"
                + "  Total     : " + total + "\n"
                + "  Pending   : " + pending + "\n"
                + "  Confirmed : " + confirmed + "\n"
                + "  Completed : " + completed + "\n"
                + "  Cancelled : " + cancelled + "\n\n"
                + "APPOINTMENTS BY URGENCY\n"
                + "  Normal    : " + normal + "\n"
                + "  Urgent    : " + urgent + "\n"
                + "  Critical  : " + critical + "\n";

        summaryArea.setText(reportText);
    }

    private void exportReportToFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("hospital_report.txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File target = chooser.getSelectedFile();
            try {
                Files.writeString(target.toPath(), summaryArea.getText(), StandardCharsets.UTF_8);
                JOptionPane.showMessageDialog(this,
                        "Report saved to:\n" + target.getAbsolutePath(),
                        "Export Complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Failed to save report:\n" + ex.getMessage(),
                        "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == refreshBtn) {
            loadReportData();
        } else if (e.getSource() == exportBtn) {
            exportReportToFile();
        } else if (e.getSource() == backBtn) {
            dispose();
        }
    }
}