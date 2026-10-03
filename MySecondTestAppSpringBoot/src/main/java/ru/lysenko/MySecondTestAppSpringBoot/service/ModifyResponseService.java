package ru.lysenko.MySecondTestAppSpringBoot.service;

import org.springframework.stereotype.Service;
import ru.lysenko.MySecondTestAppSpringBoot.model.Response;

@Service
public interface ModifyResponseService {

    Response modify(Response response);

}
