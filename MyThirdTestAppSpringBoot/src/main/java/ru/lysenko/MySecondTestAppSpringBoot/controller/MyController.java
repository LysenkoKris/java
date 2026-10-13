package ru.lysenko.MySecondTestAppSpringBoot.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.lysenko.MySecondTestAppSpringBoot.exception.UnsupportedCodeException;
import ru.lysenko.MySecondTestAppSpringBoot.exception.ValidationFailedException;
import ru.lysenko.MySecondTestAppSpringBoot.model.Codes;
import ru.lysenko.MySecondTestAppSpringBoot.model.ErrorCodes;
import ru.lysenko.MySecondTestAppSpringBoot.model.ErrorMessages;
import ru.lysenko.MySecondTestAppSpringBoot.model.Request;
import ru.lysenko.MySecondTestAppSpringBoot.model.Response;
import ru.lysenko.MySecondTestAppSpringBoot.service.ModifyResponseService;
import ru.lysenko.MySecondTestAppSpringBoot.service.ValidationService;
import ru.lysenko.MySecondTestAppSpringBoot.util.DateTimeUtil;

import java.text.ParseException;
import java.util.Date;

@Slf4j
@RestController
public class MyController {

    private final ValidationService validationService;
    private final ModifyResponseService modifyResponseService;

    @Autowired
    public MyController(ValidationService validationService,
                        @Qualifier("ModifySystemTimeResponseService") ModifyResponseService modifyResponseService) {
        this.validationService = validationService;
        this.modifyResponseService = modifyResponseService;
    }

    @PostMapping(value = "/feedback")
    public ResponseEntity<Response> feedback(@Valid @RequestBody Request request,
                                             BindingResult bindingResult) {

        Date receivedTime = new Date();

        log.info("request: {}", request);

        try {
            Date service1Time = DateTimeUtil.getCustomFormat().parse(request.getSystemTime());
            log.info("time from Service 1 receiving request to Service 2 receiving request: {} ms",
                    receivedTime.getTime() - service1Time.getTime());
        } catch (ParseException | NullPointerException e) {
            log.error("cannot calculate time difference, bad systemTime '{}'", request.getSystemTime());
        }

        Response response = Response.builder()
                .uid(request.getUid())
                .operationUid(request.getOperationUid())
                .systemTime(DateTimeUtil.getCustomFormat().format(new Date()))
                .code(Codes.SUCCESS)
                .errorCode(ErrorCodes.EMPTY)
                .errorMessage(ErrorMessages.EMPTY)
                .build();

        log.info("response created: {}", response);

        try {
            validationService.isValid(bindingResult);
            validationService.checkSupported(request);
        } catch (ValidationFailedException e) {
            log.error("validation failed: {}", e.getMessage());
            response.setCode(Codes.FAILED);
            response.setErrorCode(ErrorCodes.VALIDATION_EXCEPTION);
            response.setErrorMessage(ErrorMessages.VALIDATION);
            log.info("response changed, return {}: {}", HttpStatus.BAD_REQUEST, response);
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (UnsupportedCodeException e) {
            log.error("unsupported code: {}", e.getMessage());
            response.setCode(Codes.FAILED);
            response.setErrorCode(ErrorCodes.UNSUPPORTED_EXCEPTION);
            response.setErrorMessage(ErrorMessages.UNSUPPORTED);
            log.info("response changed, return {}: {}", HttpStatus.BAD_REQUEST, response);
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            log.error("unknown exception: {}", e.getMessage());
            response.setCode(Codes.FAILED);
            response.setErrorCode(ErrorCodes.UNKNOWN_EXCEPTION);
            response.setErrorMessage(ErrorMessages.UNKNOWN);
            log.info("response changed, return {}: {}", HttpStatus.INTERNAL_SERVER_ERROR, response);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        log.info("validation passed, modify response");
        modifyResponseService.modify(response);

        log.info("return {}: {}", HttpStatus.OK, response);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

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
