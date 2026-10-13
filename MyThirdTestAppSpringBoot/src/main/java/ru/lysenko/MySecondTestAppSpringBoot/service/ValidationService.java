package ru.lysenko.MySecondTestAppSpringBoot.service;

import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;
import ru.lysenko.MySecondTestAppSpringBoot.exception.UnsupportedCodeException;
import ru.lysenko.MySecondTestAppSpringBoot.exception.ValidationFailedException;
import ru.lysenko.MySecondTestAppSpringBoot.model.Request;

@Service
public interface ValidationService {

    void isValid(BindingResult bindingResult) throws ValidationFailedException;

    void checkSupported(Request request) throws UnsupportedCodeException;
}
