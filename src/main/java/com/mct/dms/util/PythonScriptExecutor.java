package com.mct.dms.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;

public class PythonScriptExecutor {

    public void executePythonScript(String scriptName, String scriptDir) throws Exception {
        ProcessBuilder processBuilder = new ProcessBuilder("python", scriptName);
        processBuilder.directory(new File(scriptDir));

        Process process = processBuilder.start();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        }

        int exitCode = process.waitFor();
        System.out.println("Python script exited with code: " + exitCode);
    }

    public static void main(String[] args) {
        PythonScriptExecutor executor = new PythonScriptExecutor();
        try {
            executor.executePythonScript("signature.py", "D:\\DMS\\backend\\src\\main\\resources\\static\\scripts\\signature.py");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
