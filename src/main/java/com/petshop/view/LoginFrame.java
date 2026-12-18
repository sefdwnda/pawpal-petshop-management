package com.petshop.view;

import com.petshop.dao.PetShopDataDAO;
import com.petshop.model.Pengguna;
import com.petshop.service.AuthService;
import com.petshop.util.PasswordUtil;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/** Layar masuk dan pendaftaran akun aplikasi PawPal. */
public class LoginFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel pages = new JPanel(cards);
    private final PetShopDataDAO dataDAO = new PetShopDataDAO();
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        setTitle("PawPal PetShop — Masuk");
        setSize(860, 540);
        setMinimumSize(new Dimension(760, 490));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel shell = new JPanel(new GridLayout(1, 2));
        shell.setBackground(Theme.BG);

        // Panel kiri: branding & gambar proporsional
        JPanel art = new JPanel(new BorderLayout(0, 16));
        art.setBackground(Theme.SIDEBAR);
        art.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER),
                new EmptyBorder(32, 28, 32, 28)
        ));

        JLabel logo = new JLabel("PAWPAL PETSHOP", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        logo.setForeground(Theme.PRIMARY);
        art.add(logo, BorderLayout.NORTH);

        JLabel image = new JLabel();
        ImageIcon banner = ImageUtil.load("/images/petshop_banner.png", 360, 260);
        if (banner != null) {
            image.setIcon(banner);
        }
        image.setHorizontalAlignment(SwingConstants.CENTER);
        image.setBorder(new LineBorder(Theme.BORDER, 1, true));
        art.add(image, BorderLayout.CENTER);

        JLabel tagline = new JLabel(
                "<html><center><b>Rawat sahabat berbulu dengan lebih mudah.</b><br>"
                + "<span style='color:#66766F'>Data rapi • Transaksi cepat • Laporan otomatis</span></center></html>",
                SwingConstants.CENTER
        );
        tagline.setForeground(Theme.DARK);
        tagline.setFont(Theme.BODY);
        art.add(tagline, BorderLayout.SOUTH);

        shell.add(art);
        pages.add(loginPage(), "login");
        pages.add(registerPage(), "register");
        shell.add(pages);
        setContentPane(shell);
    }

    private JPanel formPanel(String heading, String subtitle) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.WHITE);
        p.setBorder(new EmptyBorder(28, 36, 28, 36));

        JPanel f = new JPanel();
        f.setOpaque(false);
        f.setLayout(new BoxLayout(f, BoxLayout.Y_AXIS));

        JLabel h = new JLabel(heading);
        h.setFont(new Font("Segoe UI", Font.BOLD, 22));
        h.setForeground(Theme.DARK);
        h.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("<html><div style='width:290px;color:#66766F'>" + subtitle + "</div></html>");
        sub.setFont(Theme.BODY);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        f.add(h);
        f.add(Box.createVerticalStrut(6));
        f.add(sub);
        f.add(Box.createVerticalStrut(22));
        p.add(f);
        return p;
    }

    private JPanel loginPage() {
        JPanel p = formPanel("Selamat Datang", "Masuk untuk mengelola toko dan layanan hewan peliharaan.");
        JPanel f = (JPanel) p.getComponent(0);

        JTextField user = new JTextField();
        JPasswordField pass = new JPasswordField();
        styleField(user);
        styleField(pass);

        addField(f, "Username", user);
        addField(f, "Password", pass);
        f.add(Box.createVerticalStrut(10));

        JButton login = Theme.primary("Masuk");
        login.setAlignmentX(Component.LEFT_ALIGNMENT);
        login.setMaximumSize(new Dimension(300, 38));
        login.setPreferredSize(new Dimension(300, 38));
        f.add(login);
        f.add(Box.createVerticalStrut(8));

        JButton reg = Theme.button("Daftar Akun Baru");
        reg.setAlignmentX(Component.LEFT_ALIGNMENT);
        reg.setMaximumSize(new Dimension(300, 36));
        reg.setPreferredSize(new Dimension(300, 36));
        f.add(reg);

        login.addActionListener(e -> {
            try {
                Pengguna pengguna = authService.login(
                        user.getText().trim(),
                        new String(pass.getPassword())
                );
                dispose();
                MainFrame main = new MainFrame();
                main.setPenggunaAktif(pengguna);
                main.setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Masuk", JOptionPane.WARNING_MESSAGE);
            }
        });

        // Tekan Enter di kolom password langsung login
        pass.addActionListener(e -> login.doClick());
        reg.addActionListener(e -> cards.show(pages, "register"));
        return p;
    }

    private JPanel registerPage() {
        JPanel p = formPanel("Buat Akun Baru", "Daftarkan akun kasir baru untuk mengakses aplikasi PawPal.");
        JPanel f = (JPanel) p.getComponent(0);

        JTextField name = new JTextField();
        JTextField user = new JTextField();
        JPasswordField pass = new JPasswordField();
        JPasswordField confirm = new JPasswordField();
        for (JTextField x : new JTextField[]{name, user, pass, confirm}) {
            styleField(x);
        }

        addField(f, "Nama Lengkap", name);
        addField(f, "Username", user);
        addField(f, "Password (min. 6 karakter)", pass);
        addField(f, "Konfirmasi Password", confirm);
        f.add(Box.createVerticalStrut(8));

        JButton create = Theme.primary("Daftar Akun");
        create.setAlignmentX(Component.LEFT_ALIGNMENT);
        create.setMaximumSize(new Dimension(300, 38));
        create.setPreferredSize(new Dimension(300, 38));
        f.add(create);
        f.add(Box.createVerticalStrut(8));

        JButton back = Theme.button("Kembali ke Masuk");
        back.setAlignmentX(Component.LEFT_ALIGNMENT);
        back.setMaximumSize(new Dimension(300, 36));
        back.setPreferredSize(new Dimension(300, 36));
        f.add(back);

        create.addActionListener(e -> {
            String n = name.getText().trim();
            String u = user.getText().trim();
            String pw = new String(pass.getPassword());

            if (n.isEmpty() || u.isEmpty() || pw.length() < 6) {
                JOptionPane.showMessageDialog(this, "Nama, username wajib diisi dan password minimal 6 karakter.");
                return;
            }
            if (!pw.equals(new String(confirm.getPassword()))) {
                JOptionPane.showMessageDialog(this, "Konfirmasi password belum sama.");
                return;
            }
            try {
                String hashedPassword = PasswordUtil.hashPassword(pw);
                dataDAO.executeUpdate(
                        "INSERT INTO pengguna(username, password, nama_lengkap, role) VALUES(?, ?, ?, ?)",
                        u, hashedPassword, n, "kasir"
                );
                JOptionPane.showMessageDialog(this, "Akun kasir berhasil dibuat. Silakan masuk.");
                cards.show(pages, "login");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Pendaftaran gagal. Username mungkin sudah digunakan.");
            }
        });

        back.addActionListener(e -> cards.show(pages, "login"));
        return p;
    }

    private void addField(JPanel p, String label, JTextField field) {
        JLabel l = new JLabel(label);
        l.setForeground(Theme.TEXT);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setMaximumSize(new Dimension(300, 36));
        field.setPreferredSize(new Dimension(300, 36));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        p.add(l);
        p.add(Box.createVerticalStrut(4));
        p.add(field);
        p.add(Box.createVerticalStrut(10));
    }

    private void styleField(JTextField f) {
        f.setFont(Theme.BODY);
        f.setForeground(Theme.DARK);
        f.setBackground(Theme.BG);
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Theme.BORDER, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
    }
}