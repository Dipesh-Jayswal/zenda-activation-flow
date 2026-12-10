package com.zenda.activation.service.impl;

import com.zenda.activation.dto.ActivationRequest;
import com.zenda.activation.dto.ActivationResponse;
import com.zenda.activation.dto.ActivationStatusResponse;
import com.zenda.activation.entity.Activation;
import com.zenda.activation.entity.FeeDetail;
import com.zenda.activation.entity.Student;
import com.zenda.activation.exception.DuplicateActivationException;
import com.zenda.activation.exception.ResourceNotFoundException;
import com.zenda.activation.mapper.ActivationMapper;
import com.zenda.activation.repository.ActivationRepository;
import com.zenda.activation.repository.FeeDetailRepository;
import com.zenda.activation.repository.StudentRepository;
import com.zenda.activation.security.PanEncryptionService;
import com.zenda.activation.service.ActivationService;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ActivationServiceImpl implements ActivationService {

    private static final Logger log = LoggerFactory.getLogger(ActivationServiceImpl.class);

    private final StudentRepository studentRepository;
    private final FeeDetailRepository feeDetailRepository;
    private final ActivationRepository activationRepository;
    private final ActivationMapper activationMapper;
    private final PanEncryptionService panEncryptionService;

    public ActivationServiceImpl(
            StudentRepository studentRepository,
            FeeDetailRepository feeDetailRepository,
            ActivationRepository activationRepository,
            ActivationMapper activationMapper,
            PanEncryptionService panEncryptionService
    ) {
        this.studentRepository = studentRepository;
        this.feeDetailRepository = feeDetailRepository;
        this.activationRepository = activationRepository;
        this.activationMapper = activationMapper;
        this.panEncryptionService = panEncryptionService;
    }

    @Override
    @Transactional
    public ActivationResponse activate(ActivationRequest request) {
        Long studentId = request.studentId();
        log.info("Processing credit-line activation request for studentId={}", studentId);

        Student student = studentRepository.findWithSchoolById(studentId)
                .or(() -> studentRepository.findById(studentId))
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));

        FeeDetail feeDetail = resolveActiveFeeOffer(student, request.feeDetailId());

        if (activationRepository.existsByStudentIdAndFeeDetailId(studentId, feeDetail.getId())
                || activationRepository.existsByStudentId(studentId)) {
            log.warn("Rejected duplicate activation for studentId={}, feeDetailId={}", studentId, feeDetail.getId());
            throw new DuplicateActivationException("Credit line is already activated for student id: " + studentId);
        }

        String encryptedPan = panEncryptionService.encrypt(request.pan());
        Activation entity = activationMapper.toEntity(request, student, feeDetail, encryptedPan);
        Activation saved = activationRepository.save(entity);
        student.setFullName(saved.getNameAsPerPan());
        studentRepository.save(student);

        log.info(
                "Completed credit-line activation for studentId={}, feeDetailId={}, activationId={}",
                studentId,
                feeDetail.getId(),
                saved.getId()
        );
        return activationMapper.toActivationResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ActivationStatusResponse getActivationStatus(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found with id: " + studentId);
        }

        Optional<Activation> activation = feeDetailRepository.findFirstByStudentIdAndActiveTrue(studentId)
                .flatMap(fee -> activationRepository.findByStudentIdAndFeeDetailId(studentId, fee.getId()))
                .or(() -> activationRepository.findByStudentId(studentId));
        return activationMapper.toStatusResponse(studentId, activation);
    }

    private FeeDetail resolveActiveFeeOffer(Student student, Long requestedFeeDetailId) {
        if (requestedFeeDetailId != null) {
            FeeDetail feeDetail = feeDetailRepository.findById(requestedFeeDetailId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Fee offer not found with id: " + requestedFeeDetailId));
            if (!feeDetail.isActive()) {
                throw new ResourceNotFoundException("Fee offer is inactive with id: " + requestedFeeDetailId);
            }
            if (student.getSchool() != null
                    && feeDetail.getSchool() != null
                    && !feeDetail.getSchool().getId().equals(student.getSchool().getId())) {
                throw new ResourceNotFoundException(
                        "Fee offer " + requestedFeeDetailId + " does not belong to student's school");
            }
            return feeDetail;
        }

        return feeDetailRepository.findFirstByStudentIdAndActiveTrue(student.getId())
                .or(() -> {
                    Long schoolId = student.getSchool() != null ? student.getSchool().getId() : null;
                    return schoolId != null
                            ? feeDetailRepository.findFirstBySchoolIdAndActiveTrueOrderByIdAsc(schoolId)
                            : Optional.empty();
                })
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active fee offer not found for student id: " + student.getId()));
    }
}
