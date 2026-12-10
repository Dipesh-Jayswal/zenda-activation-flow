package com.zenda.activation.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.zenda.activation.dto.DashboardResponse;
import com.zenda.activation.entity.Activation;
import com.zenda.activation.entity.ActivationStatus;
import com.zenda.activation.entity.FeeDetail;
import com.zenda.activation.entity.School;
import com.zenda.activation.entity.Student;
import com.zenda.activation.exception.ResourceNotFoundException;
import com.zenda.activation.mapper.DashboardMapper;
import com.zenda.activation.repository.ActivationRepository;
import com.zenda.activation.repository.FeeDetailRepository;
import com.zenda.activation.repository.StudentRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DashboardServiceImplTest {

    @Mock
    private StudentRepository studentRepository;
    @Mock
    private FeeDetailRepository feeDetailRepository;
    @Mock
    private ActivationRepository activationRepository;

    private DashboardServiceImpl dashboardService;

    @BeforeEach
    void setUp() {
        dashboardService = new DashboardServiceImpl(
                studentRepository,
                feeDetailRepository,
                activationRepository,
                new DashboardMapper()
        );
    }

    @Test
    void getDashboardReturnsNotActivatedWhenNoActivationExists() {
        Student student = createSampleStudent();
        FeeDetail feeDetail = createSampleFeeDetail(student);

        when(studentRepository.findWithSchoolById(1L)).thenReturn(Optional.of(student));
        when(feeDetailRepository.findFirstByStudentIdAndActiveTrue(1L)).thenReturn(Optional.of(feeDetail));
        when(activationRepository.findByStudentIdAndFeeDetailId(1L, 1L)).thenReturn(Optional.empty());
        when(activationRepository.findByStudentId(1L)).thenReturn(Optional.empty());

        DashboardResponse response = dashboardService.getDashboardByStudentId(1L);

        assertThat(response.student().fullName()).isEqualTo("Jessica John Jones");
        assertThat(response.school().name()).isEqualTo("Beaconhouse International School");
        assertThat(response.feeDetails().annualFee()).isEqualByComparingTo("340000.00");
        assertThat(response.feeDetails().schoolId()).isEqualTo(1L);
        assertThat(response.feeDetails().offerCode()).isEqualTo("ZENDA-0PCT-1");
        assertThat(response.feeDetails().active()).isTrue();
        assertThat(response.activationStatus()).isEqualTo(ActivationStatus.NOT_ACTIVATED);
        assertThat(response.activatedAt()).isNull();
    }

    @Test
    void getDashboardReturnsActivatedWhenActivationExists() {
        Student student = createSampleStudent();
        FeeDetail feeDetail = createSampleFeeDetail(student);
        Activation activation = new Activation();
        activation.setStudent(student);
        activation.setStatus(ActivationStatus.ACTIVATED);
        activation.setActivatedAt(Instant.parse("2026-12-09T10:00:00Z"));

        when(studentRepository.findWithSchoolById(1L)).thenReturn(Optional.of(student));
        when(feeDetailRepository.findFirstByStudentIdAndActiveTrue(1L)).thenReturn(Optional.of(feeDetail));
        when(activationRepository.findByStudentIdAndFeeDetailId(1L, 1L)).thenReturn(Optional.of(activation));

        DashboardResponse response = dashboardService.getDashboardByStudentId(1L);

        assertThat(response.activationStatus()).isEqualTo(ActivationStatus.ACTIVATED);
        assertThat(response.activatedAt()).isEqualTo(Instant.parse("2026-12-09T10:00:00Z"));
    }

    @Test
    void getDashboardThrowsWhenStudentMissing() {
        when(studentRepository.findWithSchoolById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> dashboardService.getDashboardByStudentId(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private Student createSampleStudent() {
        School school = new School();
        school.setId(1L);
        school.setName("Beaconhouse International School");
        school.setCode("BIS-01");

        Student student = new Student();
        student.setId(1L);
        student.setFullName("Jessica John Jones");
        student.setGrade("FS1 Acacia");
        student.setSchool(school);
        return student;
    }

    private FeeDetail createSampleFeeDetail(Student student) {
        FeeDetail fee = new FeeDetail();
        fee.setId(1L);
        fee.setSchool(student.getSchool());
        fee.setStudent(student);
        fee.setAnnualFee(new BigDecimal("340000.00"));
        fee.setCurrency("INR");
        fee.setInterestRate(BigDecimal.ZERO);
        fee.setCreditLineLabel("pre-approved credit line");
        fee.setPromoHeadline("Now pay your fee monthly with @");
        fee.setOfferCode("ZENDA-0PCT-1");
        fee.setActive(true);
        return fee;
    }
}
