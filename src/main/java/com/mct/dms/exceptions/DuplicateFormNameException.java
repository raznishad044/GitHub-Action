package com.mct.dms.exceptions;

import org.modelmapper.internal.bytebuddy.implementation.bind.annotation.Super;

public class DuplicateFormNameException extends RuntimeException{

    public   DuplicateFormNameException(String message)
    {
        super(message);
    }
}
