import com.mendly.repair.exception.ResourceNotFoundException;
import com.mendly.repair.exception.BadRequestException;

package com.mendly.repair.exception;

public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
