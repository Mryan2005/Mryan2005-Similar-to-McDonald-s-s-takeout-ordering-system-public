package top.takeoutorderingsystem.backend.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Ping {

    @GetMapping("/test/ping")
    public String ping() {
        return "pong";
    }
}
