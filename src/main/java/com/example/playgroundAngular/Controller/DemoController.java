package com.example.playgroundAngular.Controller;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/demo")
public class DemoController {

    @GetMapping("/401")
    public ResponseEntity<Map<String, String>> unauthorizedDemo() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                        "error", "Unauthorized",
                        "message", "Authentication is required"
                ));
    }

    @GetMapping("/403")
    public ResponseEntity<Map<String, String>> forbiddenDemo() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of(
                        "error", "Forbidden",
                        "message", "You do not have permission to access this resource"
                ));
    }

    @GetMapping("/500")
    public ResponseEntity<Map<String, String>> internalServerErrorDemo() {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "error", "Internal Server Error",
                        "message", "Unexpected error"
                ));
    }
}