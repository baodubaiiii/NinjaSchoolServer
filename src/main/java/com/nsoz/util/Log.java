/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.nsoz.util;

import com.nsoz.server.Config;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import org.apache.log4j.Priority;

/**
 * @author Admin
 */
public class Log {
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    private static final Logger LOG = LogManager.getLogger(Log.class);

    // Info Level Logs
    public static void info(String message) {
        System.out.println(message);
    }

    public static void info(Object object) {
        System.out.println(object);
    }

    // Warn Level Logs
    public static void warn(String message) {
        LOG.warn(message);
    }

    public static void warn(Object object) {
        LOG.warn(object);
    }

    // Error Level Logs
    public static void error(String message) {
        LOG.error(message);
    }

    public static void error(Object object) {
        LOG.error(object);
    }

    // Fatal Level Logs
    public static void fatal(String message) {
        LOG.fatal(message);
    }


    // Debug Level Logs
    public static void debug(String message) {
        if (Config.getInstance().isShowLog()) {
            LOG.debug(message);
        }
    }

    public static void debug(Object object) {
        if (Config.getInstance().isShowLog()) {
            LOG.debug(object);
        }
    }

    public static void error(String message, Throwable throwable) {
        LOG.error(message, throwable);
    }

    public static void logException(String message, Class<?> clazz, Throwable throwable) {
        StackTraceElement[] stackTraceElements = throwable.getStackTrace();
     //throwable.printStackTrace();   /// không cho log lỗi ra cmd
        String method = "";
        int lineNumber = 0;
        if (stackTraceElements.length > 1) {
            method = stackTraceElements[1].getMethodName();
            lineNumber = stackTraceElements[1].getLineNumber();
        }else if (stackTraceElements.length == 1) {
            method = stackTraceElements[0].getMethodName();
            lineNumber = stackTraceElements[0].getLineNumber();
        } else {
            method = "Unknown method";
            lineNumber = -1;  // Giá trị mặc định nếu không có thông tin stack trace
        }
        StringBuilder   logMessage = new StringBuilder();

        logMessage.append("\n<----------------------------------------------------------------->\n[ERROR]Có lỗi xảy ra tại :\n")
                .append("Lớp  : ").append(clazz.getName()).append("\n")
                .append("Phương thức : ").append(method).append("\n")
                .append("Dòng   : ").append(lineNumber).append("\n")
                .append("Thông báo: ").append(message).append("\n")
                .append("Ngoại lệ: ").append(throwable.toString()).append("\n")
                .append("<----------------------------------------------------------------->")
                .append("\nChi tiết lỗi: ");
        Log.error(logMessage.toString(), throwable);
    }

    public static void log(Priority priority, Object message) {
        LOG.log(priority, message);
    }
    
    public static void logFile(String filename, String strlog) {
        BufferedWriter writer = null;
        try {
            LocalDate currentDate = LocalDate.now();
            LocalTime currentTime = LocalTime.now();
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
            String formattedDate = currentDate.format(dateFormatter);
            String formattedTime = currentTime.format(timeFormatter);
            String logMessage = "[" + formattedDate + " " + formattedTime + "] " + strlog;
            String datePath = currentDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String directoryPath = "lichsu/giaodich/" + datePath;
            String fileName = directoryPath + "/" + filename + ".txt";

            // Ensure the directory exists
            Path path = Paths.get(directoryPath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }

            // Check file size and rotate if necessary
            Path filePath = Paths.get(fileName);
            if (Files.exists(filePath) && Files.size(filePath) > MAX_FILE_SIZE) {
                int count = 1;
                while (Files.exists(filePath) && Files.size(filePath) > MAX_FILE_SIZE) {
                    fileName = directoryPath + "/" + filename + "_" + count + ".txt";
                    filePath = Paths.get(fileName);
                    count++;
                }
            }

            writer = new BufferedWriter(new FileWriter(fileName, true));
            writer.write(logMessage);
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (writer != null) {
                    writer.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    public static void logFile1(String filename, String strlog) {
        BufferedWriter writer = null;
        try {
            LocalDate currentDate = LocalDate.now();
            LocalTime currentTime = LocalTime.now();
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
            String formattedDate = currentDate.format(dateFormatter);
            String formattedTime = currentTime.format(timeFormatter);
            String logMessage = "[" + formattedDate + " " + formattedTime + "] " + strlog;
            String datePath = currentDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String directoryPath = "lichsu/shinwa/" + datePath;
            String fileName = directoryPath + "/" + filename + ".txt";

            // Ensure the directory exists
            Path path = Paths.get(directoryPath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }

            // Check file size and rotate if necessary
            Path filePath = Paths.get(fileName);
            if (Files.exists(filePath) && Files.size(filePath) > MAX_FILE_SIZE) {
                int count = 1;
                while (Files.exists(filePath) && Files.size(filePath) > MAX_FILE_SIZE) {
                    fileName = directoryPath + "/" + filename + "_" + count + ".txt";
                    filePath = Paths.get(fileName);
                    count++;
                }
            }

            writer = new BufferedWriter(new FileWriter(fileName, true));
            writer.write(logMessage);
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (writer != null) {
                    writer.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    
    public static void LogBug(String filename, String strlog) {
        BufferedWriter writer = null;
        try {
            LocalDate currentDate = LocalDate.now();
            LocalTime currentTime = LocalTime.now();
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
            String formattedDate = currentDate.format(dateFormatter);
            String formattedTime = currentTime.format(timeFormatter);
            String logMessage = "[" + formattedDate + " " + formattedTime + "] " + strlog;
            String datePath = currentDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String directoryPath = "lichsu/bug/" + datePath;
            String fileName = directoryPath + "/" + filename + ".txt";
            // Ensure the directory exists
            Path path = Paths.get(directoryPath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
            // Check file size and rotate if necessary
            Path filePath = Paths.get(fileName);
            if (Files.exists(filePath) && Files.size(filePath) > MAX_FILE_SIZE) {
                int count = 1;
                while (Files.exists(filePath) && Files.size(filePath) > MAX_FILE_SIZE) {
                    fileName = directoryPath + "/" + filename + "_" + count + ".txt";
                    filePath = Paths.get(fileName);
                    count++;
                }
            }
            writer = new BufferedWriter(new FileWriter(fileName, true));
            writer.write(logMessage);
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (writer != null) {
                    writer.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
