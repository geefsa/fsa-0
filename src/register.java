import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Random;

public class register extends JFrame implements ActionListener {
    public JPanel registerPage;
    public JTextField txtFname;
    public JTextField txtLname;
    public JComboBox cboxGender;
    public JTextField txtOccupation;
    public JTextField txtNatId;
    public JTextField txtDOB;
    public JButton btnSave;
    public JButton btnProceed;
    public JComboBox cboxCourse;
    public JPasswordField txtPassReg;
    public JPasswordField txtPassReg2;
    public JTextField txtEmail;
    public JTextField txtAdd;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/registration";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "artkins2004";

    public register() {
        getContentPane().add(registerPage);
        btnSave.addActionListener(this);
        setTitle("User Registration");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSave) {
            String password = new String(txtPassReg.getPassword());
            String rePassword = new String(txtPassReg2.getPassword());
            String selectedGender = (String) cboxGender.getSelectedItem();
            String selectedCourse = (String) cboxCourse.getSelectedItem();

            if (!password.equals(rePassword)) {
                JOptionPane.showMessageDialog(this, "Passwords do not match!", "Password Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (selectedGender.equals("Select Gender")) {
                JOptionPane.showMessageDialog(this, "Please select your gender.", "Selection Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (selectedCourse.equals("Select Course")) {
                JOptionPane.showMessageDialog(this, "Please select your course.", "Selection Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String firstName = txtFname.getText();
            String lastName = txtLname.getText();
            String gender = (String) cboxGender.getSelectedItem();
            String course = (String) cboxCourse.getSelectedItem();
            String occupation = txtOccupation.getText();
            String nationalId = txtNatId.getText();
            String dob = txtDOB.getText();
            String email = txtEmail.getText();
            String address = txtAdd.getText();

            try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                 PreparedStatement preparedStatement = connection.prepareStatement(
                         "INSERT INTO users (first_name, last_name, gender, course, occupation, national_id, dob, password, email, address, trainee_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {

                String traineeId = generateTraineeId();

                preparedStatement.setString(1, firstName);
                preparedStatement.setString(2, lastName);
                preparedStatement.setString(3, gender);
                preparedStatement.setString(4, course);
                preparedStatement.setString(5, occupation);
                preparedStatement.setString(6, nationalId);
                preparedStatement.setString(7, dob);
                preparedStatement.setString(8, password);
                preparedStatement.setString(9, email);
                preparedStatement.setString(10, address);
                preparedStatement.setString(11, traineeId);

                int rowsAffected = preparedStatement.executeUpdate();

                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(this, "Data saved successfully! Your Trainee ID is: " + traineeId, "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to save data.", "Error", JOptionPane.ERROR_MESSAGE);
                }

            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private String generateTraineeId() {
        Random random = new Random();
        int randomNumber = random.nextInt(1000000);
        String formattedRandomNumber = String.format("%06d", randomNumber);

        return "3300" + formattedRandomNumber;
    }

    private void clearFields() {
        txtFname.setText("");
        txtLname.setText("");
        cboxGender.setSelectedIndex(0);
        cboxCourse.setSelectedIndex(0);
        txtOccupation.setText("");
        txtNatId.setText("");
        txtDOB.setText("");
        txtPassReg.setText("");
        txtPassReg2.setText("");
        txtEmail.setText("");
        txtAdd.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            register frame = new register();
            frame.setVisible(true);
        });

    }
}