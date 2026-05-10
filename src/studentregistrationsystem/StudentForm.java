package studentregistrationsystem;
 
import java.awt.*;
import java.io.FileWriter;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.*;

/**
 * Student Registration System - Improved GUI
 * CC103 Final Assignment 4
 */
public class StudentForm extends javax.swing.JFrame {

    // ─── State ────────────────────────────────────────────────────────────────
    private long selectedStudentId = -1;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    // ─── UI Components ────────────────────────────────────────────────────────
    private JScrollPane jScrollPane1;
    private JTable jTable1;
    private JTextField txtSearch, txtstudentid, txtfirstname,
                       txtlastname, txtcourse, txtyearlevel;
    private JButton btnSearch, btnSave, btnUpdate,
                    btnDelete, btnClear, btnDownload;
    private JLabel lblStatus, lblRecordCount;

    // ─── Color Palette ────────────────────────────────────────────────────────
    private static final Color C_PRIMARY    = new Color(28,  57, 110);   // dark navy
    private static final Color C_ACCENT     = new Color(52, 120, 210);   // medium blue
    private static final Color C_BG         = new Color(235, 240, 248);  // light blue-gray
    private static final Color C_CARD       = Color.WHITE;
    private static final Color C_STATUS_BG  = new Color(40,  55,  80);   // dark status bar
    private static final Color C_ROW_ALT    = new Color(245, 248, 253);  // faint blue row

    private static final Color C_BTN_SAVE   = new Color(34, 153,  84);   // green
    private static final Color C_BTN_UPDATE = new Color(41, 128, 185);   // blue
    private static final Color C_BTN_DELETE = new Color(192,  57,  43);  // red
    private static final Color C_BTN_CLEAR  = new Color(127, 140, 141);  // gray
    private static final Color C_BTN_DL     = new Color(142,  68, 173);  // purple
    private static final Color C_BTN_SEARCH = new Color(52,  120, 210);  // blue

    // ─── Constructor ──────────────────────────────────────────────────────────
    public StudentForm() {
        initComponents();
        loadStudents();
    }

    // ─── UI Construction ──────────────────────────────────────────────────────
    private void initComponents() {
        setTitle("Student Registration System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 680);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(C_BG);

        root.add(buildHeader(),  BorderLayout.NORTH);
        root.add(buildCenter(),  BorderLayout.CENTER);
        root.add(buildStatus(),  BorderLayout.SOUTH);

        setContentPane(root);
        wireListeners();
    }

    /** Dark navy top banner with title */
    private JPanel buildHeader() {
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(C_PRIMARY);
        hdr.setPreferredSize(new Dimension(1000, 64));
        hdr.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        JLabel icon = new JLabel("  \uD83C\uDF93");   // graduation cap emoji
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        icon.setForeground(Color.WHITE);

        JLabel title = new JLabel("Student Registration System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Manage student records with ease");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(180, 200, 230));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(title);
        text.add(sub);

        hdr.add(icon,  BorderLayout.WEST);
        hdr.add(text,  BorderLayout.CENTER);
        return hdr;
    }

    /** Main area: table (left/center) + form card (right) */
    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(12, 0));
        center.setBackground(C_BG);
        center.setBorder(BorderFactory.createEmptyBorder(14, 14, 10, 14));

        center.add(buildTablePanel(), BorderLayout.CENTER);
        center.add(buildFormCard(),   BorderLayout.EAST);
        return center;
    }

    /** Search bar + JTable inside a white card */
    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(C_BG);

        // ── Search row ────────────────────────────────────────────────────────
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchRow.setBackground(C_BG);

        JLabel lbl = new JLabel("Search:");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(C_PRIMARY);

        txtSearch = styledTextField(220, 32);
        btnSearch = styledButton("Search", C_BTN_SEARCH, Color.WHITE, 90, 32);

        searchRow.add(lbl);
        searchRow.add(txtSearch);
        searchRow.add(btnSearch);

        // ── Table ─────────────────────────────────────────────────────────────
        tableModel = new DefaultTableModel(
            new String[]{"Student ID", "First Name", "Last Name", "Course", "Year Level"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        jTable1 = new JTable(tableModel);
        jTable1.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        jTable1.setRowHeight(26);
        jTable1.setGridColor(new Color(215, 225, 240));
        jTable1.setShowVerticalLines(true);
        jTable1.setIntercellSpacing(new Dimension(0, 1));
        jTable1.setSelectionBackground(new Color(180, 210, 250));
        jTable1.setSelectionForeground(Color.BLACK);
        jTable1.setFillsViewportHeight(true);

        // Alternating row renderer
        jTable1.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) setBackground(row % 2 == 0 ? C_CARD : C_ROW_ALT);
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        });

        // Column header styling
        JTableHeader header = jTable1.getTableHeader();
        header.setBackground(C_PRIMARY);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(0, 34));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setBackground(C_PRIMARY);
                setForeground(Color.WHITE);
                setFont(new Font("Segoe UI", Font.BOLD, 13));
                setHorizontalAlignment(JLabel.LEFT);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
                return this;
            }
        });

        // Column widths
        int[] colWidths = {90, 140, 140, 110, 90};
        for (int i = 0; i < colWidths.length; i++) {
            jTable1.getColumnModel().getColumn(i).setPreferredWidth(colWidths[i]);
        }

        // Row sorter for real-time filter
        sorter = new TableRowSorter<>(tableModel);
        jTable1.setRowSorter(sorter);

        jScrollPane1 = new JScrollPane(jTable1);
        jScrollPane1.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(195, 210, 230), 1),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));
        jScrollPane1.getViewport().setBackground(C_CARD);

        panel.add(searchRow,   BorderLayout.NORTH);
        panel.add(jScrollPane1, BorderLayout.CENTER);
        return panel;
    }

    /** White card on the right: labels + fields + buttons */
    private JPanel buildFormCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(C_CARD);
        card.setPreferredSize(new Dimension(255, 0));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(195, 210, 230), 1),
            BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));

        // Card title
        JLabel cardTitle = new JLabel("Student Details");
        cardTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        cardTitle.setForeground(C_PRIMARY);
        cardTitle.setAlignmentX(LEFT_ALIGNMENT);

        // Thin divider
        JSeparator div = new JSeparator();
        div.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        div.setForeground(new Color(215, 225, 240));
        div.setAlignmentX(LEFT_ALIGNMENT);

        txtstudentid = styledTextField(0, 30);
        txtfirstname = styledTextField(0, 30);
        txtlastname  = styledTextField(0, 30);
        txtcourse    = styledTextField(0, 30);
        txtyearlevel = styledTextField(0, 30);

        btnSave     = styledButton("Save",         C_BTN_SAVE,   Color.WHITE, 0, 34);
        btnUpdate   = styledButton("Update",       C_BTN_UPDATE, Color.WHITE, 0, 34);
        btnDelete   = styledButton("Delete",       C_BTN_DELETE, Color.WHITE, 0, 34);
        btnClear    = styledButton("Clear",        C_BTN_CLEAR,  Color.WHITE, 0, 34);
        btnDownload = styledButton("Download CSV", C_BTN_DL,     Color.WHITE, 0, 34);

        // Make buttons fill full width
        for (JButton b : new JButton[]{btnSave, btnUpdate, btnDelete, btnClear, btnDownload}) {
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            b.setAlignmentX(LEFT_ALIGNMENT);
        }

        JPanel btnGroup = new JPanel();
        btnGroup.setLayout(new BoxLayout(btnGroup, BoxLayout.Y_AXIS));
        btnGroup.setBackground(C_CARD);
        btnGroup.setAlignmentX(LEFT_ALIGNMENT);
        btnGroup.add(btnSave);
        btnGroup.add(Box.createVerticalStrut(7));
        btnGroup.add(btnUpdate);
        btnGroup.add(Box.createVerticalStrut(7));
        btnGroup.add(btnDelete);
        btnGroup.add(Box.createVerticalStrut(7));
        btnGroup.add(btnClear);
        btnGroup.add(Box.createVerticalStrut(7));
        btnGroup.add(btnDownload);

        card.add(cardTitle);
        card.add(Box.createVerticalStrut(6));
        card.add(div);
        card.add(Box.createVerticalStrut(12));
        card.add(formRow("Student ID",  txtstudentid));
        card.add(Box.createVerticalStrut(8));
        card.add(formRow("First Name",  txtfirstname));
        card.add(Box.createVerticalStrut(8));
        card.add(formRow("Last Name",   txtlastname));
        card.add(Box.createVerticalStrut(8));
        card.add(formRow("Course",      txtcourse));
        card.add(Box.createVerticalStrut(8));
        card.add(formRow("Year Level",  txtyearlevel));
        card.add(Box.createVerticalStrut(18));
        card.add(btnGroup);

        return card;
    }

    /** Dark bottom bar with status message and record counter */
    private JPanel buildStatus() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(C_STATUS_BG);
        bar.setPreferredSize(new Dimension(0, 28));
        bar.setBorder(BorderFactory.createEmptyBorder(4, 14, 4, 14));

        lblStatus      = statusLabel("Ready");
        lblRecordCount = statusLabel("Records: 0");

        bar.add(lblStatus,      BorderLayout.WEST);
        bar.add(lblRecordCount, BorderLayout.EAST);
        return bar;
    }

    // ─── Event Wiring ─────────────────────────────────────────────────────────
    private void wireListeners() {
        btnSearch.addActionListener(e -> performSearch());
        txtSearch.addActionListener(e -> performSearch());

        btnSave.addActionListener(e -> {
            if (validateFields() && validateNumbers()) saveStudent();
        });
        btnUpdate.addActionListener(e -> {
            if (selectedStudentId == -1) {
                warn("Please select a student from the table first!");
                return;
            }
            if (validateFields() && validateNumbers()) updateStudent();
        });
        btnDelete.addActionListener(e -> {
            if (selectedStudentId == -1) {
                warn("Please select a student from the table first!");
                return;
            }
            deleteStudent();
        });
        btnClear.addActionListener(e -> {
            clearFields();
            txtSearch.setText("");
            sorter.setRowFilter(null);
            selectedStudentId = -1;
            setStatus("Fields cleared.");
        });
        btnDownload.addActionListener(e -> downloadCSV());

        // Row click → populate fields
        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = jTable1.getSelectedRow();
                if (row < 0) return;
                int m = jTable1.convertRowIndexToModel(row);
                txtstudentid.setText(tableModel.getValueAt(m, 0).toString());
                txtfirstname.setText(tableModel.getValueAt(m, 1).toString());
                txtlastname .setText(tableModel.getValueAt(m, 2).toString());
                txtcourse   .setText(tableModel.getValueAt(m, 3).toString());
                txtyearlevel.setText(tableModel.getValueAt(m, 4).toString());
                selectedStudentId = Long.parseLong(tableModel.getValueAt(m, 0).toString());
                setStatus("Selected: " + txtfirstname.getText() + " " + txtlastname.getText());
            }
        });
    }

    // ─── CRUD Operations ──────────────────────────────────────────────────────
    private void loadStudents() {
        try {
            Connection conn = DBConnection.getConnection();
            if (conn == null) { warn("Database connection failed!"); return; }

            tableModel.setRowCount(0);
            ResultSet rs = conn.prepareStatement(
                "SELECT * FROM students ORDER BY student_id").executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getLong("student_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("course"),
                    rs.getInt("year_level")
                });
            }
            conn.close();
            updateRecordCount();
            setStatus("All records loaded successfully.");
        } catch (Exception ex) {
            warn("Load error: " + ex.getMessage());
        }
    }

    private void saveStudent() {
        try {
            Connection conn = DBConnection.getConnection();
            if (conn == null) { warn("Database connection failed!"); return; }

            // Duplicate check
            PreparedStatement chk = conn.prepareStatement(
                "SELECT student_id FROM students WHERE student_id = ?");
            chk.setLong(1, Long.parseLong(txtstudentid.getText().trim()));
            if (chk.executeQuery().next()) {
                JOptionPane.showMessageDialog(this,
                    "Student ID already exists! Please use Update instead.",
                    "Duplicate ID", JOptionPane.WARNING_MESSAGE);
                conn.close(); return;
            }

            PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO students (student_id, first_name, last_name, course, year_level)" +
                " VALUES (?, ?, ?, ?, ?)");
            pst.setLong(1,   Long.parseLong(txtstudentid.getText().trim()));
            pst.setString(2, txtfirstname.getText().trim());
            pst.setString(3, txtlastname.getText().trim());
            pst.setString(4, txtcourse.getText().trim().toUpperCase());
            pst.setInt(5,    Integer.parseInt(txtyearlevel.getText().trim()));
            pst.executeUpdate();
            conn.close();

            JOptionPane.showMessageDialog(this,
                "Student saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadStudents();
            clearFields();
            setStatus("New student record added.");
        } catch (Exception ex) {
            warn("Save error: " + ex.getMessage());
        }
    }

    private void updateStudent() {
        try {
            Connection conn = DBConnection.getConnection();
            if (conn == null) { warn("Database connection failed!"); return; }

            PreparedStatement pst = conn.prepareStatement(
                "UPDATE students SET student_id=?, first_name=?, last_name=?," +
                " course=?, year_level=? WHERE student_id=?");
            pst.setLong(1,   Long.parseLong(txtstudentid.getText().trim()));
            pst.setString(2, txtfirstname.getText().trim());
            pst.setString(3, txtlastname.getText().trim());
            pst.setString(4, txtcourse.getText().trim().toUpperCase());
            pst.setInt(5,    Integer.parseInt(txtyearlevel.getText().trim()));
            pst.setLong(6,   selectedStudentId);
            int rows = pst.executeUpdate();
            conn.close();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this,
                    "Student record updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                setStatus("Student record updated.");
            } else {
                JOptionPane.showMessageDialog(this,
                    "No matching student found to update.", "Not Found", JOptionPane.WARNING_MESSAGE);
            }
            loadStudents();
            clearFields();
            selectedStudentId = -1;
        } catch (Exception ex) {
            warn("Update error: " + ex.getMessage());
        }
    }

    private void deleteStudent() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to permanently delete this student record?",
            "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            Connection conn = DBConnection.getConnection();
            if (conn == null) { warn("Database connection failed!"); return; }

            PreparedStatement pst = conn.prepareStatement(
                "DELETE FROM students WHERE student_id=?");
            pst.setLong(1, selectedStudentId);
            int rows = pst.executeUpdate();
            conn.close();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this,
                    "Student deleted successfully!", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                setStatus("Student record deleted.");
            } else {
                JOptionPane.showMessageDialog(this,
                    "No matching student found.", "Not Found", JOptionPane.WARNING_MESSAGE);
            }
            loadStudents();
            clearFields();
            selectedStudentId = -1;
        } catch (Exception ex) {
            warn("Delete error: " + ex.getMessage());
        }
    }

    private void downloadCSV() {
        try {
            Connection conn = DBConnection.getConnection();
            if (conn == null) { warn("Database connection failed!"); return; }

            ResultSet rs = conn.prepareStatement(
                "SELECT * FROM students ORDER BY student_id").executeQuery();

            String filename = "students.csv";
            try (FileWriter w = new FileWriter(filename)) {
                w.append("student_id,first_name,last_name,course,year_level\n");
                while (rs.next()) {
                    w.append(rs.getLong("student_id") + ",");
                    w.append(escapeCSV(rs.getString("first_name")) + ",");
                    w.append(escapeCSV(rs.getString("last_name")) + ",");
                    w.append(escapeCSV(rs.getString("course")) + ",");
                    w.append(rs.getInt("year_level") + "\n");
                }
            }
            conn.close();

            JOptionPane.showMessageDialog(this,
                "Exported to \"" + filename + "\" successfully!",
                "Download Complete", JOptionPane.INFORMATION_MESSAGE);
            setStatus("CSV file downloaded: " + filename);
        } catch (Exception ex) {
            warn("Download error: " + ex.getMessage());
        }
    }

    // ─── Search ───────────────────────────────────────────────────────────────
    private void performSearch() {
        String kw = txtSearch.getText().trim();
        if (kw.isEmpty()) {
            sorter.setRowFilter(null);
            setStatus("Showing all " + tableModel.getRowCount() + " records.");
            updateRecordCount();
            return;
        }
        try {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + kw));
        } catch (java.util.regex.PatternSyntaxException ex) {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" +
                java.util.regex.Pattern.quote(kw)));
        }
        int visible = jTable1.getRowCount();
        if (visible == 0) {
            setStatus("No results found for: \"" + kw + "\"");
            JOptionPane.showMessageDialog(this,
                "No students match the search: \"" + kw + "\"",
                "No Results", JOptionPane.INFORMATION_MESSAGE);
        } else {
            setStatus("Showing " + visible + " result(s) for: \"" + kw + "\"");
        }
        lblRecordCount.setText("Showing: " + visible + " / " + tableModel.getRowCount());
    }

    // ─── Validation ───────────────────────────────────────────────────────────
    private boolean validateFields() {
        if (txtstudentid.getText().trim().isEmpty() ||
            txtfirstname.getText().trim().isEmpty()  ||
            txtlastname .getText().trim().isEmpty()  ||
            txtcourse   .getText().trim().isEmpty()  ||
            txtyearlevel.getText().trim().isEmpty()) {
            warn("Please fill in ALL fields before proceeding.");
            return false;
        }
        return true;
    }

    private boolean validateNumbers() {
        try {
            long id = Long.parseLong(txtstudentid.getText().trim());
            if (id <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            warn("Student ID must be a positive whole number.");
            return false;
        }
        try {
            int yr = Integer.parseInt(txtyearlevel.getText().trim());
            if (yr < 1 || yr > 5) {
                warn("Year Level must be a number between 1 and 5.");
                return false;
            }
        } catch (NumberFormatException e) {
            warn("Year Level must be a number between 1 and 5.");
            return false;
        }
        return true;
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────
    private void clearFields() {
        txtstudentid.setText(""); txtfirstname.setText("");
        txtlastname .setText(""); txtcourse.setText("");
        txtyearlevel.setText("");
        txtstudentid.requestFocus();
    }

    private void setStatus(String msg) {
        lblStatus.setText("  " + msg);
    }

    private void updateRecordCount() {
        lblRecordCount.setText("Records: " + tableModel.getRowCount() + "  ");
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Notice", JOptionPane.WARNING_MESSAGE);
    }

    private String escapeCSV(String val) {
        if (val == null) return "";
        if (val.contains(",") || val.contains("\"") || val.contains("\n"))
            return "\"" + val.replace("\"", "\"\"") + "\"";
        return val;
    }

    /** Label + field stacked vertically, left-aligned */
    private JPanel formRow(String labelText, JTextField field) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setBackground(C_CARD);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(80, 80, 100));
        lbl.setAlignmentX(LEFT_ALIGNMENT);

        field.setAlignmentX(LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        row.add(lbl);
        row.add(Box.createVerticalStrut(3));
        row.add(field);
        return row;
    }

    private JTextField styledTextField(int width, int height) {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        if (width > 0) tf.setPreferredSize(new Dimension(width, height));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(190, 205, 225)),
            BorderFactory.createEmptyBorder(3, 7, 3, 7)
        ));
        return tf;
    }

    private JButton styledButton(String text, Color bg, Color fg, int w, int h) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (w > 0) btn.setPreferredSize(new Dimension(w, h));
        // Hover effect
        Color hover = bg.brighter();
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(hover);
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(bg);
            }
        });
        return btn;
    }

    private JLabel statusLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(190, 210, 240));
        return lbl;
    }

    // ─── Entry Point ──────────────────────────────────────────────────────────
    public static void main(String[] args) {
        try {
            // Use FlatLaf if available, otherwise system L&F
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }

        java.awt.EventQueue.invokeLater(() -> new StudentForm().setVisible(true));
    }
}
