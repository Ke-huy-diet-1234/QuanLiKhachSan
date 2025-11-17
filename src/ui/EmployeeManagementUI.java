package ui;


import database.EmployeeManagement;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class EmployeeManagementUI extends JPanel {
    private JTable userTable;
    private DefaultTableModel tableModel;
    private JButton addButton, editButton, deleteButton;

    public EmployeeManagementUI() {
        setLayout(new BorderLayout());

        // Bảng danh sách nhân viên
        String[] columns = {"ID", "Username", "Account", "Password", "Role"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new JTable(tableModel);
        add(new JScrollPane(userTable), BorderLayout.CENTER);

        // Panel chức năng
        JPanel actionPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        addButton = new JButton("Thêm nhân viên");
        editButton = new JButton("Sửa thông tin");
        deleteButton = new JButton("Xóa nhân viên");
        actionPanel.add(addButton);
        actionPanel.add(editButton);
        actionPanel.add(deleteButton);
        add(actionPanel, BorderLayout.EAST);

        // Load dữ liệu
        loadUserData();

        // Sự kiện
        addButton.addActionListener(e -> showAddUserDialog());
        editButton.addActionListener(e -> showEditUserDialog());
        deleteButton.addActionListener(e -> showDeleteUserDialog());
    }

    private void loadUserData() {
        tableModel.setRowCount(0);
        List<String[]> users = EmployeeManagement.getAllUsers();
        for (String[] user : users) {
            tableModel.addRow(new Object[]{user[0], user[1], user[2],user[3],user[4]});
        }
    }

    private void showAddUserDialog() {
        JTextField nameField = new JTextField();
        JTextField usernameField = new JTextField();
        JTextField passwordField = new JTextField();
        String[] roleTypes = {"admin", "employee"};
        JComboBox<String> typeComboBox = new JComboBox<>(roleTypes);

        Object[] fields = {"Tên nhân viên:", nameField, "Tài khoản:", usernameField, "Mật khẩu:", passwordField, "Phân quyền", typeComboBox};
        int option = JOptionPane.showConfirmDialog(this, fields, "Thêm nhân viên", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();
            String roleType = (String) typeComboBox.getSelectedItem();
            if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Không được để trống trường nào!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }


            // Kiểm tra Room Number đã tồn tại hay chưa
            String[] userData = EmployeeManagement.getUserByUserName(username);

            if (userData != null) { // Phòng đã tồn tại
                if (!userData[4].equals("inactive")) { // Phòng đang hoạt động
                    JOptionPane.showMessageDialog(this,
                            "User đã tồn tại! Vui lòng nhập lại.",
                            "Lỗi trùng user",
                            JOptionPane.ERROR_MESSAGE
                    );

                } else { // Phòng tồn tại nhưng bị ẩn => Khôi phục lại

                    EmployeeManagement.restoreUser(username);
                    EmployeeManagement.editUser(name, username,password);
                    JOptionPane.showMessageDialog(this,
                            "Thêm nhân viên thành công!",
                            "Thông báo",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    loadUserData();
                }
            } else { // Phòng chưa từng tồn tại => Thêm mới
                EmployeeManagement.addUser(name, username, password, roleType);
                loadUserData();
                JOptionPane.showMessageDialog(this,
                        "Thêm phòng thành công!",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }


        }
    }

    private void showEditUserDialog() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn nhân viên để sửa!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String id = tableModel.getValueAt(selectedRow, 0).toString();
        String name = tableModel.getValueAt(selectedRow, 1).toString();
        String username = tableModel.getValueAt(selectedRow, 2).toString();
        String password = tableModel.getValueAt(selectedRow, 3).toString();
        String[] roleTypes = {"admin", "employee"};
        JComboBox<String> typeComboBox = new JComboBox<>(roleTypes);
        typeComboBox.setSelectedItem(tableModel.getValueAt(selectedRow, 4).toString());


        JTextField nameField = new JTextField(name);
        JTextField usernameField = new JTextField(username);
        JTextField passwordField = new JTextField(password);

        Object[] fields = {"Tên nhân viên:", nameField, "Tài khoản:", usernameField, "Mật khẩu:", passwordField, "Phân quyền", typeComboBox};
        int option = JOptionPane.showConfirmDialog(this, fields, "Sửa thông tin nhân viên", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            String newName = nameField.getText().trim();
            String newUsername = usernameField.getText().trim();
            String newPassword = passwordField.getText().trim();
            String selectedType = (String) typeComboBox.getSelectedItem();
            if (newName.isEmpty() || newUsername.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tên và tài khoản không được để trống!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean updated = EmployeeManagement.updateUser(id, newName, newUsername, newPassword, selectedType);
            if (updated) {
                JOptionPane.showMessageDialog(this, "Cập nhật thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                loadUserData();
            } else {
                JOptionPane.showMessageDialog(this, "Không thể cập nhật! Có thể username đã tồn tại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }


    private void showDeleteUserDialog() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn nhân viên để xóa!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String id = tableModel.getValueAt(selectedRow, 0).toString();
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa nhân viên này?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            EmployeeManagement.deleteUser(id);
            loadUserData();
        }
    }
}
