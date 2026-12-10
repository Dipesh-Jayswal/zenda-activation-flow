package com.zenda.activation.service;

import com.zenda.activation.dto.ActivationRequest;
import com.zenda.activation.dto.ActivationResponse;
import com.zenda.activation.dto.ActivationStatusResponse;

public interface ActivationService {

    ActivationResponse activate(ActivationRequest request);

    ActivationStatusResponse getActivationStatus(Long studentId);
}
