package com.sasikala.blog_application.exception.handler;

import com.sasikala.blog_application.exception.AlreadyExistException;
import com.sasikala.blog_application.exception.response.ErrorResponse;
import com.sasikala.blog_application.exception.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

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
    public ResponseEntity<ErrorResponse> handleException(NotFoundException studentNotFoundException){
        ErrorResponse errorresponse = new ErrorResponse();
        errorresponse.setStatusCode(HttpStatus.NOT_FOUND.name());
        errorresponse.setMessage(studentNotFoundException.getMessage());
        errorresponse.setTimestamp(LocalDateTime.now().toString());
        return new ResponseEntity<>(errorresponse,HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler
    public ResponseEntity<ErrorResponse> handleException(AlreadyExistException studentNotFoundException){
        ErrorResponse errorresponse = new ErrorResponse();
        errorresponse.setStatusCode(HttpStatus.NOT_FOUND.name());
        errorresponse.setMessage(studentNotFoundException.getMessage());
        errorresponse.setTimestamp(LocalDateTime.now().toString());
        return new ResponseEntity<>(errorresponse,HttpStatus.NOT_FOUND);
    }
}
