package com.example.vcam;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import java.io.File;
import static org.junit.Assert.*;

public class ConfigFilesTest {
    @Rule public TemporaryFolder folder = new TemporaryFolder();

    @Test public void flagsCanBeEnabledAndDisabledIdempotently() throws Exception {
        File root = new File(folder.getRoot(), "Camera1");
        assertTrue(ConfigFiles.setFlag(root, "disable.jpg", true));
        assertTrue(ConfigFiles.setFlag(root, "disable.jpg", true));
        assertTrue(ConfigFiles.hasFlag(root, "disable.jpg"));
        assertTrue(ConfigFiles.setFlag(root, "disable.jpg", false));
        assertTrue(ConfigFiles.setFlag(root, "disable.jpg", false));
        assertFalse(ConfigFiles.hasFlag(root, "disable.jpg"));
    }
    @Test public void directoryCannotBeReportedAsFlag() throws Exception {
        File root = folder.newFolder("source");
        assertTrue(new File(root, "disable.jpg").mkdir());
        assertFalse(ConfigFiles.hasFlag(root, "disable.jpg"));
        assertFalse(ConfigFiles.setFlag(root, "disable.jpg", true));
    }
    @Test public void unavailableDirectoryReportsFailure() throws Exception {
        File root = folder.newFile("not-a-directory");
        assertFalse(ConfigFiles.setFlag(root, "disable.jpg", true));
    }
}
