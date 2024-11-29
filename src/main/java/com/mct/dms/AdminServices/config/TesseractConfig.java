package com.mct.dms.AdminServices.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TesseractConfig {

    private static final Logger log = LoggerFactory.getLogger(TesseractConfig.class);

    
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
