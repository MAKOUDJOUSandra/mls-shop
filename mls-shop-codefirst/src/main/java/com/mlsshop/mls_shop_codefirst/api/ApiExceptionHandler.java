package com.mlsshop.mls_shop_codefirst.api;

import com.mlsshop.mls_shop_codefirst.service.BusinessRuleException;
import com.mlsshop.mls_shop_codefirst.service.DuplicateReferenceException;
import com.mlsshop.mls_shop_codefirst.service.InvalidPromoCodeException;
import com.mlsshop.mls_shop_codefirst.service.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/** Turns errors of the API controllers into clear JSON responses. */
@RestControllerAdvice(basePackageClasses = ProductsApiController.class)
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    /** 400: a validation rule of the request is not respected. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException e) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(fe -> fieldErrors.putIfAbsent(fe.getField(), fe.getDefaultMessage()));
        return response(HttpStatus.BAD_REQUEST, "Validation failed", fieldErrors);
    }

    /** 400: the body is not valid JSON, or a value has the wrong type (for example a price "abc"). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadable(HttpMessageNotReadableException e) {
        return response(HttpStatus.BAD_REQUEST, "Malformed request body", null);
    }

    /** 400: a value is not accepted (for example an unknown category). */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleBadValue(IllegalArgumentException e) {
        return response(HttpStatus.BAD_REQUEST, e.getMessage(), null);
    }

    /** 409: the reference of the product is already used. */
    @ExceptionHandler(DuplicateReferenceException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicate(DuplicateReferenceException e) {
        log.info("Duplicate reference refused: {}", e.getMessage());
        return response(HttpStatus.CONFLICT, e.getMessage(), null);
    }

    private static ResponseEntity<Map<String, Object>> response(HttpStatus status, String message,
                                                                Map<String, String> fieldErrors) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        if (fieldErrors != null) {
            body.put("fieldErrors", fieldErrors);
        }
        return ResponseEntity.status(status).body(body);
    }

    /** 404: the user, the variant or the line of the cart does not exist. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException e) {
        log.debug("Not found: {}", e.getMessage());
        return response(HttpStatus.NOT_FOUND, e.getMessage(), null);
    }

    /** 400: the promo code typed by the customer cannot be used (the message tells why). */
    @ExceptionHandler(InvalidPromoCodeException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidPromoCode(InvalidPromoCodeException e) {
        log.debug("Promo code refused: {}", e.getMessage());
        return response(HttpStatus.BAD_REQUEST, e.getMessage(), null);
    }

    /** 409: a business rule is not respected (not enough stock, empty cart, product no longer available...). */
    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<Map<String, Object>> handleBusinessRule(BusinessRuleException e) {
        log.info("Business rule refused: {}", e.getMessage());
        return response(HttpStatus.CONFLICT, e.getMessage(), null);
    }
}