package com.zenda.activation.mapper;

import com.zenda.activation.dto.DashboardResponse;
import com.zenda.activation.dto.FeeDetailDto;
import com.zenda.activation.dto.SchoolDto;
import com.zenda.activation.dto.StudentDto;
import com.zenda.activation.entity.Activation;
import com.zenda.activation.entity.ActivationStatus;
import com.zenda.activation.entity.FeeDetail;
import com.zenda.activation.entity.School;
import com.zenda.activation.entity.Student;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class DashboardMapper {

    public DashboardResponse toDashboardResponse(
            Student student,
            FeeDetail feeDetail,
            Optional<Activation> activationOpt
    ) {
        School school = student.getSchool();
        StudentDto studentDto = new StudentDto(
                student.getId(),
                student.getFullName(),
                student.getGrade(),
                student.getAvatarUrl()
        );
        SchoolDto schoolDto = new SchoolDto(
                school.getId(),
                school.getName(),
                school.getCode(),
                school.getLogoUrl()
        );
        Long schoolId = feeDetail.getSchool() != null
                ? feeDetail.getSchool().getId()
                : (school != null ? school.getId() : null);
        FeeDetailDto feeDto = new FeeDetailDto(
                feeDetail.getId(),
                schoolId,
                feeDetail.getAnnualFee(),
                feeDetail.getCurrency(),
                feeDetail.getInterestRate(),
                feeDetail.getCreditLineLabel(),
                feeDetail.getPromoHeadline(),
                feeDetail.getOfferCode(),
                feeDetail.getBannerImageUrl(),
                feeDetail.isActive()
        );
        ActivationStatus status = activationOpt
                .map(Activation::getStatus)
                .orElse(ActivationStatus.NOT_ACTIVATED);
        Instant activatedAt = activationOpt
                .map(Activation::getActivatedAt)
                .orElse(null);

        return new DashboardResponse(studentDto, schoolDto, feeDto, status, activatedAt);
    }
}
