package com.mobileclient.desktop;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.KeyboardFocusManager;
import java.util.Map;

/** Initial Windows/Linux desktop shell and editable keyboard settings. */
public final class MobileClientDesktop {
    private final KeyBindings bindings = new KeyBindings();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Ação", "Tecla"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MobileClientDesktop().show());
    }

    private void show() {
        JFrame frame = new JFrame("Mobile Client");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(560, 390));
        frame.setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        root.setBackground(new Color(12, 22, 48));

        JLabel title = new JLabel("MOBILE CLIENT");
        title.setForeground(Color.WHITE);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 25));
        JLabel subtitle = new JLabel("Configuração de teclas — Windows e Linux");
        subtitle.setForeground(new Color(190, 205, 235));

        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 5));
        heading.setOpaque(false);
        heading.add(title);
        heading.add(subtitle);

        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        table.getTableHeader().setReorderingAllowed(false);
        refresh();

        JButton change = new JButton("Configurar tecla");
        JButton reset = new JButton("Restaurar padrões");
        change.addActionListener(event -> capture(frame, table));
        reset.addActionListener(event -> {
            bindings.reset();
            refresh();
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setOpaque(false);
        actions.add(change);
        actions.add(reset);

        JLabel status = new JLabel("Base desktop inicial: o motor do Minecraft ainda não está integrado.");
        status.setForeground(new Color(255, 220, 150));

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        bottom.add(actions, BorderLayout.NORTH);
        bottom.add(status, BorderLayout.SOUTH);

        root.add(heading, BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        frame.setContentPane(root);
        frame.setVisible(true);
    }

    private void capture(JFrame owner, JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(owner, "Selecione uma ação primeiro.");
            return;
        }
        String displayAction = String.valueOf(model.getValueAt(row, 0));
        String action = internalName(displayAction);
        JDialog dialog = new JDialog(owner, "Pressione a nova tecla", true);
        JLabel prompt = new JLabel("Pressione a tecla desejada para: " + displayAction,
                SwingConstants.CENTER);
        prompt.setBorder(BorderFactory.createEmptyBorder(24, 18, 24, 18));
        dialog.add(prompt);
        dialog.setSize(390, 130);
        dialog.setLocationRelativeTo(owner);

        java.awt.KeyEventDispatcher dispatcher = event -> {
            if (event.getID() != KeyEvent.KEY_PRESSED) return false;
            if (event.getKeyCode() == KeyEvent.VK_ESCAPE) {
                dialog.dispose();
                return true;
            }
            if (event.getKeyCode() == KeyEvent.VK_UNDEFINED) return true;
            bindings.save(action, event.getKeyCode());
            refresh();
            dialog.dispose();
            return true;
        };
        dialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowOpened(java.awt.event.WindowEvent event) {
                KeyboardFocusManager.getCurrentKeyboardFocusManager()
                        .addKeyEventDispatcher(dispatcher);
            }
            @Override public void windowClosed(java.awt.event.WindowEvent event) {
                KeyboardFocusManager.getCurrentKeyboardFocusManager()
                        .removeKeyEventDispatcher(dispatcher);
            }
        });
        dialog.setVisible(true);
    }

    private void refresh() {
        model.setRowCount(0);
        for (Map.Entry<String, Integer> entry : bindings.load().entrySet()) {
            model.addRow(new Object[]{displayName(entry.getKey()),
                    KeyEvent.getKeyText(entry.getValue())});
        }
    }

    private String internalName(String displayName) {
        return switch (displayName) {
            case "Andar para frente" -> "Forward";
            case "Andar para trás" -> "Back";
            case "Mover para esquerda" -> "Left";
            case "Mover para direita" -> "Right";
            case "Pular" -> "Jump";
            case "Inventário" -> "Inventory";
            default -> throw new IllegalArgumentException("Ação desconhecida: " + displayName);
        };
    }

    private String displayName(String action) {
        return switch (action) {
            case "Forward" -> "Andar para frente";
            case "Back" -> "Andar para trás";
            case "Left" -> "Mover para esquerda";
            case "Right" -> "Mover para direita";
            case "Jump" -> "Pular";
            case "Inventory" -> "Inventário";
            default -> action;
        };
    }
}
