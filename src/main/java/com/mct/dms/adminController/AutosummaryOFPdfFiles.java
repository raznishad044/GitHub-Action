package com.mct.dms.adminController;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.AdminServices.SummarizationService;
import com.mct.dms.AdminServices.TextExtractorService;


@RestController
@RequestMapping("/extractor")
public class AutosummaryOFPdfFiles {
    private final TextExtractorService textExtractorService;
    private final SummarizationService summarizationService;

    @Autowired
    public AutosummaryOFPdfFiles(TextExtractorService textExtractorService, SummarizationService summarizationService) {
        this.textExtractorService = textExtractorService;
        this.summarizationService = summarizationService;
    }
    @PostMapping("/upload")
    public ResponseEntity<String> extractAndSummarizeText(@RequestParam("file") MultipartFile file) {
        try {
            // Extract text from the file
            String extractedText = textExtractorService.extractText(file);

            if (extractedText.isEmpty()) {
                return new ResponseEntity<>("Could not extract text from the file.", HttpStatus.BAD_REQUEST); }

            // Summarize the extracted text
            String summary = summarizationService.summarize(extractedText);

            return new ResponseEntity<>(summary, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>("An error occurred while processing the file.", HttpStatus.INTERNAL_SERVER_ERROR);  }

    }
}
