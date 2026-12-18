package com.petshop.service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfWriter;
import com.petshop.util.QrCodeUtil;
import java.io.File;
import java.io.FileOutputStream;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/** Service untuk membuat struk kasir thermal 58mm ber-PDF lengkap dengan QR Code verifikasi. */
public class StrukPdfService {

    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    public void exportStruk58mm(
            File targetFile,
            String nomorTransaksi,
            String tanggal,
            String namaKasir,
            String namaMember,
            String metodeBayar,
            List<String[]> items, // format: [namaItem, qty, hargaTotal]
            long subtotal,
            long diskon,
            long totalAkhir
    ) throws Exception {
        // Ukuran thermal 58mm (~164 pt lebar) dengan tinggi dinamis
        float width = 164f;
        float height = 310f + (items.size() * 18f);
        Rectangle pageSize = new Rectangle(width, height);

        Document doc = new Document(pageSize, 10, 10, 12, 12);
        PdfWriter.getInstance(doc, new FileOutputStream(targetFile));
        doc.open();

        Font fTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
        Font fBold  = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 7.5f);
        Font fNorm  = FontFactory.getFont(FontFactory.HELVETICA, 7.2f);
        Font fSmall = FontFactory.getFont(FontFactory.HELVETICA, 6.2f);

        // Header
        Paragraph header = new Paragraph("PAWPAL PETSHOP", fTitle);
        header.setAlignment(Element.ALIGN_CENTER);
        doc.add(header);

        Paragraph sub = new Paragraph("Jl. PawPal Care No. 6, Purwokerto\nTelp: 0812-3456-7890", fSmall);
        sub.setAlignment(Element.ALIGN_CENTER);
        doc.add(sub);

        doc.add(new Paragraph("----------------------------------------", fSmall));

        // Info transaksi
        doc.add(new Paragraph("No     : " + nomorTransaksi, fNorm));
        doc.add(new Paragraph("Tgl    : " + tanggal, fNorm));
        doc.add(new Paragraph("Kasir  : " + (namaKasir == null ? "-" : namaKasir), fNorm));
        doc.add(new Paragraph("Member : " + (namaMember == null || namaMember.isBlank() ? "Umum" : namaMember), fNorm));
        doc.add(new Paragraph("Bayar  : " + metodeBayar, fNorm));

        doc.add(new Paragraph("----------------------------------------", fSmall));

        // Daftar item
        for (String[] it : items) {
            String nama = it[0];
            String qty = it[1];
            String totalItem = it[2];
            Paragraph line = new Paragraph(nama + "\n  " + qty + "x   " + totalItem, fNorm);
            doc.add(line);
        }

        doc.add(new Paragraph("----------------------------------------", fSmall));

        // Ringkasan harga
        doc.add(new Paragraph("Subtotal : " + formatRp(subtotal), fNorm));
        if (diskon > 0) {
            doc.add(new Paragraph("Diskon   : -" + formatRp(diskon), fNorm));
        }
        Paragraph pTotal = new Paragraph("TOTAL    : " + formatRp(totalAkhir), fBold);
        doc.add(pTotal);

        doc.add(new Paragraph("----------------------------------------", fSmall));

        // QR Code verifikasi transaksi
        String qrContent = "PAWPAL|" + nomorTransaksi + "|" + totalAkhir + "|" + metodeBayar + "|" + tanggal;
        byte[] qrBytes = QrCodeUtil.generatePngBytes(qrContent, 140);
        Image qrImg = Image.getInstance(qrBytes);
        qrImg.scaleToFit(72, 72);
        qrImg.setAlignment(Element.ALIGN_CENTER);
        doc.add(qrImg);

        Paragraph foot = new Paragraph("Scan QR untuk verifikasi struk\nTerima kasih sudah berbelanja!", fSmall);
        foot.setAlignment(Element.ALIGN_CENTER);
        doc.add(foot);

        doc.close();
    }

    private String formatRp(long nominal) {
        return rupiah.format(nominal).replace(",00", "");
    }
}
