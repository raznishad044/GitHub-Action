package com.mct.dms.exceptions;

public class FileFormatNotFoundException extends RuntimeException{

    public FileFormatNotFoundException(String message) {
        super(message);
    }
}
