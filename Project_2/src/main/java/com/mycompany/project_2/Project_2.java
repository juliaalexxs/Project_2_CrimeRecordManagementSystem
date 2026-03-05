package com.mycompany.project_2;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;

class CrimeRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    String id, crimeType, location, accusedName, officer;

    CrimeRecord(String id, String crimeType, String location, String accusedName, String officer) {
        this.id = id;
        this.crimeType = crimeType;
        this.location = location;
        this.accusedName = accusedName;
        this.officer = officer;
    }
}

public class Project_2 {
    private ArrayList<CrimeRecord> crimeList = new ArrayList<>();
    private JFrame frame;
    private JTextField tfId, tfLocation, tfAccused, tfOfficer, tfSearch;
    private JComboBox<String> cbCrimeType;
    private DefaultTableModel tableModel;
    private JTable table;
    private final String DATA_FILE = "crimedata.dat";

    public Project_2() {
        loadData();
        
        frame = new JFrame("Crime Record Management System");
        frame.setSize(800, 550);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        JLabel title = new JLabel("Crime Record Management System", JLabel.CENTER);
        title.setFont(new Font("Verdana", Font.BOLD, 22));
        title.setForeground(Color.RED);
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        frame.add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        formPanel.setBackground(new Color(255, 240, 240));

        tfId = new JTextField();
        cbCrimeType = new JComboBox<>(new String[]{"Theft", "Murder", "Fraud", "Assault", "Cybercrime"});
        tfLocation = new JTextField();
        tfAccused = new JTextField();
        tfOfficer = new JTextField();
        tfSearch = new JTextField();

        formPanel.add(new JLabel("Crime ID:"));
        formPanel.add(tfId);
        formPanel.add(new JLabel("Crime Type:"));
        formPanel.add(cbCrimeType);
        formPanel.add(new JLabel("Location:"));
        formPanel.add(tfLocation);
        formPanel.add(new JLabel("Accused Name:"));
        formPanel.add(tfAccused);
        formPanel.add(new JLabel("Officer In Charge:"));
        formPanel.add(tfOfficer);

        JButton btnAdd = new JButton("Add Record");
        JButton btnSearch = new JButton("Search Crime Type");
        formPanel.add(btnAdd);
        formPanel.add(btnSearch);

        frame.add(formPanel, BorderLayout.WEST);

        tableModel = new DefaultTableModel(new String[]{"ID", "Crime Type", "Location", "Accused", "Officer"}, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        frame.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.setBackground(new Color(255, 240, 240));
        bottomPanel.add(new JLabel("Search Crime Type:"));
        bottomPanel.add(tfSearch);

        JButton btnShowAll = new JButton("Show All");
        JButton btnDelete = new JButton("Delete Selected");
        bottomPanel.add(btnShowAll);
        bottomPanel.add(btnDelete);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addRecord());
        btnSearch.addActionListener(e -> searchCrimeType());
        btnDelete.addActionListener(e -> deleteRecord());
        btnShowAll.addActionListener(e -> showAllRecords());

        if (crimeList.isEmpty()) {
            crimeList.add(new CrimeRecord("C101", "Theft", "NYC", "John Doe", "Officer Mark"));
            crimeList.add(new CrimeRecord("C102", "Murder", "LA", "Jane Smith", "Officer Sarah"));
        }
        showAllRecords();
        
        frame.setVisible(true);
    }

    private void addRecord() {
        String id = tfId.getText().trim();
        String crimeType = cbCrimeType.getSelectedItem().toString();
        String location = tfLocation.getText().trim();
        String accused = tfAccused.getText().trim();
        String officer = tfOfficer.getText().trim();

        if (id.isEmpty() || location.isEmpty() || accused.isEmpty() || officer.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please fill all fields.");
            return;
        }

        crimeList.add(new CrimeRecord(id, crimeType, location, accused, officer));
        saveData();
        showAllRecords();

        tfId.setText("");
        tfLocation.setText("");
        tfAccused.setText("");
        tfOfficer.setText("");
    }

    private void showAllRecords() {
        tableModel.setRowCount(0);
        for (CrimeRecord cr : crimeList) {
            tableModel.addRow(new Object[]{cr.id, cr.crimeType, cr.location, cr.accusedName, cr.officer});
        }
    }

    private void searchCrimeType() {
        String search = tfSearch.getText().trim();
        if (search.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Enter crime type to search.");
            return;
        }
        
        tableModel.setRowCount(0);
        for (CrimeRecord cr : crimeList) {
            if (cr.crimeType.equalsIgnoreCase(search)) {
                tableModel.addRow(new Object[]{cr.id, cr.crimeType, cr.location, cr.accusedName, cr.officer});
            }
        }
        
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(frame, "No records found for crime type: " + search);
        }
    }

    private void deleteRecord() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(frame, "Select a record to delete.");
            return;
        }
        String id = tableModel.getValueAt(row, 0).toString();
        crimeList.removeIf(cr -> cr.id.equals(id));
        saveData();
        showAllRecords();
    }

    @SuppressWarnings("unchecked")
    private void loadData() {
        File file = new File(DATA_FILE);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                crimeList = (ArrayList<CrimeRecord>) ois.readObject();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(crimeList);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new Project_2();
        });
    }
}