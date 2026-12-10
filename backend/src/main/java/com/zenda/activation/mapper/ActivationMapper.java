package com.zenda.activation.mapper;

import com.zenda.activation.dto.ActivationRequest;
import com.zenda.activation.dto.ActivationResponse;
import com.zenda.activation.dto.ActivationStatusResponse;
import com.zenda.activation.entity.Activation;
import com.zenda.activation.entity.ActivationStatus;
import com.zenda.activation.entity.Student;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class ActivationMapper {

    public Activation toEntity(ActivationRequest request, Student student) {
        Activation activation = new Activation();
        activation.setStudent(student);
        activation.setNameAsPerPan(request.name().trim());
        activation.setPhone(request.phone().trim());
        activation.setEmail(request.email().trim().toLowerCase());
        activation.setPan(request.pan().trim().toUpperCase());
        activation.setStatus(ActivationStatus.ACTIVATED);
        activation.setActivatedAt(Instant.now());
        return activation;
    }

    public ActivationResponse toActivationResponse(Activation activation) {
        return new ActivationResponse(
                activation.getId(),
                activation.getStudent().getId(),
                activation.getStatus(),
                activation.getActivatedAt(),
                activation.getNameAsPerPan(),
                "Credit line activated successfully"
        );
    }

    public ActivationStatusResponse toStatusResponse(Long studentId, Optional<Activation> activationOpt) {
        return activationOpt
                .map(activation -> new ActivationStatusResponse(
                        studentId,
                        activation.getStatus() == ActivationStatus.ACTIVATED,
                        activation.getStatus(),
                        activation.getActivatedAt()
                ))
                .orElseGet(() -> new ActivationStatusResponse(
                        studentId,
                        false,
                        ActivationStatus.NOT_ACTIVATED,
                        null
                ));
    }
}
