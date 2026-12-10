package com.zenda.activation.mapper;

import com.zenda.activation.dto.ActivationRequest;
import com.zenda.activation.dto.ActivationResponse;
import com.zenda.activation.dto.ActivationStatusResponse;
import com.zenda.activation.entity.Activation;
import com.zenda.activation.entity.ActivationStatus;
import com.zenda.activation.entity.FeeDetail;
import com.zenda.activation.entity.Student;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class ActivationMapper {

    public Activation toEntity(
            ActivationRequest request,
            Student student,
            FeeDetail feeDetail,
            String encryptedPan
    ) {
        Activation activation = new Activation();
        activation.setStudent(student);
        activation.setFeeDetail(feeDetail);
        activation.setNameAsPerPan(request.name().trim());
        activation.setPhone(request.phone().trim());
        activation.setEmail(request.email().trim().toLowerCase());
        activation.setPan(encryptedPan);
        activation.setStatus(ActivationStatus.ACTIVATED);
        activation.setActivatedAt(Instant.now());
        return activation;
    }

    public ActivationResponse toActivationResponse(Activation activation) {
        Long feeDetailId = activation.getFeeDetail() != null ? activation.getFeeDetail().getId() : null;
        return new ActivationResponse(
                activation.getId(),
                activation.getStudent().getId(),
                feeDetailId,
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
                        activation.getFeeDetail() != null ? activation.getFeeDetail().getId() : null,
                        activation.getStatus() == ActivationStatus.ACTIVATED,
                        activation.getStatus(),
                        activation.getActivatedAt()
                ))
                .orElseGet(() -> new ActivationStatusResponse(
                        studentId,
                        null,
                        false,
                        ActivationStatus.NOT_ACTIVATED,
                        null
                ));
    }
}
