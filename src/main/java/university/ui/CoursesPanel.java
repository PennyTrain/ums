package main.java.university.ui;

import main.java.university.model.Course;
import main.java.university.model.Module;
import main.java.university.model.Student;
import main.java.university.model.User;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;

/** Displays courses and the module records and students associated with them. */
public class CoursesPanel extends JPanel {

    private final ArrayList<User> users;
    private final ArrayList<Course> courses;
    private final ArrayList<Module> modules;
    private final JPanel browserPage;

    /** Creates a course browser using the application's shared collections. */
    public CoursesPanel(ArrayList<User> users, ArrayList<Course> courses, ArrayList<Module> modules) {
        this.users = users;
        this.courses = courses;
        this.modules = modules;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);
        browserPage = createBrowser();
        showPage(browserPage);
    }

    private JPanel createBrowser() {
        ArrayList<Course> sorted = new ArrayList<>(courses);
        sorted.sort(Comparator.comparing(Course::getName,
                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
        Object[][] rows = new Object[sorted.size()][3];
        for (int i = 0; i < sorted.size(); i++) {
            Course course = sorted.get(i);
            rows[i] = new Object[] { text(course.getName()), text(course.getCode()), text(course.getDepartment()) };
        }

        JTable table = UiTheme.table(new String[] { "Course", "Code", "Department" }, rows);
        table.setName("courseDirectoryTable");
        table.getColumnModel().getColumn(0).setPreferredWidth(430);
        table.getColumnModel().getColumn(1).setPreferredWidth(110);
        table.getColumnModel().getColumn(2).setPreferredWidth(270);
        UiTheme.onOpen(table, () -> {
            int selected = table.getSelectedRow();
            if (selected >= 0) showCourse(sorted.get(table.convertRowIndexToModel(selected)));
        });

        JPanel page = UiTheme.page();
        page.add(UiTheme.header("Courses", courses.size()
                + " courses. Select a course to view its modules and enrolled students."), BorderLayout.NORTH);
        JPanel directory = new JPanel(new BorderLayout(0, 14));
        directory.setOpaque(false);
        directory.add(UiTheme.searchBar(table, "Search courses, codes or departments"), BorderLayout.NORTH);
        directory.add(UiTheme.tableSection("Course directory", table), BorderLayout.CENTER);
        page.add(directory, BorderLayout.CENTER);
        return page;
    }

    private void showCourse(Course course) {
        ArrayList<Module> courseModules = new ArrayList<>();
        ArrayList<String> codes = course.getModuleCodes();
        if (codes != null) {
            for (Module module : modules) {
                if (module.getCode() != null && codes.contains(module.getCode())) courseModules.add(module);
            }
        }
        courseModules.sort(Comparator.comparing(Module::getName,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                .thenComparing(Module::getAcademicYear, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));

        Object[][] moduleRows = new Object[courseModules.size()][3];
        for (int i = 0; i < courseModules.size(); i++) {
            Module module = courseModules.get(i);
            moduleRows[i] = new Object[] { text(module.getName()), text(module.getCode()), text(module.getAcademicYear()) };
        }
        JTable moduleTable = UiTheme.table(new String[] { "Module", "Code", "Academic year" }, moduleRows);
        moduleTable.getColumnModel().getColumn(0).setPreferredWidth(540);
        moduleTable.getColumnModel().getColumn(1).setPreferredWidth(130);
        moduleTable.getColumnModel().getColumn(2).setPreferredWidth(120);

        ArrayList<Student> students = new ArrayList<>();
        for (User user : users) {
            if (user instanceof Student student && course.getCode() != null
                    && course.getCode().equals(student.getCourseCode())) students.add(student);
        }
        students.sort(Comparator.comparing(User::getFullName,
                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
        Object[][] studentRows = new Object[students.size()][3];
        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            studentRows[i] = new Object[] { student.getId(), text(student.getFullName()), text(student.getEmail()) };
        }
        JTable studentTable = UiTheme.table(new String[] { "ID", "Student", "Email" }, studentRows);
        studentTable.getColumnModel().getColumn(0).setPreferredWidth(70);
        studentTable.getColumnModel().getColumn(1).setPreferredWidth(280);
        studentTable.getColumnModel().getColumn(2).setPreferredWidth(430);

        JPanel page = UiTheme.page();
        JPanel heading = UiTheme.header(text(course.getName()), text(course.getCode())
                + "  |  " + text(course.getDepartment()));
        JButton back = UiTheme.secondaryButton("Back to courses");
        back.addActionListener(e -> showPage(browserPage));
        heading.add(UiTheme.action(back), BorderLayout.EAST);
        page.add(heading, BorderLayout.NORTH);

        JPanel details = new JPanel(new GridLayout(2, 1, 0, 14));
        details.setOpaque(false);
        details.add(UiTheme.tableSection("Modules (" + courseModules.size() + ")", moduleTable));
        details.add(UiTheme.tableSection("Students (" + students.size() + ")", studentTable));
        page.add(details, BorderLayout.CENTER);
        showPage(page);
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
