import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class Main {

    private static ArrayList<Student> students = new ArrayList<>();
    private static int count = 0;

    public static void main(String[] args) {

        JFrame frame = new JFrame("Student Entry System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(680, 430);
        frame.setLayout(new BorderLayout());

        Font font = new Font("Segoe UI", Font.PLAIN, 16);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        topPanel.setBackground(new Color(255, 230, 240));

        JLabel title = new JLabel("Please enter 10 students");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JLabel counter = new JLabel("0/10");
        counter.setFont(new Font("Segoe UI", Font.BOLD, 20));

        topPanel.add(title, BorderLayout.WEST);
        topPanel.add(counter, BorderLayout.EAST);

        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 15, 15));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        inputPanel.setBackground(new Color(245, 245, 255));

        JTextField nameField = new JTextField();
        JTextField rollField = new JTextField();
        JTextField addressField = new JTextField();

        nameField.setFont(font);
        rollField.setFont(font);
        addressField.setFont(font);

        nameField.setPreferredSize(new Dimension(100, 24));
        rollField.setPreferredSize(new Dimension(100, 24));
        addressField.setPreferredSize(new Dimension(100, 24));

        JLabel nameLabel = new JLabel("Name:");
        JLabel rollLabel = new JLabel("Roll Number:");
        JLabel addressLabel = new JLabel("Address:");

        nameLabel.setFont(font);
        rollLabel.setFont(font);
        addressLabel.setFont(font);

        inputPanel.add(nameLabel);
        inputPanel.add(nameField);
        inputPanel.add(rollLabel);
        inputPanel.add(rollField);
        inputPanel.add(addressLabel);
        inputPanel.add(addressField);

        JPanel buttonPanel = new JPanel(new BorderLayout());
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 40, 20, 40));
        buttonPanel.setBackground(new Color(255, 240, 245));

        JButton addButton = new JButton("Add Student");
        addButton.setFont(new Font("Segoe UI", Font.BOLD, 20));
        addButton.setBackground(new Color(200, 230, 255));
        addButton.setPreferredSize(new Dimension(260, 45));

        JPanel addButtonWrapper = new JPanel();
        addButtonWrapper.setBackground(new Color(255, 240, 245));
        addButtonWrapper.add(addButton);

        JPanel bottomButtons = new JPanel(new GridLayout(1, 2, 20, 20));
        bottomButtons.setBackground(new Color(255, 240, 245));

        JButton showButton = new JButton("Show Sorted Lists");
        JButton deleteButton = new JButton("Delete & Replace");

        showButton.setFont(font);
        deleteButton.setFont(font);

        showButton.setBackground(new Color(200, 255, 220));
        deleteButton.setBackground(new Color(255, 220, 220));

        bottomButtons.add(showButton);
        bottomButtons.add(deleteButton);

        buttonPanel.add(addButtonWrapper, BorderLayout.NORTH);
        buttonPanel.add(bottomButtons, BorderLayout.CENTER);

        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(inputPanel, BorderLayout.CENTER);
        frame.add(buttonPanel, BorderLayout.SOUTH);

        frame.setVisible(true);

        addButton.addActionListener(e -> {

            if (count >= 10) {
                JOptionPane.showMessageDialog(frame, "Complete: You entered 10 students.");
                return;
            }

            String name = nameField.getText().trim();
            String rollText = rollField.getText().trim();
            String address = addressField.getText().trim();

            if (!name.matches("[a-zA-Z ]+")) {
                JOptionPane.showMessageDialog(frame, "Name must contain letters only.");
                return;
            }

            int roll;
            try {
                roll = Integer.parseInt(rollText);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Roll number must be a whole number.");
                return;
            }

            for (Student s : students) {
                if (s.rollno == roll) {
                    JOptionPane.showMessageDialog(frame, "Roll number already exists.");
                    return;
                }
            }

            if (address.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Address cannot be empty.");
                return;
            }

            students.add(new Student(roll, name, address));
            count++;
            counter.setText(count + "/10");

            JOptionPane.showMessageDialog(frame, "Student added.");

            nameField.setText("");
            rollField.setText("");
            addressField.setText("");

            if (count == 10) {
                JOptionPane.showMessageDialog(frame, "All 10 students entered.");
            }
        });

        showButton.addActionListener(e -> {
            if (students.size() < 10) {
                JOptionPane.showMessageDialog(frame, "Please enter all 10 students first.");
                return;
            }

            ArrayList<Student> original = new ArrayList<>(students);
            ArrayList<Student> byName = new ArrayList<>(students);
            ArrayList<Student> byRoll = new ArrayList<>(students);

            SelectionSort.selectionSort(byName, new NameComparator());
            SelectionSort.selectionSort(byRoll, new RollnoComparator());

            JFrame results = new JFrame("Sorted Students");
            results.setSize(900, 600);
            results.setLayout(new GridLayout(3, 1));

            results.add(makeTablePanel("Original Order", original));
            results.add(makeTablePanel("Sorted by Name", byName));
            results.add(makeTablePanel("Sorted by Roll Number", byRoll));

            results.setVisible(true);
        });

        deleteButton.addActionListener(e -> {

            if (students.size() == 0) {
                JOptionPane.showMessageDialog(frame, "No students to delete.");
                return;
            }

            String rollText = JOptionPane.showInputDialog(frame, "Please enter roll number to delete:");
            if (rollText == null)
                return;

            int rollToDelete;
            try {
                rollToDelete = Integer.parseInt(rollText);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Invalid roll number.");
                return;
            }

            Student toRemove = null;
            for (Student s : students) {
                if (s.rollno == rollToDelete) {
                    toRemove = s;
                    break;
                }
            }

            if (toRemove == null) {
                JOptionPane.showMessageDialog(frame, "Roll number not found.");
                return;
            }

            students.remove(toRemove);
            count--;
            counter.setText(count + "/10");

            JOptionPane.showMessageDialog(frame, "Student removed. Please enter replacement.");

            JTextField newName = new JTextField();
            JTextField newRoll = new JTextField();
            JTextField newAddress = new JTextField();

            newName.setFont(font);
            newRoll.setFont(font);
            newAddress.setFont(font);

            Object[] fields = {
                    "New Name:", newName,
                    "New Roll Number:", newRoll,
                    "New Address:", newAddress
            };

            int option = JOptionPane.showConfirmDialog(frame, fields, "Add Replacement Student",
                    JOptionPane.OK_CANCEL_OPTION);

            if (option == JOptionPane.OK_OPTION) {

                String name = newName.getText().trim();
                String rollStr = newRoll.getText().trim();
                String address = newAddress.getText().trim();

                if (!name.matches("[a-zA-Z ]+")) {
                    JOptionPane.showMessageDialog(frame, "Name must contain letters only.");
                    return;
                }

                int newRollNum;
                try {
                    newRollNum = Integer.parseInt(rollStr);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Roll number must be a whole number.");
                    return;
                }

                for (Student s : students) {
                    if (s.rollno == newRollNum) {
                        JOptionPane.showMessageDialog(frame, "Roll number already exists.");
                        return;
                    }
                }

                if (address.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Address cannot be empty.");
                    return;
                }

                students.add(new Student(newRollNum, name, address));
                count++;
                counter.setText(count + "/10");

                JOptionPane.showMessageDialog(frame, "Replacement student added.");
            }
        });
    }

    private static JPanel makeTablePanel(String title, ArrayList<Student> list) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.setBackground(new Color(245, 245, 255));

        String[] columns = { "Roll #", "Name", "Address" };
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Student s : list) {
            model.addRow(new Object[] { s.rollno, s.name, s.address });
        }

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(22);

        JScrollPane scroll = new JScrollPane(table);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }
}
