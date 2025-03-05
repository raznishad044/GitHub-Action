//package com.mct.dms.services;
//
//import org.apache.poi.xwpf.usermodel.XWPFDocument;
//
//import java.io.ByteArrayInputStream;
//import java.io.ByteArrayOutputStream;
//import java.io.IOException;
//
//public class DocumentConversionService {
//
//
//    public byte[] convertDocumentFormat(byte[] originalContent, String targetExtension) throws IOException {
//        if ("pdf".equalsIgnoreCase(targetExtension)) {
//            return convertWordToPdf(originalContent);
//        }
//        // Add more conversion logic for other formats if needed
//        throw new UnsupportedOperationException("Conversion to " + targetExtension + " is not supported.");
//    }
//
//    private byte[] convertWordToPdf(byte[] originalContent) throws IOException {
//        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(originalContent);
//             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
//
//            // Load the Word document
//            XWPFDocument document = new XWPFDocument(inputStream);
//
//            // Convert to PDF
//            PdfOptions options = PdfOptions.create();
//            PdfConverter.getInstance().convert(document, outputStream, options);
//
//            return outputStream.toByteArray();
//        }
//    }
//}
