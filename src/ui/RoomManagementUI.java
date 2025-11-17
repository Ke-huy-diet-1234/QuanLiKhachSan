package ui;

import database.RoomDatabase;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Arrays;
import java.util.List;



public class RoomManagementUI extends JPanel {
    private JTable roomTable;
    private DefaultTableModel tableModel;
    private JButton  addButton, editButton, deleteButton;
    private JTextField searchField;

    public RoomManagementUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        // Bảng danh sách phòng
        String[] columns = {"Room Number", "Type", "Price", "Price per Hour", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        roomTable = new JTable(tableModel);
        roomTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        roomTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        roomTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        // Căn giữa nội dung của bảng, ngoại trừ cột mô tả
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < roomTable.getColumnCount(); i++) {
            roomTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        // Hiệu ứng dòng chọn màu xanh
        roomTable.setSelectionBackground(new Color(30, 144, 255));
        roomTable.setSelectionForeground(Color.WHITE);
        // Panel tìm kiếm
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setToolTipText("Tìm kiếm theo Room Number, Type hoặc Status...");
        searchField.setPreferredSize(new Dimension(200, 30)); // <= Giới hạn chiều ngang

        searchPanel.add(new JLabel("Tìm kiếm:"));
        searchPanel.add(searchField);

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
        });

        add(searchPanel, BorderLayout.NORTH);

        add(new JScrollPane(roomTable), BorderLayout.CENTER);


        // Panel chức năng
        JPanel actionPanel = new JPanel();
        actionPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));

        addButton = new JButton("Thêm phòng");
        editButton = new JButton("Sửa phòng");
        deleteButton = new JButton("Xóa phòng");

        addButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        editButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        deleteButton.setFont(new Font("Segoe UI", Font.BOLD, 14));

        actionPanel.add(addButton);
        actionPanel.add(editButton);
        actionPanel.add(deleteButton);
        add(actionPanel, BorderLayout.SOUTH);




        // Load dữ liệu
        loadRoomData();

        // Sự kiện
        addButton.addActionListener(e -> showAddRoomDialog());
        editButton.addActionListener(e -> showEditRoomDialog());
        deleteButton.addActionListener(e -> showDeleteRoomDialog());
    }

    private void loadRoomData() {
        tableModel.setRowCount(0);
        List<String[]> rooms = RoomDatabase.getAllRooms();
        for (String[] room : rooms) {
            tableModel.addRow(new Object[]{room[0], room[1], room[2] + " VND", room[3] + " VND", room[4]});
        }
    }

    private void showAddRoomDialog() {
        while (true) {
            JTextField roomNumberField = new JTextField();
            String[] roomTypes = {"VIP", "STANDARD"};
            JComboBox<String> typeComboBox = new JComboBox<>(roomTypes);
            JTextField priceField = new JTextField();
            JTextField pricePerHourField = new JTextField();

            Object[] fields = {
                    "Room Number:", roomNumberField,
                    "Type:", typeComboBox,
                    "Price:", priceField,
                    "Price per Hour:", pricePerHourField,

            };

            int option = JOptionPane.showConfirmDialog(
                    this, fields, "Thêm phòng", JOptionPane.OK_CANCEL_OPTION
            );

            if (option != JOptionPane.OK_OPTION) {return;}

            String roomNumber = roomNumberField.getText().trim();
            String selectedType = (String) typeComboBox.getSelectedItem();
            String price = priceField.getText().trim();
            String pricePerHour = pricePerHourField.getText().trim();

            if ( Double.parseDouble(price) < Double.parseDouble(pricePerHour)) {
                JOptionPane.showMessageDialog(this, "Tiền thuê theo giờ luôn nhỏ hơn tiền thuê theo ngày ", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
                return;

            }
            // Kiểm tra nếu có trường nào bị bỏ trống
            if (roomNumber.isEmpty() || price.isEmpty() || pricePerHour.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Không được để trống bất kỳ trường nào!", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Kiểm tra Room Number đã tồn tại hay chưa
            String[] roomData = RoomDatabase.getRoomByNumber(roomNumber);

            if (roomData != null) {
                if (roomData[5].equals("active")) {
                    JOptionPane.showMessageDialog(this,
                            "Room Number đã tồn tại! Vui lòng nhập lại.",
                            "Lỗi trùng Room Number",
                            JOptionPane.ERROR_MESSAGE
                    );
                    continue;
                } else { // Phòng tồn tại nhưng bị ẩn => Khôi phục lại
                    RoomDatabase.restoreRoom(roomNumber);
                    RoomDatabase.editRoom(roomNumber, selectedType,  price, pricePerHour);
                    JOptionPane.showMessageDialog(this,
                            "Thêm phòng thành công!",
                            "Thông báo",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    loadRoomData();
                }
            } else { // Phòng chưa từng tồn tại => Thêm mới
                RoomDatabase.addRoom(roomNumber, selectedType, price, pricePerHour);
                JOptionPane.showMessageDialog(this,
                        "Thêm phòng thành công!",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

            loadRoomData(); // Cập nhật lại bảng sau khi thêm hoặc khôi phục
            break;
        }
    }

    private void showEditRoomDialog() {

        int selectedRow = roomTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một phòng để sửa!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String roomNumber = (String) tableModel.getValueAt(selectedRow, 0);
        String[] roomData = RoomDatabase.getRoomByNumber(roomNumber);

        System.out.println("Room Data: " + Arrays.toString(roomData));
        // Kiểm tra nếu roomData == null để tránh lỗi
        if (roomData == null) {
            JOptionPane.showMessageDialog(this, "Lỗi khi lấy dữ liệu phòng!", "Lỗi hệ thống", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JTextField roomField = new JTextField(roomData[0]);
        String[] roomTypes = {"VIP", "STANDARD"};
        JComboBox<String> typeComboBox = new JComboBox<>(roomTypes);
        typeComboBox.setSelectedItem(roomData[1]);
        JTextField priceField = new JTextField(roomData[2]);
        JTextField pricePerHourField = new JTextField(roomData[3]);


        String[] roomStatuses = {"Available", "Booked", "Cleaning", "Maintenance"};
        JComboBox<String> statusComboBox = new JComboBox<>(roomStatuses);

        statusComboBox.setSelectedItem(roomData[4]);
        System.out.println("Room status from database: " + roomData[4]);
        String status1 = (String) statusComboBox.getSelectedItem();
        System.out.println(status1);

        Object[] fields = {
                "Room: ", roomField,
                "Type:", typeComboBox,
                "Price:", priceField,
                "Price per Hour:", pricePerHourField,
                "Status:", statusComboBox
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Sửa phòng", JOptionPane.OK_CANCEL_OPTION);

        // Nếu bấm Cancel hoặc đóng hộp thoại, thoát luôn
        if (option != JOptionPane.OK_OPTION) return;

        String room = roomField.getText().trim();
        String selectedType = (String) typeComboBox.getSelectedItem();
        String price = priceField.getText().trim();
        String status = (String) statusComboBox.getSelectedItem();
        String pricePerHour = pricePerHourField.getText().trim();
        if (room.isEmpty() ||  price.isEmpty()|| pricePerHour.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không được để trống Room, Type hoặc Price!", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!room.equals(roomNumber) && RoomDatabase.isRoomNumberExists(room)) {
            JOptionPane.showMessageDialog(this, "Room Number đã tồn tại! Vui lòng nhập lại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Cập nhật dữ liệu trong database
        RoomDatabase.editRoom(roomNumber, selectedType, price,pricePerHour, room,status);
        loadRoomData();
        JOptionPane.showMessageDialog(this, "Sửa phòng thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }



    private void showDeleteRoomDialog() {
        int selectedRow = roomTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một phòng để xóa!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String roomNumber = (String) tableModel.getValueAt(selectedRow, 0);
        if (roomNumber != null) {
            int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa phòng " + roomNumber + " không?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                RoomDatabase.deleteRoom(roomNumber);
                loadRoomData(); // Refresh danh sách
            }
        }
    }
    private void filterTable() {
        String keyword = searchField.getText().trim().toLowerCase();
        tableModel.setRowCount(0); // Clear bảng

        List<String[]> rooms = RoomDatabase.getAllRooms();
        for (String[] room : rooms) {
            String roomNumber = room[0].toLowerCase();
            String type = room[1].toLowerCase();
            String status = room[4].toLowerCase();

            if (roomNumber.contains(keyword) || type.contains(keyword) || status.contains(keyword)) {
                tableModel.addRow(new Object[]{
                        room[0], room[1], room[2] + " VND", room[3] + " VND", room[4]
                });
            }
        }
    }

}
