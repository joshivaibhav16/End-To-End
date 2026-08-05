package com.aws.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@RestController
public class HelloController {

    @GetMapping("/hello")
    public String hello() {
        return "Hello AWS Application Demo";
    }

    /**
     * Demo-only endpoint that keeps one request busy on the CPU. It exists to
     * make CPU-based autoscaling easy to demonstrate without changing normal
     * application traffic.
     */
    @GetMapping("/load/cpu")
    public Map<String, Object> cpuLoad(
            @RequestParam(defaultValue = "1000") long durationMs) {
        if (durationMs < 1 || durationMs > 30_000) {
            throw new ResponseStatusException(BAD_REQUEST,
                    "durationMs must be between 1 and 30000");
        }

        long deadline = System.nanoTime() + durationMs * 1_000_000;
        long iterations = 0;
        double value = 1.0;
        while (System.nanoTime() < deadline) {
            value = Math.sqrt(value + 1.23456789);
            if (value > 10_000) {
                value = 1.0;
            }
            iterations++;
        }

        return Map.of("durationMs", durationMs, "iterations", iterations);
    }
}
