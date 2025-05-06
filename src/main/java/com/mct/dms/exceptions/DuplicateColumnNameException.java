package com.mct.dms.exceptions;

public class DuplicateColumnNameException extends RuntimeException{

    public   DuplicateColumnNameException(String message)
    {
        super(message);
    }
}
