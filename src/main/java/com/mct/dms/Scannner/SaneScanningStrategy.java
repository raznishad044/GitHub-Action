package com.mct.dms.Scannner;

import java.awt.image.BufferedImage;
import java.io.IOException;

public class SaneScanningStrategy implements ScanningStrategy {
    @Override
    public BufferedImage captureFromScanner(String scannerName) throws IOException {
        // Implement SANE scanning logic here
        System.out.println("Capturing document from scanner using SANE: " + scannerName);
        // Example: return SaneManager.getInstance().getImage(scannerName);
        return new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB); // Placeholder
    }
}