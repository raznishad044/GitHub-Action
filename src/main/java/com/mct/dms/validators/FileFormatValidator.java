package com.mct.dms.validators;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class FileFormatValidator {

    // Define supported file extensions and MIME types
    public static final Map<String, String[]> SUPPORTED_FILE_TYPES = new HashMap<>();

    static {
        SUPPORTED_FILE_TYPES.put(".docx", new String[]{"application/vnd.openxmlformats-officedocument.wordprocessingml.document"});
        SUPPORTED_FILE_TYPES.put(".doc", new String[]{"application/msword"});
        SUPPORTED_FILE_TYPES.put(".xlsx", new String[]{"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"});
        SUPPORTED_FILE_TYPES.put(".xls", new String[]{"application/vnd.ms-excel"});
        SUPPORTED_FILE_TYPES.put(".csv", new String[]{"text/csv"});
        SUPPORTED_FILE_TYPES.put(".pptx", new String[]{"application/vnd.openxmlformats-officedocument.presentationml.presentation"});
        SUPPORTED_FILE_TYPES.put(".ppt", new String[]{"application/vnd.ms-powerpoint"});
        SUPPORTED_FILE_TYPES.put(".pdf", new String[]{"application/pdf"});
        SUPPORTED_FILE_TYPES.put(".wav", new String[]{"audio/wav", "audio/x-wav", "audio/wave"});
        SUPPORTED_FILE_TYPES.put(".mp3", new String[]{"audio/mpeg"});
        SUPPORTED_FILE_TYPES.put(".mov", new String[]{"video/quicktime"});
        SUPPORTED_FILE_TYPES.put(".avi", new String[]{"video/x-msvideo"});
        SUPPORTED_FILE_TYPES.put(".mxf", new String[]{"application/mxf"});
        SUPPORTED_FILE_TYPES.put(".wmv", new String[]{"video/x-ms-wmv"});
        SUPPORTED_FILE_TYPES.put(".mpeg", new String[]{"video/mpeg"});
        SUPPORTED_FILE_TYPES.put(".mp4", new String[]{"video/mp4"});
        SUPPORTED_FILE_TYPES.put(".dpx", new String[]{"image/x-dpx"});
        SUPPORTED_FILE_TYPES.put(".dcp", new String[]{"application/dcp"});
        SUPPORTED_FILE_TYPES.put(".tiff", new String[]{"image/tiff"});
        SUPPORTED_FILE_TYPES.put(".tif", new String[]{"image/tiff"});
        SUPPORTED_FILE_TYPES.put(".jpeg", new String[]{"image/jpeg"});
        SUPPORTED_FILE_TYPES.put(".jpg", new String[]{"image/jpeg"});
        SUPPORTED_FILE_TYPES.put(".png", new String[]{"image/png"});
        SUPPORTED_FILE_TYPES.put(".ott", new String[]{"OpenDocument Text Template"});


    }

    // Method to check if the file type is supported
    public static boolean isSupportedFileType(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (fileName == null) {
            return false;
        }

        String fileExtension = getFileExtension(fileName);
        String mimeType = file.getContentType();

        // Debug logs to check file extension and MIME type
        System.out.println("File Extension: " + fileExtension);
        System.out.println("File MIME Type: " + mimeType);

        // Check if the file extension exists in the map and if the MIME type is supported for that extension
        if (SUPPORTED_FILE_TYPES.containsKey(fileExtension)) {

            // Iterate over possible MIME types for the extension
            for (String supportedMimeType : SUPPORTED_FILE_TYPES.get(fileExtension)) {
                if (supportedMimeType.equals(mimeType)) {
                    return true;
                }
            }
        }
        // If MIME type doesn't match, log the failure
        System.out.println("MIME type does not match the file extension or is not supported.");
        return false;
    }

    private static String getFileExtension(String fileName) {
        int index = fileName.lastIndexOf(".");
        return (index > 0) ? fileName.substring(index).toLowerCase() : "";
    }

    // Maximum file size (100MB in bytes)
    private static final long MAX_FILE_SIZE = 100 * 1024 * 1024;

    public boolean validateFileSize(MultipartFile file) {
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new RuntimeException("File size exceeds maximum limit of 100MB");
        }
        return true;
    }

    public static long getMaxFileSize() {

        return MAX_FILE_SIZE;
    }

}
