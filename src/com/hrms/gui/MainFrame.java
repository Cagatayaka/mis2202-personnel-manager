package com.hrms.gui;

import com.hrms.algorithms.SearchAlgorithms;
import com.hrms.algorithms.SortAlgorithms;
import com.hrms.datastructures.DataManager;
import com.hrms.datastructures.PrintQueue;
import com.hrms.datastructures.UndoStack;
import com.hrms.file.FileManager;
import com.hrms.models.Action;
import com.hrms.models.Employee;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class MainFrame extends JFrame {

    private DataManager database;
    private UndoStack undoStack;
    private PrintQueue printQueue;
    private FileManager fileManager;

    private DefaultTableModel tableModel;
    private JTable table;
    
    // UI Colors - Modern Dark Theme
    private final Color BG_COLOR = new Color(30, 30, 30);
    private final Color PANEL_COLOR = new Color(37, 37, 38);
    private final Color TEXT_COLOR = new Color(212, 212, 212);
    private final Color ACCENT_COLOR = new Color(14, 99, 156);
    private final Color BUTTON_TEXT_COLOR = Color.WHITE;

    private JTextField txtId, txtName, txtDept, txtRole, txtSalary, txtSearch;
    private JLabel lblStatus;

    public MainFrame() {
        // Initialize logic components
        database = DataManager.getInstance();
        undoStack = new UndoStack();
        printQueue = new PrintQueue();
        fileManager = new FileManager();

        // Data is now loaded manually by the user via the 'Load File' button

        // Setup Frame
        setTitle("Personnel Record Management System");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(BG_COLOR);

        initUI();
        refreshTable(database.getAllEmployees());
    }

    private void initUI() {
        // --- Left Panel (Form) ---
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 15));
        formPanel.setBackground(PANEL_COLOR);
        TitledBorder formBorder = BorderFactory.createTitledBorder("Employee Details");
        formBorder.setTitleColor(TEXT_COLOR);
        formPanel.setBorder(BorderFactory.createCompoundBorder(new EmptyBorder(10, 10, 10, 10), formBorder));

        formPanel.add(createLabel("ID:"));
        txtId = createTextField();
        formPanel.add(txtId);

        formPanel.add(createLabel("Name:"));
        txtName = createTextField();
        formPanel.add(txtName);

        formPanel.add(createLabel("Department:"));
        txtDept = createTextField();
        formPanel.add(txtDept);

        formPanel.add(createLabel("Role:"));
        txtRole = createTextField();
        formPanel.add(txtRole);

        formPanel.add(createLabel("Salary:"));
        txtSalary = createTextField();
        formPanel.add(txtSalary);

        JButton btnAdd = createButton("Add / Update");
        btnAdd.addActionListener(e -> addOrUpdateEmployee());
        formPanel.add(btnAdd);

        JButton btnDelete = createButton("Delete");
        btnDelete.setBackground(new Color(170, 50, 50));
        btnDelete.addActionListener(e -> deleteEmployee());
        formPanel.add(btnDelete);

        // Wrapper for left panel to keep it at top
        JPanel leftWrapper = new JPanel(new BorderLayout());
        leftWrapper.setBackground(BG_COLOR);
        leftWrapper.add(formPanel, BorderLayout.NORTH);
        add(leftWrapper, BorderLayout.WEST);

        // --- Top Panel (Search & Sort) ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topPanel.setBackground(PANEL_COLOR);
        
        topPanel.add(createLabel("Search Name:"));
        txtSearch = createTextField();
        txtSearch.setPreferredSize(new Dimension(200, 30));
        topPanel.add(txtSearch);

        JButton btnSearch = createButton("Linear Search");
        btnSearch.addActionListener(e -> linearSearch());
        topPanel.add(btnSearch);

        JButton btnBinarySearch = createButton("Binary Search (Sorted)");
        btnBinarySearch.addActionListener(e -> binarySearch());
        topPanel.add(btnBinarySearch);

        JButton btnSort = createButton("Sort by Name");
        btnSort.addActionListener(e -> sortEmployees());
        topPanel.add(btnSort);

        add(topPanel, BorderLayout.NORTH);

        // --- Center Panel (Table) ---
        String[] columns = {"ID", "Name", "Department", "Role", "Salary"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setBackground(BG_COLOR);
        table.setForeground(TEXT_COLOR);
        table.setGridColor(new Color(60, 60, 60));
        table.setRowHeight(25);
        table.setSelectionBackground(ACCENT_COLOR);
        table.setSelectionForeground(Color.WHITE);
        
        JTableHeader header = table.getTableHeader();
        header.setBackground(PANEL_COLOR);
        header.setForeground(TEXT_COLOR);
        header.setFont(new Font("SansSerif", Font.BOLD, 14));

        // Click on table row to fill form
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                txtId.setText(tableModel.getValueAt(row, 0).toString());
                txtName.setText(tableModel.getValueAt(row, 1).toString());
                txtDept.setText(tableModel.getValueAt(row, 2).toString());
                txtRole.setText(tableModel.getValueAt(row, 3).toString());
                txtSalary.setText(tableModel.getValueAt(row, 4).toString());
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(BG_COLOR);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);

        // --- Bottom Panel (Actions & Status) ---
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(BG_COLOR);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        actionPanel.setBackground(PANEL_COLOR);

        JButton btnUndo = createButton("Undo Last Action");
        btnUndo.setBackground(new Color(150, 100, 30));
        btnUndo.addActionListener(e -> undoAction());
        actionPanel.add(btnUndo);

        JButton btnEnqueue = createButton("Add to Print Queue");
        btnEnqueue.addActionListener(e -> enqueuePrint());
        actionPanel.add(btnEnqueue);

        JButton btnProcessQueue = createButton("Process Print Queue");
        btnProcessQueue.setBackground(new Color(50, 120, 50));
        btnProcessQueue.addActionListener(e -> processQueue());
        actionPanel.add(btnProcessQueue);

        JButton btnLoad = createButton("Load File");
        btnLoad.setBackground(new Color(60, 100, 120));
        btnLoad.addActionListener(e -> loadFromFile());
        actionPanel.add(btnLoad);

        JButton btnSave = createButton("Save & Export");
        btnSave.setBackground(new Color(80, 50, 120));
        btnSave.addActionListener(e -> saveToFile());
        actionPanel.add(btnSave);

        bottomPanel.add(actionPanel, BorderLayout.CENTER);

        lblStatus = new JLabel(" Ready");
        lblStatus.setForeground(new Color(150, 255, 150));
        lblStatus.setBorder(new EmptyBorder(5, 5, 5, 5));
        bottomPanel.add(lblStatus, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_COLOR);
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));
        return label;
    }

    private JTextField createTextField() {
        JTextField tf = new JTextField();
        tf.setBackground(new Color(50, 50, 50));
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(Color.WHITE);
        tf.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));
        tf.setFont(new Font("SansSerif", Font.PLAIN, 14));
        return tf;
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(ACCENT_COLOR);
        btn.setForeground(BUTTON_TEXT_COLOR);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void refreshTable(List<Employee> employees) {
        tableModel.setRowCount(0);
        for (Employee emp : employees) {
            tableModel.addRow(new Object[]{
                emp.getId(), emp.getName(), emp.getDepartment(), emp.getRole(), emp.getSalary()
            });
        }
    }

    private void updateStatus(String msg) {
        lblStatus.setText(" " + msg);
    }

    // --- Action Methods ---

    private void addOrUpdateEmployee() {
        try {
            String id = txtId.getText().trim();
            String name = txtName.getText().trim();
            String dept = txtDept.getText().trim();
            String role = txtRole.getText().trim();
            double salary = Double.parseDouble(txtSalary.getText().trim());

            if (id.isEmpty() || name.isEmpty()) {
                updateStatus("ID and Name are required.");
                return;
            }

            Employee newEmp = new Employee(id, name, dept, role, salary);
            
            if (database.exists(id)) {
                Employee oldEmp = database.getEmployee(id);
                undoStack.push(new Action(Action.ActionType.UPDATE, newEmp, oldEmp));
                database.addEmployee(newEmp);
                updateStatus("Employee updated: " + name);
            } else {
                undoStack.push(new Action(Action.ActionType.ADD, newEmp));
                database.addEmployee(newEmp);
                updateStatus("Employee added: " + name);
            }
            refreshTable(database.getAllEmployees());
            clearForm();
        } catch (NumberFormatException ex) {
            updateStatus("Invalid salary amount.");
        }
    }

    private void deleteEmployee() {
        String id = txtId.getText().trim();
        if (id.isEmpty() || !database.exists(id)) {
            updateStatus("Employee not found to delete.");
            return;
        }

        Employee emp = database.getEmployee(id);
        undoStack.push(new Action(Action.ActionType.DELETE, emp));
        database.removeEmployee(id);
        
        updateStatus("Employee deleted: " + emp.getName());
        refreshTable(database.getAllEmployees());
        clearForm();
    }

    private void undoAction() {
        if (undoStack.isEmpty()) {
            updateStatus("Nothing to undo.");
            return;
        }

        Action action = undoStack.pop();
        switch (action.getType()) {
            case ADD:
                database.removeEmployee(action.getEmployee().getId());
                updateStatus("Undo Add: " + action.getEmployee().getName() + " removed.");
                break;
            case DELETE:
                database.addEmployee(action.getEmployee());
                updateStatus("Undo Delete: " + action.getEmployee().getName() + " restored.");
                break;
            case UPDATE:
                database.addEmployee(action.getPreviousState());
                updateStatus("Undo Update: " + action.getPreviousState().getName() + " restored.");
                break;
        }
        refreshTable(database.getAllEmployees());
    }

    private void enqueuePrint() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            updateStatus("Please select an employee from the table to print.");
            return;
        }

        String id = tableModel.getValueAt(selectedRow, 0).toString();
        Employee emp = database.getEmployee(id);
        printQueue.enqueue(emp);
        updateStatus("Added " + emp.getName() + " to Print Queue.");
    }

    private void processQueue() {
        if (printQueue.isEmpty()) {
            updateStatus("Print Queue is empty.");
            return;
        }

        Employee emp = printQueue.dequeue();
        // Simulate printing...
        JOptionPane.showMessageDialog(this, 
            "Printing Employee Record:\n\n" +
            "ID: " + emp.getId() + "\n" +
            "Name: " + emp.getName() + "\n" +
            "Dept: " + emp.getDepartment() + "\n" +
            "Role: " + emp.getRole() + "\n" +
            "Salary: $" + emp.getSalary(), 
            "Print Output", JOptionPane.INFORMATION_MESSAGE);
        
        updateStatus("Printed: " + emp.getName());
    }

    private void linearSearch() {
        String query = txtSearch.getText().trim();
        if (query.isEmpty()) {
            refreshTable(database.getAllEmployees());
            updateStatus("Showing all employees.");
            return;
        }
        
        List<Employee> results = SearchAlgorithms.linearSearchByName(database.getAllEmployees(), query);
        refreshTable(results);
        updateStatus("Linear Search: Found " + results.size() + " results.");
    }

    private void binarySearch() {
        String targetName = txtSearch.getText().trim();
        if (targetName.isEmpty()) {
            refreshTable(database.getAllEmployees());
            updateStatus("Showing all employees.");
            return;
        }

        // Binary search requires sorted data
        List<Employee> sortedList = SortAlgorithms.mergeSortByName(database.getAllEmployees());
        Employee result = SearchAlgorithms.binarySearchByNameExact(sortedList, targetName);
        
        if (result != null) {
            refreshTable(List.of(result));
            updateStatus("Binary Search: Found exact match for " + targetName);
        } else {
            refreshTable(List.of());
            updateStatus("Binary Search: No exact match found for " + targetName);
        }
    }

    private void sortEmployees() {
        List<Employee> sortedList = SortAlgorithms.mergeSortByName(database.getAllEmployees());
        refreshTable(sortedList);
        updateStatus("Sorted employees by name.");
    }

    private void saveToFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Compressed Data (Huffman)");
        
        int userSelection = fileChooser.showSaveDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            try {
                // Save compressed .huf
                fileManager.saveToFile(database, fileToSave);
                
                // Also create a readable .txt version next to it
                File readableFile = new File(fileToSave.getAbsolutePath() + "_readable.txt");
                fileManager.exportToReadableText(database, readableFile);
                
                updateStatus("Saved compressed & readable data successfully!");
            } catch (IOException e) {
                updateStatus("Error saving data: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void loadFromFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Compressed (.huf) or (.txt) Data to Load");
        
        int userSelection = fileChooser.showOpenDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToLoad = fileChooser.getSelectedFile();
            try {
                String fileName = fileToLoad.getName().toLowerCase();
                if (fileName.endsWith(".txt") || fileName.endsWith(".csv")) {
                    fileManager.importFromReadableText(database, fileToLoad);
                } else {
                    fileManager.loadFromFile(database, fileToLoad);
                }
                refreshTable(database.getAllEmployees());
                updateStatus("Data loaded successfully from " + fileToLoad.getName());
            } catch (Exception e) {
                updateStatus("Error loading data. Make sure it's a valid file.");
                e.printStackTrace();
            }
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtName.setText("");
        txtDept.setText("");
        txtRole.setText("");
        txtSalary.setText("");
        table.clearSelection();
    }
}
