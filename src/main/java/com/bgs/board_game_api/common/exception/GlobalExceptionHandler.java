package com.bgs.board_game_api.common.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    private static final String ERROR_INTERNAL_SERVER_ERROR = "Internal Server Error";
    private static final String ERROR_NOT_FOUND = "Not Found";
    private static final String ERROR_BAD_REQUEST = "Bad Request";
    private static final String ERROR_FORBIDDEN = "Forbidden";

        @ExceptionHandler(UserAlreadyExistsException.class)
        public ResponseEntity<ErrorResponse> handleUserAlreadyExists(UserAlreadyExistsException ex) {
                log.warn("User already exists: {}", ex.getMessage());
                return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body(new ErrorResponse(HttpStatus.CONFLICT.value(), "Conflict", ex.getMessage(),
                                                LocalDateTime.now()));
        }

        @ExceptionHandler(AuthenticationFailedException.class)
        public ResponseEntity<ErrorResponse> handleAuthenticationFailed(AuthenticationFailedException ex) {
                log.warn("Authentication failed");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body(new ErrorResponse(HttpStatus.UNAUTHORIZED.value(), "Unauthorized",
                                                ex.getMessage(),
                                                LocalDateTime.now()));
        }

        @ExceptionHandler(AuthenticationException.class)
        public ResponseEntity<ErrorResponse> handleSpringAuthException(AuthenticationException ex) {
                log.warn("Spring authentication exception");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body(new ErrorResponse(HttpStatus.UNAUTHORIZED.value(), "Unauthorized",
                                                "Authentication failed",
                                                LocalDateTime.now()));
        }

        @ExceptionHandler(UserNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundException ex) {
                log.warn("User not found: {}", ex.getUserId());
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), ERROR_NOT_FOUND, ex.getMessage(),
                                                LocalDateTime.now()));
        }

        @ExceptionHandler(AuthenticatedUserNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleAuthenticatedUserNotFound(AuthenticatedUserNotFoundException ex) {
                log.error("Authenticated user not found in database (data inconsistency): {}", ex.getMessage(), ex);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                                ERROR_INTERNAL_SERVER_ERROR,
                                                ex.getMessage(),
                                                LocalDateTime.now()));
        }

        @ExceptionHandler(GameNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleGameNotFound(GameNotFoundException ex) {
                log.warn("Game not found: {}", ex.getGameId());
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), ERROR_NOT_FOUND, ex.getMessage(),
                                                LocalDateTime.now()));
        }

        @ExceptionHandler(SessionNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleSessionNotFound(SessionNotFoundException ex) {
                log.warn("Session not found: {}", ex.getSessionId());
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), ERROR_NOT_FOUND, ex.getMessage(),
                                                LocalDateTime.now()));
        }

        @ExceptionHandler(GameStateNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleGameStateNotFound(GameStateNotFoundException ex) {
                log.warn("Game state not found for session: {}", ex.getSessionId());
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), ERROR_NOT_FOUND, ex.getMessage(),
                                                LocalDateTime.now()));
        }

        @ExceptionHandler(DeckTypeNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleDeckTypeNotFound(DeckTypeNotFoundException ex) {
                log.warn("Deck type not found: {}", ex.getDeckType());
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), ERROR_NOT_FOUND, ex.getMessage(),
                                                LocalDateTime.now()));
        }

        @ExceptionHandler(ForbiddenException.class)
        public ResponseEntity<ErrorResponse> handleForbidden(ForbiddenException ex) {
                log.warn("Forbidden: {}", ex.getMessage());
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                .body(new ErrorResponse(HttpStatus.FORBIDDEN.value(), ERROR_FORBIDDEN, ex.getMessage(),
                                                LocalDateTime.now()));
        }

        @ExceptionHandler(NotPartOfGameException.class)
        public ResponseEntity<ErrorResponse> handleNotPartOfGame(NotPartOfGameException ex) {
                log.warn("User not part of game session: {}", ex.getMessage());
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                .body(new ErrorResponse(HttpStatus.FORBIDDEN.value(), ERROR_FORBIDDEN,
                                                ex.getMessage(), LocalDateTime.now()));
        }

        @ExceptionHandler(NotYourTurnException.class)
        public ResponseEntity<ErrorResponse> handleNotYourTurn(NotYourTurnException ex) {
                log.warn("Not user's turn: {}", ex.getMessage());
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                .body(new ErrorResponse(HttpStatus.FORBIDDEN.value(), ERROR_FORBIDDEN,
                                                ex.getMessage(), LocalDateTime.now()));
        }

        @ExceptionHandler(WrongGamePhaseException.class)
        public ResponseEntity<ErrorResponse> handleWrongGamePhase(WrongGamePhaseException ex) {
                log.warn("Wrong game phase: {}", ex.getMessage());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), ERROR_BAD_REQUEST,
                                                ex.getMessage(), LocalDateTime.now()));
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<Map<String, Object>> handleValidationErrors(MethodArgumentNotValidException ex) {
                Map<String, String> fieldErrors = new HashMap<>();
                ex.getBindingResult().getAllErrors().forEach(error -> {
                        String fieldName = ((FieldError) error).getField();
                        String errorMessage = error.getDefaultMessage();
                        fieldErrors.put(fieldName, errorMessage);
                });

                Map<String, Object> response = new HashMap<>();
                response.put("status", HttpStatus.BAD_REQUEST.value());
                response.put("error", "Validation Failed");
                response.put("fieldErrors", fieldErrors);
                response.put("timestamp", LocalDateTime.now());

                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        @ExceptionHandler(MethodArgumentTypeMismatchException.class)
        public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
                log.warn("Type mismatch for parameter: {}", ex.getName());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), ERROR_BAD_REQUEST,
                                                "Invalid parameter format",
                                                LocalDateTime.now()));
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
                log.warn("Bad request: {}", ex.getMessage());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), ERROR_BAD_REQUEST, ex.getMessage(),
                                                LocalDateTime.now()));
        }

        @ExceptionHandler(IllegalStateException.class)
        public ResponseEntity<ErrorResponse> handleIllegalState(IllegalStateException ex) {
                log.error("Illegal state (data inconsistency): {}", ex.getMessage(), ex);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                                ERROR_INTERNAL_SERVER_ERROR,
                                                "A data inconsistency occurred. Please contact support.",
                                                LocalDateTime.now()));
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
                log.error("Unexpected error", ex);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                                ERROR_INTERNAL_SERVER_ERROR,
                                                "An unexpected error occurred", LocalDateTime.now()));
        }

        public record ErrorResponse(int status, String error, String message, LocalDateTime timestamp) {
        }
}
