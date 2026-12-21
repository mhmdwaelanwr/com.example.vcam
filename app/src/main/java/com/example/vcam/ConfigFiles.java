package com.example.vcam;

import java.io.File;
import java.io.IOException;

final class ConfigFiles {
    static boolean hasFlag(File root, String name) {
        return new File(root, name).isFile();
    }
    static boolean setFlag(File root, String name, boolean enabled) {
        try {
            if (!root.isDirectory() && !root.mkdirs() && !root.isDirectory()) return false;
            File flag = new File(root, name);
            if (flag.exists() && !flag.isFile()) return false;
            if (enabled) {
                if (!flag.isFile() && !flag.createNewFile() && !flag.isFile()) return false;
            } else if (flag.isFile() && !flag.delete()) {
                return false;
            }
            return flag.isFile() == enabled;
        } catch (IOException | SecurityException error) {
            return false;
        }
    }
    private ConfigFiles() {}
}
