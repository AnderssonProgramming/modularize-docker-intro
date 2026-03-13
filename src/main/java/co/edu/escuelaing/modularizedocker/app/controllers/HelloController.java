package co.edu.escuelaing.modularizedocker.app.controllers;

import co.edu.escuelaing.modularizedocker.framework.annotations.GetMapping;
import co.edu.escuelaing.modularizedocker.framework.annotations.RequestParam;
import co.edu.escuelaing.modularizedocker.framework.annotations.RestController;

import java.util.concurrent.atomic.AtomicLong;

@RestController
public class HelloController {

    private static final String TEMPLATE = "Hello, %s!";
    private final AtomicLong counter = new AtomicLong();

    @GetMapping("/hello")
    public String hello() {
        long id = counter.incrementAndGet();
        return "{" + "\"id\":" + id + ",\"content\":\"Hello World!\"}";
    }

    @GetMapping("/greeting")
    public String greeting(@RequestParam(value = "name", defaultValue = "World") String name) {
        long id = counter.incrementAndGet();
        String content = String.format(TEMPLATE, name);
        return "{" + "\"id\":" + id + ",\"content\":\"" + content + "\"}";
    }
}
