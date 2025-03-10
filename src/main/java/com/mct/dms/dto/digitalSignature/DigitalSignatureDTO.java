package com.mct.dms.dto.digitalSignature;


import lombok.Data;

@Data
public class DigitalSignatureDTO {



    private String filePath;
    private String signerName;
    private String publicKey;
    private Long documentId;
    private String email;
    private Long folderId;

}
