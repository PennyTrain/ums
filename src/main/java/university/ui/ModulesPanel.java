package main.java.university.ui;

import main.java.university.model.Module;
import main.java.university.model.Staff;
import main.java.university.model.Student;
import main.java.university.model.User;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;

/** Browses module names while retaining every imported module record. */
public class ModulesPanel extends JPanel {

    private final ArrayList<User> users;
    private final ArrayList<Module> modules;
    private final JPanel browserPage;

    /** Creates a module directory using the application's shared collections. */
    public ModulesPanel(ArrayList<User> users, ArrayList<Module> modules) {
        this.users = users;
        this.modules = modules;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);
        browserPage = createBrowser();
        showPage(browserPage);
    }

    private JPanel createBrowser() {
        ArrayList<Module> sorted = new ArrayList<>(modules);
        sorted.sort(Comparator.comparing(Module::getName,
                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));

        // Names are grouped only for display; no module records are discarded.
        LinkedHashMap<String, ArrayList<Module>> byName = new LinkedHashMap<>();
        for (Module module : sorted) {
            byName.computeIfAbsent(module.getName(), key -> new ArrayList<>()).add(module);
        }
        ArrayList<ArrayList<Module>> groups = new ArrayList<>(byName.values());
        Object[][] rows = new Object[groups.size()][2];
        for (int i = 0; i < groups.size(); i++) {
            rows[i] = new Object[] { text(groups.get(i).get(0).getName()), groups.get(i).size() };
        }

        JTable table = UiTheme.table(new String[] { "Module", "Records" }, rows);
        table.setName("moduleDirectoryTable");
        table.getColumnModel().getColumn(0).setPreferredWidth(700);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        UiTheme.onOpen(table, () -> {
            int selected = table.getSelectedRow();
            if (selected >= 0) showModule(groups.get(table.convertRowIndexToModel(selected)));
        });

        JPanel page = UiTheme.page();
        page.add(UiTheme.header("Modules", groups.size()
                + " module names. Select a name to view records, students and tutors."), BorderLayout.NORTH);
        JPanel directory = new JPanel(new BorderLayout(0, 14));
        directory.setOpaque(false);
        directory.add(UiTheme.searchBar(table, "Search module names"), BorderLayout.NORTH);
        directory.add(UiTheme.tableSection("Module directory", table), BorderLayout.CENTER);
        page.add(directory, BorderLayout.CENTER);
        return page;
    }

    /** Opens one name group, keeping individual records available in the picker. */
    private void showModule(ArrayList<Module> group) {
        ArrayList<Module> records = new ArrayList<>(group);
        records.sort(Comparator.comparing((Module module) -> year(module),
                        String.CASE_INSENSITIVE_ORDER).reversed()
                .thenComparing(Module::getCode, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));

        int preferredRecord = 0;
        for (int i = 0; i < records.size(); i++) {
            if (hasMembers(records.get(i))) {
                preferredRecord = i;
                break;
            }
        }

        JPanel page = UiTheme.page();
        JPanel heading = UiTheme.header(text(group.get(0).getName()),
                "View the students and tutors linked to each module record.");
        JButton back = UiTheme.secondaryButton("Back to modules");
        back.addActionListener(e -> showPage(browserPage));
        heading.add(UiTheme.action(back), BorderLayout.EAST);
        page.add(heading, BorderLayout.NORTH);

        JComboBox<Module> recordBox = new JComboBox<>(records.toArray(new Module[0]));
        recordBox.setName("moduleRecordBox");
        recordBox.setFont(UiTheme.BODY);
        recordBox.setBackground(UiTheme.SURFACE);
        recordBox.setForeground(UiTheme.INK);
        recordBox.setPreferredSize(new Dimension(350, 38));
        recordBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean selected, boolean focused) {
                super.getListCellRendererComponent(list, value, index, selected, focused);
                if (value instanceof Module module) {
                    setText(text(module.getCode()) + "  |  Academic year " + text(module.getAcademicYear()));
                }
                setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
                return this;
            }
        });
        UiTheme.styleCombo(recordBox);
        recordBox.setSelectedIndex(preferredRecord);

        JPanel picker = UiTheme.card(new BorderLayout(16, 0));
        JLabel recordLabel = UiTheme.label("Module record", Font.BOLD, 13, UiTheme.INK);
        recordLabel.setLabelFor(recordBox);
        picker.add(recordLabel, BorderLayout.WEST);
        picker.add(recordBox, BorderLayout.CENTER);

        JPanel rosters = new JPanel(new GridLayout(2, 1, 0, 14));
        rosters.setOpaque(false);
        recordBox.addActionListener(e -> updateRosters((Module) recordBox.getSelectedItem(), rosters));
        updateRosters((Module) recordBox.getSelectedItem(), rosters);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(picker, BorderLayout.NORTH);
        body.add(rosters, BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);
        showPage(page);
    }

    private boolean hasMembers(Module module) {
        for (User user : users) {
            if (user instanceof Student student && student.isEnrolledOnModule(module.getCode())) return true;
            if (user instanceof Staff staff && staff.isAssignedToModule(module.getCode())) return true;
        }
        return false;
    }

    /** Membership is based on explicit module codes, rather than course membership. */
    private void updateRosters(Module module, JPanel rosters) {
        ArrayList<User> students = new ArrayList<>();
        ArrayList<User> tutors = new ArrayList<>();
        if (module != null) {
            for (User user : users) {
                if (user instanceof Student student && student.isEnrolledOnModule(module.getCode())) {
                    students.add(student);
                } else if (user instanceof Staff staff && staff.isAssignedToModule(module.getCode())) {
                    tutors.add(staff);
                }
            }
        }
        rosters.removeAll();
        rosters.add(UiTheme.tableSection("Students (" + students.size() + ")", rosterTable(students, "Student")));
        rosters.add(UiTheme.tableSection("Tutors (" + tutors.size() + ")", rosterTable(tutors, "Tutor")));
        rosters.revalidate();
        rosters.repaint();
    }

    private JTable rosterTable(ArrayList<User> members, String role) {
        members.sort(Comparator.comparing(User::getFullName,
                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
        Object[][] rows = new Object[members.size()][4];
        for (int i = 0; i < members.size(); i++) {
            User user = members.get(i);
            rows[i] = new Object[] { user.getId(), text(user.getFullName()),
                    text(user.getEmail()), text(user.getDepartment()) };
        }
        JTable table = UiTheme.table(new String[] { "ID", role, "Email", "Department" }, rows);
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(210);
        table.getColumnModel().getColumn(2).setPreferredWidth(280);
        table.getColumnModel().getColumn(3).setPreferredWidth(200);
        return table;
    }

    private String year(Module module) {
        return module.getAcademicYear() == null ? "" : module.getAcademicYear();
    }

    private String text(String value) {
        return value == null || value.isBlank() ? "Not specified" : value;
    }

    private void showPage(JPanel page) {
        removeAll();
        add(page, BorderLayout.CENTER);
        revalidate();
        repaint();
    }
}
