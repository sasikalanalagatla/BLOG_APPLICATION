package com.spring.blog_application.exception.handler;

import com.spring.blog_application.exception.response.ErrorResponse;
import com.spring.blog_application.exception.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler
    public ResponseEntity<ErrorResponse> handleException(Exception exception){
        ErrorResponse errorresponse = new ErrorResponse();
        errorresponse.setStatusCode(HttpStatus.BAD_REQUEST.name());
        errorresponse.setMessage(exception.getMessage());
        errorresponse.setTimestamp(LocalDateTime.now().toString());
        return new ResponseEntity<>(errorresponse,HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler
    public ResponseEntity<ErrorResponse> handleException(NotFoundException notFoundException){
        ErrorResponse errorresponse = new ErrorResponse();
        errorresponse.setStatusCode(HttpStatus.NOT_FOUND.name());
        errorresponse.setMessage(notFoundException.getMessage());
        errorresponse.setTimestamp(LocalDateTime.now().toString());
        return new ResponseEntity<>(errorresponse,HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView handleAccessDeniedException(AccessDeniedException accessDeniedException) {
        ModelAndView mav = new ModelAndView();
        mav.setViewName("redirect:/access-denied");
        return mav;
    }
}
