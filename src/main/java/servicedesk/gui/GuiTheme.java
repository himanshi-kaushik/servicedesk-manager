package servicedesk.gui;

import java.awt.Color;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;

// Shared styling helper so the GUI keeps one consistent blue and white colour scheme.
final class GuiTheme {
    static final Color PRIMARY_BLUE = new Color(28, 96, 168);
    static final Color DARK_BLUE = new Color(15, 56, 105);
    static final Color LIGHT_BLUE = new Color(232, 243, 255);
    static final Color BORDER_BLUE = new Color(171, 203, 235);
    static final Color WHITE = Color.WHITE;
    static final Color TEXT = new Color(30, 43, 60);

    private GuiTheme() {
        // Utility class:it should not be instantiated
    }

    static void stylePanel(JPanel panel) {
        panel.setBackground(WHITE);
    }

    static void stylePagePanel(JPanel panel) {
        panel.setBackground(LIGHT_BLUE);
    }

    static void styleTitle(JLabel label, int size) {
        label.setForeground(DARK_BLUE);
        label.setFont(label.getFont().deriveFont(Font.BOLD, size));
    }

    static void styleLabel(JLabel label) {
        label.setForeground(TEXT);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
    }

    static void styleButton(JButton button) {
        button.setBackground(PRIMARY_BLUE);
        button.setForeground(WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DARK_BLUE),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));
    }

    static void styleSecondaryButton(JButton button) {
        button.setBackground(WHITE);
        button.setForeground(DARK_BLUE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_BLUE),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));
    }

    static void styleInput(JTextField field) {
        field.setBackground(WHITE);
        field.setForeground(TEXT);
        field.setCaretColor(DARK_BLUE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_BLUE),
                BorderFactory.createEmptyBorder(5, 6, 5, 6)
        ));
    }

    static void styleTextArea(JTextArea area) {
        area.setBackground(WHITE);
        area.setForeground(TEXT);
        area.setCaretColor(DARK_BLUE);
        area.setBorder(BorderFactory.createEmptyBorder(5, 6, 5, 6));
    }

    static Border titledBorder(String title) {
        // Gives titled panels the same border colour and heading style.
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_BLUE),
                title
        );
        border.setTitleColor(DARK_BLUE);
        border.setTitleFont(border.getTitleFont().deriveFont(Font.BOLD));
        return border;
    }

    static void styleTable(JTable table) {
        // JTable needs separate styling for table rows and the header row.
        table.setBackground(WHITE);
        table.setForeground(TEXT);
        table.setGridColor(BORDER_BLUE);
        table.setSelectionBackground(new Color(196, 223, 251));
        table.setSelectionForeground(TEXT);
        table.getTableHeader().setBackground(PRIMARY_BLUE);
        table.getTableHeader().setForeground(WHITE);
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
    }

    static void styleComponentBackground(JComponent component) {
        component.setBackground(WHITE);
    }
}
