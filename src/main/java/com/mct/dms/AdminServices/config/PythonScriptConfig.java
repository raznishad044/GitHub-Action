package com.mct.dms.AdminServices.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;



@Configuration
public class PythonScriptConfig {
    private static final Logger log = LoggerFactory.getLogger(PythonScriptConfig.class);

    @Value("${python.script.path}")
    private String pythonScriptPath;

    @Value("${python.executable.path}")
    private String pythonExecutablePath;

    public String getPythonScriptPath() {
        return pythonScriptPath;
    }

    public String getPythonExecutablePath() {
        return pythonExecutablePath;
    }
}
