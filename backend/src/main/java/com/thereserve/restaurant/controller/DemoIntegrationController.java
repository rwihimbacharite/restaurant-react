package com.thereserve.restaurant.controller;

import com.thereserve.restaurant.dto.DemoIntegrationRequest;
import com.thereserve.restaurant.dto.DemoIntegrationResponse;
import com.thereserve.restaurant.service.DemoIntegrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/sandbox")
public class DemoIntegrationController {
    private final DemoIntegrationService integrationService;

    public DemoIntegrationController(DemoIntegrationService integrationService) {
        this.integrationService = integrationService;
    }

    @GetMapping("/events")
    public List<DemoIntegrationResponse> getEvents() {
        return integrationService.getEvents();
    }

    @PostMapping("/{channel}")
    @ResponseStatus(HttpStatus.CREATED)
    public DemoIntegrationResponse simulate(@PathVariable String channel,
                                             @Valid @RequestBody DemoIntegrationRequest request,
                                             Authentication authentication) {
        return integrationService.simulate(channel, request, authentication.getName());
    }
}
