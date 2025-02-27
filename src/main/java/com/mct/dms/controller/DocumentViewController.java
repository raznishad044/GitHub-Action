package com.mct.dms.controller;

import org.springframework.context.annotation.Conditional;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class DocumentViewController {


    @GetMapping("/view-document")
    public String viewDocument() {
        return "DocumentPreviews"; // This should match the HTML file name without the extension
    }
}
