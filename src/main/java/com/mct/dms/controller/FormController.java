package com.mct.dms.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.dto.FormRequest;
import com.mct.dms.entities.Form;
import com.mct.dms.services.FormService;

@RestController
@RequestMapping("/form")
public class FormController {
    @Autowired
    private FormService formService;
    // Endpoint to create a new form
    @PostMapping("/create")
    public ResponseEntity<Form> createForm(@RequestBody FormRequest formRequest) {
        Form form = formService.createForm(formRequest.getTitle(), formRequest.getFields());
        return ResponseEntity.ok(form);
    }
    // Endpoint to submit user answers to a form
    @PostMapping("/{formTitle}/answers")
    public ResponseEntity<String> saveUserAnswers(@PathVariable String formTitle, @RequestBody Map<String, String> answers) {
        Form form = formService.getFormByTitle(formTitle);
        if (form == null) {
            return ResponseEntity.notFound().build();
        }
        formService.saveUserAnswers(form, answers);
        return ResponseEntity.ok("Answers saved successfully");
    }
    // Endpoint to get a form by title
    @GetMapping("/{title}")
    public ResponseEntity<Form> getFormByTitle(@PathVariable String title) {
        Form form = formService.getFormByTitle(title);
        if (form == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(form);
    }
}