package com.mct.dms.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter@NoArgsConstructor
public class DocumentCompositeDto {

    private DocumentDetailsDto documentDetails;
    private DocumentHistoryDto latestHistory;

    public DocumentCompositeDto(DocumentDetailsDto documentDetails, DocumentHistoryDto latestHistory) {
        this.documentDetails = documentDetails;
        this.latestHistory = latestHistory;
    }

}
