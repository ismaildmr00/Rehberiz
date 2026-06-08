package com.education.rehberiz.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  // ─────────────────────────────────────────
  // 404 — Kayıt bulunamadı
  // ─────────────────────────────────────────
  @ExceptionHandler(ResourceNotFoundException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public ErrorResponse handleNotFound(
      ResourceNotFoundException ex,
      HttpServletRequest request
  ) {
    log.warn("Kayıt bulunamadı: {}", ex.getMessage());
    return ErrorResponse.builder()
        .status(404)
        .error("Not Found")
        .message(ex.getMessage())
        .timestamp(LocalDateTime.now())
        .path(request.getRequestURI())
        .build();
  }

  // ─────────────────────────────────────────
  // 403 — Yetkisiz erişim
  // ─────────────────────────────────────────
  @ExceptionHandler(UnauthorizedException.class)
  @ResponseStatus(HttpStatus.FORBIDDEN)
  public ErrorResponse handleUnauthorized(
      UnauthorizedException ex,
      HttpServletRequest request
  ) {
    log.warn("Yetkisiz erişim: {}", ex.getMessage());
    return ErrorResponse.builder()
        .status(403)
        .error("Forbidden")
        .message(ex.getMessage())
        .timestamp(LocalDateTime.now())
        .path(request.getRequestURI())
        .build();
  }

  // ─────────────────────────────────────────
  // 400 — Geçersiz istek
  // ─────────────────────────────────────────
  @ExceptionHandler(BadRequestException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ErrorResponse handleBadRequest(
      BadRequestException ex,
      HttpServletRequest request
  ) {
    log.warn("Geçersiz istek: {}", ex.getMessage());
    return ErrorResponse.builder()
        .status(400)
        .error("Bad Request")
        .message(ex.getMessage())
        .timestamp(LocalDateTime.now())
        .path(request.getRequestURI())
        .build();
  }

  // ─────────────────────────────────────────
  // 400 — @Valid doğrulama hatası
  // örn: email boş, şifre eksik vb.
  // ─────────────────────────────────────────
  @ExceptionHandler(MethodArgumentNotValidException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ErrorResponse handleValidation(
      MethodArgumentNotValidException ex,
      HttpServletRequest request
  ) {
    // Tüm hata mesajlarını birleştir
    String message = ex.getBindingResult()
        .getFieldErrors()
        .stream()
        .map(FieldError::getDefaultMessage)
        .collect(Collectors.joining(", "));

    log.warn("Doğrulama hatası: {}", message);
    return ErrorResponse.builder()
        .status(400)
        .error("Validation Error")
        .message(message)
        .timestamp(LocalDateTime.now())
        .path(request.getRequestURI())
        .build();
  }

  // ─────────────────────────────────────────
  // 500 — Beklenmeyen genel hata
  // ─────────────────────────────────────────
  @ExceptionHandler(Exception.class)
  @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
  public ErrorResponse handleGeneral(
      Exception ex,
      HttpServletRequest request
  ) {
    log.error("Beklenmeyen hata: {}", ex.getMessage(), ex);
    return ErrorResponse.builder()
        .status(500)
        .error("Internal Server Error")
        .message("Sunucu hatası oluştu. Lütfen tekrar deneyin.")
        .timestamp(LocalDateTime.now())
        .path(request.getRequestURI())
        .build();
  }
}