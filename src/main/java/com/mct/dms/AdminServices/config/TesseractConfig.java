package com.mct.dms.AdminServices.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TesseractConfig {
    @Value("${tesseract.datapath}")
    private String tesseractDatapath;

    @Value("${tesseract.language}")
    private String tesseractLanguage;

    public String getTesseractDatapath() {
        return tesseractDatapath;
    }

    public String getTesseractLanguage() {
        return tesseractLanguage;
    }

    public void setTesseractDatapath(String tesseractDatapath) {
        this.tesseractDatapath = tesseractDatapath;
    }

    public void setTesseractLanguage(String tesseractLanguage) {
        this.tesseractLanguage = tesseractLanguage;
    }
}
