package main.java.university.ui;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.UIResource;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.util.regex.Pattern;

/**
 * Shared colours, typography and Swing component styles.
 * This class changes presentation rather than application permissions or data.
 */
public final class UiTheme {

    public static final Color BACKGROUND = new Color(18, 18, 18);
    public static final Color SURFACE = new Color(29, 28, 27);
    public static final Color INK = new Color(242, 236, 226);
    public static final Color MUTED = new Color(186, 177, 164);
    public static final Color ACCENT = new Color(195, 166, 119);
    public static final Color BORDER = new Color(66, 62, 56);
    public static final Color NAVY = new Color(12, 12, 12);
    public static final Color ON_ACCENT = new Color(28, 23, 17);
    public static final Color ERROR = new Color(234, 163, 146);
    private static final Color HOVER = new Color(42, 39, 35);
    private static final Color STRIPE = new Color(35, 33, 30);
    private static final Color SELECTION = new Color(67, 56, 40);
    private static final Color CONTROL_BORDER = new Color(127, 117, 102);
    public static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    public static final Font SMALL = BODY.deriveFont(12f);
    public static final Font TITLE = BODY.deriveFont(Font.BOLD, 28f);

    private static boolean installed;

    private UiTheme() {}

    /** Paints a focus outline without changing the control's layout. */
    private static final class FocusOutline extends AbstractBorder {
        private final Color normal, focused;

        private FocusOutline(Color normal, Color focused) {
            this.normal = normal;
            this.focused = focused;
        }

        @Override public Insets getBorderInsets(Component component) { return new Insets(1, 1, 1, 1); }

        @Override public Insets getBorderInsets(Component component, Insets insets) {
            insets.set(1, 1, 1, 1);
            return insets;
        }

        @Override public void paintBorder(Component component, Graphics graphics,
                                          int x, int y, int width, int height) {
            Component focus = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
            boolean within = focus == component || focus != null && SwingUtilities.isDescendingFrom(focus, component);
            graphics.setColor(!component.isEnabled() ? BORDER : within ? focused : normal);
            graphics.drawRect(x, y, width - 1, height - 1);
        }
    }

    private static void repaintOnFocus(JComponent component) {
        if (Boolean.TRUE.equals(component.getClientProperty("UiTheme.focusListener"))) return;
        component.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { component.repaint(); }
            @Override public void focusLost(FocusEvent e) { component.repaint(); }
        });
        component.putClientProperty("UiTheme.focusListener", Boolean.TRUE);
    }

    /** Applies the same standard Java look and fonts across the application. */
    public static void install() {
        if (installed) return;
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // Keep the available look and feel if the preferred one is unavailable.
        }
        FontUIResource font = new FontUIResource(BODY);
        for (String key : new String[]{"Label.font", "Button.font", "TextField.font", "PasswordField.font",
                "TextArea.font", "ComboBox.font", "List.font", "Table.font", "TableHeader.font",
                "ToolTip.font", "CheckBox.font", "RadioButton.font", "OptionPane.messageFont", "OptionPane.buttonFont"}) {
            UIManager.put(key, font);
        }
        UIManager.put("Panel.background", SURFACE);
        UIManager.put("Label.foreground", INK);
        UIManager.put("Label.disabledForeground", MUTED);
        UIManager.put("Button.gradient", null);
        UIManager.put("Button.background", SURFACE);
        UIManager.put("Button.foreground", INK);
        UIManager.put("Button.select", HOVER);
        UIManager.put("Button.focus", ACCENT);
        UIManager.put("Button.disabledText", MUTED);
        UIManager.put("Button.border", BorderFactory.createCompoundBorder(
                new FocusOutline(CONTROL_BORDER, ACCENT), BorderFactory.createEmptyBorder(9, 15, 9, 15)));
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("OptionPane.foreground", INK);
        UIManager.put("OptionPane.messageForeground", INK);
        UIManager.put("OptionPane.questionIcon", statusIcon("?", ACCENT));
        UIManager.put("OptionPane.informationIcon", statusIcon("i", ACCENT));
        UIManager.put("OptionPane.warningIcon", statusIcon("!", new Color(234, 201, 140)));
        UIManager.put("OptionPane.errorIcon", statusIcon("!", ERROR));
        UIManager.put("List.background", SURFACE);
        UIManager.put("List.foreground", INK);
        UIManager.put("List.selectionBackground", SELECTION);
        UIManager.put("List.selectionForeground", INK);
        UIManager.put("List.focusCellHighlightBorder", BorderFactory.createLineBorder(ACCENT));
        UIManager.put("ComboBox.background", SURFACE);
        UIManager.put("ComboBox.foreground", INK);
        UIManager.put("ComboBox.selectionBackground", SELECTION);
        UIManager.put("ComboBox.selectionForeground", INK);
        UIManager.put("ComboBox.disabledBackground", BACKGROUND);
        UIManager.put("ComboBox.disabledForeground", MUTED);
        UIManager.put("ComboBox.buttonBackground", SURFACE);
        UIManager.put("ComboBox.buttonDarkShadow", BORDER);
        UIManager.put("ComboBox.buttonHighlight", SURFACE);
        UIManager.put("TextField.background", SURFACE);
        UIManager.put("TextField.foreground", INK);
        UIManager.put("TextField.caretForeground", ACCENT);
        UIManager.put("TextField.selectionBackground", SELECTION);
        UIManager.put("TextField.selectionForeground", INK);
        UIManager.put("TextField.inactiveBackground", BACKGROUND);
        UIManager.put("TextField.inactiveForeground", MUTED);
        UIManager.put("PasswordField.background", SURFACE);
        UIManager.put("PasswordField.foreground", INK);
        UIManager.put("PasswordField.caretForeground", ACCENT);
        UIManager.put("PasswordField.selectionBackground", SELECTION);
        UIManager.put("PasswordField.selectionForeground", INK);
        UIManager.put("PasswordField.inactiveBackground", BACKGROUND);
        UIManager.put("PasswordField.inactiveForeground", MUTED);
        UIManager.put("TextArea.background", SURFACE);
        UIManager.put("TextArea.foreground", INK);
        UIManager.put("TextArea.selectionBackground", SELECTION);
        UIManager.put("TextArea.selectionForeground", INK);
        UIManager.put("Table.background", SURFACE);
        UIManager.put("Table.foreground", INK);
        UIManager.put("Table.selectionBackground", SELECTION);
        UIManager.put("Table.selectionForeground", INK);
        UIManager.put("Table.focusCellHighlightBorder", BorderFactory.createLineBorder(ACCENT));
        UIManager.put("TableHeader.background", BACKGROUND);
        UIManager.put("TableHeader.foreground", MUTED);
        UIManager.put("ToolTip.background", SURFACE);
        UIManager.put("ToolTip.foreground", INK);
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(CONTROL_BORDER));
        UIManager.put("ScrollPane.background", SURFACE);
        UIManager.put("ScrollBar.background", BACKGROUND);
        UIManager.put("ScrollBar.track", BACKGROUND);
        UIManager.put("ScrollBar.thumb", CONTROL_BORDER);
        UIManager.put("ScrollBar.thumbHighlight", CONTROL_BORDER);
        UIManager.put("ScrollBar.thumbShadow", CONTROL_BORDER);
        UIManager.put("ScrollBar.thumbDarkShadow", CONTROL_BORDER);
        installed = true;
    }

    private static Icon statusIcon(String symbol, Color colour) {
        return new Icon() {
            @Override public int getIconWidth() { return 34; }
            @Override public int getIconHeight() { return 34; }
            @Override public void paintIcon(Component component, Graphics graphics, int x, int y) {
                Graphics2D canvas = (Graphics2D) graphics.create();
                canvas.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                canvas.setColor(colour);
                canvas.fillOval(x, y, 34, 34);
                canvas.setColor(ON_ACCENT);
                canvas.setFont(BODY.deriveFont(Font.BOLD, 24f));
                FontMetrics metrics = canvas.getFontMetrics();
                canvas.drawString(symbol, x + (34 - metrics.stringWidth(symbol)) / 2, y + 26);
                canvas.dispose();
            }
        };
    }

    public static JPanel page() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 26, 24, 26));
        return panel;
    }

    public static JLabel label(String text, int style, int size, Color colour) {
        JLabel label = new JLabel(text);
        label.setFont(style == Font.BOLD && size >= 24 ? TITLE.deriveFont((float) size)
                : BODY.deriveFont(style, (float) size));
        label.setForeground(colour);
        return label;
    }

    public static JPanel header(String title, String subtitle) {
        JPanel panel = new JPanel(new BorderLayout(16, 0));
        panel.setOpaque(false);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel heading = label(title, Font.BOLD, 28, INK);
        heading.setToolTipText(title);
        heading.setMinimumSize(new Dimension(0, 34));
        heading.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JLabel description = label(subtitle, Font.PLAIN, 13, MUTED);
        description.setToolTipText(subtitle);
        description.setMinimumSize(new Dimension(0, 20));
        description.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        text.add(heading);
        text.add(Box.createVerticalStrut(5));
        text.add(description);
        panel.add(text, BorderLayout.CENTER);
        return panel;
    }

    public static JPanel card(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        return panel;
    }

    public static JPanel action(JComponent component) {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.add(component);
        return wrapper;
    }

    private static JButton button(String text, Color background, Color foreground, Color outline) {
        JButton button = new JButton(text) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D canvas = (Graphics2D) graphics.create();
                Color fill = isEnabled() ? getBackground() : BACKGROUND;
                int lift = !isEnabled() ? 0
                        : getModel().isPressed() && getModel().isArmed() ? 12 : getModel().isRollover() ? 5 : 0;
                canvas.setColor(new Color(Math.min(255, fill.getRed() + lift),
                        Math.min(255, fill.getGreen() + lift), Math.min(255, fill.getBlue() + lift)));
                canvas.fillRect(0, 0, getWidth(), getHeight());
                canvas.dispose();
                super.paintComponent(graphics);
            }
            @Override protected void paintBorder(Graphics graphics) {
                super.paintBorder(graphics);
                if (isFocusOwner()) {
                    graphics.setColor(getForeground().equals(ON_ACCENT) ? ON_ACCENT : ACCENT);
                    graphics.drawRect(3, 3, getWidth() - 7, getHeight() - 7);
                }
            }
        };
        button.setFont(BODY.deriveFont(Font.BOLD, 13f));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(outline), BorderFactory.createEmptyBorder(11, 17, 11, 17)));
        return button;
    }

    public static JButton primaryButton(String text) {
        return button(text, ACCENT, ON_ACCENT, ACCENT);
    }

    public static JButton secondaryButton(String text) {
        return button(text, SURFACE, INK, CONTROL_BORDER);
    }

    public static JButton navButton(String text) {
        return button(text, SURFACE, INK, BORDER);
    }

    public static JButton menuButton(String title, String description, String meta) {
        JButton button = secondaryButton("<html><span style='font-size:22px'>" + html(title)
                + "</span><br><br><span style='font-size:11px;font-weight:normal;color:" + hex(MUTED) + "'>" + html(description)
                + "</span><br><br><span style='font-size:12px;color:" + hex(ACCENT) + "'>" + html(meta) + "</span></html>");
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(22, 22, 22, 22)));
        button.setPreferredSize(new Dimension(280, 190));
        button.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { button.setBackground(HOVER); }
            @Override public void mouseExited(MouseEvent e) { button.setBackground(SURFACE); }
        });
        return button;
    }

    private static String hex(Color colour) {
        return String.format("#%02x%02x%02x", colour.getRed(), colour.getGreen(), colour.getBlue());
    }

    private static String html(String text) {
        return text == null ? "" : text.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }

    /** Creates a read-only, sortable table with consistent rows and headers. */
    public static JTable table(String[] columns, Object[][] rows) {
        DefaultTableModel model = new DefaultTableModel(rows, columns) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
            @Override public Class<?> getColumnClass(int column) {
                for (int row = 0; row < getRowCount(); row++) {
                    Object value = getValueAt(row, column);
                    if (value != null) return value.getClass();
                }
                return Object.class;
            }
        };
        JTable table = new JTable(model);
        table.setFont(BODY);
        table.setRowHeight(40);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setBackground(SURFACE);
        table.setForeground(INK);
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(INK);
        table.setGridColor(new Color(49, 46, 41));
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 42));

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable owner, Object value,
                                                                     boolean selected, boolean focused, int row, int column) {
                super.getTableCellRendererComponent(owner, value, selected, focused, row, column);
                if (selected) {
                    setBackground(owner.getSelectionBackground());
                    setForeground(owner.getSelectionForeground());
                } else {
                    setBackground(row % 2 == 0 ? SURFACE : STRIPE);
                    setForeground(INK);
                }
                setFont(BODY);
                setBorder(focused ? BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ACCENT), BorderFactory.createEmptyBorder(0, 11, 0, 11))
                        : BorderFactory.createEmptyBorder(0, 12, 0, 12));
                setHorizontalAlignment(value instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);
                setToolTipText(value == null ? null : value.toString());
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, renderer);
        table.setDefaultRenderer(Number.class, renderer);
        TableCellRenderer originalHeader = table.getTableHeader().getDefaultRenderer();
        table.getTableHeader().setDefaultRenderer((owner, value, selected, focused, row, column) -> {
            Component component = originalHeader.getTableCellRendererComponent(owner, value, selected, focused, row, column);
            if (component instanceof JLabel) {
                JLabel label = (JLabel) component;
                label.setFont(BODY.deriveFont(Font.BOLD, 12f));
                label.setForeground(MUTED);
                label.setBackground(BACKGROUND);
                label.setOpaque(true);
                label.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
            }
            return component;
        });
        return table;
    }

    public static JScrollPane scroll(JComponent component) {
        JScrollPane scroll = new JScrollPane(component);
        if (component instanceof JTable) scroll.setColumnHeaderView(((JTable) component).getTableHeader());
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(SURFACE);
        styleScrollBar(scroll.getVerticalScrollBar());
        styleScrollBar(scroll.getHorizontalScrollBar());
        return scroll;
    }

    private static void styleScrollBar(JScrollBar bar) {
        if (bar == null) return;
        bar.setUnitIncrement(20);
        bar.setPreferredSize(bar.getOrientation() == JScrollBar.VERTICAL
                ? new Dimension(12, 0) : new Dimension(0, 12));
        bar.setUI(new BasicScrollBarUI() {
            private JButton blankButton() {
                JButton button = new JButton();
                Dimension size = new Dimension(0, 0);
                button.setPreferredSize(size);
                button.setMinimumSize(size);
                button.setMaximumSize(size);
                return button;
            }
            @Override protected JButton createDecreaseButton(int orientation) { return blankButton(); }
            @Override protected JButton createIncreaseButton(int orientation) { return blankButton(); }
            @Override protected Dimension getMinimumThumbSize() {
                return bar.getOrientation() == JScrollBar.VERTICAL ? new Dimension(8, 26) : new Dimension(26, 8);
            }
            @Override protected void paintTrack(Graphics graphics, JComponent component, Rectangle bounds) {
                graphics.setColor(BACKGROUND);
                graphics.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
            @Override protected void paintThumb(Graphics graphics, JComponent component, Rectangle bounds) {
                if (!bar.isEnabled() || bounds.isEmpty()) return;
                Graphics2D canvas = (Graphics2D) graphics.create();
                canvas.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                canvas.setColor(isThumbRollover() ? ACCENT : new Color(132, 121, 103));
                canvas.fillRoundRect(bounds.x + 2, bounds.y + 2,
                        Math.max(0, bounds.width - 4), Math.max(0, bounds.height - 4), 6, 6);
                canvas.dispose();
            }
        });
    }

    /** Styles the control and popup while retaining the existing model and renderer. */
    public static void styleCombo(JComboBox<?> combo) {
        configureCombo(combo);
    }

    private static <T> void configureCombo(JComboBox<T> combo) {
        ListCellRenderer<? super T> renderer = combo.getRenderer();
        combo.setFont(BODY);
        combo.setBackground(combo.isEnabled() ? SURFACE : BACKGROUND);
        combo.setForeground(INK);
        combo.setUI(new BasicComboBoxUI() {
            @Override protected JButton createArrowButton() {
                JButton arrow = new BasicArrowButton(SwingConstants.SOUTH, SURFACE, BORDER, ACCENT, SURFACE);
                arrow.setBorder(BorderFactory.createEmptyBorder());
                arrow.setPreferredSize(new Dimension(34, 34));
                return arrow;
            }
            @Override protected ComboPopup createPopup() {
                BasicComboPopup popup = new BasicComboPopup(comboBox) {
                    @Override protected JScrollPane createScroller() {
                        JScrollPane scroller = super.createScroller();
                        styleScrollBar(scroller.getVerticalScrollBar());
                        styleScrollBar(scroller.getHorizontalScrollBar());
                        return scroller;
                    }
                };
                popup.setBorder(BorderFactory.createLineBorder(CONTROL_BORDER));
                popup.getList().setBackground(SURFACE);
                popup.getList().setForeground(INK);
                popup.getList().setSelectionBackground(SELECTION);
                popup.getList().setSelectionForeground(INK);
                return popup;
            }
            @Override public void paintCurrentValueBackground(Graphics graphics, Rectangle bounds, boolean focused) {
                graphics.setColor(comboBox.isEnabled() ? SURFACE : BACKGROUND);
                graphics.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        });
        // The caller's renderer supplies course names or module code/year labels.
        if (renderer != null) combo.setRenderer(renderer);
        combo.setBorder(BorderFactory.createCompoundBorder(
                new FocusOutline(CONTROL_BORDER, ACCENT), BorderFactory.createEmptyBorder(5, 6, 5, 3)));
        repaintOnFocus(combo);
        if (!Boolean.TRUE.equals(combo.getClientProperty("UiTheme.enabledListener"))) {
            combo.addPropertyChangeListener("enabled", e -> {
                combo.setBackground(combo.isEnabled() ? SURFACE : BACKGROUND);
                combo.repaint();
            });
            combo.putClientProperty("UiTheme.enabledListener", Boolean.TRUE);
        }
    }

    public static JPanel tableSection(String title, JTable table) {
        JPanel panel = card(new BorderLayout(0, 12));
        panel.add(label(title, Font.BOLD, 15, INK), BorderLayout.NORTH);
        panel.add(scroll(table), BorderLayout.CENTER);
        if (table.getRowCount() == 0) {
            panel.add(label("No records to display.", Font.PLAIN, 13, MUTED), BorderLayout.SOUTH);
        }
        return panel;
    }

    public static JPanel searchBar(JTable table, String hint) {
        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setOpaque(false);
        JTextField search = new JTextField(24);
        styleInput(search);
        search.setToolTipText(hint);
        JLabel label = label("Search", Font.BOLD, 13, MUTED);
        label.setLabelFor(search);
        panel.add(label, BorderLayout.WEST);
        panel.add(search, BorderLayout.CENTER);
        search.getDocument().addDocumentListener(new DocumentListener() {
            private void update() {
                String value = search.getText().trim();
                TableRowSorter<?> sorter = (TableRowSorter<?>) table.getRowSorter();
                sorter.setRowFilter(value.isEmpty() ? null : RowFilter.regexFilter("(?iu)" + Pattern.quote(value)));
            }
            @Override public void insertUpdate(DocumentEvent e) { update(); }
            @Override public void removeUpdate(DocumentEvent e) { update(); }
            @Override public void changedUpdate(DocumentEvent e) { update(); }
        });
        return panel;
    }

    /** Opens a selected record with a single click or the Enter key. */
    public static void onOpen(JTable table, Runnable open) {
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 1 && row >= 0) {
                    table.setRowSelectionInterval(row, row);
                    open.run();
                }
            }
        });
        table.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "openRecord");
        table.getActionMap().put("openRecord", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                if (table.getSelectedRow() >= 0) open.run();
            }
        });
    }

    public static void styleInput(JTextField field) {
        field.setFont(BODY);
        field.setBackground(field.isEnabled() ? SURFACE : BACKGROUND);
        field.setForeground(INK);
        field.setCaretColor(ACCENT);
        field.setSelectionColor(SELECTION);
        field.setSelectedTextColor(INK);
        field.setDisabledTextColor(MUTED);
        field.setBorder(BorderFactory.createCompoundBorder(
                new FocusOutline(CONTROL_BORDER, ACCENT), BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        repaintOnFocus(field);
        if (!Boolean.TRUE.equals(field.getClientProperty("UiTheme.enabledListener"))) {
            field.addPropertyChangeListener("enabled", e -> {
                field.setBackground(field.isEnabled() ? SURFACE : BACKGROUND);
                field.repaint();
            });
            field.putClientProperty("UiTheme.enabledListener", Boolean.TRUE);
        }
    }

    /** Restyles an existing form while retaining values, enabled state and application callbacks. */
    public static void applyForm(Component component) {
        if (component instanceof JTextField) {
            styleInput((JTextField) component);
            return;
        }
        if (component instanceof JComboBox<?>) {
            styleCombo((JComboBox<?>) component);
            return;
        }
        if (component instanceof JButton) {
            JButton button = (JButton) component;
            button.setFont(BODY.deriveFont(Font.BOLD));
            button.setBackground(button.isEnabled() ? ACCENT : BACKGROUND);
            button.setForeground(ON_ACCENT);
            button.setContentAreaFilled(false);
            button.setOpaque(true);
            button.setBorder(BorderFactory.createCompoundBorder(
                    new FocusOutline(ACCENT, ON_ACCENT), BorderFactory.createEmptyBorder(11, 17, 11, 17)));
            repaintOnFocus(button);
            if (!Boolean.TRUE.equals(button.getClientProperty("UiTheme.enabledListener"))) {
                button.addPropertyChangeListener("enabled", e ->
                        button.setBackground(button.isEnabled() ? ACCENT : BACKGROUND));
                button.putClientProperty("UiTheme.enabledListener", Boolean.TRUE);
            }
            return;
        }
        if (component instanceof JLabel) {
            JLabel label = (JLabel) component;
            if (label.getFont().getSize() < 18) label.setFont(BODY);
            Color colour = label.getForeground();
            if (Color.RED.equals(colour)) label.setForeground(ERROR);
            else if (colour == null || colour instanceof UIResource || Color.BLACK.equals(colour)) label.setForeground(INK);
            return;
        }
        if (component instanceof JPanel) component.setBackground(SURFACE);
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) applyForm(child);
        }
    }
}
