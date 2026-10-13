package ru.lysenko.MySecondTestAppSpringBoot.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import ru.lysenko.MySecondTestAppSpringBoot.model.Response;
import ru.lysenko.MySecondTestAppSpringBoot.util.DateTimeUtil;

import java.util.Date;

@Slf4j
@Service
@Qualifier("ModifySystemTimeResponseService")
public class ModifySystemTimeResponseService
        implements ModifyResponseService {

    @Override
    public Response modify(Response response) {

        log.info("response before modify: {}", response);

        response.setSystemTime(DateTimeUtil.getCustomFormat()
                .format(new Date()));

        log.info("response after modify (systemTime): {}", response);

        return response;
    }
}
