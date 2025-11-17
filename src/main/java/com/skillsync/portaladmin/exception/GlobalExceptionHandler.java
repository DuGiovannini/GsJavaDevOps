package com.skillsync.portaladmin.exception;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ModelAndView handleValidationExceptions(MethodArgumentNotValidException ex, WebRequest request) {
        logger.warn("Erro de validação: {}", ex.getMessage());
        
        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.toList());

        ModelAndView mav = new ModelAndView("error");
        mav.addObject("errorMessage", "Erro de validação");
        mav.addObject("errors", errors);
        mav.setStatus(HttpStatus.BAD_REQUEST);
        return mav;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolationException(
            ConstraintViolationException ex, WebRequest request) {
        logger.warn("Violação de restrição: {}", ex.getMessage());

        ApiError apiError = new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                "Constraint Violation",
                ex.getMessage(),
                request.getDescription(false));

        return new ResponseEntity<>(apiError, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DataAccessException.class)
    public ModelAndView handleDataAccessException(DataAccessException ex, WebRequest request) {
        logger.error("Erro de acesso a dados", ex);

        ModelAndView mav = new ModelAndView("error");
        mav.addObject("errorMessage", "Erro ao acessar o banco de dados");
        mav.addObject("errors", List.of(ex.getMessage()));
        mav.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        return mav;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView handleAccessDeniedException(AccessDeniedException ex, WebRequest request) {
        logger.warn("Acesso negado: {}", ex.getMessage());

        ModelAndView mav = new ModelAndView("error");
        mav.addObject("errorMessage", "Acesso negado");
        mav.addObject("errors", List.of("Você não tem permissão para acessar este recurso"));
        mav.setStatus(HttpStatus.FORBIDDEN);
        return mav;
    }

    @ExceptionHandler(RuntimeException.class)
    public ModelAndView handleRuntimeException(RuntimeException ex, WebRequest request) {
        logger.error("Erro inesperado", ex);

        ModelAndView mav = new ModelAndView("error");
        mav.addObject("errorMessage", "Erro inesperado");
        mav.addObject("errors", List.of(ex.getMessage()));
        mav.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        return mav;
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleGenericException(Exception ex, WebRequest request) {
        logger.error("Erro genérico não tratado", ex);

        ModelAndView mav = new ModelAndView("error");
        mav.addObject("errorMessage", "Erro interno do servidor");
        mav.addObject("errors", List.of("Ocorreu um erro inesperado. Por favor, tente novamente."));
        mav.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        return mav;
    }
}

