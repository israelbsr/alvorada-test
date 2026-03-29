package com.docupload.tests.utils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Paths;

/**
 * FileUtil — utility methods for resolving test resource files and creating
 * synthetic files (e.g. an oversized PDF) at runtime.
 */
public final class FileUtil {

    private static final String TEST_FILES_DIR = "src/test/resources/testfiles/";

    private FileUtil() {}

    /**
     * @param fileName filename relative to the testfiles/ folder
     * @return absolute path string suitable for Selenium's sendKeys
     */
    public static String getTestFilePath(String fileName) {
        return Paths.get(TEST_FILES_DIR, fileName)
                    .toAbsolutePath()
                    .toString();
    }

    /**
     * Creates a file in the system temp directory whose size exceeds the given
     * number of megabytes.  The file starts with a valid PDF magic-byte header
     * so it carries a .pdf extension without being detected as plainly corrupt
     * by simple header checks; its content is otherwise padded with zeros.
     *
     * @param fileName  name of the temp file (include .pdf extension)
     * @param sizeInMB  desired minimum size in megabytes
     * @return absolute path of the created file
     */
    public static String createOversizedPdfFile(String fileName, int sizeInMB) {
        File file = new File(System.getProperty("java.io.tmpdir"), fileName);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            // Minimal PDF header
            fos.write("%PDF-1.4\n".getBytes());
            // Pad with 1 KB blocks until we reach the requested size
            byte[] block = new byte[1024];
            int blocks = sizeInMB * 1024; // 1 KB × 1024 = 1 MB
            for (int i = 0; i < blocks; i++) {
                fos.write(block);
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not create oversized test file: " + e.getMessage(), e);
        }
        return file.getAbsolutePath();
    }

    /**
     * Deletes a file that was previously created in the system temp directory.
     *
     * @param fileName name of the file (not the full path)
     */
    public static void deleteTempFile(String fileName) {
        File file = new File(System.getProperty("java.io.tmpdir"), fileName);
        if (file.exists()) {
            file.delete();
        }
    }
}
