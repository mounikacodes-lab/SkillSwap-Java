import javax.swing.*;
import java.awt.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.List;
import java.io.*;

public class Main {

    static JFrame frame;
    static JPanel mainPanel;
    static CardLayout layout;

    static String currentEmail = "";
    static String currentName = "";

    static final String STUDENTS = "data/students.txt";
    static final String REQUESTS = "data/requests.txt";

    static Color bg = new Color(245, 247, 250);
    static Color navy = new Color(40, 57, 85);

    public static void main(String[] args) {

        try {
            Files.createDirectories(Paths.get("data"));
            Files.createFile(Paths.get(STUDENTS));
        } catch (Exception ignored) {}

        try {
            Files.createFile(Paths.get(REQUESTS));
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {

            frame = new JFrame("SkillSwap");
            frame.setSize(950, 650);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);

            layout = new CardLayout();
            mainPanel = new JPanel(layout);

            mainPanel.add(home(), "home");
            mainPanel.add(register(), "register");
            mainPanel.add(login(), "login");

            frame.add(mainPanel);
            frame.setVisible(true);
        });
    }

    static String encode(String s) {
        return Base64.getEncoder().encodeToString(
            s.getBytes(StandardCharsets.UTF_8));
    }

    static String decode(String s) {
        return new String(
            Base64.getDecoder().decode(s),
            StandardCharsets.UTF_8);
    }

    static void message(String s) {
        JOptionPane.showMessageDialog(frame, s);
    }

    static JLabel title(String s) {
        JLabel l = new JLabel(s);
        l.setFont(new Font("Arial", Font.BOLD, 30));
        l.setForeground(navy);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    static JButton btn(String s) {
        JButton b = new JButton(s);
        b.setFont(new Font("Arial", Font.BOLD, 14));
        b.setBackground(navy);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }

    static JTextField field(String s) {
        JTextField f = new JTextField();
        f.setMaximumSize(new Dimension(400, 45));
        f.setBorder(BorderFactory.createTitledBorder(s));
        return f;
    }

    static JPanel page() {
        JPanel p = new JPanel();
        p.setBackground(bg);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(40, 100, 40, 100));
        return p;
    }

    static JPanel home() {

        JPanel p = page();

        p.add(Box.createVerticalGlue());
        p.add(title("Welcome to SkillSwap"));
        p.add(Box.createVerticalStrut(20));

        JLabel sub = new JLabel(
            "Learn Together. Share Skills. Grow Together.");
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        sub.setFont(new Font("Arial", Font.PLAIN, 18));

        p.add(sub);
        p.add(Box.createVerticalStrut(35));

        JButton start = btn("Get Started");
        start.setAlignmentX(Component.CENTER_ALIGNMENT);

        start.addActionListener(e ->
            layout.show(mainPanel, "register"));

        p.add(start);
        p.add(Box.createVerticalGlue());

        return p;
    }

    static JPanel register() {

        JPanel p = page();

        p.add(title("Student Registration"));
        p.add(Box.createVerticalStrut(25));

        JTextField name = field("Full Name");
        JTextField email = field("Email");
        JPasswordField pass = new JPasswordField();
        pass.setMaximumSize(new Dimension(400, 45));
        pass.setBorder(BorderFactory.createTitledBorder("Password"));

        JTextField teach = field("Skills You Can Teach");
        JTextField learn = field("Skills You Want To Learn");

        p.add(name);
        p.add(Box.createVerticalStrut(12));
        p.add(email);
        p.add(Box.createVerticalStrut(12));
        p.add(pass);
        p.add(Box.createVerticalStrut(12));
        p.add(teach);
        p.add(Box.createVerticalStrut(12));
        p.add(learn);
        p.add(Box.createVerticalStrut(20));

        JButton register = btn("Create Account");
        register.setAlignmentX(Component.CENTER_ALIGNMENT);

        register.addActionListener(e -> {

            String n = name.getText().trim();
            String em = email.getText().trim();
            String pw = new String(pass.getPassword());

            if (n.isEmpty() || em.isEmpty() || pw.isEmpty()) {
                message("Please fill all required fields.");
                return;
            }

            if (!em.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                message("Enter a valid email.");
                return;
            }

            if (pw.length() < 4) {
                message("Password must contain at least 4 characters.");
                return;
            }

            if (find(em) != null) {
                message("Email already registered.");
                return;
            }

            try (BufferedWriter w = new BufferedWriter(
                new FileWriter(STUDENTS, true))) {

                w.write(encode(n) + "|" + encode(em) + "|" +
                    encode(pw) + "|" + encode(teach.getText()) +
                    "|" + encode(learn.getText()));

                w.newLine();

                currentEmail = em;
                currentName = n;

                message("Registration successful!");
                dashboard();

            } catch (Exception ex) {
                message("Unable to save account.");
            }
        });

        p.add(register);
        p.add(Box.createVerticalStrut(12));

        JButton login = btn("Already Registered? Login");
        login.setAlignmentX(Component.CENTER_ALIGNMENT);
        login.addActionListener(e -> layout.show(mainPanel, "login"));

        p.add(login);

        return p;
    }

    static String[] find(String email) {

        try {
            for (String line : Files.readAllLines(
                Paths.get(STUDENTS))) {

                String[] a = line.split("\\|", -1);

                if (a.length == 5 &&
                    decode(a[1]).equalsIgnoreCase(email)) {
                    return a;
                }
            }
        } catch (Exception ignored) {}

        return null;
    }

    static JPanel login() {

        JPanel p = page();

        p.add(title("Student Login"));
        p.add(Box.createVerticalStrut(35));

        JTextField email = field("Email Address");
        JPasswordField pass = new JPasswordField();

        pass.setMaximumSize(new Dimension(400, 45));
        pass.setBorder(BorderFactory.createTitledBorder("Password"));

        p.add(email);
        p.add(Box.createVerticalStrut(15));
        p.add(pass);
        p.add(Box.createVerticalStrut(25));

        JButton login = btn("Login");
        login.setAlignmentX(Component.CENTER_ALIGNMENT);

        login.addActionListener(e -> {

            String[] student = find(email.getText().trim());

            if (student == null ||
                !decode(student[2]).equals(
                    new String(pass.getPassword()))) {

                message("Invalid email or password.");
                return;
            }

            currentName = decode(student[0]);
            currentEmail = decode(student[1]);

            dashboard();
        });

        p.add(login);
        p.add(Box.createVerticalStrut(15));

        JButton back = btn("Back to Home");
        back.setAlignmentX(Component.CENTER_ALIGNMENT);
        back.addActionListener(e -> layout.show(mainPanel, "home"));

        p.add(back);

        return p;
    }

    static void dashboard() {

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(bg);
        p.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(bg);

        JLabel welcome = title("Hello, " + currentName);
        welcome.setHorizontalAlignment(SwingConstants.LEFT);
        top.add(welcome, BorderLayout.WEST);

        JButton logout = btn("Logout");
        logout.addActionListener(e -> {
            currentEmail = "";
            currentName = "";
            layout.show(mainPanel, "home");
        });

        top.add(logout, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("My Profile", profile());
        tabs.addTab("Explore Students", explore());
        tabs.addTab("My Requests", requests());

        p.add(tabs, BorderLayout.CENTER);

        mainPanel.add(p, "dashboard");
        layout.show(mainPanel, "dashboard");
    }

    static JPanel profile() {

        JPanel p = page();

        String[] s = find(currentEmail);

        p.add(title("My Profile"));
        p.add(Box.createVerticalStrut(25));

        JLabel name = new JLabel("Name: " + currentName);
        JLabel email = new JLabel("Email: " + currentEmail);

        name.setFont(new Font("Arial", Font.PLAIN, 17));
        email.setFont(new Font("Arial", Font.PLAIN, 17));

        p.add(name);
        p.add(Box.createVerticalStrut(15));
        p.add(email);
        p.add(Box.createVerticalStrut(25));

        JTextField teach = field("Skills You Can Teach");
        JTextField learn = field("Skills You Want To Learn");

        teach.setText(decode(s[3]));
        learn.setText(decode(s[4]));

        p.add(teach);
        p.add(Box.createVerticalStrut(15));
        p.add(learn);
        p.add(Box.createVerticalStrut(20));

        JButton save = btn("Update Profile");
        save.setAlignmentX(Component.CENTER_ALIGNMENT);

        save.addActionListener(e -> {

            try {
                List<String> lines = Files.readAllLines(
                    Paths.get(STUDENTS));

                try (BufferedWriter w = new BufferedWriter(
                    new FileWriter(STUDENTS))) {

                    for (String line : lines) {

                        String[] a = line.split("\\|", -1);

                        if (a.length == 5 &&
                            decode(a[1]).equalsIgnoreCase(currentEmail)) {

                            a[3] = encode(teach.getText());
                            a[4] = encode(learn.getText());

                            line = String.join("|", a);
                        }

                        w.write(line);
                        w.newLine();
                    }
                }

                message("Profile updated successfully!");

            } catch (Exception ex) {
                message("Profile update failed.");
            }
        });

        p.add(save);

        return p;
    }

    static JPanel explore() {

        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(bg);

        JTextField search = new JTextField();
        search.setBorder(BorderFactory.createTitledBorder(
            "Search by name or skill"));

        JButton findBtn = btn("Search");

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.add(search);
        top.add(findBtn, BorderLayout.EAST);

        DefaultListModel<String> model = new DefaultListModel<>();
        JList<String> list = new JList<>(model);

        Runnable refresh = () -> {

            model.clear();

            try {
                for (String line : Files.readAllLines(
                    Paths.get(STUDENTS))) {

                    String[] a = line.split("\\|", -1);

                    if (a.length != 5) continue;

                    String em = decode(a[1]);

                    if (em.equalsIgnoreCase(currentEmail)) continue;

                    String n = decode(a[0]);
                    String t = decode(a[3]);
                    String l = decode(a[4]);

                    String all = (n + " " + t + " " + l).toLowerCase();

                    if (all.contains(search.getText().toLowerCase())) {
                        model.addElement(n + " | " + em +
                            " | Teaches: " + t + " | Learns: " + l);
                    }
                }
            } catch (Exception ignored) {}
        };

        findBtn.addActionListener(e -> refresh.run());

        JButton request = btn("Send Skill Exchange Request");

        request.addActionListener(e -> {

            String selected = list.getSelectedValue();

            if (selected == null) {
                message("Select a student first.");
                return;
            }

            String[] parts = selected.split("\\|");
            String receiver = parts[1].trim();

            String skill = JOptionPane.showInputDialog(
                frame, "Enter skill you want to exchange:");

            if (skill == null || skill.trim().isEmpty()) return;

            try (BufferedWriter w = new BufferedWriter(
                new FileWriter(REQUESTS, true))) {

                w.write(encode(currentEmail) + "|" +
                    encode(receiver) + "|" +
                    encode(skill.trim()) + "|PENDING");

                w.newLine();

                message("Exchange request sent!");

            } catch (Exception ex) {
                message("Unable to send request.");
            }
        });

        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(list), BorderLayout.CENTER);
        p.add(request, BorderLayout.SOUTH);

        refresh.run();

        return p;
    }

    static JPanel requests() {

        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(bg);

        DefaultListModel<String> model = new DefaultListModel<>();
        JList<String> list = new JList<>(model);

        Runnable refresh = () -> {

            model.clear();

            try {
                for (String line : Files.readAllLines(
                    Paths.get(REQUESTS))) {

                    String[] a = line.split("\\|", -1);

                    if (a.length != 4) continue;

                    String from = decode(a[0]);
                    String to = decode(a[1]);

                    if (from.equalsIgnoreCase(currentEmail) ||
                        to.equalsIgnoreCase(currentEmail)) {

                        String direction = to.equalsIgnoreCase(currentEmail)
                            ? "Incoming from " + from
                            : "Sent to " + to;

                        model.addElement(line + "###" + direction +
                            " | Skill: " + decode(a[2]) +
                            " | Status: " + a[3]);
                    }
                }
            } catch (Exception ignored) {}
        };

        JButton accept = btn("Accept");
        JButton reject = btn("Reject");
        JButton refreshBtn = btn("Refresh");

        java.util.function.Consumer<String> update = status -> {

            String selected = list.getSelectedValue();

            if (selected == null) {
                message("Select a request.");
                return;
            }

            String original = selected.split("###")[0];
            String[] chosen = original.split("\\|", -1);

            if (chosen.length != 4 ||
                !decode(chosen[1]).equalsIgnoreCase(currentEmail) ||
                !chosen[3].equals("PENDING")) {

                message("Only incoming pending requests can be updated.");
                return;
            }

            try {
                List<String> lines = Files.readAllLines(
                    Paths.get(REQUESTS));

                try (BufferedWriter w = new BufferedWriter(
                    new FileWriter(REQUESTS))) {

                    for (String line : lines) {

                        String[] a = line.split("\\|", -1);

                        if (line.equals(original)) {
                            a[3] = status;
                            line = String.join("|", a);
                        }

                        w.write(line);
                        w.newLine();
                    }
                }

                message("Request " + status.toLowerCase() + "!");
                refresh.run();

            } catch (Exception ex) {
                message("Unable to update request.");
            }
        };

        accept.addActionListener(e -> update.accept("ACCEPTED"));
        reject.addActionListener(e -> update.accept("REJECTED"));
        refreshBtn.addActionListener(e -> refresh.run());

        JPanel actions = new JPanel();
        actions.add(accept);
        actions.add(reject);
        actions.add(refreshBtn);

        p.add(new JScrollPane(list), BorderLayout.CENTER);
        p.add(actions, BorderLayout.SOUTH);

        refresh.run();

        return p;
    }
}