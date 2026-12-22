
package com.tiffinflow.common.exception;

import com.tiffinflow.auth.service.AuthException;
import com.tiffinflow.catalog.CatalogItemNotFoundException;
import com.tiffinflow.catalog.DuplicateCatalogItemCodeException;
import com.tiffinflow.menu.DuplicateMenuException;
import com.tiffinflow.menu.DuplicateMenuItemException;
import com.tiffinflow.menu.MenuItemNotFoundException;
import com.tiffinflow.menu.MenuNotFoundException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CatalogItemNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleCatalogItemNotFound(
            CatalogItemNotFoundException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(MenuNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleMenuNotFound(
            MenuNotFoundException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(MenuItemNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleMenuItemNotFound(
            MenuItemNotFoundException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler({
            DuplicateCatalogItemCodeException.class,
            DuplicateMenuException.class,
            DuplicateMenuItemException.class,
            DataIntegrityViolationException.class
    })
    public ResponseEntity<Map<String, String>> handleDuplicateOrConstraintError(
            Exception exception
    ) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of("error", "The requested operation conflicts with existing data."));
    }

    @ExceptionHandler(AuthException.class)
    public ResponseEntity<Map<String, String>> handleAuthException(
            AuthException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationError(
            MethodArgumentNotValidException exception
    ) {
        String errorMessage = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse("Invalid request data");

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", errorMessage));
    }
}
