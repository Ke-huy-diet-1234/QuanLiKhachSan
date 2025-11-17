package ui;

import database.RoomDatabase;
import database.ServiceManagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;



public class ServiceManagementUI extends JPanel {
    private JTable roomTable;
    private DefaultTableModel tableModel;
    private JButton prevButton, nextButton, addButton, editButton, deleteButton;

    public ServiceManagementUI() {
        setLayout(new BorderLayout());

        // Bảng danh sách phòng
        String[] columns = {"Tên dịch vụ", "Mô tả", "Giá", "Đơn vị"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        roomTable = new JTable(tableModel);
        add(new JScrollPane(roomTable), BorderLayout.CENTER);

        // Thanh điều hướng
        JPanel navigationPanel = new JPanel();
        prevButton = new JButton("<");
        nextButton = new JButton(">");
        navigationPanel.add(prevButton);
        navigationPanel.add(nextButton);
        add(navigationPanel, BorderLayout.SOUTH);

        // Panel chức năng
        JPanel actionPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        addButton = new JButton("Thêm dịch vụ");
        editButton = new JButton("Sửa dịch vụ");
        deleteButton = new JButton("Xóa dịch vụ");
        actionPanel.add(addButton);
        actionPanel.add(editButton);
        actionPanel.add(deleteButton);
        add(actionPanel, BorderLayout.EAST);

        // Load dữ liệu
        loadServiceData();

        // Sự kiện
        addButton.addActionListener(e -> showAddServiceDialog());
        editButton.addActionListener(e -> showEditServiceDialog());
        deleteButton.addActionListener(e -> showDeleteServiceDialog());
    }

    private void loadServiceData() {
        tableModel.setRowCount(0);
        List<String[]> services = ServiceManagement.getAllServices();
        System.out.println("Total services loaded: " + services.size());

        for (String[] service : services) {
            String formattedPrice = service[2] +"/"+ service[3];

            tableModel.addRow(new Object[]{service[0], service[1], formattedPrice, service[3]});
        }
    }

    private void showAddServiceDialog() {
        while (true) {
            JTextField nameField = new JTextField();
            JTextField descField = new JTextField();
            JTextField priceField = new JTextField();
            JComboBox<String> unitBox = new JComboBox<>(new String[]{"kg", "hour", "item"});

            Object[] fields = {
                    "Tên dịch vụ:", nameField,
                    "Mô tả:", descField,
                    "Giá:", priceField,
                    "Đơn vị:",  unitBox
            };

            int option = JOptionPane.showConfirmDialog(
                    this, fields, "Thêm dịch vụ", JOptionPane.OK_CANCEL_OPTION
            );

            if (option != JOptionPane.OK_OPTION) {
                return;
            }

            String name = nameField.getText().trim();
            String desc = descField.getText().trim();
            String price = priceField.getText().trim();
            String unit = (String) unitBox.getSelectedItem();

            // Kiểm tra nếu có trường nào bị bỏ trống
            if (name.isEmpty() || desc.isEmpty() || price.isEmpty() || unit.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Không được để trống các trường!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                continue;
            }

            // Kiểm tra Room Number đã tồn tại hay chưa
            String[] serviceData = ServiceManagement.getServiceByName(name);

            if (serviceData != null) { // Phòng đã tồn tại
                if (!serviceData[4].equals("inactive")) { // Phòng đang hoạt động
                    JOptionPane.showMessageDialog(this,
                            "Dịch vụ đã tồn tại! Vui lòng nhập lại.",
                            "Lỗi trùng tên dich vụ",
                            JOptionPane.ERROR_MESSAGE
                    );
                    continue;
                } else { // Dịch vụ tồn tại nhưng bị ẩn => Khôi phục lại
                    ServiceManagement.restoreService(name);
                    ServiceManagement.editService(name, desc, price, unit);
                    JOptionPane.showMessageDialog(this,
                            "Thêm dịch vụ thành công!",
                            "Thông báo",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    loadServiceData();
                }
            } else { // Dịch vụ chưa từng tồn tại => Thêm mới
                ServiceManagement.addService(name, desc, price, unit);
                JOptionPane.showMessageDialog(this,
                        "Thêm dịch vụ thành công!",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

            loadServiceData(); // Cập nhật lại bảng sau khi thêm hoặc khôi phục
            break;
        }
    }

    private void showEditServiceDialog() {
        String name = JOptionPane.showInputDialog(this, "Nhập tên dịch vụ cần sửa:");
        if (name == null) {
            return;
        }

        name = name.trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tên dịch vụ không được để trống! ", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return; // Không hiển thị thông báo lỗi nếu nhập rỗng
        }

        String[] serviceData = ServiceManagement.getServiceByName(name);
        if (serviceData == null) {
            JOptionPane.showMessageDialog(this, "Dịch vụ không tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JTextField nameField = new JTextField(serviceData[0]);
        JTextField descField = new JTextField(serviceData[1]);
        JTextField priceField = new JTextField(serviceData[2]);
        JComboBox<String> unitBox = new JComboBox<>(new String[]{"kg", "hour", "item"});
        unitBox.setSelectedItem(serviceData[3]);

        Object[] fields = {
                "Tên dịch vụ:",nameField,
                "Mô tả:", descField,
                "Giá:", priceField,
                "Đơn vị:", unitBox
        };

        int option = JOptionPane.showConfirmDialog(
                this, fields, "Sửa dịch vụ", JOptionPane.OK_CANCEL_OPTION
        );

        if (option == JOptionPane.OK_OPTION) {
            String name1 = nameField.getText().trim();
            String desc = descField.getText().trim();
            String price = priceField.getText().trim();
            String unit = (String) unitBox.getSelectedItem();
            if ( name1.isEmpty() ||desc.isEmpty() || price.isEmpty() || unit.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Không được để trống các trường!", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!name1.equals(name) && ServiceManagement.isNameServiceExists(name1)) {
                JOptionPane.showMessageDialog(this, "Dịch vụ đã tồn tại! Vui lòng nhập lại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            ServiceManagement.editService(name1, desc, price, unit,name);
            JOptionPane.showMessageDialog(this, "Sửa dịch vụ thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            loadServiceData();
        }
    }

    private void showDeleteServiceDialog() {
        String name = JOptionPane.showInputDialog(this, "Nhập tên dịch vụ cần xóa:");
        if (name != null && !name.trim().isEmpty()) {
            int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa dịch vụ " + name + " không?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                ServiceManagement.deleteService(name);
                JOptionPane.showMessageDialog(this, "Xóa dịch vụ thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                loadServiceData();
            }
        }
    }
}
