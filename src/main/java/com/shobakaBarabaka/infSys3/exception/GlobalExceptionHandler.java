package com.shobakaBarabaka.infSys3.exception;

import com.shobakaBarabaka.infSys3.dto.ErrorResponse;
import com.shobakaBarabaka.infSys3.dto.ImportErrorResponse;
import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ResponseEntity.BodyBuilder;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import com.shobakaBarabaka.infSys3.storage.StorageUnavailableException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.transaction.CannotCreateTransactionException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

   @ExceptionHandler(NotFoundException.class)
   public ResponseEntity<Object> handleNotFound(NotFoundException ex) {
      return this.build(HttpStatus.NOT_FOUND, ex.getMessage(), Collections.emptyMap());
   }

   @ExceptionHandler(BadRequestException.class)
   public ResponseEntity<Object> handleBadRequest(BadRequestException ex) {
      return this.build(HttpStatus.BAD_REQUEST, ex.getMessage(), Collections.emptyMap());
   }

   @ExceptionHandler(ConflictException.class)
   public ResponseEntity<Object> handleConflict(ConflictException ex) {
      return this.build(HttpStatus.CONFLICT, ex.getMessage(), Collections.emptyMap());
   }

   @ExceptionHandler(DataIntegrityViolationException.class)
   public ResponseEntity<Object> handleDataIntegrity(DataIntegrityViolationException ex) {
      log.warn("Нарушение ограничения БД", ex);
      return this.build(HttpStatus.CONFLICT, "Операция нарушает ограничения базы данных", Collections.emptyMap());
   }

   @ExceptionHandler(Exception.class)
   public ResponseEntity<Object> handleUnexpected(Exception ex) {
      if (ConcurrencyErrors.isConflict(ex)) {
         return conflictResponse();
      }
      log.error("Непредвиденная ошибка", ex);
      return this.build(HttpStatus.INTERNAL_SERVER_ERROR, "Внутренняя ошибка сервера", Collections.emptyMap());
   }

   @ExceptionHandler(StorageUnavailableException.class)
   public ResponseEntity<Object> handleStorageUnavailable(StorageUnavailableException ex) {
      log.warn("Файловое хранилище недоступно: {}", ex.getMessage());
      return build(HttpStatus.SERVICE_UNAVAILABLE,
              "Файловое хранилище недоступно. Операция отменена, данные не изменены",
              Collections.emptyMap());
   }

   @ExceptionHandler({CannotCreateTransactionException.class, DataAccessResourceFailureException.class})
   public ResponseEntity<Object> handleDatabaseUnavailable(Exception ex) {
      log.warn("База данных недоступна: {}", ex.getMessage());
      return build(HttpStatus.SERVICE_UNAVAILABLE,
              "База данных недоступна. Повторите запрос позже",
              Collections.emptyMap());
   }

   @ExceptionHandler(FieldErrorException.class)
   public ResponseEntity<Object> handleFieldError(FieldErrorException ex) {
      return build(ex.getStatus(), ex.getMessage(), ex.getFieldErrors());
   }

   @ExceptionHandler(AccessDeniedException.class)
   public ResponseEntity<Object> handleAccessDenied(AccessDeniedException ex) {
      return build(HttpStatus.FORBIDDEN, "Недостаточно прав", Collections.emptyMap());
   }

   @ExceptionHandler(AuthenticationException.class)
   public ResponseEntity<Object> handleAuthentication(AuthenticationException ex) {
      return build(HttpStatus.UNAUTHORIZED, "Требуется вход в систему", Collections.emptyMap());
   }

   @ExceptionHandler(ImportValidationException.class)
   public ResponseEntity<Object> handleImportValidation(ImportValidationException ex) {
      ImportErrorResponse body = new ImportErrorResponse(
              400, "Импорт отклонён: в файле есть ошибки",
              ex.getErrors(), ex.getOperationId(), Instant.now());
      return ResponseEntity.badRequest().body(body);
   }

   protected ResponseEntity<Object> handleMethodArgumentNotValid(
      MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request
   ) {
      Map<String, String> fieldErrors = new LinkedHashMap<>();
      ex.getBindingResult().getFieldErrors().forEach(e -> fieldErrors.putIfAbsent(e.getField(), e.getDefaultMessage()));
      ex.getBindingResult().getGlobalErrors().forEach(e -> fieldErrors.putIfAbsent(e.getObjectName(), e.getDefaultMessage()));
      return this.build(HttpStatus.BAD_REQUEST, "Ошибка валидации данных", fieldErrors);
   }

   protected ResponseEntity<Object> handleHandlerMethodValidationException(
      HandlerMethodValidationException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request
   ) {
      String message = ex.getAllErrors().stream().map(e -> e.getDefaultMessage()).collect(Collectors.joining("; "));
      return this.build(HttpStatus.BAD_REQUEST, message.isBlank() ? "Некорректные параметры запроса" : message, Collections.emptyMap());
   }

   protected ResponseEntity<Object> handleHttpMessageNotReadable(
      HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request
   ) {
      return this.build(HttpStatus.BAD_REQUEST, "Некорректное тело запроса: проверьте формат JSON и допустимые значения полей", Collections.emptyMap());
   }

   protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {
      String message = body instanceof ProblemDetail pd && pd.getDetail() != null ? pd.getDetail() : HttpStatus.valueOf(statusCode.value()).getReasonPhrase();
      ErrorResponse response = new ErrorResponse(statusCode.value(), message, Collections.emptyMap(), Instant.now());
      return ((BodyBuilder)ResponseEntity.status(statusCode).headers(headers)).body(response);
   }

   private ResponseEntity<Object> build(HttpStatus status, String message, Map<String, String> fieldErrors) {
      ErrorResponse body = new ErrorResponse(status.value(), message, fieldErrors, Instant.now());
      return ResponseEntity.status(status).body(body);
   }

   @ExceptionHandler(ConcurrencyFailureException.class)
   public ResponseEntity<Object> handleConcurrency(ConcurrencyFailureException ex) {
      log.info("Конфликт одновременных изменений: {}", ex.getMessage());
      return conflictResponse();
   }

   private ResponseEntity<Object> conflictResponse() {
      return build(HttpStatus.CONFLICT,
              "Данные одновременно изменены другим пользователем. Обновите страницу и повторите действие",
              Collections.emptyMap());
   }
}
