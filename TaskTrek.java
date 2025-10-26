/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.tasktrek;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class TaskTrek extends JFrame {
    private ArrayList<Task> tasks = new ArrayList<>();
    private JTable taskTable;
    private DefaultTableModel taskTableModel;
    private String currentUser = "";
    private final String TASK_FILE = "tasks.txt";

    public TaskTrek() {
        setTitle("TaskTrek - To-Do Application");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        showLoginWindow();
    }

    private void showLoginWindow() {
        JPanel loginPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

        loginPanel.add(new JLabel("Username:"));
        loginPanel.add(usernameField);
        loginPanel.add(new JLabel("Password:"));
        loginPanel.add(passwordField);

        int result = JOptionPane.showConfirmDialog(this, loginPanel, "Login", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            currentUser = usernameField.getText();
            if (!currentUser.isEmpty()) {
                initializeUI();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid login.");
                showLoginWindow();
            }
        } else {
            System.exit(0);
        }
    }

    private void initializeUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());

        taskTableModel = new DefaultTableModel(new String[]{"Task Name", "Subject", "Deadline", "Urgency", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        taskTable = new JTable(taskTableModel);
        taskTable.setDefaultRenderer(Object.class, new TaskRenderer());
        taskTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openTaskDetails(taskTable.getSelectedRow());
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(taskTable);
        JButton createTaskButton = new JButton("Create New Task");
        createTaskButton.addActionListener(e -> openCreateTaskWindow());

        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(createTaskButton, BorderLayout.SOUTH);

        loadTasks();
        add(mainPanel);
    }

    private void openCreateTaskWindow() {
        JPanel taskPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        JTextField taskNameField = new JTextField();
        JTextField subjectField = new JTextField();
        JTextField deadlineField = new JTextField();
        JComboBox<String> urgencyBox = new JComboBox<>(new String[]{"Low", "Medium", "High"});

        taskPanel.add(new JLabel("Task Name:"));
        taskPanel.add(taskNameField);
        taskPanel.add(new JLabel("Subject:"));
        taskPanel.add(subjectField);
        taskPanel.add(new JLabel("Deadline (YYYY-MM-DD):"));
        taskPanel.add(deadlineField);
        taskPanel.add(new JLabel("Urgency:"));
        taskPanel.add(urgencyBox);

        int result = JOptionPane.showConfirmDialog(this, taskPanel, "Create Task", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            String name = taskNameField.getText();
            String subject = subjectField.getText();
            String deadline = deadlineField.getText();
            String urgency = (String) urgencyBox.getSelectedItem();

            tasks.add(new Task(name, subject, deadline, urgency));
            taskTableModel.addRow(new String[]{name, subject, deadline, urgency, "Pending"});
            saveTasks();
        }
    }

    private void openTaskDetails(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < tasks.size()) {
            Task task = tasks.get(rowIndex);
            JOptionPane.showMessageDialog(this, "Task: " + task.name + "\nSubject: " + task.subject + "\nDeadline: " + task.deadline + "\nUrgency: " + task.urgency + "\nCompleted: " + task.completed);
        }
    }

    private void loadTasks() { /* Loading with completed status */ }

    private void saveTasks() { /* Saving with completed status */ }

    private void logout() { currentUser = ""; showLoginWindow(); }

    public static void main(String[] args) { SwingUtilities.invokeLater(() -> new TaskTrek().setVisible(true)); }

    class Task {
        String name, subject, deadline, urgency;
        boolean completed = false;

        public Task(String name, String subject, String deadline, String urgency) {
            this.name = name; this.subject = subject; this.deadline = deadline; this.urgency = urgency;
        }

        public boolean isOverdue() { return LocalDate.now().isAfter(LocalDate.parse(deadline)); }
    }

    class TaskRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String urgency = (String) table.getValueAt(row, 3);
            if ("Low".equals(urgency)) cell.setForeground(Color.ORANGE);
            else if ("Medium".equals(urgency)) cell.setForeground(Color.GREEN);
            else if ("High".equals(urgency)) cell.setForeground(Color.RED);

            return cell;
        }
    }
}
