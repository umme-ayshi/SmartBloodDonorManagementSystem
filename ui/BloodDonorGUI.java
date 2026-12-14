package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import model.Donor;
import service.DonorService;

public class BloodDonorGUI extends JFrame {
    private JTextField txtId;
    private JTextField txtName;
    private JTextField txtPhone;
    private JTextField txtBloodGroup;
    private JTextField txtCity;
    private JTextField txtDays;

    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnSearch;
    private JButton btnClear;
    private JButton btnCompatible;
    private JButton btnShowAll;

    private JTable donorTable;
    private DefaultTableModel tableModel;
    private DonorService donorService;

    public BloodDonorGUI() {
        donorService = new DonorService();

        setTitle("Smart Blood Donor Management System");
        setSize(1200, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        JLabel heading = new JLabel(
            "SMART BLOOD DONOR MANAGEMENT SYSTEM",
            SwingConstants.CENTER
        );
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        mainPanel.add(heading, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 15));
        formPanel.setBorder(
            BorderFactory.createTitledBorder("Donor Information")
        );

        formPanel.add(new JLabel("Donor ID:"));
        txtId = new JTextField();
        formPanel.add(txtId);

        formPanel.add(new JLabel("Donor Name:"));
        txtName = new JTextField();
        formPanel.add(txtName);

        formPanel.add(new JLabel("Phone:"));
        txtPhone = new JTextField();
        formPanel.add(txtPhone);

        formPanel.add(new JLabel("Blood Group (A+, O-, AB+ ...):"));
        txtBloodGroup = new JTextField();
        formPanel.add(txtBloodGroup);

        formPanel.add(new JLabel("City:"));
        txtCity = new JTextField();
        formPanel.add(txtCity);

        formPanel.add(new JLabel("Days Since Last Donation:"));
        txtDays = new JTextField();
        formPanel.add(txtDays);

        String[] columns = {
            "Donor ID",
            "Name",
            "Phone",
            "Blood Group",
            "City",
            "Days Since Donation",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        donorTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(donorTable);
        scrollPane.setBorder(
            BorderFactory.createTitledBorder("Donor Records")
        );

        JPanel centerPanel = new JPanel(
            new GridLayout(1, 2, 15, 15)
        );
        centerPanel.add(formPanel);
        centerPanel.add(scrollPane);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(
            new GridLayout(1, 7, 10, 10)
        );

        btnAdd = new JButton("Add Donor");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnSearch = new JButton("Search");
        btnClear = new JButton("Clear");
        btnCompatible = new JButton("Find Compatible");
        btnShowAll = new JButton("Show All");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnSearch);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnCompatible);
        buttonPanel.add(btnShowAll);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        btnAdd.addActionListener(e -> addDonor());
        btnSearch.addActionListener(e -> searchDonor());
        btnUpdate.addActionListener(e -> updateDonor());
        btnDelete.addActionListener(e -> deleteDonor());
        btnClear.addActionListener(e -> clearFields());
        btnCompatible.addActionListener(e -> findCompatible());
        btnShowAll.addActionListener(e -> refreshTable());

        donorTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedDonor();
            }
        });

        setVisible(true);
    }

    private void addDonor() {
        if (!validateFields()) {
            return;
        }

        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        String phone = txtPhone.getText().trim();
        String group = txtBloodGroup.getText().trim().toUpperCase();
        String city = txtCity.getText().trim();
        int days = Integer.parseInt(txtDays.getText().trim());

        Donor donor = new Donor(id, name, phone, group, city, days);

        boolean added = donorService.addDonor(donor);

        if (added) {
            refreshTable();
            JOptionPane.showMessageDialog(
                this,
                "Donor added successfully!"
            );
            clearFields();
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Donor ID already exists!"
            );
        }
    }

    private void searchDonor() {
        String id = txtId.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter Donor ID."
            );
            return;
        }

        Donor donor = donorService.searchDonor(id);

        if (donor != null) {
            txtName.setText(donor.getName());
            txtPhone.setText(donor.getPhone());
            txtBloodGroup.setText(donor.getBloodGroup());
            txtCity.setText(donor.getCity());
            txtDays.setText(
                String.valueOf(donor.getDaysSinceDonation())
            );

            JOptionPane.showMessageDialog(
                this,
                "Donor found! Status: " + donor.getStatus()
            );
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Donor not found!"
            );
        }
    }

    private void updateDonor() {
        if (!validateFields()) {
            return;
        }

        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        String phone = txtPhone.getText().trim();
        String group = txtBloodGroup.getText().trim().toUpperCase();
        String city = txtCity.getText().trim();
        int days = Integer.parseInt(txtDays.getText().trim());

        boolean updated = donorService.updateDonor(
            id, name, phone, group, city, days
        );

        if (updated) {
            refreshTable();
            JOptionPane.showMessageDialog(
                this,
                "Donor updated successfully!"
            );
            clearFields();
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Donor not found!"
            );
        }
    }

    private void deleteDonor() {
        String id = txtId.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter Donor ID."
            );
            return;
        }

        Donor donor = donorService.searchDonor(id);

        if (donor == null) {
            JOptionPane.showMessageDialog(
                this,
                "Donor not found!"
            );
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this donor?",
            "Delete Confirmation",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            donorService.deleteDonor(id);
            refreshTable();
            JOptionPane.showMessageDialog(
                this,
                "Donor deleted successfully!"
            );
            clearFields();
        }
    }

    // Shows only eligible donors who can give blood to the patient
    private void findCompatible() {
        String patient = JOptionPane.showInputDialog(
            this,
            "Enter patient's blood group (A+, O-, AB+ ...):"
        );

        if (patient == null || patient.trim().isEmpty()) {
            return;
        }

        patient = patient.trim().toUpperCase();

        if (!isValidGroup(patient)) {
            JOptionPane.showMessageDialog(
                this,
                "Invalid blood group."
            );
            return;
        }

        ArrayList<Donor> result =
            donorService.findCompatibleDonors(patient);

        showDonors(result);

        JOptionPane.showMessageDialog(
            this,
            result.size() + " eligible donor(s) found."
        );
    }

    private void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtPhone.setText("");
        txtBloodGroup.setText("");
        txtCity.setText("");
        txtDays.setText("");
        donorTable.clearSelection();
    }

    private boolean isValidGroup(String group) {
        String[] groups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        for (String g : groups) {
            if (g.equals(group)) {
                return true;
            }
        }
        return false;
    }

    private boolean validateFields() {
        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        String phone = txtPhone.getText().trim();
        String group = txtBloodGroup.getText().trim().toUpperCase();
        String city = txtCity.getText().trim();
        String daysText = txtDays.getText().trim();

        if (id.isEmpty() || name.isEmpty() ||
            phone.isEmpty() || group.isEmpty() ||
            city.isEmpty() || daysText.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please fill in all fields."
            );
            return false;
        }

        if (phone.length() != 11) {
            JOptionPane.showMessageDialog(
                this,
                "Phone number must be 11 digits."
            );
            return false;
        }

        if (!isValidGroup(group)) {
            JOptionPane.showMessageDialog(
                this,
                "Blood group must be A+, A-, B+, B-, AB+, AB-, O+ or O-."
            );
            return false;
        }

        try {
            int days = Integer.parseInt(daysText);
            if (days < 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "Days cannot be negative."
                );
                return false;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid number of days."
            );
            return false;
        }

        return true;
    }

    private void refreshTable() {
        showDonors(donorService.getAllDonors());
    }

    private void showDonors(ArrayList<Donor> list) {
        tableModel.setRowCount(0);

        for (Donor d : list) {
            Object[] row = {
                d.getDonorId(),
                d.getName(),
                d.getPhone(),
                d.getBloodGroup(),
                d.getCity(),
                d.getDaysSinceDonation(),
                d.getStatus()
            };
            tableModel.addRow(row);
        }
    }

    private void loadSelectedDonor() {
        int selectedRow = donorTable.getSelectedRow();

        if (selectedRow >= 0) {
            txtId.setText(
                tableModel.getValueAt(selectedRow, 0).toString()
            );
            txtName.setText(
                tableModel.getValueAt(selectedRow, 1).toString()
            );
            txtPhone.setText(
                tableModel.getValueAt(selectedRow, 2).toString()
            );
            txtBloodGroup.setText(
                tableModel.getValueAt(selectedRow, 3).toString()
            );
            txtCity.setText(
                tableModel.getValueAt(selectedRow, 4).toString()
            );
            txtDays.setText(
                tableModel.getValueAt(selectedRow, 5).toString()
            );
        }
    }
}
