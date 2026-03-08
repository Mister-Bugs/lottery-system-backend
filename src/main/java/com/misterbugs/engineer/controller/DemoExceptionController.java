package com.misterbugs.engineer.controller;

import com.misterbugs.engineer.common.ErrorCode;
import com.misterbugs.engineer.exception.BusinessException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Demo")
@RestController
@RequestMapping("/api/demo")
@Validated
public class DemoExceptionController {

    @Operation(summary = "Throw business exception", description = "Demo endpoint for BusinessException")
    @GetMapping("/business-error")
    public String businessError() {
        throw new BusinessException(ErrorCode.NOT_FOUND, "demo resource not found");
    }

    @Operation(summary = "Throw bad request", description = "Demo endpoint for validation and IllegalArgumentException")
    @GetMapping("/bad-request")
    public String badRequest(@RequestParam @NotBlank(message = "name must not be blank") String name) {
        if ("x".equalsIgnoreCase(name)) {
            throw new IllegalArgumentException("name x is not allowed");
        }
        return "ok";
    }
}
