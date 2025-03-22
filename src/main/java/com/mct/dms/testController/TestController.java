package com.mct.dms.testController;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @GetMapping("/security-exception")
    public ResponseEntity<String> testSecurityException() {
        throw new SecurityException("Test SecurityException");
    }
}