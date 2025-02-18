//package com.mct.dms.Scannner;
//
//import javax.imageio.ImageIO;
//import java.awt.image.BufferedImage;
//import java.io.File;
//import java.io.IOException;
//
//public class TwainScanningStrategy implements ScanningStrategy {
//    @Override
//    public BufferedImage captureFromScanner(String scannerName) throws IOException {
//        @Override
//        public BufferedImage captureFromScanner (String scannerName) throws IOException {
//            TwainManager manager = null;
//            TwainSource source = null;
//            BufferedImage image = null;
//
//            try {
//                // Initialize the Twain manager
//                manager = TwainManager.getInstance();
//
//                // Select the scanner
//                source = manager.selectSource(scannerName);
//                if (source == null) {
//                    throw new IOException("Scanner not found: " + scannerName);
//                }
//
//                // Acquire the image
//                source.open();
//                image = source.acquireImage();
//
//                // Save the image to a file (optional)
//                File outputFile = new File("scanned_image.jpg");
//                ImageIO.write(image, "jpg", outputFile);
//                System.out.println("Image saved to: " + outputFile.getAbsolutePath());
//
//            } catch (TwainException e) {
//                throw new IOException("Error during scanning: " + e.getMessage(), e);
//            } finally {
//                // Clean up resources
//                if (source != null) {
//                    source.close();
//                }
//                if (manager != null) {
//                    manager.close();
//                }
//            }
//
//            return image;
//        }
//    }
//
//}
