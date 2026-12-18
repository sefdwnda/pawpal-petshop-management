package com.petshop.service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.petshop.dao.TransaksiDAO;
import java.awt.Color;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class LaporanService {

    private final TransaksiDAO transaksiDAO = new TransaksiDAO();

    public List<Object[]> ambilDataLaporan(String tglMulai, String tglAkhir) throws Exception {
        if (tglMulai == null || tglMulai.isBlank() || tglAkhir == null || tglAkhir.isBlank()) {
            throw new Exception("Tanggal mulai dan tanggal akhir wajib diisi (format: YYYY-MM-DD)!");
        }
        LocalDate mulai;
        LocalDate akhir;
        try {
            mulai = LocalDate.parse(tglMulai.trim());
            akhir = LocalDate.parse(tglAkhir.trim());
        } catch (DateTimeParseException e) {
            throw new Exception("Format tanggal salah! Gunakan format YYYY-MM-DD (contoh: 2026-12-04).");
        }
        if (mulai.isAfter(akhir)) {
            throw new Exception("Tanggal mulai tidak boleh lebih besar dari tanggal akhir!");
        }
        return transaksiDAO.getLaporanByTanggal(tglMulai.trim(), tglAkhir.trim());
    }

    public void exportCSV(File fileTujuan, List<Object[]> data) throws Exception {
        if (data == null || data.isEmpty()) {
            throw new Exception("Tidak ada data transaksi pada rentang tanggal tersebut!");
        }
        if (!fileTujuan.getName().toLowerCase().endsWith(".csv")) {
            fileTujuan = new File(fileTujuan.getAbsolutePath() + ".csv");
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileTujuan))) {
            writer.write("ID Transaksi,Tanggal & Waktu,Pelanggan,Metode Bayar,Total Harga");
            writer.newLine();

            long grandTotal = 0;
            for (Object[] row : data) {
                long harga = Long.parseLong(String.valueOf(row[4]));
                grandTotal += harga;
                writer.write(
                    sanitasiCSV(String.valueOf(row[0])) + "," +
                    sanitasiCSV(String.valueOf(row[1])) + "," +
                    sanitasiCSV(String.valueOf(row[2])) + "," +
                    sanitasiCSV(String.valueOf(row[3])) + "," +
                    sanitasiCSV(String.valueOf(harga))
                );
                writer.newLine();
            }

            // Baris rekap total di bagian penutup laporan CSV
            writer.write("\"TOTAL\",\"\",\"\",\"" + data.size() + " transaksi\",\"" + grandTotal + "\"");
            writer.newLine();
        }
    }

    private String sanitasiCSV(String teks) {
        if (teks == null) return "";
        if (teks.startsWith("=") || teks.startsWith("+") || teks.startsWith("-") || teks.startsWith("@")) {
            teks = "'" + teks;
        }
        return "\"" + teks.replace("\"", "\"\"") + "\"";
    }

    public void exportPDF(File fileTujuan, List<Object[]> data, String periode) throws Exception {
        if (data == null || data.isEmpty()) {
            throw new Exception("Tidak ada data transaksi pada rentang tanggal tersebut!");
        }
        if (!fileTujuan.getName().toLowerCase().endsWith(".pdf")) {
            fileTujuan = new File(fileTujuan.getAbsolutePath() + ".pdf");
        }

        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(fileTujuan);
            PdfWriter.getInstance(doc, fos);
            doc.open();

            Font fontJudul = new Font(Font.HELVETICA, 16, Font.BOLD, Color.BLACK);
            Paragraph judul = new Paragraph("LAPORAN TRANSAKSI PENJUALAN PAWPAL PETSHOP", fontJudul);
            judul.setAlignment(Element.ALIGN_CENTER);
            doc.add(judul);

            Font fontSub = new Font(Font.HELVETICA, 11, Font.NORMAL, Color.DARK_GRAY);
            Paragraph subJudul = new Paragraph("Periode Laporan: " + periode + "\n\n", fontSub);
            subJudul.setAlignment(Element.ALIGN_CENTER);
            doc.add(subJudul);

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1.5f, 2.5f, 2.2f, 1.8f, 2f});

            Font fontHeader = new Font(Font.HELVETICA, 10, Font.BOLD, Color.WHITE);
            String[] headers = {"ID Transaksi", "Tanggal & Waktu", "Pelanggan", "Metode", "Total Harga"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, fontHeader));
                cell.setBackgroundColor(new Color(52, 73, 94));
                cell.setPadding(6);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(cell);
            }

            Font fontIsi = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.BLACK);
            long grandTotal = 0;
            for (Object[] row : data) {
                PdfPCell c0 = new PdfPCell(new Phrase(String.valueOf(row[0]), fontIsi));
                PdfPCell c1 = new PdfPCell(new Phrase(String.valueOf(row[1]), fontIsi));
                PdfPCell c2 = new PdfPCell(new Phrase(String.valueOf(row[2]), fontIsi));
                PdfPCell c3 = new PdfPCell(new Phrase(String.valueOf(row[3]), fontIsi));
                for (PdfPCell c : new PdfPCell[]{c0, c1, c2, c3}) {
                    c.setPadding(5);
                    table.addCell(c);
                }

                long harga = Long.parseLong(String.valueOf(row[4]));
                PdfPCell cellHarga = new PdfPCell(new Phrase("Rp " + String.format("%,d", harga), fontIsi));
                cellHarga.setPadding(5);
                cellHarga.setHorizontalAlignment(Element.ALIGN_RIGHT);
                table.addCell(cellHarga);

                grandTotal += harga;
            }
            doc.add(table);

            Font fontTotal = new Font(Font.HELVETICA, 11, Font.BOLD, Color.BLACK);
            Paragraph ringkasan = new Paragraph(
                "\nTotal Jumlah Transaksi : " + data.size() + " transaksi" +
                "\nTotal Pendapatan       : Rp " + String.format("%,d", grandTotal),
                fontTotal
            );
            doc.add(ringkasan);

        } finally {
            if (doc != null && doc.isOpen()) {
                doc.close();
            }
            if (fos != null) {
                fos.close();
            }
        }
    }
}