package com.zenda.activation.service.impl;

import com.zenda.activation.dto.DashboardResponse;
import com.zenda.activation.entity.Activation;
import com.zenda.activation.entity.FeeDetail;
import com.zenda.activation.entity.Student;
import com.zenda.activation.exception.ResourceNotFoundException;
import com.zenda.activation.mapper.DashboardMapper;
import com.zenda.activation.repository.ActivationRepository;
import com.zenda.activation.repository.FeeDetailRepository;
import com.zenda.activation.repository.StudentRepository;
import com.zenda.activation.service.DashboardService;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardServiceImpl implements DashboardService {

    private static final Logger log = LoggerFactory.getLogger(DashboardServiceImpl.class);

    private final StudentRepository studentRepository;
    private final FeeDetailRepository feeDetailRepository;
    private final ActivationRepository activationRepository;
    private final DashboardMapper dashboardMapper;

    public DashboardServiceImpl(
            StudentRepository studentRepository,
            FeeDetailRepository feeDetailRepository,
            ActivationRepository activationRepository,
            DashboardMapper dashboardMapper
    ) {
        this.studentRepository = studentRepository;
        this.feeDetailRepository = feeDetailRepository;
        this.activationRepository = activationRepository;
        this.dashboardMapper = dashboardMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse getDashboardByStudentId(Long studentId) {
        log.info("Fetching dashboard for studentId={}", studentId);

        Student student = studentRepository.findWithSchoolById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));

        FeeDetail feeDetail = feeDetailRepository.findFirstByStudentIdAndActiveTrue(studentId)
                .or(() -> feeDetailRepository.findFirstBySchoolIdAndActiveTrueOrderByIdAsc(student.getSchool().getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Active fee offer not found for student id: " + studentId));

        Optional<Activation> activation = activationRepository
                .findByStudentIdAndFeeDetailId(studentId, feeDetail.getId())
                .or(() -> activationRepository.findByStudentId(studentId));
        return dashboardMapper.toDashboardResponse(student, feeDetail, activation);
    }
}
