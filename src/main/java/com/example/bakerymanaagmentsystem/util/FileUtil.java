package com.example.bakerymanaagmentsystem.util;

import java.io.File;

public class FileUtil {

    private static final String APP_FOLDER = "BakeryManagementSystem";


    public static String getApplicationPath(String moduleName, Long id) {
        return System.getProperty("user.home") + File.separator
                + APP_FOLDER + File.separator
                + moduleName + File.separator
                + id + File.separator;
    }

}
