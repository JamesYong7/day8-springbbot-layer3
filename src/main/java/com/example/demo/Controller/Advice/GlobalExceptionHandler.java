package com.example.demo.Controller.Advice;

import com.example.demo.Exception.IllegalAgeException;
import com.example.demo.Exception.IllegalSalaryException;
import com.example.demo.Exception.IllegalStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResponseStatusException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public HttpResponseException exception(Exception e){
        return new HttpResponseException(e.getMessage());
    }

    @ExceptionHandler(IllegalSalaryException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public HttpResponseException illegalSalaryException(Exception e){
        return new HttpResponseException(e.getMessage());
    }

    @ExceptionHandler(IllegalAgeException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public HttpResponseException illegalArgumentException(Exception e){
        return new HttpResponseException(e.getMessage());
    }

    @ExceptionHandler(IllegalStatusException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public HttpResponseException illegalStatusException(Exception e){
        return new HttpResponseException(e.getMessage());
    }
}
