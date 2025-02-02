package com.mct.dms.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class InvalidPermissionException extends RuntimeException{
    public InvalidPermissionException (String message){
        super(message);
    }
}
