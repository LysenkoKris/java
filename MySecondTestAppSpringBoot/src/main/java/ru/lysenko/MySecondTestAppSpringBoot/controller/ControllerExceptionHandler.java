package ru.lysenko.MySecondTestAppSpringBoot.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.lysenko.MySecondTestAppSpringBoot.model.Codes;
import ru.lysenko.MySecondTestAppSpringBoot.model.ErrorCodes;
import ru.lysenko.MySecondTestAppSpringBoot.model.ErrorMessages;
import ru.lysenko.MySecondTestAppSpringBoot.model.Response;
import ru.lysenko.MySecondTestAppSpringBoot.util.DateTimeUtil;

import java.util.Date;

@Slf4j
@RestControllerAdvice
public class ControllerExceptionHandler {

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Response> handleNotReadable(HttpMessageNotReadableException e) {
        log.error("request not readable: {}", e.getMostSpecificCause().getMessage());

        Response response = Response.builder()
                .systemTime(DateTimeUtil.getCustomFormat().format(new Date()))
                .code(Codes.FAILED)
                .errorCode(ErrorCodes.VALIDATION_EXCEPTION)
                .errorMessage(ErrorMessages.VALIDATION)
                .build();

        log.info("response changed, return {}: {}", HttpStatus.BAD_REQUEST, response);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
}
