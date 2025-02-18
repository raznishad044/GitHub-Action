package com.mct.dms.Scannner;

import java.awt.image.BufferedImage;
import java.io.IOException;

public interface ScanningStrategy  {
    BufferedImage captureFromScanner(String scannerName) throws IOException;
}
