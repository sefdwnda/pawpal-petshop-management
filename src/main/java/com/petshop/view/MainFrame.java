package com.petshop.view;

import com.petshop.dao.PetShopDataDAO;
import com.petshop.dao.ProdukDAO;
import com.petshop.model.Produk;
import com.petshop.model.Transaksi;
import com.petshop.service.PetShopService;
import com.petshop.view.ImageUtil;
import com.petshop.model.Discount;
import com.petshop.model.ProfitLossReport;
import com.petshop.service.DiscountService;
import com.petshop.service.ReportService;
import com.petshop.model.StockPurchase;
import com.petshop.service.StockPurchaseService;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.text.NumberFormat;
import java.util.*;
import java.util.List;
import java.util.Locale;
import com.petshop.service.LaporanService;
import com.petshop.service.BackupService;
import com.petshop.service.StrukPdfService;
import com.petshop.model.Pengguna;
import com.petshop.util.QrCodeUtil;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;



public class MainFrame extends JFrame {

    private final DiscountService discountService = new DiscountService();
    private final ReportService reportService = new ReportService();
    private final StockPurchaseService stockPurchaseService = new StockPurchaseService();
    private final PetShopService petShopService = new PetShopService();
    private final ProdukDAO produkDAO = new ProdukDAO();
    private final PetShopDataDAO dataDAO = new PetShopDataDAO();
    private final LaporanService laporanService = new LaporanService();
    private final BackupService backupService = new BackupService();
    private final StrukPdfService strukPdfService = new StrukPdfService();
    private final JLabel lblSesiLogin = new JLabel("Login: -");
    private String currentUserRole = "admin";
    private final Map<String, JButton> navButtons = new HashMap<>();
    private final JPanel content = new JPanel(new BorderLayout());
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private final Map<Integer, Integer> cart = new LinkedHashMap<>();
    private final List<ServiceLine> serviceCart = new ArrayList<>();
    private Integer cashierMemberId = null;
    private String cashierPayment = "Tunai";
    private boolean focusPayment = false;
    private int cashierTab = 0;

    public MainFrame() {
        setTitle("PawPal PetShop Management System");
        setSize(1240, 790);
        setMinimumSize(new Dimension(1050, 680));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        build();
        showHome();
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CREAM);
        JPanel header = new JPanel(new BorderLayout(15, 5));
        header.setBackground(Theme.WHITE);
        header.setBorder(new EmptyBorder(14, 22, 14, 22));
        JLabel brand = new JLabel("🐾  PAWPAL PETSHOP");
        brand.setFont(new Font("SansSerif", Font.BOLD, 23));
        brand.setForeground(Theme.DARK);
        header.add(brand, BorderLayout.WEST);
        JLabel sub = new JLabel("Pet care made happier  •  Member rewards");
        sub.setFont(Theme.BODY);
        sub.setForeground(Theme.MUTED);
        header.add(sub, BorderLayout.EAST);
        lblSesiLogin.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblSesiLogin.setForeground(Theme.GREEN);
        JPanel eastHeader = new JPanel(new GridLayout(2, 1, 0, 2));
        eastHeader.setOpaque(false);
        eastHeader.add(sub);
        eastHeader.add(lblSesiLogin);
        header.remove(sub);
        header.add(eastHeader, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);
        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(new Color(231, 243, 236));
        nav.setBorder(new EmptyBorder(14, 12, 14, 12));
        nav.setPreferredSize(new Dimension(220, 0));
        String[][] items = {
            {"🏡  Dashboard", "home"},
            {"👤  Data Pemilik", "owners"},
            {"🐶  Data Hewan", "pets"},
            {"🛍  Produk & Stok", "products"},
            {"📅  Jadwal Reservasi", "services"},
            {"🧴  Catatan Perawatan", "care"},
            {"🧾  Transaksi / Kasir", "sales"},
            {"💳  Pembayaran", "payments"},
            {"📚  Riwayat Transaksi", "history"},
            {"🏷  Diskon & Promo", "discounts"},
            {"📊  Laba Rugi", "profitloss"},
            {"📄  Laporan (CSV & PDF)", "laporan"},
            {"💚  Member & Poin", "members"},
            {"🎁  Reward", "rewards"},
            {"Backup Database", "backup"}

        };
        for (String[] it : items) {
            JButton b = Theme.navButton(it[0]);
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            b.setMaximumSize(new Dimension(195, 42));
            b.setPreferredSize(new Dimension(195, 42));
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setBackground(Theme.WHITE);
            b.setOpaque(true);
            nav.add(b);
            navButtons.put(it[1], b);
            nav.add(Box.createVerticalStrut(7));
            b.addActionListener(e -> {
                switch (it[1]) {
                    case "laporan" ->
                        showLaporanExport();
                    case "home" ->
                        showHome();
                    case "owners" ->
                        showOwners();
                    case "pets" ->
                        showPets();
                    case "products" ->
                        showProducts();
                    case "sales" ->
                        showSales();
                    case "services" ->
                        showServices();
                    case "care" ->
                        showCare();
                    case "members" ->
                        showMembers();
                    case "history" ->
                        showHistory();
                    case "discounts" ->
                        showDiscounts();
                    case "profitloss" ->
                        showProfitLoss();
                    case "payments" ->
                        showPayments();
                    case "rewards" ->
                        showRewards();
                    case "backup" ->
                        doBackupDatabase();
                }
            });
        }

        nav.add(Box.createVerticalGlue());
        JLabel foot = new JLabel("PawPal v1.0");
        foot.setFont(Theme.SMALL);
        foot.setForeground(Theme.MUTED);
        foot.setBorder(new EmptyBorder(10, 12, 5, 8));
        nav.add(foot);
        root.add(nav, BorderLayout.WEST);
        content.setBackground(Theme.CREAM);
        content.setBorder(new EmptyBorder(18, 20, 18, 20));
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);
    }

    public void setPenggunaAktif(Pengguna user) {
        if (user != null) {
            this.currentUserRole = user.getRole();
            String waktu = java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
            lblSesiLogin.setText("Login: " + user.getNamaLengkap() + " (" + user.getRole().toUpperCase() + ") | " + waktu);
            setTitle("PawPal PetShop Management System — " + user.getNamaLengkap() + " [" + user.getRole().toUpperCase() + "]");
            applyRoleAccess();
        }
    }

    private void applyRoleAccess() {
        boolean isAdmin = "admin".equalsIgnoreCase(currentUserRole);
        String[] menuKhususAdmin = {"discounts", "profitloss", "laporan", "backup"};
        for (String key : menuKhususAdmin) {
            JButton btn = navButtons.get(key);
            if (btn != null) {
                btn.setEnabled(isAdmin);
            }
        }
    }

    private void show(JComponent c) {
        content.removeAll();
        content.add(c, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private JLabel title(String s, String hint) {
        return new JLabel("<html><div style='font-size:24pt;font-weight:bold;color:#22493e'>" + s + "</div><div style='font-size:11pt;color:#6c7e75'>" + hint + "</div></html>");
    }

    private JPanel page(String t, String hint) {
        JPanel p = new JPanel(new BorderLayout(0, 18));
        p.setOpaque(false);
        p.add(title(t, hint), BorderLayout.NORTH);
        return p;
    }

    private JPanel stat(String emoji, String label, String value, Color color) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(Theme.WHITE);
        p.setPreferredSize(new Dimension(0, 78));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, color),
                BorderFactory.createCompoundBorder(
                        new LineBorder(Theme.BORDER, 1, false),
                        new EmptyBorder(10, 14, 10, 14)
                )
        ));
        JLabel icon = new JLabel(emoji + "  " + label);
        icon.setFont(Theme.SMALL);
        icon.setForeground(Theme.MUTED);
        JLabel v = new JLabel(value);
        v.setFont(Theme.KPI_NUM);
        v.setForeground(color);
        p.add(icon, BorderLayout.NORTH);
        p.add(v, BorderLayout.CENTER);
        return p;
    }
    private String money(Object o) {
        return rupiah.format(o instanceof Number ? ((Number) o).longValue() : 0).replace(",00", "");
    }

    private void showHome() {
        try {
            var products = dataDAO.rows("SELECT COUNT(*) n FROM products");
            var members = dataDAO.rows("SELECT COUNT(*) n FROM members");
            var sales = dataDAO.rows("SELECT COUNT(*) n FROM sales");
            var revenue = dataDAO.rows("SELECT COALESCE(SUM(subtotal),0) n FROM sales");
            JPanel p = page("Halo, Pet Lover! 🐾", "Kelola toko, bantu hewan tetap bahagia.");
            JPanel body = new JPanel(new BorderLayout(0, 18));
            body.setOpaque(false);
            JLabel banner = new JLabel();
            banner.setIcon(ImageUtil.icon("petshop_banner.png", 900, 230));
            banner.setHorizontalAlignment(SwingConstants.CENTER);
            banner.setBorder(new LineBorder(new Color(221, 235, 225)));
            body.add(banner, BorderLayout.NORTH);
            JPanel stats = new JPanel(new GridLayout(1, 4, 12, 12));
            stats.setOpaque(false);
            stats.add(stat("📦", "Jenis Produk", products.get(0).get("n").toString(), Theme.GREEN));
            stats.add(stat("💚", "Member Aktif", members.get(0).get("n").toString(), Theme.GREEN));
            stats.add(stat("🧾", "Transaksi", sales.get(0).get("n").toString(), Theme.ORANGE));
            stats.add(stat("💰", "Total Penjualan", money(revenue.get(0).get("n")), Theme.GREEN));
            JPanel low = Theme.card();
            low.setLayout(new BorderLayout(10, 8));
            low.add(Theme.heading("⚠  Perlu restock"), BorderLayout.NORTH);
            var rows = dataDAO.rows("SELECT name,stock,min_stock FROM products WHERE stock<=min_stock ORDER BY stock");
            StringBuilder sb = new StringBuilder("<html><div style='line-height:1.6'>");
            for (var r : rows) {
                sb.append("• ").append(r.get("name")).append(" — stok ").append(r.get("stock")).append("<br>");
            }
            if (rows.isEmpty()) {
                sb.append("Semua stok masih aman.");
            }
            sb.append("</div></html>");
            low.add(new JLabel(sb.toString()), BorderLayout.CENTER);
            JPanel bottom = new JPanel(new BorderLayout(0, 12));
            bottom.setOpaque(false);
            bottom.add(stats, BorderLayout.NORTH);
            bottom.add(low, BorderLayout.CENTER);
            body.add(bottom, BorderLayout.CENTER);
            p.add(body, BorderLayout.CENTER);
            show(p);
        } catch (Exception e) {
            error(e);
        }
    }

    private JTable table(String[] cols, Object[][] data) {
        JTable t = new JTable(data, cols);
        t.setRowHeight(30);
        t.setFont(Theme.BODY);
        t.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        t.getTableHeader().setBackground(Theme.MINT);
        t.setSelectionBackground(new Color(207, 236, 219));
        return t;
    }

    private JScrollPane scroll(JTable t) {
        JScrollPane s = new JScrollPane(t);
        s.setBorder(new LineBorder(new Color(220, 233, 226)));
        return s;
    }

    private void showProducts() {
        try {
            JPanel p = page("Produk & Stok 📦", "Kelola katalog produk, cari instan (Live Search), dan catat restock transaksi atomik.");
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
            actions.setOpaque(false);
            JButton add = Theme.primary("+ Produk");
            JButton restock = Theme.primary("+ Restock");
            JButton restockHist = Theme.button("Riwayat Restock");
            JButton edit = Theme.button("Edit");
            JButton del = Theme.button("Hapus");

// Perkecil padding & font tombol agar muat 1 baris rapi
            for (JButton b : new JButton[]{add, restock, restockHist, edit, del}) {
                b.setFont(new Font("SansSerif", Font.BOLD, 12));
                b.setMargin(new Insets(6, 10, 6, 10));
            }
            JTextField txtSearch = new JTextField(16);
            txtSearch.setPreferredSize(new Dimension(160, 32));

            actions.add(add);
            actions.add(restock);
            actions.add(restockHist);
            actions.add(edit);
            actions.add(del);
            DefaultTableModel model = new DefaultTableModel(
                    new String[]{"ID", "Nama Produk", "Kategori", "Harga", "Stok", "Batas Minimum"}, 0
            ) {
                @Override
                public boolean isCellEditable(int r, int c) {
                    return false;
                }
            };
            JTable t = new JTable(model);
            t.setRowHeight(30);
            t.setFont(Theme.BODY);
            t.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
            t.getTableHeader().setBackground(Theme.MINT);
            t.setSelectionBackground(new Color(207, 236, 219));

            Runnable loadSearch = () -> {
                try {
                    model.setRowCount(0);
                    List<Object[]> rows = stockPurchaseService.liveSearchProducts(txtSearch.getText());
                    for (Object[] r : rows) {
                        model.addRow(new Object[]{r[0], r[1], r[2], money(r[3]), r[4], r[5]});
                    }
                } catch (Exception ex) {
                    error(ex);
                }
            };

            txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                public void insertUpdate(javax.swing.event.DocumentEvent e) {
                    loadSearch.run();
                }

                public void removeUpdate(javax.swing.event.DocumentEvent e) {
                    loadSearch.run();
                }

                public void changedUpdate(javax.swing.event.DocumentEvent e) {
                    loadSearch.run();
                }
            });
            loadSearch.run();

            JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            searchBox.setOpaque(false);
            txtSearch.setPreferredSize(new Dimension(200, 34));
            txtSearch.setFont(Theme.BODY);
            txtSearch.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.DARK, 1),
                    new EmptyBorder(4, 8, 4, 8)
            ));
            searchBox.add(new JLabel("Cari:"));
            searchBox.add(txtSearch);

            JPanel topBar = new JPanel(new BorderLayout(10, 0));
            topBar.setOpaque(false);
            topBar.add(actions, BorderLayout.WEST);
            topBar.add(searchBox, BorderLayout.EAST);

            JPanel center = new JPanel(new BorderLayout(0, 12));
            center.setOpaque(false);
            center.add(topBar, BorderLayout.NORTH);
            center.add(scroll(t), BorderLayout.CENTER);
            p.add(center, BorderLayout.CENTER);
            add.addActionListener(e -> productDialog(null));

            // Form Transaksi Restock (Atomik commit & rollback)
            restock.addActionListener(e -> {
                int r = t.getSelectedRow();
                if (r < 0) {
                    msg("Pilih produk di tabel yang akan di-restock terlebih dahulu.");
                    return;
                }
                int pid = (Integer) t.getValueAt(r, 0);
                String pname = t.getValueAt(r, 1).toString();

                JTextField txtSupplier = new JTextField("PT PetSupply Nusantara");
                JTextField txtQty = new JTextField("10");
                JTextField txtCost = new JTextField("20000");

                JPanel f = new JPanel(new GridLayout(0, 2, 8, 8));
                f.add(new JLabel("Produk:"));
                f.add(new JLabel(pname + " (ID: " + pid + ")"));
                f.add(new JLabel("Nama Supplier:"));
                f.add(txtSupplier);
                f.add(new JLabel("Jumlah Masuk (Qty):"));
                f.add(txtQty);
                f.add(new JLabel("Harga Modal Satuan (Rp):"));
                f.add(txtCost);

                if (JOptionPane.showConfirmDialog(this, f, "Catat Restock Produk", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                    try {
                        String sup = txtSupplier.getText().trim();
                        if (sup.isEmpty()) {
                            throw new IllegalArgumentException("Nama supplier wajib diisi.");
                        }
                        int q = Integer.parseInt(txtQty.getText().trim());
                        int cost = Integer.parseInt(txtCost.getText().trim());

                        stockPurchaseService.recordStockPurchase(pid, sup, q, cost);
                        msg("Transaksi restock berhasil disimpan (Commit)!\nStok produk bertambah +" + q + ".");
                        loadSearch.run();
                    } catch (Exception ex) {
                        error(ex);
                    }
                }
            });

            // Menampilkan tabel relasional INNER JOIN, tombol Void/Return, dan Summary Bar (COUNT & SUM)
            restockHist.addActionListener(e -> {
                try {
                    JDialog dlg = new JDialog(this, "Riwayat Restock (INNER JOIN, Void & Statistik)", true);
                    dlg.setSize(760, 440);
                    dlg.setLocationRelativeTo(this);
                    dlg.setLayout(new BorderLayout(10, 10));

                    DefaultTableModel hModel = new DefaultTableModel(
                            new String[]{"ID Restock", "ID Produk", "Produk (Master JOIN)", "Supplier", "Qty Masuk", "Modal/Unit", "Tanggal"}, 0
                    ) {
                        @Override
                        public boolean isCellEditable(int r, int c) {
                            return false;
                        }
                    };
                    JTable ht = new JTable(hModel);
                    ht.setRowHeight(28);
                    ht.getTableHeader().setBackground(Theme.MINT);

                    JLabel lblSummary = new JLabel();
                    lblSummary.setFont(new Font("SansSerif", Font.BOLD, 13));
                    lblSummary.setForeground(Theme.DARK);
                    lblSummary.setBorder(new EmptyBorder(8, 12, 8, 12));

                    JPanel summaryBar = new JPanel(new BorderLayout());
                    summaryBar.setBackground(Theme.MINT);
                    summaryBar.setBorder(new LineBorder(new Color(180, 215, 195)));
                    summaryBar.add(lblSummary, BorderLayout.WEST);

                    Runnable reloadHistory = () -> {
                        try {
                            hModel.setRowCount(0);
                            List<StockPurchase> list = stockPurchaseService.getPurchaseHistory();
                            for (StockPurchase sp : list) {
                                hModel.addRow(new Object[]{
                                    sp.getId(), sp.getProductId(), sp.getProductName(),
                                    sp.getSupplierName(), sp.getQty(), money(sp.getUnitCost()), sp.getPurchaseDate()
                                });
                            }
                            long[] stats = stockPurchaseService.getPurchaseStats();
                            lblSummary.setText("📊 Ringkasan Statistik (SQL COUNT & SUM):   Total Transaksi Restock: "
                                    + stats[0] + " transaksi   |   Total Nilai Pembelian: " + money(stats[1]));
                        } catch (Exception ex) {
                            error(ex);
                        }
                    };

                    JPanel topAct = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
                    JButton btnVoid = Theme.primary("↩ Batalkan / Void Transaksi Terpilih");
                    topAct.add(btnVoid);

                    btnVoid.addActionListener(ev -> {
                        int selRow = ht.getSelectedRow();
                        if (selRow < 0) {
                            msg("Pilih baris riwayat restock yang ingin dibatalkan (Void).");
                            return;
                        }
                        int purchaseId = (Integer) hModel.getValueAt(selRow, 0);
                        int prodId = (Integer) hModel.getValueAt(selRow, 1);
                        String prodLabel = hModel.getValueAt(selRow, 2).toString();
                        int qtyVoid = (Integer) hModel.getValueAt(selRow, 4);

                        int ok = JOptionPane.showConfirmDialog(dlg,
                                "Batalkan (Void) transaksi #" + purchaseId + " untuk " + prodLabel + "?\nStok master akan dikurangi kembali sebanyak " + qtyVoid + " unit.",
                                "Konfirmasi Void / Return", JOptionPane.YES_NO_OPTION);
                        if (ok == JOptionPane.YES_OPTION) {
                            try {
                                stockPurchaseService.voidStockPurchase(purchaseId, prodId, qtyVoid);
                                msg("Transaksi berhasil di-Void (Commit)! Stok master telah dikembalikan.");
                                reloadHistory.run();
                                loadSearch.run(); // Refresh tabel produk utama di belakang
                            } catch (Exception ex) {
                                error(ex);
                            }
                        }
                    });

                    reloadHistory.run();
                    dlg.add(topAct, BorderLayout.NORTH);
                    dlg.add(scroll(ht), BorderLayout.CENTER);
                    dlg.add(summaryBar, BorderLayout.SOUTH);
                    dlg.setVisible(true);
                } catch (Exception ex) {
                    error(ex);
                }
            });

            edit.addActionListener(e -> {
                int r = t.getSelectedRow();
                if (r < 0) {
                    msg("Pilih produk dulu.");
                    return;
                }
                productDialog((Integer) t.getValueAt(r, 0));
            });

            del.addActionListener(e -> {
                int r = t.getSelectedRow();
                if (r < 0) {
                    msg("Pilih produk dulu.");
                    return;
                }
                if (JOptionPane.showConfirmDialog(this, "Hapus produk terpilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == 0) {
                    try {
                        dataDAO.update("DELETE FROM products WHERE id=?", t.getValueAt(r, 0));
                        loadSearch.run();
                    } catch (Exception ex) {
                        error(ex);
                    }
                }
            });

            show(p);
        } catch (Exception e) {
            error(e);
        }
    }

    private JTable productsTable() throws SQLException {
        List<Object[]> a = stockPurchaseService.liveSearchProducts("");
        Object[][] d = new Object[a.size()][6];
        for (int i = 0; i < a.size(); i++) {
            Object[] r = a.get(i);
            d[i] = new Object[]{r[0], r[1], r[2], money(r[3]), r[4], r[5]};
        }
        return table(new String[]{"ID", "Nama Produk", "Kategori", "Harga", "Stok", "Batas Minimum"}, d);
    }

    private void productDialog(Integer id) {
        try {
            Map<String, Object> old = null;
            if (id != null) {
                old = dataDAO.rows("SELECT * FROM products WHERE id=?", id).get(0);
            }
            JTextField name = new JTextField(old == null ? "" : old.get("name").toString()), price = new JTextField(old == null ? "" : old.get("price").toString()), stock = new JTextField(old == null ? "" : old.get("stock").toString()), min = new JTextField(old == null ? "5" : old.get("min_stock").toString());
            JComboBox<String> cat = new JComboBox<>(new String[]{"Makanan", "Mainan", "Perawatan", "Aksesori", "Kebersihan", "Kesehatan"});
            if (old != null) {
                cat.setSelectedItem(old.get("category"));
            }
            JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
            form.add(new JLabel("Nama produk"));
            form.add(name);
            form.add(new JLabel("Kategori"));
            form.add(cat);
            form.add(new JLabel("Harga (Rp)"));
            form.add(price);
            form.add(new JLabel("Stok"));
            form.add(stock);
            form.add(new JLabel("Batas stok minimum"));
            form.add(min);
            if (JOptionPane.showConfirmDialog(this, form, id == null ? "Tambah Produk" : "Edit Produk", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                String n = name.getText().trim();
                int pr = Integer.parseInt(price.getText().trim()), st = Integer.parseInt(stock.getText().trim()), mn = Integer.parseInt(min.getText().trim());
                if (n.isEmpty() || pr < 0 || st < 0 || mn < 0) {
                    throw new IllegalArgumentException();
                }
                if (id == null) {
                    dataDAO.update("INSERT INTO products(name,category,price,stock,min_stock,image) VALUES(?,?,?,?,?,?)", n, cat.getSelectedItem(), pr, st, mn, "care");
                } else {
                    dataDAO.update("UPDATE products SET name=?,category=?,price=?,stock=?,min_stock=? WHERE id=?", n, cat.getSelectedItem(), pr, st, mn, id);
                }
                showProducts();
            } catch (Exception ex) {
                msg("Data tidak valid. Pastikan harga, stok, dan batas stok berupa angka positif.");
            }
        } catch (Exception e) {
            error(e);
        }
    }

    private void showMembers() {
        try {
            JPanel p = page("Member & Poin 💚", "Setiap transaksi member mendapat 1 poin per Rp10.000 belanja.");
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            actions.setOpaque(false);
            JButton add = Theme.primary("+ Daftarkan Member"), edit = Theme.button("Edit Member"), del = Theme.button("Hapus Member");
            actions.add(add);
            actions.add(edit);
            actions.add(del);
            JPanel center = new JPanel(new BorderLayout(0, 12));
            center.setOpaque(false);
            center.add(actions, BorderLayout.NORTH);
            JTable t = membersTable();
            center.add(scroll(t), BorderLayout.CENTER);
            JPanel note = Theme.card();
            note.add(new JLabel("⭐ Poin bisa ditukar manual di toko. Contoh program: 100 poin = voucher Rp10.000."));
            center.add(note, BorderLayout.SOUTH);
            p.add(center, BorderLayout.CENTER);
            add.addActionListener(e -> memberDialog(null));
            edit.addActionListener(e -> {
                int r = t.getSelectedRow();
                if (r < 0) {
                    msg("Pilih member dulu.");
                    return;
                }
                memberDialog((Integer) t.getValueAt(r, 0));
            });
            del.addActionListener(e -> {
                int r = t.getSelectedRow();
                if (r < 0) {
                    msg("Pilih member dulu.");
                    return;
                }
                if (JOptionPane.showConfirmDialog(this, "Hapus member?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == 0) try {
                    dataDAO.update("DELETE FROM members WHERE id=?", t.getValueAt(r, 0));
                    showMembers();
                } catch (Exception ex) {
                    error(ex);
                }
            });
            show(p);
        } catch (Exception e) {
            error(e);
        }
    }

    private JTable membersTable() throws SQLException {
        var a = dataDAO.rows("SELECT id,name,phone,pet_name,points,created_at FROM members ORDER BY id ASC");
        Object[][] d = new Object[a.size()][6];
        for (int i = 0; i < a.size(); i++) {
            var r = a.get(i);
            d[i] = new Object[]{r.get("id"), r.get("name"), r.get("phone"), r.get("pet_name"), r.get("points"), r.get("created_at")};
        }
        return table(new String[]{"ID", "Nama Member", "No. HP", "Nama Hewan", "Poin ⭐", "Terdaftar"}, d);
    }

    private void memberDialog(Integer id) {
        try {
            Map<String, Object> old = null;
            if (id != null) {
                old = dataDAO.rows("SELECT * FROM members WHERE id=?", id).get(0);
            }
            JTextField name = new JTextField(old == null ? "" : old.get("name").toString()), phone = new JTextField(old == null ? "" : Objects.toString(old.get("phone"), "")), pet = new JTextField(old == null ? "" : Objects.toString(old.get("pet_name"), "")), points = new JTextField(old == null ? "0" : old.get("points").toString());
            JPanel f = new JPanel(new GridLayout(0, 2, 8, 8));
            f.add(new JLabel("Nama member"));
            f.add(name);
            f.add(new JLabel("Nomor HP"));
            f.add(phone);
            f.add(new JLabel("Nama hewan"));
            f.add(pet);
            f.add(new JLabel("Poin awal"));
            f.add(points);
            if (JOptionPane.showConfirmDialog(this, f, id == null ? "Daftar Member" : "Edit Member", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                String n = name.getText().trim(), ph = phone.getText().trim(), pt = pet.getText().trim();
                int po = Integer.parseInt(points.getText().trim());
                if (n.isEmpty() || po < 0) {
                    throw new IllegalArgumentException();
                }
                if (id == null) {
                    dataDAO.update("INSERT INTO members(name,phone,pet_name,points) VALUES(?,?,?,?)", n, ph.isEmpty() ? null : ph, pt, po);
                } else {
                    dataDAO.update("UPDATE members SET name=?,phone=?,pet_name=?,points=? WHERE id=?", n, ph.isEmpty() ? null : ph, pt, po, id);
                }
                showMembers();
            } catch (Exception ex) {
                msg("Data tidak valid atau nomor HP sudah terdaftar.");
            }
        } catch (Exception e) {
            error(e);
        }
    }

    private static final String[][] SERVICE_CATALOG = {{"Grooming", "35000"}, {"Mandi & pengeringan", "25000"}, {"Potong kuku", "15000"}, {"Pembersihan telinga", "20000"}, {"Pemeriksaan dasar", "40000"}, {"Perawatan kutu", "30000"}};

    private void showSales() {
        try {
            JPanel p = page("Kasir / Transaksi 🧾", "Pilih produk dan/atau layanan. Diskon aktif diterapkan otomatis saat transaksi disimpan.");
            JPanel body = new JPanel(new GridLayout(1, 2, 14, 14));
            body.setOpaque(false);
            JPanel left = Theme.card();
            left.setLayout(new BorderLayout(8, 8));
            left.add(Theme.heading("Pilih item"), BorderLayout.NORTH);
            JTabbedPane tabs = new JTabbedPane();
            tabs.setFont(new Font("SansSerif", Font.BOLD, 14));
            JPanel prodTab = new JPanel(new BorderLayout(8, 8));
            prodTab.setOpaque(false);
            JTable products = productsTable();
            prodTab.add(scroll(products), BorderLayout.CENTER);
            JPanel pick = new JPanel(new FlowLayout(FlowLayout.LEFT));
            pick.setOpaque(false);
            JSpinner qty = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
            JButton put = Theme.primary("Tambah ke Keranjang");
            pick.add(new JLabel("Jumlah:"));
            pick.add(qty);
            pick.add(put);
            prodTab.add(pick, BorderLayout.SOUTH);
            JPanel svcTab = new JPanel(new BorderLayout(8, 8));
            svcTab.setOpaque(false);
            JPanel bk = new JPanel(new BorderLayout(6, 6));
            bk.setOpaque(false);
            bk.add(new JLabel("Jadwal reservasi yang belum dibayar:"), BorderLayout.NORTH);
            var pending = dataDAO.rows("SELECT id,pet_id,customer_name,pet_name,service_type,service_date,price,status FROM service_bookings WHERE sale_id IS NULL ORDER BY service_date,id");
            pending.removeIf(r -> {
                for (var sl : serviceCart) {
                    if (sl.bookingId() != null && sl.bookingId().equals(((Number) r.get("id")).intValue())) {
                        return true;
                    }
                }
                return false;
            });
            Object[][] pd = new Object[pending.size()][7];
            for (int i = 0; i < pending.size(); i++) {
                var r = pending.get(i);
                pd[i] = new Object[]{r.get("id"), r.get("customer_name"), r.get("pet_name"), r.get("service_type"), r.get("service_date"), money(r.get("price")), r.get("status")};
            }
            JTable bookings = table(new String[]{"ID", "Pemilik", "Hewan", "Layanan", "Jadwal", "Biaya", "Status"}, pd);
            bk.add(scroll(bookings), BorderLayout.CENTER);
            JButton putBk = Theme.primary("Tambah Reservasi ke Keranjang");
            bk.add(putBk, BorderLayout.SOUTH);
            svcTab.add(bk, BorderLayout.CENTER);
            JPanel sf = new JPanel(new GridLayout(0, 2, 6, 6));
            sf.setOpaque(false);
            sf.setBorder(new TitledBorder("Layanan langsung (tanpa reservasi)"));
            JComboBox<String> svcType = new JComboBox<>();
            for (String[] sc : SERVICE_CATALOG) {
                svcType.addItem(sc[0]);
            }
            JTextField svcPrice = new JTextField(SERVICE_CATALOG[0][1]);
            svcType.addActionListener(e -> svcPrice.setText(SERVICE_CATALOG[svcType.getSelectedIndex()][1]));
            sf.add(new JLabel("Jenis layanan"));
            sf.add(svcType);
            sf.add(new JLabel("Biaya (Rp)"));
            sf.add(svcPrice);
            JButton putSvc = Theme.button("Tambah Layanan Langsung");
            JPanel south = new JPanel(new BorderLayout(0, 6));
            south.setOpaque(false);
            south.add(sf, BorderLayout.CENTER);
            south.add(putSvc, BorderLayout.SOUTH);
            svcTab.add(south, BorderLayout.SOUTH);
            tabs.addTab("🛍 Produk", prodTab);
            tabs.addTab("📅 Reservasi & Layanan", svcTab);
            tabs.setSelectedIndex(cashierTab);
            tabs.addChangeListener(e -> cashierTab = tabs.getSelectedIndex());
            left.add(tabs, BorderLayout.CENTER);

            JPanel right = Theme.card();
            right.setLayout(new BorderLayout(8, 8));
            right.add(Theme.heading("Keranjang belanja"), BorderLayout.NORTH);
            DefaultTableModel model = new DefaultTableModel(new String[]{"Jenis", "Item", "Qty", "Subtotal"}, 0) {
                public boolean isCellEditable(int r, int c) {
                    return false;
                }
            };
            JTable ct = new JTable(model);
            ct.setRowHeight(28);
            right.add(scroll(ct), BorderLayout.CENTER);
            JPanel checkout = new JPanel(new GridLayout(0, 1, 6, 6));
            checkout.setOpaque(false);
            JComboBox<String> member = new JComboBox<>();
            member.addItem("Tanpa member");
            for (var m : dataDAO.rows("SELECT id,name,phone FROM members ORDER BY id ASC")) {
                member.addItem(m.get("id") + " | " + m.get("name") + " | " + Objects.toString(m.get("phone"), "-"));
            }
            if (cashierMemberId != null) {
                for (int i = 1; i < member.getItemCount(); i++) {
                    if (member.getItemAt(i).startsWith(cashierMemberId + " | ")) {
                        member.setSelectedIndex(i);
                        break;
                    }
                }
            }
            JComboBox<String> paymentMethod = new JComboBox<>(new String[]{"Tunai", "QRIS", "Transfer Bank", "Kartu Debit"});
            paymentMethod.setSelectedItem(cashierPayment);
            paymentMethod.addActionListener(e -> cashierPayment = (String) paymentMethod.getSelectedItem());
            JLabel total = new JLabel("Total: Rp0");
            total.setFont(Theme.H2);
            total.setForeground(Theme.GREEN);
            JLabel ptsInfo = new JLabel(" ");
            ptsInfo.setForeground(Theme.MUTED);
            JButton remove = Theme.button("Hapus item terpilih"), pay = Theme.primary("Simpan Transaksi");
            JButton newMember = Theme.button("+ Member Baru");
            JPanel memberRow = new JPanel(new BorderLayout(6, 0));
            memberRow.setOpaque(false);
            memberRow.add(member, BorderLayout.CENTER);
            memberRow.add(newMember, BorderLayout.EAST);
            checkout.add(new JLabel("Member (opsional)"));
            checkout.add(memberRow);
            checkout.add(new JLabel("Metode pembayaran"));
            checkout.add(paymentMethod);
            checkout.add(total);
            checkout.add(ptsInfo);
            checkout.add(remove);
            checkout.add(pay);
            right.add(checkout, BorderLayout.SOUTH);
            Runnable refresh = () -> refreshCart(model, total, ptsInfo, member.getSelectedIndex() > 0);
            member.addActionListener(e -> {
                String sel = (String) member.getSelectedItem();
                cashierMemberId = member.getSelectedIndex() <= 0 || sel == null ? null : Integer.parseInt(sel.substring(0, sel.indexOf(" | ")));
                refresh.run();
            });
            put.addActionListener(e -> {
                int r = products.getSelectedRow();
                if (r < 0) {
                    msg("Pilih produk dari tabel.");
                    return;
                }
                int pid = (Integer) products.getValueAt(r, 0), q = (Integer) qty.getValue();
                int existing = cart.getOrDefault(pid, 0);
                if (existing + q > (Integer) products.getValueAt(r, 4)) {
                    msg("Jumlah melebihi stok tersedia.");
                    return;
                }
                cart.put(pid, existing + q);
                refresh.run();
            });
            newMember.addActionListener(e -> {
                String[] pf = ownerPrefill();
                JTextField nm = new JTextField(pf[0]), ph = new JTextField(pf[1]), pt = new JTextField(pf[2]);
                JPanel f = new JPanel(new GridLayout(0, 2, 8, 8));
                f.add(new JLabel("Nama member"));
                f.add(nm);
                f.add(new JLabel("Nomor HP"));
                f.add(ph);
                f.add(new JLabel("Nama hewan"));
                f.add(pt);
                if (JOptionPane.showConfirmDialog(this, f, "Daftarkan Member Baru", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
                    return;
                }
                try {
                    String n = nm.getText().trim(), phone = ph.getText().trim();
                    if (n.isEmpty()) {
                        throw new IllegalArgumentException();
                    }
                    dataDAO.update("INSERT INTO members(name,phone,pet_name,points) VALUES(?,?,?,0)", n, phone.isEmpty() ? null : phone, pt.getText().trim());
                    cashierMemberId = ((Number) dataDAO.rows("SELECT MAX(id) id FROM members").get(0).get("id")).intValue();
                    msg("Member \"" + n + "\" terdaftar dan langsung dipilih.");
                    showSales();
                } catch (Exception ex) {
                    msg("Nama wajib diisi, dan nomor HP tidak boleh sama dengan member lain.");
                }
            });
            putSvc.addActionListener(e -> {
                try {
                    int pr = Integer.parseInt(svcPrice.getText().trim());
                    if (pr < 0) {
                        throw new IllegalArgumentException();
                    }
                    serviceCart.add(new ServiceLine(null, null, (String) svcType.getSelectedItem(), null, null, pr));
                    focusPayment = true;
                    showSales();
                } catch (Exception ex) {
                    msg("Biaya harus berupa angka.");
                }
            });
            Runnable addBooking = () -> {
                int[] rows = bookings.getSelectedRows();
                if (rows.length == 0) {
                    msg("Pilih jadwal reservasi dari tabel.");
                    return;
                }
                for (int r : rows) {
                    var row = pending.get(r);
                    Integer petId = row.get("pet_id") == null ? null : ((Number) row.get("pet_id")).intValue();
                    String owner = row.get("customer_name").toString();
                    serviceCart.add(new ServiceLine(((Number) row.get("id")).intValue(), petId, row.get("service_type").toString(), row.get("pet_name").toString(), owner, ((Number) row.get("price")).intValue()));
                    autoMember(petId, owner);
                }
                focusPayment = true;
                showSales();
            };
            putBk.addActionListener(e -> addBooking.run());
            bookings.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent ev) {
                    if (ev.getClickCount() == 2 && bookings.rowAtPoint(ev.getPoint()) >= 0) {
                        addBooking.run();
                    }
                }
            });
            remove.addActionListener(e -> {
                int r = ct.getSelectedRow();
                if (r < 0) {
                    return;
                }
                int n = cart.size();
                if (r < n) {
                    Integer key = new ArrayList<>(cart.keySet()).get(r);
                    cart.remove(key);
                } else {
                    serviceCart.remove(r - n);
                }
                showSales();
            });
            pay.addActionListener(e -> {
                if (cart.isEmpty() && serviceCart.isEmpty()) {
                    msg("Keranjang masih kosong.");
                    return;
                }
                try {
                    String sel = (String) member.getSelectedItem();
                    Integer mid = sel == null || sel.equals("Tanpa member") ? null : Integer.parseInt(sel.substring(0, sel.indexOf(" | ")));
                    PetShopService.SaleResult res = petShopService.prosesTransaksiKeranjang(mid, new LinkedHashMap<>(cart), new ArrayList<>(serviceCart), cashierPayment);

                    long totalAkhir = res.total();
                    String infoPromo = "";
                    Discount activePromo = discountService.getActiveDiscount(LocalDate.now());
                    if (activePromo != null) {
                        long potongan = discountService.calculateDiscountAmount(res.total(), activePromo.getPercentage());
                        totalAkhir = res.total() - potongan;
                        dataDAO.update("UPDATE sales SET subtotal=?, discount_amount=? WHERE id=?", totalAkhir, potongan, res.id());
                        infoPromo = "\nPromo Aktif: " + activePromo.getName() + " (" + activePromo.getPercentage() + "%)"
                                + "\nPotongan Diskon: -" + money(potongan);
                    }

                    cart.clear();
                    serviceCart.clear();
                    cashierMemberId = null;
                    cashierPayment = "Tunai";
                    msg("Transaksi #" + res.id() + " berhasil!"
                            + "\nSubtotal Awal: " + money(res.total())
                            + infoPromo
                            + "\nTotal Akhir: " + money(totalAkhir)
                            + "\nPembayaran: " + paymentMethod.getSelectedItem()
                            + (mid == null ? "\n(Tanpa member — tidak ada poin)" : "\nPoin diperoleh: +" + res.pointsEarned()));
                    showSales();
                } catch (Exception ex) {
                    error(ex);
                }
            });
            body.add(left);
            body.add(right);
            p.add(body, BorderLayout.CENTER);
            show(p);
            refresh.run();
            if (focusPayment) {
                focusPayment = false;
                SwingUtilities.invokeLater(() -> {
                    paymentMethod.requestFocusInWindow();
                    if (paymentMethod.isShowing()) {
                        paymentMethod.showPopup();
                    }
                });
            }
        } catch (Exception e) {
            error(e);
        }
    }

    private void autoMember(Integer petId, String ownerName) {
        if (cashierMemberId != null) {
            return;
        }
        try {
            var r = dataDAO.rows("SELECT m.id FROM members m WHERE (m.phone IS NOT NULL AND m.phone<>'' AND m.phone IN (SELECT o.phone FROM pets p JOIN owners o ON o.id=p.owner_id WHERE p.id=?)) OR m.name=? ORDER BY m.id LIMIT 1", petId == null ? -1 : petId, ownerName);
            if (!r.isEmpty()) {
                cashierMemberId = ((Number) r.get(0).get("id")).intValue();
            }
        } catch (Exception e) {
            error(e);
        }
    }

    private String[] ownerPrefill() {
        try {
            for (var sl : serviceCart) {
                if (sl.petId() == null) {
                    continue;
                }
                var r = dataDAO.rows("SELECT o.name,o.phone,p.name pet FROM pets p LEFT JOIN owners o ON o.id=p.owner_id WHERE p.id=?", sl.petId());
                if (!r.isEmpty() && r.get(0).get("name") != null) {
                    return new String[]{r.get(0).get("name").toString(), Objects.toString(r.get(0).get("phone"), ""), r.get(0).get("pet").toString()};
                }
            }
        } catch (Exception e) {
            error(e);
        }
        return new String[]{"", "", ""};
    }

    private void refreshCart(DefaultTableModel model, JLabel total, JLabel ptsInfo, boolean isMember) {
        model.setRowCount(0);
        long sum = 0;
        try {
            for (var en : new ArrayList<>(cart.entrySet())) {
                var rs = dataDAO.rows("SELECT name,price FROM products WHERE id=?", en.getKey());
                if (rs.isEmpty()) {
                    cart.remove(en.getKey());
                    continue;
                }
                var r = rs.get(0);
                long line = ((Number) r.get("price")).longValue() * en.getValue();
                model.addRow(new Object[]{"Produk", r.get("name"), en.getValue(), money(line)});
                sum += line;
            }
            for (var sv : serviceCart) {
                model.addRow(new Object[]{"Layanan", (sv.pet() == null || sv.pet().isBlank() ? sv.name() : sv.name() + " — " + sv.pet()), 1, money(sv.price())});
                sum += sv.price();
            }
            Discount activePromo = discountService.getActiveDiscount(LocalDate.now());
            if (activePromo != null && sum > 0) {
                long pot = discountService.calculateDiscountAmount(sum, activePromo.getPercentage());
                total.setText("Total: " + money(sum - pot) + " (Promo " + activePromo.getPercentage() + "%)");
            } else {
                total.setText("Total: " + money(sum));
            }
        } catch (Exception e) {
            error(e);
            total.setText("Total: " + money(sum));
        }
        ptsInfo.setText(isMember ? "⭐ Poin yang akan didapat: +" + (sum / PetShopService.RUPIAH_PER_POINT) : "Pilih member untuk mendapat poin (1 poin / Rp10.000)");
    }

    private void showServices() {
        try {
            JPanel p = page("Jadwal Reservasi 📅", "Buat reservasi untuk hewan yang sudah terdaftar.");
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            actions.setOpaque(false);
            JButton add = Theme.primary("+ Buat Reservasi"), done = Theme.button("Tandai Selesai"), del = Theme.button("Hapus Reservasi"), refresh = Theme.button("Muat Ulang");
            actions.add(add);
            actions.add(done);
            actions.add(del);
            actions.add(refresh);
            var a = dataDAO.rows("SELECT id,customer_name,pet_name,service_type,service_date,price,status,notes FROM service_bookings WHERE sale_id IS NULL ORDER BY service_date ASC,id ASC");
            Object[][] d = new Object[a.size()][8];
            for (int i = 0; i < a.size(); i++) {
                var r = a.get(i);
                d[i] = new Object[]{r.get("id"), r.get("customer_name"), r.get("pet_name"), r.get("service_type"), r.get("service_date"), money(r.get("price")), r.get("status"), r.get("notes")};
            }
            JTable t = table(new String[]{"ID", "Pemilik", "Nama Hewan", "Layanan", "Jadwal", "Biaya", "Status", "Catatan"}, d);
            JPanel center = new JPanel(new BorderLayout(0, 12));
            center.setOpaque(false);
            center.add(actions, BorderLayout.NORTH);
            center.add(scroll(t), BorderLayout.CENTER);
            p.add(center, BorderLayout.CENTER);
            add.addActionListener(e -> serviceDialog());
            refresh.addActionListener(e -> showServices());
            done.addActionListener(e -> {
                int r = t.getSelectedRow();
                if (r < 0) {
                    msg("Pilih reservasi terlebih dahulu.");
                    return;
                }
                try {
                    dataDAO.update("UPDATE service_bookings SET status='Selesai' WHERE id=?", t.getValueAt(r, 0));
                    showServices();
                } catch (Exception ex) {
                    error(ex);
                }
            });
            del.addActionListener(e -> {
                int r = t.getSelectedRow();
                if (r < 0) {
                    msg("Pilih reservasi terlebih dahulu.");
                    return;
                }
                if (JOptionPane.showConfirmDialog(this, "Hapus reservasi terpilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                    return;
                }
                try {
                    if (dataDAO.update("DELETE FROM service_bookings WHERE id=? AND sale_id IS NULL", t.getValueAt(r, 0)) == 0) {
                        msg("Reservasi yang sudah dibayar tidak bisa dihapus.");
                    } else {
                        serviceCart.removeIf(sl -> sl.bookingId() != null && sl.bookingId().equals(t.getValueAt(r, 0)));
                        showServices();
                    }
                } catch (Exception ex) {
                    error(ex);
                }
            });
            show(p);
        } catch (Exception e) {
            error(e);
        }
    }

    private void serviceDialog() {
        try {
            var petRows = dataDAO.rows("SELECT p.id,p.name,COALESCE(o.name,'Tanpa pemilik') owner FROM pets p LEFT JOIN owners o ON o.id=p.owner_id ORDER BY p.name");
            if (petRows.isEmpty()) {
                msg("Belum ada data hewan. Tambahkan dulu di menu Data Hewan.");
                return;
            }
            JComboBox<String> pet = new JComboBox<>();
            for (var r : petRows) {
                pet.addItem(r.get("name") + " — pemilik: " + r.get("owner"));
            }
            JComboBox<String> type = new JComboBox<>();
            for (String[] sc : SERVICE_CATALOG) {
                type.addItem(sc[0]);
            }
            JTextField date = new JTextField(LocalDate.now().toString()), price = new JTextField(SERVICE_CATALOG[0][1]), notes = new JTextField();
            type.addActionListener(e -> price.setText(SERVICE_CATALOG[type.getSelectedIndex()][1]));
            JPanel f = new JPanel(new GridLayout(0, 2, 8, 8));
            f.add(new JLabel("Hewan"));
            f.add(pet);
            f.add(new JLabel("Jenis layanan"));
            f.add(type);
            f.add(new JLabel("Tanggal (YYYY-MM-DD)"));
            f.add(date);
            f.add(new JLabel("Biaya (Rp)"));
            f.add(price);
            f.add(new JLabel("Catatan"));
            f.add(notes);
            if (JOptionPane.showConfirmDialog(this, f, "Buat Reservasi", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                var pr = petRows.get(pet.getSelectedIndex());
                String dt = date.getText().trim();
                int bi = Integer.parseInt(price.getText().trim());
                LocalDate.parse(dt);
                if (bi < 0) {
                    throw new IllegalArgumentException();
                }
                dataDAO.update("INSERT INTO service_bookings(customer_name,pet_id,pet_name,service_type,service_date,price,status,notes) VALUES(?,?,?,?,?,?,'Dijadwalkan',?)", pr.get("owner"), pr.get("id"), pr.get("name"), type.getSelectedItem(), dt, bi, notes.getText().trim());
                showServices();
            } catch (Exception ex) {
                msg("Data belum valid. Tanggal gunakan format YYYY-MM-DD dan biaya berupa angka.");
            }
        } catch (Exception e) {
            error(e);
        }
    }

        private void showCare() {
        try {
            JPanel p = page("Perawatan Pet 🧴", "Catat perawatan hewan dan jadwal perawatan berikutnya agar tidak terlewat.");
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            actions.setOpaque(false);
            JButton add = Theme.primary("+ Catat Perawatan");
            JButton refresh = Theme.button("Muat Ulang");
            JButton copyWa = Theme.button("Salin Pesan WA");
            actions.add(add);
            actions.add(refresh);
            actions.add(copyWa);

            var a = dataDAO.rows("SELECT id,customer_name,pet_name,care_type,care_date,next_date,notes,status FROM care_records ORDER BY id ASC");
            Object[][] d = new Object[a.size()][8];
            for (int i = 0; i < a.size(); i++) {
                var r = a.get(i);
                d[i] = new Object[]{
                    r.get("id"), r.get("customer_name"), r.get("pet_name"), r.get("care_type"),
                    r.get("care_date"), r.get("next_date"), r.get("notes"), r.get("status")
                };
            }
            JTable t = table(new String[]{"ID", "Pelanggan", "Nama Hewan", "Jenis Perawatan", "Tanggal", "Jadwal Berikutnya", "Catatan", "Status"}, d);

            // Ambil jadwal 7 hari ke depan (dari hari ini s/d +7 hari)
            LocalDate today = LocalDate.now();
            LocalDate limit = today.plusDays(7);
            StringBuilder dueList = new StringBuilder();
            String firstWaMessage = "";

            for (var r : a) {
                String rawNext = Objects.toString(r.get("next_date"), "").trim();
                if (rawNext.isEmpty()) continue;
                try {
                    LocalDate nextDt = LocalDate.parse(rawNext.substring(0, Math.min(10, rawNext.length())));
                    if (!nextDt.isBefore(today) && !nextDt.isAfter(limit)) {
                        String customer = Objects.toString(r.get("customer_name"), "Kak");
                        String pet = Objects.toString(r.get("pet_name"), "hewan");
                        String careType = Objects.toString(r.get("care_type"), "perawatan");
                        dueList.append("• ").append(nextDt).append(" — ").append(pet)
                               .append(" (").append(customer).append("): ").append(careType).append("\n");
                        if (firstWaMessage.isEmpty()) {
                            firstWaMessage = "Halo " + customer + ", pengingat dari PawPal PetShop: jadwal "
                                    + careType + " untuk " + pet + " jatuh pada tanggal " + nextDt
                                    + ". Silakan konfirmasi jika ingin menjadwalkan ulang. Terima kasih!";
                        }
                    }
                } catch (Exception ignored) {
                }
            }

            JTextArea reminderBox = new JTextArea(4, 40);
            reminderBox.setEditable(false);
            reminderBox.setLineWrap(true);
            reminderBox.setWrapStyleWord(true);
            reminderBox.setText(dueList.length() == 0
                    ? "Tidak ada jadwal vaksin/grooming dalam 7 hari ke depan."
                    : dueList.toString().trim());

            JPanel reminderPanel = new JPanel(new BorderLayout(6, 6));
            reminderPanel.setBorder(BorderFactory.createTitledBorder("Pengingat Vaksin & Grooming (7 Hari ke Depan)"));
            reminderPanel.add(new JScrollPane(reminderBox), BorderLayout.CENTER);

            JPanel center = new JPanel(new BorderLayout(0, 12));
            center.setOpaque(false);
            center.add(actions, BorderLayout.NORTH);
            center.add(scroll(t), BorderLayout.CENTER);
            center.add(reminderPanel, BorderLayout.SOUTH);

            p.add(center, BorderLayout.CENTER);

            final String defaultWa = firstWaMessage;
            add.addActionListener(e -> careDialog());
            refresh.addActionListener(e -> showCare());
            copyWa.addActionListener(e -> {
                String msgWa = defaultWa;
                int row = t.getSelectedRow();
                if (row >= 0) {
                    String customer = Objects.toString(t.getValueAt(row, 1), "Kak");
                    String pet = Objects.toString(t.getValueAt(row, 2), "hewan");
                    String careType = Objects.toString(t.getValueAt(row, 3), "perawatan");
                    String nextDt = Objects.toString(t.getValueAt(row, 5), "-");
                    msgWa = "Halo " + customer + ", pengingat dari PawPal PetShop: jadwal "
                            + careType + " untuk " + pet + " jatuh pada tanggal " + nextDt
                            + ". Silakan konfirmasi jika ingin menjadwalkan ulang. Terima kasih!";
                }
                if (msgWa.isEmpty()) {
                    msg("Pilih baris perawatan di tabel atau pastikan ada jadwal 7 hari ke depan.");
                    return;
                }
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(msgWa), null);
                msg("Pesan WhatsApp berhasil disalin:\n\n" + msgWa);
            });

            show(p);
        } catch (Exception e) {
            error(e);
        }
    }

    private void careDialog() {
        JTextField customer = new JTextField(), pet = new JTextField(), date = new JTextField(LocalDate.now().toString()), next = new JTextField(), notes = new JTextField();
        JComboBox<String> type = new JComboBox<>(new String[]{"Mandi rutin", "Sikat bulu", "Potong kuku", "Pembersihan telinga", "Pemberian vitamin", "Obat kutu/cacing", "Kontrol kesehatan", "Perawatan gigi"});
        JPanel f = new JPanel(new GridLayout(0, 2, 8, 8));
        f.add(new JLabel("Nama pelanggan"));
        f.add(customer);
        f.add(new JLabel("Nama hewan"));
        f.add(pet);
        f.add(new JLabel("Jenis perawatan"));
        f.add(type);
        f.add(new JLabel("Tanggal perawatan (YYYY-MM-DD)"));
        f.add(date);
        f.add(new JLabel("Jadwal berikutnya (opsional)"));
        f.add(next);
        f.add(new JLabel("Catatan"));
        f.add(notes);
        if (JOptionPane.showConfirmDialog(this, f, "Catat Perawatan", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            String c = customer.getText().trim(), pn = pet.getText().trim(), dt = date.getText().trim(), nd = next.getText().trim();
            LocalDate.parse(dt);
            if (!nd.isEmpty()) {
                LocalDate.parse(nd);
            }
            if (c.isEmpty() || pn.isEmpty()) {
                throw new IllegalArgumentException();
            }
            dataDAO.update("INSERT INTO care_records(customer_name,pet_name,care_type,care_date,next_date,notes,status) VALUES(?,?,?,?,?,?, 'Tercatat')", c, pn, type.getSelectedItem(), dt, nd.isEmpty() ? null : nd, notes.getText().trim());
            showCare();
        } catch (Exception ex) {
            msg("Data belum valid. Tanggal gunakan format YYYY-MM-DD.");
        }
    }

    private void showHistory() {
        try {
            JPanel p = page("Riwayat Transaksi 📚", "Riwayat penjualan (INNER JOIN produk), ringkasan omzet, dan pembatalan transaksi (Void).");

            // 1. Ambil data riwayat via PetShopService -> TransaksiDAO.getAll() (INNER JOIN)
            List<Transaksi> listTrx = petShopService.getRiwayatTransaksi();
            Object[][] d = new Object[listTrx.size()][7];
            for (int i = 0; i < listTrx.size(); i++) {
                Transaksi t = listTrx.get(i);
                d[i] = new Object[]{
                    t.getId(),
                    t.getNamaProduk(),
                    t.getQty(),
                    money(t.getDiscountAmount()),
                    money(t.getTotalBayar()),
                    t.getPaymentMethod(),
                    t.getCreatedAt()
                };
            }

            // 2. Label Ringkasan Agregasi SQL (COUNT & SUM)
            long[] ringkasan = petShopService.getRingkasanOmzet();
            JLabel lblRingkasan = new JLabel("Total Transaksi: " + ringkasan[0] + "   |   Total Omzet: " + money(ringkasan[1]));
            lblRingkasan.setFont(new Font("SansSerif", Font.BOLD, 14));
            lblRingkasan.setForeground(Theme.DARK);
            lblRingkasan.setBorder(new EmptyBorder(0, 0, 10, 0));

            JTable tblHistory = table(new String[]{"ID", "Nama Produk", "Qty", "Diskon", "Total Bayar", "Metode", "Tanggal"}, d);

            JPanel c = Theme.card();
            c.setLayout(new BorderLayout(0, 8));
            c.add(lblRingkasan, BorderLayout.NORTH);
            c.add(scroll(tblHistory), BorderLayout.CENTER);

            // 3. Panel Tombol Bawah (Muat Ulang & Batalkan Transaksi / Void)
            JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            bottomBar.setOpaque(false);

            JButton refresh = Theme.button("Muat Ulang");
            refresh.addActionListener(e -> showHistory());

            JButton btnVoid = Theme.primary("Batalkan Transaksi (Void)");
            btnVoid.setBackground(new Color(192, 57, 43));
            btnVoid.addActionListener(e -> {
                int row = tblHistory.getSelectedRow();
                if (row < 0) {
                    msg("Pilih baris transaksi yang ingin dibatalkan terlebih dahulu.");
                    return;
                }
                int idTransaksi = Integer.parseInt(tblHistory.getValueAt(row, 0).toString());
                String namaProduk = tblHistory.getValueAt(row, 1).toString();
                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "Batalkan transaksi #" + idTransaksi + " (" + namaProduk + ")?\nCatatan transaksi akan dihapus dan stok produk dikembalikan otomatis.",
                        "Konfirmasi Void Transaksi",
                        JOptionPane.YES_NO_OPTION
                );
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        petShopService.batalkanTransaksi(idTransaksi);
                        msg("Transaksi #" + idTransaksi + " berhasil dibatalkan (Void) dan stok telah dikembalikan.");
                        showHistory();
                    } catch (Exception ex) {
                        error(ex);
                    }
                }
            });
                        JButton btnStruk = Theme.button("Cetak Struk QR (PDF)");
            btnStruk.addActionListener(e -> {
                int row = tblHistory.getSelectedRow();
                if (row < 0) {
                    msg("Pilih baris transaksi yang ingin dicetak struknya terlebih dahulu.");
                    return;
                }
                try {
                    String idTrx = String.valueOf(tblHistory.getValueAt(row, 0));
                    String namaItem = String.valueOf(tblHistory.getValueAt(row, 1));
                    String qty = String.valueOf(tblHistory.getValueAt(row, 2));
                    String diskonStr = String.valueOf(tblHistory.getValueAt(row, 3)).replaceAll("[^0-9]", "");
                    String totalStr = String.valueOf(tblHistory.getValueAt(row, 4)).replaceAll("[^0-9]", "");
                    String metode = String.valueOf(tblHistory.getValueAt(row, 5));
                    String tanggal = String.valueOf(tblHistory.getValueAt(row, 6));

                    long totalAkhir = totalStr.isEmpty() ? 0 : Long.parseLong(totalStr);
                    long diskon = diskonStr.isEmpty() ? 0 : Long.parseLong(diskonStr);
                    long subtotal = totalAkhir + diskon;

                    JFileChooser fc = new JFileChooser();
                    fc.setDialogTitle("Simpan Struk Thermal 58mm (PDF)");
                    fc.setSelectedFile(new java.io.File("struk_pawpal_" + idTrx + ".pdf"));
                    if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                        return;
                    }

                   ArrayList<String[]> items = new ArrayList<>();
                    items.add(new String[]{namaItem, qty, money(totalAkhir)});

                    
                    strukPdfService.exportStruk58mm(
                            fc.getSelectedFile(),
                            "TRX-" + idTrx,
                            tanggal,
                            lblSesiLogin.getText(),
                            "-",
                            metode,
                            items,
                            subtotal,
                            diskon,
                            totalAkhir
                    );
                    msg("Struk QR berhasil disimpan ke:\n" + fc.getSelectedFile().getAbsolutePath());
                } catch (Exception ex) {
                    error(ex);
                }
            });


            bottomBar.add(refresh);
            bottomBar.add(btnVoid);
            bottomBar.add(btnStruk);
            c.add(bottomBar, BorderLayout.SOUTH);

            p.add(c, BorderLayout.CENTER);
            show(p);
        } catch (Exception e) {
            error(e);
        }
    }

    private void showDiscounts() {
        try {
            JPanel p = page("Pengaturan Diskon & Promo 🏷", "Atur periode diskon harian, mingguan, bulanan, atau event khusus.");
            JPanel form = new JPanel(new GridLayout(2, 5, 8, 8));
            form.setOpaque(false);
            JTextField txtNama = new JTextField();
            JComboBox<String> cbPeriode = new JComboBox<>(new String[]{
                "HARIAN (1 Hari)", "MINGGUAN (7 Hari)", "BULANAN (30 Hari)", "EVENT (Custom Hari)"
            });
            JTextField txtPersen = new JTextField("10");
            JTextField txtDurasi = new JTextField("7");
            JButton btnSimpan = Theme.primary("+ Simpan Promo");

            form.add(new JLabel("Nama Promo / Event:"));
            form.add(new JLabel("Jenis Periode:"));
            form.add(new JLabel("Diskon (%):"));
            form.add(new JLabel("Durasi (Hari):"));
            form.add(new JLabel(""));

            form.add(txtNama);
            form.add(cbPeriode);
            form.add(txtPersen);
            form.add(txtDurasi);
            form.add(btnSimpan);

            cbPeriode.addActionListener(e -> {
                int idx = cbPeriode.getSelectedIndex();
                if (idx == 0) {
                    txtDurasi.setText("1");
                } else if (idx == 1) {
                    txtDurasi.setText("7");
                } else if (idx == 2) {
                    txtDurasi.setText("30");
                }
            });

            var list = discountService.getAllDiscounts();
            Object[][] data = new Object[list.size()][6];
            for (int i = 0; i < list.size(); i++) {
                Discount d = list.get(i);
                data[i] = new Object[]{
                    d.getId(), d.getName(), d.getPeriodType(),
                    d.getPercentage() + "%", d.getStartDate(), d.getEndDate()
                };
            }
            JTable table = table(new String[]{"ID", "Nama Promo", "Tipe", "Diskon", "Mulai", "Berakhir"}, data);

            btnSimpan.addActionListener(e -> {
                try {
                    String nama = txtNama.getText().trim();
                    if (nama.isEmpty()) {
                        msg("Nama promo tidak boleh kosong!");
                        return;
                    }
                    String tipe = cbPeriode.getSelectedItem().toString().split(" ")[0];
                    double persen = Double.parseDouble(txtPersen.getText().trim());
                    int hari = Integer.parseInt(txtDurasi.getText().trim());

                    discountService.addDiscount(nama, tipe, persen, LocalDate.now(), hari);
                    msg("Promo diskon berhasil disimpan!");
                    showDiscounts();
                } catch (Exception ex) {
                    error(ex);
                }
            });

            JPanel center = new JPanel(new BorderLayout(0, 12));
            center.setOpaque(false);
            center.add(form, BorderLayout.NORTH);
            center.add(scroll(table), BorderLayout.CENTER);
            p.add(center, BorderLayout.CENTER);
            show(p);
        } catch (Exception e) {
            error(e);
        }
    }

    private void showProfitLoss() {
        try {
            JPanel p = page("Laporan Laba Rugi 📊", "Rekapitulasi omzet, modal, dan laba bersih per minggu atau per bulan.");
            JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            topBar.setOpaque(false);
            JComboBox<String> cbFilter = new JComboBox<>(new String[]{"Per Minggu", "Per Bulan"});
            JButton btnTampilkan = Theme.primary("Tampilkan Laporan");
            topBar.add(new JLabel("Periode Laporan:"));
            topBar.add(cbFilter);
            topBar.add(btnTampilkan);

            JPanel tableContainer = new JPanel(new BorderLayout());
            tableContainer.setOpaque(false);

            Runnable loadTable = () -> {
                try {
                    String mode = cbFilter.getSelectedIndex() == 0 ? "MINGGUAN" : "BULANAN";
                    var reports = reportService.getProfitLossReport(mode);
                    Object[][] data = new Object[reports.size()][4];
                    for (int i = 0; i < reports.size(); i++) {
                        ProfitLossReport r = reports.get(i);
                        data[i] = new Object[]{
                            r.getPeriodLabel(),
                            money(r.getTotalRevenue()),
                            money(r.getTotalCost()),
                            money(r.getNetProfit())
                        };
                    }
                    tableContainer.removeAll();
                    tableContainer.add(scroll(table(new String[]{
                        "Periode", "Total Pemasukan (Omzet)", "Total Modal (HPP)", "Laba Bersih"
                    }, data)), BorderLayout.CENTER);
                    tableContainer.revalidate();
                    tableContainer.repaint();
                } catch (Exception ex) {
                    error(ex);
                }
            };

            btnTampilkan.addActionListener(e -> loadTable.run());
            loadTable.run();

            JPanel center = new JPanel(new BorderLayout(0, 12));
            center.setOpaque(false);
            center.add(topBar, BorderLayout.NORTH);
            center.add(tableContainer, BorderLayout.CENTER);
            p.add(center, BorderLayout.CENTER);
            show(p);
        } catch (Exception e) {
            error(e);
        }
    }

    private void showOwners() {
        try {
            JPanel p = page("Data Pemilik 👤", "Simpan informasi kontak pemilik hewan.");
            var a = dataDAO.rows("SELECT id,name,phone,email,address FROM owners ORDER BY id ASC");
            Object[][] d = new Object[a.size()][5];
            for (int i = 0; i < a.size(); i++) {
                var r = a.get(i);
                d[i] = new Object[]{r.get("id"), r.get("name"), r.get("phone"), r.get("email"), r.get("address")};
            }
            JTable t = table(new String[]{"ID", "Nama Pemilik", "Nomor HP", "Email", "Alamat"}, d);
            JPanel c = new JPanel(new BorderLayout(0, 12));
            c.setOpaque(false);
            JPanel act = new JPanel(new FlowLayout(FlowLayout.LEFT));
            act.setOpaque(false);
            JButton add = Theme.primary("+ Tambah Pemilik"), edit = Theme.button("Edit Data"), del = Theme.button("Hapus"), refresh = Theme.button("Muat Ulang");
            for (JButton b : new JButton[]{add, edit, del, refresh}) {
                act.add(b);
            }
            c.add(act, BorderLayout.NORTH);
            c.add(scroll(t), BorderLayout.CENTER);
            p.add(c, BorderLayout.CENTER);
            add.addActionListener(e -> ownerDialog(null));
            edit.addActionListener(e -> {
                int r = t.getSelectedRow();
                if (r < 0) {
                    msg("Pilih data pemilik terlebih dahulu.");
                    return;
                }
                ownerDialog((Integer) t.getValueAt(r, 0));
            });
            del.addActionListener(e -> {
                int r = t.getSelectedRow();
                if (r < 0) {
                    msg("Pilih data yang akan dihapus.");
                    return;
                }
                try {
                    dataDAO.update("DELETE FROM owners WHERE id=?", t.getValueAt(r, 0));
                    showOwners();
                } catch (Exception ex) {
                    error(ex);
                }
            });
            refresh.addActionListener(e -> showOwners());
            show(p);
        } catch (Exception e) {
            error(e);
        }
    }

    private void ownerDialog(Integer id) {
        try {
            Map<String, Object> o = id == null ? null : dataDAO.rows("SELECT * FROM owners WHERE id=?", id).get(0);
            JTextField name = new JTextField(o == null ? "" : Objects.toString(o.get("name"), "")), phone = new JTextField(o == null ? "" : Objects.toString(o.get("phone"), "")), email = new JTextField(o == null ? "" : Objects.toString(o.get("email"), "")), address = new JTextField(o == null ? "" : Objects.toString(o.get("address"), ""));
            JPanel f = new JPanel(new GridLayout(0, 2, 8, 8));
            for (Object[] v : new Object[][]{{"Nama lengkap", name}, {"Nomor HP", phone}, {"Email", email}, {"Alamat", address}}) {
                f.add(new JLabel((String) v[0]));
                f.add((JTextField) v[1]);
            }
            if (JOptionPane.showConfirmDialog(this, f, id == null ? "Tambah Pemilik" : "Edit Pemilik", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
                return;
            }
            if (name.getText().trim().isEmpty()) {
                msg("Nama pemilik wajib diisi.");
                return;
            }
            if (id == null) {
                dataDAO.update("INSERT INTO owners(name,phone,email,address) VALUES(?,?,?,?)", name.getText().trim(), phone.getText().trim(), email.getText().trim(), address.getText().trim());
            } else {
                dataDAO.update("UPDATE owners SET name=?,phone=?,email=?,address=? WHERE id=?", name.getText().trim(), phone.getText().trim(), email.getText().trim(), address.getText().trim(), id);
            }
            showOwners();
        } catch (Exception e) {
            error(e);
        }
    }

    private void showPets() {
    JPanel p = page("Data Hewan", "Kelola identitas hewan dan hubungkan hewan dengan pemilik yang terdaftar.");
    JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    bar.setOpaque(false);
    JButton add = new JButton("+ Tambah Hewan");
    JButton edit = new JButton("Edit Data");
    JButton del = new JButton("Hapus");
    JButton ref = new JButton("Muat Ulang");

    bar.add(add);
    bar.add(edit);
    bar.add(del);
    bar.add(ref);
    p.add(bar, BorderLayout.NORTH);

    String[] cols = {"ID", "Foto", "Nama Hewan", "Jenis", "Ras", "Usia", "Kelamin", "Pemilik", "Catatan"};
    DefaultTableModel m = new DefaultTableModel(cols, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            return columnIndex == 1 ? ImageIcon.class : Object.class;
        }
    };

    JTable t = new JTable(m);
    t.setFillsViewportHeight(true);
    t.setRowHeight(54);
    t.getColumnModel().getColumn(1).setPreferredWidth(68);
    t.getColumnModel().getColumn(1).setMaxWidth(80);

    try {
        for (var r : dataDAO.rows(
                "SELECT p.*, o.name AS owner_name FROM pets p LEFT JOIN owners o ON o.id=p.owner_id ORDER BY p.id ASC")) {
            ImageIcon thumb = loadPetThumbnail(Objects.toString(r.get("photo_path"), ""), 48, 48);
            m.addRow(new Object[]{
                r.get("id"),
                thumb,
                r.get("name"),
                r.get("species"),
                r.get("breed"),
                r.get("age"),
                r.get("gender"),
                Objects.toString(r.get("owner_name"), "-"),
                r.get("notes")
            });
        }
    } catch (Exception e) {
        error(e);
    }

    add.addActionListener(e -> petDialog(null));
    edit.addActionListener(e -> {
        int r = t.getSelectedRow();
        if (r < 0) {
            msg("Pilih data hewan dulu.");
            return;
        }
        petDialog(((Number) m.getValueAt(r, 0)).intValue());
    });
    del.addActionListener(e -> {
        int r = t.getSelectedRow();
        if (r < 0) {
            msg("Pilih data hewan dulu.");
            return;
        }
        int id = ((Number) m.getValueAt(r, 0)).intValue();
        if (JOptionPane.showConfirmDialog(this, "Hapus data hewan #" + id + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                dataDAO.update("DELETE FROM pets WHERE id=?", id);
                showPets();
            } catch (Exception ex) {
                error(ex);
            }
        }
    });
    ref.addActionListener(e -> showPets());

    p.add(scroll(t), BorderLayout.CENTER);
    show(p);
}

private ImageIcon loadPetThumbnail(String photoPath, int w, int h) {
    if (photoPath == null || photoPath.isBlank()) {
        return null;
    }
    java.io.File f = new java.io.File(photoPath.trim());
    if (!f.exists()) {
        f = new java.io.File("pet_photos", photoPath.trim());
    }
    if (!f.exists()) {
        return null;
    }
    Image scaled = new ImageIcon(f.getAbsolutePath()).getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
    return new ImageIcon(scaled);
}

        private void petDialog(Integer id) {
        try {
        try {
                dataDAO.update("ALTER TABLE pets ADD COLUMN photo_path TEXT");
            } catch (Exception ignored) {
            }

            Map<String, Object> o = id == null ? null : dataDAO.rows("SELECT * FROM pets WHERE id=?", id).get(0);
            JTextField name = new JTextField(o == null ? "" : Objects.toString(o.get("name"), ""));
            JTextField breed = new JTextField(o == null ? "" : Objects.toString(o.get("breed"), ""));
            JTextField age = new JTextField(o == null ? "" : Objects.toString(o.get("age"), ""));
            JTextField notes = new JTextField(o == null ? "" : Objects.toString(o.get("notes"), ""));
            JTextField photoPath = new JTextField(o == null ? "" : Objects.toString(o.get("photo_path"), ""));
            photoPath.setEditable(false);

            JComboBox<String> species = new JComboBox<>(new String[]{"Kucing", "Anjing", "Kelinci", "Burung", "Hamster", "Lainnya"});
            JComboBox<String> gender = new JComboBox<>(new String[]{"Betina", "Jantan", "Belum diketahui"});
            JComboBox<String> owner = new JComboBox<>();
            owner.addItem("Tanpa pemilik");
            for (var r : dataDAO.rows("SELECT id,name FROM owners ORDER BY id ASC")) {
                owner.addItem(r.get("id") + " | " + r.get("name"));
            }
            if (o != null) {
                species.setSelectedItem(o.get("species"));
                gender.setSelectedItem(o.get("gender"));
                if (o.get("owner_id") != null) {
                    String prefix = o.get("owner_id") + " | ";
                    for (int i = 1; i < owner.getItemCount(); i++) {
                        if (owner.getItemAt(i).startsWith(prefix)) {
                            owner.setSelectedIndex(i);
                            break;
                        }
                    }
                }
            }

            JLabel preview = new JLabel("Belum ada foto", SwingConstants.CENTER);
            preview.setPreferredSize(new Dimension(110, 110));
            preview.setBorder(new LineBorder(Theme.BORDER));

            Runnable refreshPreview = () -> {
                String p = photoPath.getText().trim();
                if (p.isEmpty()) {
                    preview.setIcon(null);
                    preview.setText("Belum ada foto");
                    return;
                }
                java.io.File f = new java.io.File(p);
                if (!f.exists()) {
                    f = new java.io.File("pet_photos", p);
                }
                if (f.exists()) {
                    Image scaled = new ImageIcon(f.getAbsolutePath()).getImage().getScaledInstance(110, 110, Image.SCALE_SMOOTH);
                    preview.setText(null);
                    preview.setIcon(new ImageIcon(scaled));
                } else {
                    preview.setIcon(null);
                    preview.setText("Foto hilang");
                }
            };
            refreshPreview.run();

            JButton btnChoose = Theme.button("Pilih Foto...");
            btnChoose.addActionListener(e -> {
                JFileChooser fc = new JFileChooser();
                if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
                    return;
                }
                try {
                    java.io.File src = fc.getSelectedFile();
                    java.io.File dir = new java.io.File("pet_photos");
                    if (!dir.exists()) {
                        dir.mkdirs();
                    }
                    String ext = "";
                    int dot = src.getName().lastIndexOf('.');
                    if (dot >= 0) {
                        ext = src.getName().substring(dot);
                    }
                    java.io.File dest = new java.io.File(dir, "pet_" + System.currentTimeMillis() + ext);
                    java.nio.file.Files.copy(src.toPath(), dest.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    photoPath.setText(dest.getPath());
                    refreshPreview.run();
                } catch (Exception ex) {
                    error(ex);
                }
            });

            JPanel form = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            Object[][] rows = {
                {"Nama hewan", name},
                {"Jenis", species},
                {"Ras", breed},
                {"Usia", age},
                {"Jenis kelamin", gender},
                {"Pemilik", owner},
                {"Catatan khusus", notes}
            };
            for (int i = 0; i < rows.length; i++) {
                gbc.gridx = 0;
                gbc.gridy = i;
                gbc.weightx = 0;
                form.add(new JLabel((String) rows[i][0]), gbc);

                gbc.gridx = 1;
                gbc.weightx = 1;
                form.add((Component) rows[i][1], gbc);
            }

            JPanel photoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            photoPanel.add(preview);
            JPanel photoBtns = new JPanel(new BorderLayout(0, 6));
            photoBtns.add(btnChoose, BorderLayout.NORTH);
            photoBtns.add(photoPath, BorderLayout.SOUTH);
            photoPanel.add(photoBtns);

            gbc.gridx = 0;
            gbc.gridy = rows.length;
            gbc.weightx = 0;
            form.add(new JLabel("Foto hewan"), gbc);

            gbc.gridx = 1;
            gbc.weightx = 1;
            form.add(photoPanel, gbc);

            if (JOptionPane.showConfirmDialog(this, form, id == null ? "Tambah Hewan" : "Edit Hewan", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
                return;
            }
            String n = name.getText().trim();
            if (n.isEmpty()) {
                msg("Nama hewan wajib diisi.");
                return;
            }
            String ow = (String) owner.getSelectedItem();
            Object ownerId = ow == null || ow.equals("Tanpa pemilik") ? null : Integer.valueOf(ow.substring(0, ow.indexOf(" | ")));
            String pathVal = photoPath.getText().trim();

            if (id == null) {
                dataDAO.update("INSERT INTO pets(owner_id,name,species,breed,age,gender,notes,photo_path) VALUES(?,?,?,?,?,?,?,?)",
                        ownerId, n, species.getSelectedItem(), breed.getText().trim(), age.getText().trim(), gender.getSelectedItem(), notes.getText().trim(), pathVal);
            } else {
                dataDAO.update("UPDATE pets SET owner_id=?,name=?,species=?,breed=?,age=?,gender=?,notes=?,photo_path=? WHERE id=?",
                        ownerId, n, species.getSelectedItem(), breed.getText().trim(), age.getText().trim(), gender.getSelectedItem(), notes.getText().trim(), pathVal, id);
            }
            showPets();
        } catch (Exception e) {
            error(e);
        }
    }

    private void showPayments() {
        try {
            JPanel p = page("Pembayaran 💳", "Pantau metode dan status pembayaran dari setiap transaksi kasir.");
            var a = dataDAO.rows("SELECT id,subtotal,payment_method,payment_status,created_at FROM sales ORDER BY id ASC");
            Object[][] d = new Object[a.size()][5];
            for (int i = 0; i < a.size(); i++) {
                var r = a.get(i);
                d[i] = new Object[]{r.get("id"), money(r.get("subtotal")), r.get("payment_method"), r.get("payment_status"), r.get("created_at")};
            }
            JTable t = table(new String[]{"ID Transaksi", "Total Tagihan", "Metode", "Status", "Tanggal"}, d);
            JPanel c = Theme.card();
            c.setLayout(new BorderLayout(0, 12));
            c.add(scroll(t), BorderLayout.CENTER);
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton paid = Theme.primary("Tandai Lunas"), refresh = Theme.button("Muat Ulang");
            actions.add(paid);
            actions.add(refresh);
            c.add(actions, BorderLayout.SOUTH);
            p.add(c, BorderLayout.CENTER);
            paid.addActionListener(e -> {
                int r = t.getSelectedRow();
                if (r < 0) {
                    msg("Pilih transaksi terlebih dahulu.");
                    return;
                }
                try {
                    dataDAO.update("UPDATE sales SET payment_status='Lunas' WHERE id=?", t.getValueAt(r, 0));
                    showPayments();
                } catch (Exception ex) {
                    error(ex);
                }
            });
            refresh.addActionListener(e -> showPayments());
            show(p);
        } catch (Exception e) {
            error(e);
        }
    }

    private void showRewards() {
        try {
            JPanel p = page("Reward & Penukaran Poin 🎁", "Tukarkan poin member menjadi hadiah.");
            var a = dataDAO.rows("SELECT id,name,description,points_cost,stock FROM rewards ORDER BY id ASC");
            Object[][] d = new Object[a.size()][5];
            for (int i = 0; i < a.size(); i++) {
                var r = a.get(i);
                d[i] = new Object[]{r.get("id"), r.get("name"), r.get("description"), r.get("points_cost"), r.get("stock")};
            }
            JTable t = table(new String[]{"ID", "Nama Reward", "Deskripsi", "Biaya Poin", "Stok"}, d);
            JPanel c = new JPanel(new BorderLayout(0, 12));
            c.setOpaque(false);
            c.add(scroll(t), BorderLayout.CENTER);
            JPanel act = new JPanel(new FlowLayout(FlowLayout.LEFT));
            act.setOpaque(false);
            JButton redeem = Theme.primary("Tukarkan Reward"), hist = Theme.button("Riwayat Penukaran");
            act.add(redeem);
            act.add(hist);
            c.add(act, BorderLayout.SOUTH);
            p.add(c, BorderLayout.CENTER);
            redeem.addActionListener(e -> {
                int r = t.getSelectedRow();
                if (r < 0) {
                    msg("Pilih reward terlebih dahulu.");
                    return;
                }
                try {
                    var ms = dataDAO.rows("SELECT id,name,points FROM members ORDER BY id ASC");
                    if (ms.isEmpty()) {
                        msg("Daftarkan member terlebih dahulu.");
                        return;
                    }
                    String[] opts = new String[ms.size()];
                    for (int i = 0; i < ms.size(); i++) {
                        opts[i] = ms.get(i).get("id") + " | " + ms.get(i).get("name") + " (" + ms.get(i).get("points") + " poin)";
                    }
                    String pick = (String) JOptionPane.showInputDialog(this, "Pilih member:", "Penukaran Reward", JOptionPane.QUESTION_MESSAGE, null, opts, opts[0]);
                    if (pick == null) {
                        return;
                    }
                    int mid = Integer.parseInt(pick.substring(0, pick.indexOf(" | ")));
                    int cost = (Integer) t.getValueAt(r, 3), stock = (Integer) t.getValueAt(r, 4);
                    int points = ((Number) dataDAO.rows("SELECT points FROM members WHERE id=?", mid).get(0).get("points")).intValue();
                    if (stock <= 0) {
                        msg("Stok reward habis.");
                        return;
                    }
                    if (points < cost) {
                        msg("Poin member tidak cukup. Poin saat ini: " + points);
                        return;
                    }
                    if (JOptionPane.showConfirmDialog(this, "Tukarkan " + cost + " poin untuk " + t.getValueAt(r, 1) + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                        return;
                    }
                    dataDAO.update("UPDATE members SET points=points-? WHERE id=?", cost, mid);
                    dataDAO.update("UPDATE rewards SET stock=stock-1 WHERE id=?", t.getValueAt(r, 0));
                    dataDAO.update("INSERT INTO reward_redemptions(member_id,reward_id,points_spent) VALUES(?,?,?)", mid, t.getValueAt(r, 0), cost);
                    msg("Reward berhasil ditukarkan!");
                    showRewards();
                } catch (Exception ex) {
                    error(ex);
                }
            });
            hist.addActionListener(e -> {
                try {
                    var rr = dataDAO.rows("SELECT rr.id,m.name member,r.name reward,rr.points_spent,rr.redeemed_at FROM reward_redemptions rr JOIN members m ON m.id=rr.member_id JOIN rewards r ON r.id=rr.reward_id ORDER BY rr.id ASC");
                    Object[][] dd = new Object[rr.size()][5];
                    for (int i = 0; i < rr.size(); i++) {
                        var z = rr.get(i);
                        dd[i] = new Object[]{z.get("id"), z.get("member"), z.get("reward"), z.get("points_spent"), z.get("redeemed_at")};
                    }
                    JTable rt = table(new String[]{"ID", "Member", "Reward", "Poin Digunakan", "Tanggal"}, dd);
                    JOptionPane.showMessageDialog(this, scroll(rt), "Riwayat Penukaran", JOptionPane.PLAIN_MESSAGE);
                } catch (Exception ex) {
                    error(ex);
                }
            });
            show(p);
        } catch (Exception e) {
            error(e);
        }
    }

    private void msg(String s) {
        JOptionPane.showMessageDialog(this, s, "PawPal PetShop", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    private void showLaporanExport() {
        JPanel p = page("Laporan Transaksi & Ekspor 📄", "Filter transaksi berdasarkan rentang tanggal (YYYY-MM-DD) lalu ekspor ke CSV atau PDF.");

        JPanel filterBar = Theme.card();
        filterBar.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 6));

        String hariIni = LocalDate.now().toString();
        JTextField txtMulai = new JTextField(hariIni, 10);
        JTextField txtAkhir = new JTextField(hariIni, 10);
        JButton btnFilter = Theme.primary("Filter");
        JButton btnCSV = Theme.button("Export CSV");
        JButton btnPDF = Theme.primary("Export PDF");

        filterBar.add(new JLabel("Dari Tanggal:"));
        filterBar.add(txtMulai);
        filterBar.add(new JLabel("Sampai Tanggal:"));
        filterBar.add(txtAkhir);
        filterBar.add(btnFilter);
        filterBar.add(btnCSV);
        filterBar.add(btnPDF);

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID Transaksi", "Tanggal & Waktu", "Pelanggan", "Metode Bayar", "Total Harga"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        JTable tblLaporan = new JTable(model);
        tblLaporan.setRowHeight(28);
        tblLaporan.setFont(Theme.BODY);
        tblLaporan.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        tblLaporan.getTableHeader().setBackground(Theme.MINT);

        JLabel lblRekap = new JLabel("Total Transaksi: 0  |  Total Pendapatan: Rp0");
        lblRekap.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblRekap.setForeground(Theme.DARK);

        final List<Object[]>[] dataAktif = new List[]{new ArrayList<>()};

        Runnable muatLaporan = () -> {
            try {
                List<Object[]> hasil = laporanService.ambilDataLaporan(txtMulai.getText(), txtAkhir.getText());
                dataAktif[0] = hasil;
                model.setRowCount(0);
                long totalPendapatan = 0;
                for (Object[] row : hasil) {
                    long harga = Long.parseLong(String.valueOf(row[4]));
                    totalPendapatan += harga;
                    model.addRow(new Object[]{row[0], row[1], row[2], row[3], money(harga)});
                }
                lblRekap.setText("Total Transaksi: " + hasil.size() + "  |  Total Pendapatan: " + money(totalPendapatan));
            } catch (Exception ex) {
                error(ex);
            }
        };

        btnFilter.addActionListener(e -> muatLaporan.run());

        btnCSV.addActionListener(e -> {
            try {
                muatLaporan.run();
                if (dataAktif[0].isEmpty()) {
                    msg("Tidak ada data transaksi pada rentang tanggal tersebut.");
                    return;
                }
                JFileChooser fc = new JFileChooser();
                fc.setSelectedFile(new java.io.File("laporan_transaksi_" + txtMulai.getText() + "_sd_" + txtAkhir.getText() + ".csv"));
                if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                    laporanService.exportCSV(fc.getSelectedFile(), dataAktif[0]);
                    msg("Laporan CSV berhasil disimpan!");
                }
            } catch (Exception ex) {
                error(ex);
            }
        });

        btnPDF.addActionListener(e -> {
            try {
                muatLaporan.run();
                if (dataAktif[0].isEmpty()) {
                    msg("Tidak ada data transaksi pada rentang tanggal tersebut.");
                    return;
                }
                JFileChooser fc = new JFileChooser();
                fc.setSelectedFile(new java.io.File("laporan_transaksi_" + txtMulai.getText() + "_sd_" + txtAkhir.getText() + ".pdf"));
                if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                    String periode = txtMulai.getText().trim() + " s/d " + txtAkhir.getText().trim();
                    laporanService.exportPDF(fc.getSelectedFile(), dataAktif[0], periode);
                    msg("Laporan PDF berhasil disimpan!");
                }
            } catch (Exception ex) {
                error(ex);
            }
        });

        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 10));
        card.add(scroll(tblLaporan), BorderLayout.CENTER);
        card.add(lblRekap, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(filterBar, BorderLayout.NORTH);
        center.add(card, BorderLayout.CENTER);

        p.add(center, BorderLayout.CENTER);
        muatLaporan.run();
        show(p);
    }

    public record ServiceLine(Integer bookingId, Integer petId, String name, String pet, String owner, int price) {}

    public void setInfoLogin(String fullName, String username, String waktuLogin) {
        String namaTampil = (fullName != null && !fullName.isBlank()) ? fullName : username;
        setTitle("PawPal PetShop • Login: " + namaTampil + " (" + waktuLogin + ")");
        lblSesiLogin.setText("👤 " + namaTampil + " (" + username + ") • Masuk: " + waktuLogin);
    }

    private void doBackupDatabase() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Backup Database PawPal");
        chooser.setSelectedFile(new java.io.File(backupService.generateDefaultBackupName()));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            java.io.File sourceDb = new java.io.File("main.db");
            if (!sourceDb.exists()) {
                sourceDb = new java.io.File("data/main.db");
            }
            if (!sourceDb.exists()) {
                sourceDb = new java.io.File("petshop.db");
            }
            java.io.File saved = backupService.backupDatabase(sourceDb, chooser.getSelectedFile());
            msg("Backup database berhasil disimpan ke:\n" + saved.getAbsolutePath());
        } catch (Exception ex) {
            error(ex);
        }
    }
}