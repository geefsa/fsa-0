import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.Vector;

public class admin extends JFrame implements ActionListener {

    private JTabbedPane adminTabs;
    private JButton btnDelete;
    private JButton btnUpdate;
    private JTable dataTable;
    private DefaultTableModel tableModel;
    private static final String DB_URL = "jdbc:mysql://localhost:3306/registration";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "artkins2004";
    private JPanel tabPanel1;
    private JPanel tabPanel2;
    private JPanel tabPanel3;
    private JPanel tablePanel;

    public admin() {
        setTitle("Admin Panel");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        adminTabs = new JTabbedPane();
        btnDelete = new JButton("Delete");
        btnUpdate = new JButton("Update");
        dataTable = new JTable();
        tableModel = new DefaultTableModel();
        dataTable.setModel(tableModel);

        tabPanel1 = new JPanel();
        tabPanel2 = new JPanel();
        tabPanel3 = new JPanel();

        tablePanel = new JPanel(new BorderLayout());
        tablePanel.add(new JScrollPane(dataTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(adminTabs, BorderLayout.NORTH);
        mainPanel.add(tablePanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        btnUpdate.addActionListener(this);
        btnDelete.addActionListener(this);

        adminTabs.addTab("Trainers", tabPanel1);
        adminTabs.addTab("Schedules", tabPanel2);
        adminTabs.addTab("Trainees", tabPanel3);

        loadTableData("Trainers");

        adminTabs.addChangeListener(e -> {
            int selectedIndex = adminTabs.getSelectedIndex();
            String selectedTabName = adminTabs.getTitleAt(selectedIndex);
            loadTableData(selectedTabName);
        });

        setVisible(true);
    }

    private void loadTableData(String tableName) {
        tableModel.setColumnCount(0);
        tableModel.setRowCount(0);
        String actualTableName = tableName.equals("Trainees") ? "traineedetails" : tableName;

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String query = "SELECT * FROM " + actualTableName;
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(query);

            ResultSetMetaData metaData = resultSet.getMetaData();
            int columnCount = metaData.getColumnCount();
            Vector<String> columnNames = new Vector<>();
            for (int i = 1; i <= columnCount; i++) {
                columnNames.add(metaData.getColumnName(i));
            }
            tableModel.setColumnIdentifiers(columnNames);

            while (resultSet.next()) {
                Vector<Object> rowData = new Vector<>();
                for (int i = 1; i <= columnCount; i++) {
                    rowData.add(resultSet.getObject(i));
                }
                tableModel.addRow(rowData);
            }

            Component selectedTab = adminTabs.getSelectedComponent();
            if (selectedTab instanceof JPanel) {
                ((JPanel) selectedTab).removeAll();
                ((JPanel) selectedTab).setLayout(new BorderLayout());
                ((JPanel) selectedTab).add(tablePanel, BorderLayout.CENTER);
                ((JPanel) selectedTab).revalidate();
                ((JPanel) selectedTab).repaint();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTableData(String tableName) {
        int selectedRow = dataTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row to update.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String actualTableName = tableName.equals("Trainees") ? "traineedetails" : tableName;

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            StringBuilder updateQuery = new StringBuilder("UPDATE " + actualTableName + " SET ");
            for (int i = 0; i < tableModel.getColumnCount(); i++) {
                updateQuery.append(tableModel.getColumnName(i)).append(" = ?, ");
            }
            updateQuery.delete(updateQuery.length() - 2, updateQuery.length());

            String primaryKeyColumn = getPrimaryKeyColumn("Trainees");
            updateQuery.append(" WHERE ").append(primaryKeyColumn).append(" = ?");

            PreparedStatement preparedStatement = connection.prepareStatement(updateQuery.toString());

            for (int i = 0; i < tableModel.getColumnCount(); i++) {
                preparedStatement.setObject(i + 1, tableModel.getValueAt(selectedRow, i));
            }
            int primaryKeyValueColumnIndex = getPrimaryKeyColumnIndex("Trainees");
            preparedStatement.setObject(tableModel.getColumnCount() + 1, tableModel.getValueAt(selectedRow, primaryKeyValueColumnIndex));

            int rowsUpdated = preparedStatement.executeUpdate();
            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(this, "Data updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadTableData("Trainees");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update data.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteTableData(String tableName) {
        int selectedRow = dataTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String actualTableName = tableName.equals("Trainees") ? "traineedetails" : tableName;

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String primaryKeyColumn = getPrimaryKeyColumn("Trainees");
            String deleteQuery = "DELETE FROM " + actualTableName + " WHERE " + primaryKeyColumn + " = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(deleteQuery);

            int primaryKeyValueColumnIndex = getPrimaryKeyColumnIndex("Trainees");
            preparedStatement.setObject(1, tableModel.getValueAt(selectedRow, primaryKeyValueColumnIndex));

            int rowsDeleted = preparedStatement.executeUpdate();
            if (rowsDeleted > 0) {
                JOptionPane.showMessageDialog(this, "Data deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadTableData("Trainees");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete data.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getPrimaryKeyColumn(String tableName) {
        switch (tableName) {
            case "Trainers":
                return "TrainerID";
            case "Schedules":
                return "ScheduleID";
            case "Trainees":
                return "trainee_id";
            default:
                return tableModel.getColumnName(0);
        }
    }

    private int getPrimaryKeyColumnIndex(String tableName) {
        switch (tableName) {
            case "Trainers":
                return 0;
            case "Schedules":
                return 0;
            case "Trainees":
                for (int i = 0; i < tableModel.getColumnCount(); i++) {
                    if ("trainee_id".equalsIgnoreCase(tableModel.getColumnName(i))) {
                        return i;
                    }
                }
                return -1;
            default:
                return 0;
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String selectedTabName = adminTabs.getTitleAt(adminTabs.getSelectedIndex());
        if (e.getSource() == btnUpdate) {
            updateTableData(selectedTabName);
        } else if (e.getSource() == btnDelete) {
            deleteTableData(selectedTabName);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(admin::new);
    }
}