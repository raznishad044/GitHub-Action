
package com.mct.dms.controller;

import java.awt.image.BufferedImage;
import java.io.IOException;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

@RestController
@RequestMapping("/tesseract")
public class TextExtractorController {

    private final ITesseract tesseract;

    public TextExtractorController() {
        tesseract = new Tesseract();
        tesseract.setDatapath("/usr/share/tesseract-ocr/4.00/tessdata"); // Path to tessdata directory

        // Configure Tesseract to use multiple languages
        tesseract.setLanguage("asm+ben+bod+dog+guj+hin+eng+kan+kas+kok+mai+mal+mni+mar+nep+ori+pan+san+sat+snd+tam+kha+lus+tel+urd");
    }

    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file) {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            PDFRenderer pdfRenderer = new PDFRenderer(document);
            StringBuilder extractedText = new StringBuilder();

            // Extract text from each page of the PDF
            for (int page = 0; page < document.getNumberOfPages(); ++page) {
                BufferedImage pageImage = pdfRenderer.renderImageWithDPI(page, 300);
                String pageText = tesseract.doOCR(pageImage);
                extractedText.append(pageText).append("\n");
            }

            return extractedText.toString(); // Return combined extracted text
        } catch (TesseractException | IOException e) {
            return "Error: " + e.getMessage();
        }
    }

}
