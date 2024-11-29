package com.mct.dms.AdminServices;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;



import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;

@Service
public class LanguageTranslationService {

    private static final Logger log = LoggerFactory.getLogger(LanguageTranslationService.class);

    // Injecting the properties from application.properties
    @Value("${tesseract.datapath}")
    private String tesseractDatapath;

    @Value("${python.scriptPath}")
    private String scriptPath;

    // Extract text from the image using Tesseract OCR
    public String extractTextFromImage(MultipartFile file) throws TesseractException, IOException {
        // Save the file locally as a temporary file
        File tempFile = File.createTempFile("temp", file.getOriginalFilename());
        file.transferTo(tempFile);

        // Initialize Tesseract
        Tesseract tesseract = new Tesseract();
        tesseract.setDatapath(tesseractDatapath); // Use the injected datapath

        // Perform OCR to extract text from the image
        String extractedText = tesseract.doOCR(tempFile);

        // Clean up the temp file after processing
        tempFile.delete();
        return extractedText;
    }

    // Translate the extracted text using Python script
    public String translateText(String extractedText, String targetLanguage) throws IOException {
        // Create a process to run the Python script
        ProcessBuilder processBuilder = new ProcessBuilder("python", scriptPath, extractedText, targetLanguage); // Use the injected script path
        Process process = processBuilder.start();

        // Capture output from the Python script
        BufferedReader outputReader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        StringBuilder output = new StringBuilder();
        String line;
        while ((line = outputReader.readLine()) != null) {
            output.append(line).append("\n");
        }

        // Capture errors from the Python script
        BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
        StringBuilder errorOutput = new StringBuilder();
        while ((line = errorReader.readLine()) != null) {
            errorOutput.append(line).append("\n");
        }

        if (errorOutput.length() > 0) {
            throw new IOException("Python script error: " + errorOutput.toString());
        }

        return output.toString().trim(); // Return the translated text
    }
}
