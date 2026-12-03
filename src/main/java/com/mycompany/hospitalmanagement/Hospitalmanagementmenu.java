package com.mycompany.hospitalmanagement;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Hospitalmanagementmenu extends JFrame implements ActionListener {

    private static final Color BG_COLOR = new Color(241, 245, 249);      // Soft slate background
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color PRIMARY_COLOR = new Color(29, 78, 216);  // Medical blue
    private static final Color HOVER_COLOR = new Color(30, 64, 175);
    private static final Color EXIT_BG = new Color(254, 226, 226);
    private static final Color EXIT_TEXT = new Color(185, 28, 28);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);

    private JButton btnPatients, btnDoctors, btnAppointments, btnReports, btnExit;

    public Hospitalmanagementmenu() {
        setTitle("Hospital Management System");
        setSize(480, 560);
        setMinimumSize(new Dimension(420, 520));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main container with clean padding
        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(BG_COLOR);
        rootPanel.setBorder(new EmptyBorder(24, 28, 24, 28));
        setContentPane(rootPanel);

        // Center card container
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(CARD_COLOR);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                new EmptyBorder(28, 32, 28, 32)
        ));
        rootPanel.add(cardPanel, BorderLayout.CENTER);

        // Title & subtitle centered horizontally
        JLabel title = new JLabel("HOSPITAL MANAGEMENT");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_DARK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel subtitle = new JLabel("Main Navigation Menu");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);

        cardPanel.add(title);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        cardPanel.add(subtitle);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 24)));

        // Uniform buttons
        btnPatients = createMenuButton("Patient Management", PRIMARY_COLOR, Color.WHITE, HOVER_COLOR, PRIMARY_COLOR);
        btnDoctors = createMenuButton("Doctor Management", PRIMARY_COLOR, Color.WHITE, HOVER_COLOR, PRIMARY_COLOR);
        btnAppointments = createMenuButton("Appointment Management", PRIMARY_COLOR, Color.WHITE, HOVER_COLOR, PRIMARY_COLOR);
        btnReports = createMenuButton("Reports", PRIMARY_COLOR, Color.WHITE, HOVER_COLOR, PRIMARY_COLOR);
        btnExit = createMenuButton("Exit", EXIT_BG, EXIT_TEXT, new Color(254, 202, 202), EXIT_BG);

        addMenuButton(cardPanel, btnPatients);
        addMenuButton(cardPanel, btnDoctors);
        addMenuButton(cardPanel, btnAppointments);
        addMenuButton(cardPanel, btnReports);

        cardPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        separator.setForeground(new Color(226, 232, 240));
        cardPanel.add(separator);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 14)));

        addMenuButton(cardPanel, btnExit);

        // Action listeners
        btnPatients.addActionListener(this);
        btnDoctors.addActionListener(this);
        btnAppointments.addActionListener(this);
        btnReports.addActionListener(this);
        btnExit.addActionListener(this);
    }

    private void addMenuButton(JPanel container, JButton button) {
        container.add(button);
        container.add(Box.createRigidArea(new Dimension(0, 12)));
    }

    private JButton createMenuButton(String text, Color bg, Color fg, Color hoverBg, Color normalBg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Equal width and height across all buttons
        Dimension btnSize = new Dimension(280, 44);
        btn.setPreferredSize(btnSize);
        btn.setMinimumSize(btnSize);
        btn.setMaximumSize(btnSize);

        // Center-align button inside BoxLayout and center text inside button
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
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

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnPatients) {
            Patient patientWindow = new Patient();
            patientWindow.setVisible(true);

        } else if (e.getSource() == btnDoctors) {
            Doctor doctorWindow = new Doctor();
            doctorWindow.setVisible(true);

        } else if (e.getSource() == btnAppointments) {
            Appointment appointmentWindow = new Appointment();
            appointmentWindow.setVisible(true);

        } else if (e.getSource() == btnReports) {
            JOptionPane.showMessageDialog(this,
                    "Reports are not available yet.");

        } else if (e.getSource() == btnExit) {
            System.exit(0);
        }
    }
}