package com.petshop.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Service backup database SQLite 1 klik khusus admin. */
public class BackupService {

    public String generateDefaultBackupName() {
        String tgl = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        return "backup_pawpal_" + tgl + ".db";
    }

    public File backupDatabase(File sourceDb, File targetFile) throws IOException {
        if (sourceDb == null || !sourceDb.exists()) {
            throw new IOException("File database sumber tidak ditemukan: " + sourceDb);
        }
        Path src = sourceDb.toPath();
        Path dst = targetFile.toPath();
        Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING);
        return targetFile;
    }
}