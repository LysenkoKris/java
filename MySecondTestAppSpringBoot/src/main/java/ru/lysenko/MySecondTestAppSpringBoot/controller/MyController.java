package ru.lysenko.MySecondTestAppSpringBoot.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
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
import ru.lysenko.MySecondTestAppSpringBoot.service.AnnualBonusService;
import ru.lysenko.MySecondTestAppSpringBoot.service.ModifyRequestService;
import ru.lysenko.MySecondTestAppSpringBoot.service.ModifyResponseService;
import ru.lysenko.MySecondTestAppSpringBoot.service.ValidationService;
import ru.lysenko.MySecondTestAppSpringBoot.util.DateTimeUtil;

import java.util.Date;

@Slf4j
@RestController
@RequiredArgsConstructor
public class MyController {

    private final ValidationService validationService;
    @Qualifier("ModifySystemTimeResponseService")
    private final ModifyResponseService modifyResponseService;
    @Qualifier("ModifySourceRequestService")
    private final ModifyRequestService modifySourceRequestService;
    @Qualifier("ModifySystemNameRequestService")
    private final ModifyRequestService modifySystemNameRequestService;
    private final AnnualBonusService annualBonusService;

    @PostMapping(value = "/feedback")
    public ResponseEntity<Response> feedback(@Valid @RequestBody Request request,
                                             BindingResult bindingResult) {

        Date receivedTime = new Date();

        log.info("request: {}", request);

        Response response = Response.builder()
                .uid(request.getUid())
                .operationUid(request.getOperationUid())
                .systemTime(DateTimeUtil.getCustomFormat().format(receivedTime))
                .code(Codes.SUCCESS)
                .errorCode(ErrorCodes.EMPTY)
                .errorMessage(ErrorMessages.EMPTY)
                .build();

        log.info("response created: {}", response);

        try {
            validationService.isValid(bindingResult);
            validationService.checkSupported(request);

            response.setAnnualBonus(annualBonusService.calculate(request.getPosition(),
                    request.getSalary(), request.getBonus(), request.getWorkDays()));
            log.info("response modified (annualBonus): {}", response);

            request.setSystemTime(DateTimeUtil.getCustomFormat().format(receivedTime));
            log.info("request modified (systemTime = time received by Service 1): {}", request);

            modifySourceRequestService.modify(request);
            modifySystemNameRequestService.modify(request);
        } catch (ValidationFailedException e) {
            log.error("validation failed: {}", e.getMessage());
            return failed(response, ErrorCodes.VALIDATION_EXCEPTION, ErrorMessages.VALIDATION, HttpStatus.BAD_REQUEST);
        } catch (UnsupportedCodeException e) {
            log.error("unsupported code: {}", e.getMessage());
            return failed(response, ErrorCodes.UNSUPPORTED_EXCEPTION, ErrorMessages.UNSUPPORTED, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            log.error("unknown exception: {}", e.getMessage());
            return failed(response, ErrorCodes.UNKNOWN_EXCEPTION, ErrorMessages.UNKNOWN, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        modifyResponseService.modify(response);

        log.info("return {}: {}", HttpStatus.OK, response);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    private ResponseEntity<Response> failed(Response response, ErrorCodes errorCode,
                                            ErrorMessages errorMessage, HttpStatus status) {
        response.setCode(Codes.FAILED);
        response.setErrorCode(errorCode);
        response.setErrorMessage(errorMessage);

        log.info("response changed, return {}: {}", status, response);
        return new ResponseEntity<>(response, status);
    }
}
