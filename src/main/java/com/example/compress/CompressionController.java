package com.example.compress;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.*;

@RestController
public class CompressionController {

    private final CompressionService service = new CompressionService();

    @GetMapping("/benchmark")
    public Map<String, Object> benchmark() {
        return service.runBenchmarks();
    }
}
