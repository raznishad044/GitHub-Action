//package com.mct.dms.documentserver.callbacks.implementations;
//
//import com.mct.dms.documentserver.callbacks.Callback;
//import com.mct.dms.dto.Track;
//import com.mct.dms.entities.DocumentEditHistory;
//import com.mct.dms.entities.DocumentEntity;
//import com.mct.dms.repositories.DocumentEditHistoryRepository;
//import com.mct.dms.repositories.DocumentRepository;
//import org.springframework.stereotype.Component;
//
//import java.math.BigDecimal;
//import java.util.Date;
//
//@Component
//public class Status2CallbackHandler implements Callback {
//
//    private final DocumentEditHistoryRepository historyRepository;
//    private final DocumentRepository documentRepository;
//
//    public Status2CallbackHandler(DocumentEditHistoryRepository historyRepository,
//                                  DocumentRepository documentRepository) {
//        this.historyRepository = historyRepository;
//        this.documentRepository = documentRepository;
//    }
//
//    @Override
//    public int handle(Track body, String fileName) {
//        try {
//            Long documentId = extractDocumentIdFromFileName(fileName);
//            DocumentEntity document = documentRepository.findById(documentId)
//                    .orElseThrow(() -> new IllegalArgumentException("Document not found: " + documentId));
//
//            String modifiedBy = body.getUsers() != null && !body.getUsers().isEmpty()
//                    ? body.getUsers().get(0)
//                    : "Unknown";
//
//            BigDecimal version = getNextVersion(documentId);
//
//            DocumentEditHistory history = new DocumentEditHistory();
//            history.setDocument(document);
//            history.setModifiedBy(modifiedBy);
//            history.setModifiedDate(new Date());
//            history.setVersionHistory(version);
//
//            historyRepository.save(history);
//
//            return 0;
//        } catch (Exception e) {
//            e.printStackTrace();
//            return 1;
//        }
//    }
//
//    @Override
//    public int getStatus() {
//        return 2;
//    }
//
//    private Long extractDocumentIdFromFileName(String fileName) {
//        // Example: "doc_123.docx" -> 123
//        String idStr = fileName.replaceAll("\\D+", "");
//        return Long.parseLong(idStr);
//    }
//
//    private BigDecimal getNextVersion(Long documentId) {
//        return historyRepository.findTopByDocument_IdOrderByVersionHistoryDesc(documentId)
//                .map(h -> h.getVersionHistory().add(BigDecimal.valueOf(1)))
//                .orElse(BigDecimal.valueOf(1));
//    }
//}
