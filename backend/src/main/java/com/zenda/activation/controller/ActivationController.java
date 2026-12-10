package com.zenda.activation.controller;

import com.zenda.activation.dto.ActivationRequest;
import com.zenda.activation.dto.ActivationResponse;
import com.zenda.activation.dto.ActivationStatusResponse;
import com.zenda.activation.service.ActivationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/activations")
public class ActivationController {

    private final ActivationService activationService;

    public ActivationController(ActivationService activationService) {
        this.activationService = activationService;
    }

    @PostMapping
    public ResponseEntity<ActivationResponse> activate(@Valid @RequestBody ActivationRequest request) {
        ActivationResponse response = activationService.activate(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{studentId}/status")
    public ResponseEntity<ActivationStatusResponse> getStatus(@PathVariable Long studentId) {
        return ResponseEntity.ok(activationService.getActivationStatus(studentId));
    }
}
