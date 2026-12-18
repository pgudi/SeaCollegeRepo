package com.gentech.usermanagement.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_ACCEPTABLE)
public class ResourceNotNullException extends RuntimeException{

    public ResourceNotNullException(String message)
    {
        super(message);
    }
}
