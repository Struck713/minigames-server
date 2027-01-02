package com.noah.mg.util;

import java.io.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class FileUtil {

    private static final Logger LOGGER = Logger.getLogger("FileUtil");

    public static String read(File file) {

        if (file.isDirectory()) {
            throw new RuntimeException("Cannot read from directory.");
        }

        File parentDirectory = file.getParentFile();
        if (!(parentDirectory == null || parentDirectory.exists())) parentDirectory.mkdirs();

        StringBuilder builder = new StringBuilder();
        try {

            if (!file.exists()) {
                file.createNewFile();
                return "";
            }

            BufferedReader reader = new BufferedReader(new FileReader(file));
            reader.lines().forEach(builder::append);
            reader.close();
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Could not read " + file, e);
        }
        return builder.toString();
    }

    public static boolean write(String data, File file) {

        if (file.isDirectory()) {
            throw new RuntimeException("Cannot write to directory.");
        }

        File parentDirectory = file.getParentFile();
        if (!(parentDirectory == null || parentDirectory.exists())) parentDirectory.mkdirs();

        try {

            if (!file.exists()) {
                file.createNewFile();
            }

            BufferedWriter writer = new BufferedWriter(new FileWriter(file));
            writer.write(data);
            writer.close();
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Could not write " + file, e);
            return false;
        }
        return true;
    }

}
