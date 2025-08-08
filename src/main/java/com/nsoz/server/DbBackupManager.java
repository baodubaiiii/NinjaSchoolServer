package com.nsoz.server;

import com.nsoz.db.jdbc.DbManager;

import java.io.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.concurrent.*;

public class DbBackupManager {
    private static final String BACKUP_FOLDER = "backup_sql/";
    private static final long BACKUP_INTERVAL = 1; // backup mỗi 1 giờ
    private static final TimeUnit TIME_UNIT = TimeUnit.HOURS;
    private static final long BACKUP_EXPIRATION = 7 * 24 * 60 * 60 * 1000L; // 7 ngày

    public static void startAutoBackup() {
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        scheduler.scheduleAtFixedRate(DbBackupManager::backupDatabase, 0, BACKUP_INTERVAL, TIME_UNIT);
        System.out.println("Auto backup started! Backup sẽ chạy mỗi " + BACKUP_INTERVAL + " giờ");
    }

    public static void backupDatabase() {
        if (DbManager.ds == null) {
            System.err.println("[ERROR] Không có kết nối database!");
            return;
        }

        String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
        String backupFile = BACKUP_FOLDER + "backup_" + timestamp + ".sql";

        try (Connection conn = DbManager.ds.getConnection();
             BufferedWriter fw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(backupFile), "UTF-8"))) {

            String databaseName = conn.getCatalog();

            File backupDir = new File(BACKUP_FOLDER);
            if (!backupDir.exists()) {
                backupDir.mkdirs();
            }

            DatabaseMetaData metaData = conn.getMetaData();
            try (ResultSet tables = metaData.getTables(databaseName, null, "%", new String[]{"TABLE"})) {
                while (tables.next()) {
                    String tableName = tables.getString("TABLE_NAME");
//                    System.out.println("Backup table: " + tableName);
                    backupTable(conn, fw, tableName);
                }
            }

            fw.flush();
            System.out.println("[SUCCESS] Backup thành công: " + backupFile);
            cleanOldBackups();
        } catch (Exception e) {
            System.err.println("[ERROR] Lỗi khi backup database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void backupTable(Connection conn, BufferedWriter fw, String tableName) throws SQLException, IOException {
//        fw.write("-- Backup table `" + tableName + "`\n");
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SHOW CREATE TABLE `" + tableName + "`")) {
            if (rs.next()) {
                fw.write(rs.getString(2) + ";\n\n");
            }
        }

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM `" + tableName + "`")) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            while (rs.next()) {
                StringBuilder insert = new StringBuilder("INSERT INTO `" + tableName + "` VALUES (");
                for (int i = 1; i <= columnCount; i++) {
                    String value = rs.getString(i);
                    if (value == null) {
                        insert.append("NULL");
                    } else {
                        value = escapeSql(value);
                        insert.append("'").append(value).append("'");
                    }
                    if (i < columnCount) {
                        insert.append(", ");
                    }
                }
                insert.append(");\n");
                fw.write(insert.toString());
            }
        }

        fw.write("\n");
    }

    private static String escapeSql(String value) {
        return value.replace("\\", "\\\\")
                    .replace("'", "\\'")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
    }

    private static void cleanOldBackups() {
        File backupDir = new File(BACKUP_FOLDER);
        if (!backupDir.exists()) return;

        File[] backupFiles = backupDir.listFiles((dir, name) -> name.endsWith(".sql"));
        if (backupFiles == null || backupFiles.length <= 5) return;

        Arrays.sort(backupFiles, (f1, f2) -> Long.compare(f2.lastModified(), f1.lastModified())); // mới nhất lên đầu

        for (int i = 5; i < backupFiles.length; i++) {
            if (backupFiles[i].delete()) {
                System.out.println("[INFO] Xóa backup cũ: " + backupFiles[i].getName());
            }
        }
    }
}
