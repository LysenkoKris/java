package ru.education.springmvc;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;

@RestController
public class TaskController {

    private static final String TEXT_UTF8 = MediaType.TEXT_PLAIN_VALUE + ";charset=UTF-8";

    @GetMapping(value = "/about", produces = TEXT_UTF8)
    public String about() {
        return "Кристина Лысенко, РИМ-250950";
    }

    @GetMapping(value = "/time", produces = TEXT_UTF8)
    public String time() {
        return OffsetDateTime.now().toString();
    }

    @GetMapping(value = "/square", produces = TEXT_UTF8)
    public String square(@RequestParam(name = "value") int value) {
        return Long.toString((long) value * value);
    }

    @GetMapping(value = "/length", produces = TEXT_UTF8)
    public String length(@RequestParam(name = "text") String text) {
        return Integer.toString(text.length());
    }

    @GetMapping(value = "/uppercase", produces = TEXT_UTF8)
    public String uppercase(@RequestParam(name = "text") String text) {
        return text.toUpperCase();
    }

    @GetMapping(value = "/repeat", produces = TEXT_UTF8)
    public String repeat(
            @RequestParam(name = "text") String text,
            @RequestParam(name = "count") int count) {
        return text.repeat(count);
    }
}
