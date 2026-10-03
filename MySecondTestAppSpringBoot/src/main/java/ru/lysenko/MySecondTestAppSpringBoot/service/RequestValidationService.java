package ru.lysenko.MySecondTestAppSpringBoot.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import ru.lysenko.MySecondTestAppSpringBoot.exception.UnsupportedCodeException;
import ru.lysenko.MySecondTestAppSpringBoot.exception.ValidationFailedException;
import ru.lysenko.MySecondTestAppSpringBoot.model.Request;

@Slf4j
@Service
public class RequestValidationService implements ValidationService {

    private static final String UNSUPPORTED_UID = "123";

    @Override
    public void isValid(BindingResult bindingResult) throws ValidationFailedException {
        if (bindingResult.hasErrors()) {
            for (FieldError error : bindingResult.getFieldErrors()) {
                log.error("bindingResult error: field '{}', rejected value '{}', message: {}",
                        error.getField(), error.getRejectedValue(), error.getDefaultMessage());
            }
            log.error("throw ValidationFailedException");
            throw new ValidationFailedException(bindingResult.getFieldError().toString());
        }
    }

    @Override
    public void checkSupported(Request request) throws UnsupportedCodeException {
        if (UNSUPPORTED_UID.equals(request.getUid())) {
            log.error("throw UnsupportedCodeException: uid {} не поддерживается", UNSUPPORTED_UID);
            throw new UnsupportedCodeException("uid " + UNSUPPORTED_UID + " не поддерживается");
        }
    }
}
