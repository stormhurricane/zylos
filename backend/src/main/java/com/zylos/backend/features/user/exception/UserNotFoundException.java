package com.zylos.backend.features.user.exception;

import com.zylos.backend.core.exception.NotFoundException;

public class UserNotFoundException extends NotFoundException {
    public UserNotFoundException(String message) {
        super(message);
    }
}
