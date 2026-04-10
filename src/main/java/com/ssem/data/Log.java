package com.ssem.data;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;

public class Log {

    private static final String LOG_FILE = "ssem-jdbc.log";

    public static void d(String msg) {
//        try (PrintWriter pw = new PrintWriter(new FileWriter(LOG_FILE, true))) {
//            pw.println(LocalDateTime.now() + " " + msg);
//        } catch (IOException ignored) {}
    }

    public static void d(String format, Object... args) {
        d(String.format(format, args));
    }
}
