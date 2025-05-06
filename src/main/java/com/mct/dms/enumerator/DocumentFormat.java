package com.mct.dms.enumerator;

public enum DocumentFormat {
    PDF, DOCX, XLSX;

    public static DocumentFormat fromFilename(String filename) {
        if (filename == null || !filename.contains(".")) {
            throw new IllegalArgumentException("Invalid filename: " + filename);
        }

        String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        switch (extension) {
            case "pdf":
                return PDF;
            case "docx":
                return DOCX;
            case "xlsx":
                return XLSX;
            default:
                throw new IllegalArgumentException("Unsupported file format: " + extension);
        }
    }
}