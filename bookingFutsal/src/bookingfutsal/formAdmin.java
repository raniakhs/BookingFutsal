/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package bookingfutsal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JPanel;



/**
 *
 * @author asus
 */
public class formAdmin extends javax.swing.JFrame {
      private boolean isInitializing = true;
        private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(formAdmin.class.getName());
    public formAdmin() {
        initComponents();
        setLocationRelativeTo(null);
        
    daftarlapangan.removeAllItems();
    daftarlapangan.addItem("Pilih Lapangan...");
    daftarlapangan.addItem("Floor");
    daftarlapangan.addItem("Sintetis");
    daftarlapangan.addItem("Interlock");
    daftarlapangan.setSelectedIndex(0);


        loadDataBooking();   // load data tabel
        loadComboBooking();  // load data combobox

        buttonHapus.addActionListener(evt -> hapusData()); // event tombol hapus
        jButton1.addActionListener(evt -> searchData());
        
        daftarlapangan.addActionListener(evt -> {
           if (isInitializing) return;   
        // hanya load jika tanggal sudah dipilih
        if (pilihtanggal.getDate() != null && daftarlapangan.getSelectedIndex() > 0) {
            loadGridBasedOnSelection();
        } else {
            // Kalau mau tetap tampil grid kosong/preset ketika baru pilih lapangan, panggil generateJamGrid()
            generateJamGrid();
        }
    });

    // PropertyChangeListener untuk JDateChooser (ketika admin pilih tanggal)
    pilihtanggal.addPropertyChangeListener("date", evt -> {
        if (isInitializing) return;
        // hanya load jika lapangan sudah dipilih (index > 0 asumsi index 0 = "Daftar Lapangan")
        if (daftarlapangan.getSelectedIndex() > 0 && pilihtanggal.getDate() != null) {
            loadGridBasedOnSelection();
        } else {
            generateJamGrid();
        }
    });

    // Inisialisasi awal grid (kosong / semua jam)
    generateJamGrid();
}
    
    private void loadDataBooking() {
    DefaultTableModel model = new DefaultTableModel();
    model.addColumn("ID");
    model.addColumn("Nama Pemesan");
    model.addColumn("Kontak");
    model.addColumn("Lapangan");
    model.addColumn("Durasi");
    model.addColumn("DP");
    model.addColumn("Sisa");
    model.addColumn("Total");
    model.addColumn("Waktu Booking");

    try {
        Connection conn = koneksi.getConnection();
        String sql = "SELECT * FROM booking";
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery(sql);

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("id"),
                rs.getString("nama_pemesan"),
                rs.getString("kontak"),
                rs.getString("lapangan"),
                rs.getInt("durasi"),
                rs.getInt("dp"),
                rs.getInt("sisa"),
                rs.getInt("total"),
                rs.getString("waktu_booking")
            });
        }

        tabeldata.setModel(model);

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Gagal mengambil data: " + e.getMessage());
    }
}
    
    private void loadComboBooking() {
    try {
        Connection conn = koneksi.getConnection();
        String sql = "SELECT id FROM booking";
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery(sql);

        daftarlapangan.removeAllItems();

        while (rs.next()) {
            daftarlapangan.addItem(rs.getString("id"));
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Gagal load ComboBox: " + e.getMessage());
    }
}

    private void loadGridBasedOnSelection() {
    String lap = daftarlapangan.getSelectedItem().toString();
    java.util.Date tgl = pilihtanggal.getDate();

    if (tgl == null) return; // belum pilih tanggal

    generateJamGrid(); // buat tombolnya dulu

    try {
        // format tanggal
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
        String tanggalFix = sdf.format(tgl);

        Connection conn = koneksi.getConnection();
        String sql = "SELECT jam FROM booking WHERE lapangan=? AND tanggal=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, lap);
        ps.setString(2, tanggalFix);
        ResultSet rs = ps.executeQuery();

        // Loop tombol
        for (java.awt.Component c : panelJam.getComponents()) {
            if (c instanceof JButton) {
                JButton b = (JButton) c;
                b.setBackground(java.awt.Color.GREEN); // default available
            }
        }

        // UBAH jadi merah yang tidak available
        while (rs.next()) {
            String jamBooked = rs.getString("jam");

            for (java.awt.Component c : panelJam.getComponents()) {
                if (c instanceof JButton) {
                    JButton b = (JButton) c;

                    if (b.getText().equals(jamBooked)) {
                        b.setBackground(java.awt.Color.RED);
                        b.setEnabled(false);
                    }
                }
            }
        }

    } catch (Exception e) {
        System.err.println("Error loadGrid: " + e.getMessage());
    }
}

    private void hapusData() {
        if (daftarlapangan.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Tidak ada data untuk dihapus!");
            return;
        }

        String id = daftarlapangan.getSelectedItem().toString();

        try {
            Connection conn = koneksi.getConnection();
            String sql = "DELETE FROM booking WHERE id = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, id);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Data berhasil dihapus!");

            loadDataBooking();
            loadComboBooking();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus data: " + e.getMessage());
        }
    }
    
    private void searchData() {
    String keyword = jTextField1.getText().trim();

    if (keyword.equals("")) {
        JOptionPane.showMessageDialog(this, "Masukkan nama untuk dicari!");
        return;
    }

    DefaultTableModel model = new DefaultTableModel();
    model.addColumn("Nama Pemesan");
    model.addColumn("Kontak");
    model.addColumn("Lapangan");
    model.addColumn("Durasi");
    model.addColumn("DP");
    model.addColumn("Sisa");
    model.addColumn("Total");
    model.addColumn("Waktu Booking");

    try {
        Connection conn = koneksi.getConnection();
        String sql = "SELECT * FROM booking WHERE nama_pemesan LIKE ?";
        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setString(1, "%" + keyword + "%");

        ResultSet rs = pst.executeQuery();

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getString("nama_pemesan"),
                rs.getString("kontak"),
                rs.getString("lapangan"),
                rs.getInt("durasi"),
                rs.getInt("dp"),
                rs.getInt("sisa"),
                rs.getInt("total"),
                rs.getString("waktu_booking")
            });
        }

        tabeldata.setModel(model);

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Gagal mencari data: " + e.getMessage());
    }
}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabeldata = new javax.swing.JTable();
        labelData = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        buttonHapus = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        ComboBox1 = new javax.swing.JComboBox<>();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        pilihtanggal = new com.toedter.calendar.JDateChooser();
        panelJam = new javax.swing.JPanel();
        daftarlapangan = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(0, 51, 255));

        jScrollPane1.setBackground(new java.awt.Color(204, 204, 204));
        jScrollPane1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        tabeldata.setBackground(new java.awt.Color(204, 204, 204));
        tabeldata.setFont(new java.awt.Font("Segoe UI Variable", 1, 12)); // NOI18N
        tabeldata.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Nama Pemesan", "Kontak", "Jenis Lapangan", "Durasi", "DP"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.Integer.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        tabeldata.setGridColor(new java.awt.Color(153, 153, 153));
        jScrollPane1.setViewportView(tabeldata);

        labelData.setFont(new java.awt.Font("Segoe UI Black", 1, 24)); // NOI18N
        labelData.setForeground(new java.awt.Color(255, 255, 255));
        labelData.setText("Data Customer Booking");

        buttonHapus.setBackground(new java.awt.Color(255, 51, 51));
        buttonHapus.setFont(new java.awt.Font("Microsoft PhagsPa", 1, 14)); // NOI18N
        buttonHapus.setForeground(new java.awt.Color(255, 255, 255));
        buttonHapus.setText("Hapus");

        jLabel1.setFont(new java.awt.Font("STZhongsong", 1, 18)); // NOI18N
        jLabel1.setText("Hapus Data");

        ComboBox1.setFont(new java.awt.Font("Segoe UI Emoji", 1, 14)); // NOI18N
        ComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        ComboBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ComboBox1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(ComboBox1, 0, 181, Short.MAX_VALUE)
                            .addComponent(buttonHapus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(22, 22, 22))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(39, 39, 39))))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(ComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(buttonHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(46, 46, 46))
        );

        jLabel2.setFont(new java.awt.Font("STZhongsong", 1, 18)); // NOI18N
        jLabel2.setText("Cari Data");

        jTextField1.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N
        jTextField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField1ActionPerformed(evt);
            }
        });

        jButton1.setBackground(new java.awt.Color(0, 204, 0));
        jButton1.setFont(new java.awt.Font("Microsoft PhagsPa", 1, 14)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Cari");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, 166, Short.MAX_VALUE)
                    .addComponent(jTextField1))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(65, 65, 65))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(18, 18, 18))
        );

        panelJam.setLayout(new java.awt.GridLayout());

        daftarlapangan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Floor", "Sintesis", "Interlock" }));
        daftarlapangan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                daftarlapanganActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(labelData, javax.swing.GroupLayout.PREFERRED_SIZE, 365, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 471, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, 197, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(99, 99, 99)
                        .addComponent(panelJam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 151, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(pilihtanggal, javax.swing.GroupLayout.DEFAULT_SIZE, 157, Short.MAX_VALUE)
                            .addComponent(daftarlapangan, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(66, 66, 66))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(labelData, javax.swing.GroupLayout.DEFAULT_SIZE, 92, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addComponent(panelJam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(daftarlapangan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(70, 70, 70)
                        .addComponent(pilihtanggal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(28, 28, 28))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void generateJamGrid() {
    panelJam.removeAll();
    panelJam.setLayout(new GridLayout(0, 4, 8, 8)); // 4 kolom, jarak 8px

    String[] jamList = {
        "08:00","09:00","10:00","11:00",
        "12:00","13:00","14:00","15:00",
        "16:00","17:00","18:00","19:00",
        "20:00","21:00"
    };

    for (String jam : jamList) {
        JButton btn = new JButton(jam);
        btn.setEnabled(true);
        btn.setBackground(java.awt.Color.LIGHT_GRAY); // default neutral
        btn.setOpaque(true);
        btn.setBorderPainted(true);

        // Optional: action saat admin klik jam (mis. preview booking)
        btn.addActionListener(e -> {
            // lakukan sesuatu: mis. tampilkan popup dengan info jam terpilih
            JOptionPane.showMessageDialog(this, "Jam dipilih: " + jam);
        });

        panelJam.add(btn);
    }

    panelJam.revalidate();
    panelJam.repaint();
}

    private void ComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ComboBox1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ComboBox1ActionPerformed

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void daftarlapanganActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_daftarlapanganActionPerformed
        // TODO add your handling code here:
        loadGridBasedOnSelection();
        String lapangan = daftarlapangan.getSelectedItem().toString();
    generateJamGrid();
    }//GEN-LAST:event_daftarlapanganActionPerformed

    /**
     * @param args the command line arguments
     */
        public static void main(String args[]) {
    try {
        for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
            if ("Nimbus".equals(info.getName())) {
                javax.swing.UIManager.setLookAndFeel(info.getClassName());
                break;
            }
        }
    } catch (Exception ex) {
        logger.log(java.util.logging.Level.SEVERE, null, ex);
    }

    java.awt.EventQueue.invokeLater(() -> {
        new formAdmin().setVisible(true);
    });
}

        //</editor-fold>

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> ComboBox1;
    private javax.swing.JButton buttonHapus;
    private javax.swing.JComboBox<String> daftarlapangan;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JLabel labelData;
    private javax.swing.JPanel panelJam;
    private com.toedter.calendar.JDateChooser pilihtanggal;
    private javax.swing.JTable tabeldata;
    // End of variables declaration//GEN-END:variables
}
