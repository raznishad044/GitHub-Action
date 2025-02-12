package com.mct.dms.exceptions;

public class DuplicateDocumentException extends RuntimeException{

    public DuplicateDocumentException(String message) {
        super(message);
    }
}
