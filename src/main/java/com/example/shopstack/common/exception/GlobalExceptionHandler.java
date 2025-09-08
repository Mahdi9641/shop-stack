package com.example.shopstack.common.exception;

import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(MethodArgumentNotValidException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ApiError handleValidation(MethodArgumentNotValidException ex){
    var msg = ex.getBindingResult().getFieldErrors().stream().map(f->f.getField()+": "+f.getDefaultMessage())
      .collect(Collectors.joining(", "));
    return new ApiError("VALIDATION_ERROR", msg, MDC.get("traceId"));
  }
  @ExceptionHandler(NotFoundException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public ApiError nf(NotFoundException ex){ return new ApiError("NOT_FOUND", ex.getMessage(), MDC.get("traceId")); }
  @ExceptionHandler(BusinessRuleException.class)
  @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
  public ApiError br(BusinessRuleException ex){ return new ApiError("BUSINESS_RULE", ex.getMessage(), MDC.get("traceId")); }
}
