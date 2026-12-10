package com.zenda.activation.service.impl;

import com.zenda.activation.dto.ActivationRequest;
import com.zenda.activation.dto.ActivationResponse;
import com.zenda.activation.dto.ActivationStatusResponse;
import com.zenda.activation.entity.Activation;
import com.zenda.activation.entity.Student;
import com.zenda.activation.exception.DuplicateActivationException;
import com.zenda.activation.exception.ResourceNotFoundException;
import com.zenda.activation.mapper.ActivationMapper;
import com.zenda.activation.repository.ActivationRepository;
import com.zenda.activation.repository.StudentRepository;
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
    private final ActivationRepository activationRepository;
    private final ActivationMapper activationMapper;

    public ActivationServiceImpl(
            StudentRepository studentRepository,
            ActivationRepository activationRepository,
            ActivationMapper activationMapper
    ) {
        this.studentRepository = studentRepository;
        this.activationRepository = activationRepository;
        this.activationMapper = activationMapper;
    }

    @Override
    @Transactional
    public ActivationResponse activate(ActivationRequest request) {
        Long studentId = request.studentId();
        log.info("Processing credit-line activation request for studentId={}", studentId);

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));

        if (activationRepository.existsByStudentId(studentId)) {
            log.warn("Rejected duplicate activation for studentId={}", studentId);
            throw new DuplicateActivationException("Credit line is already activated for student id: " + studentId);
        }

        Activation entity = activationMapper.toEntity(request, student);
        Activation saved = activationRepository.save(entity);
        student.setFullName(saved.getNameAsPerPan());
        studentRepository.save(student);

        log.info("Completed credit-line activation for studentId={}, activationId={}", studentId, saved.getId());
        return activationMapper.toActivationResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ActivationStatusResponse getActivationStatus(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found with id: " + studentId);
        }

        Optional<Activation> activation = activationRepository.findByStudentId(studentId);
        return activationMapper.toStatusResponse(studentId, activation);
    }
}
