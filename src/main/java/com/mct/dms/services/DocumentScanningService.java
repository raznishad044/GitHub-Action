//package com.mct.dms.services;
//
//import com.mct.dms.Scannner.SaneScanningStrategy;
//import com.mct.dms.Scannner.ScanningStrategy;
//import com.mct.dms.Scannner.TwainScanningStrategy;
//import com.mct.dms.entities.DocumentEntity;
//import com.mct.dms.repositories.DocumentRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//
//import javax.imageio.ImageIO;
//import javax.print.PrintService;
//import javax.print.PrintServiceLookup;
//import java.awt.image.BufferedImage;
//import java.io.File;
//import java.io.IOException;
//import java.util.List;
//import java.util.stream.Collectors;
//import java.util.stream.Stream;
//import java.time.LocalDateTime;
//
//@Service
//public class DocumentScanningService {
//
//
//    @Autowired
//    private DocumentRepository documentRepository;
//
//    @Autowired
//    private FolderService folderService;
//
//    @Value("${dms.base-folder-path}")
//    private String baseFolderPath;
//
//    private ScanningStrategy scanningStrategy;
//
//    public DocumentScanningService() {
//        String osName = System.getProperty("os.name").toLowerCase();
//        if (osName.contains("win")) {
//            this.scanningStrategy = new TwainScanningStrategy();
//        } else if (osName.contains("nix") || osName.contains("nux") || osName.contains("mac")) {
//            this.scanningStrategy = new SaneScanningStrategy();
//        } else {
//            throw new UnsupportedOperationException("Unsupported operating system: " + osName);
//        }
//    }
//
//    public void scanAndSaveDocument(String scannerName, String documentName) throws IOException {
//        BufferedImage scannedImage = scanningStrategy.captureFromScanner(scannerName);
//
//        File scannedFile = new File(baseFolderPath + File.separator + documentName + ".jpg");
//        ImageIO.write(scannedImage, "jpg", scannedFile);
//
//        DocumentEntity documentEntity = new DocumentEntity();
//        documentEntity.setFileName(documentName + ".jpg");
//        documentEntity.setFilePath(scannedFile.getAbsolutePath());
//        documentEntity.setCreatedBy("Scanner User");
//
//        documentRepository.save(documentEntity);
//        System.out.println("Scanned document saved: " + documentEntity.getFileName());
//    }
//    public List<String> listAvailableScanners() {
//        PrintService[] printServices = PrintServiceLookup.lookupPrintServices(null, null);
//        return Stream.of(printServices)
//                .map(PrintService::getName)
//                .collect(Collectors.toList());
//    }
//}
