package com.zenda.activation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zenda.activation.dto.ActivationRequest;
import com.zenda.activation.dto.ActivationResponse;
import com.zenda.activation.dto.ActivationStatusResponse;
import com.zenda.activation.dto.DashboardResponse;
import com.zenda.activation.dto.FeeDetailDto;
import com.zenda.activation.dto.SchoolDto;
import com.zenda.activation.dto.StudentDto;
import com.zenda.activation.entity.ActivationStatus;
import com.zenda.activation.exception.DuplicateActivationException;
import com.zenda.activation.exception.ResourceNotFoundException;
import com.zenda.activation.service.ActivationService;
import com.zenda.activation.service.DashboardService;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = {DashboardController.class, ActivationController.class})
class ActivationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DashboardService dashboardService;

    @MockBean
    private ActivationService activationService;

    @Test
    void getDashboardReturns200WithPayload() throws Exception {
        DashboardResponse dashboard = new DashboardResponse(
                new StudentDto(1L, "Jessica John Jones", "FS1 Acacia", "assets/images/student-avatar.png"),
                new SchoolDto(1L, "Beaconhouse International School", "BIS-01", "assets/images/school-logo.svg"),
                new FeeDetailDto(1L, 1L, new BigDecimal("340000.00"), "INR", BigDecimal.ZERO,
                        "pre-approved credit line", "Now pay your fee monthly with @", "ZENDA-0PCT-1", null, true),
                ActivationStatus.NOT_ACTIVATED,
                null
        );
        when(dashboardService.getDashboardByStudentId(1L)).thenReturn(dashboard);

        mockMvc.perform(get("/api/dashboard/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.student.fullName").value("Jessica John Jones"))
                .andExpect(jsonPath("$.school.name").value("Beaconhouse International School"))
                .andExpect(jsonPath("$.feeDetails.annualFee").value(340000.00))
                .andExpect(jsonPath("$.feeDetails.offerCode").value("ZENDA-0PCT-1"))
                .andExpect(jsonPath("$.feeDetails.active").value(true))
                .andExpect(jsonPath("$.activationStatus").value("NOT_ACTIVATED"));
    }

    @Test
    void getDashboardReturns404WhenStudentNotFound() throws Exception {
        when(dashboardService.getDashboardByStudentId(999L))
                .thenThrow(new ResourceNotFoundException("Student not found with id: 999"));

        mockMvc.perform(get("/api/dashboard/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void postActivationReturns201WhenValid() throws Exception {
        ActivationRequest request = new ActivationRequest(
                1L, 1L, "KRISHNA KUMAR SINGH", "+919876543210", "student@gmail.com", "ABCDE1234F"
        );
        ActivationResponse response = new ActivationResponse(
                1L, 1L, 1L, ActivationStatus.ACTIVATED, Instant.now(), "KRISHNA KUMAR SINGH",
                "Credit line activated successfully"
        );
        when(activationService.activate(any(ActivationRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/activations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ACTIVATED"))
                .andExpect(jsonPath("$.name").value("KRISHNA KUMAR SINGH"))
                .andExpect(jsonPath("$.studentId").value(1))
                .andExpect(jsonPath("$.feeDetailId").value(1))
                .andExpect(jsonPath("$.pan").doesNotExist());
    }

    @Test
    void postActivationReturns400ForInvalidPhoneEmailPanAndName() throws Exception {
        ActivationRequest invalid = new ActivationRequest(
                1L, "KRISHNA@123", "9876543210", "user@example.in", "INVALIDPAN"
        );

        mockMvc.perform(post("/api/activations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.phone").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.pan").exists());
    }

    @Test
    void postActivationReturns400WhenRequiredFieldsMissing() throws Exception {
        mockMvc.perform(post("/api/activations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.studentId").exists())
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.phone").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.pan").exists());
    }

    @Test
    void postActivationReturns409OnDuplicateActivation() throws Exception {
        ActivationRequest request = new ActivationRequest(
                1L, "KRISHNA KUMAR SINGH", "+919876543210", "student@gmail.com", "ABCDE1234F"
        );
        when(activationService.activate(any(ActivationRequest.class)))
                .thenThrow(new DuplicateActivationException("Credit line is already activated"));

        mockMvc.perform(post("/api/activations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void getStatusReturns200() throws Exception {
        when(activationService.getActivationStatus(1L))
                .thenReturn(new ActivationStatusResponse(1L, 1L, true, ActivationStatus.ACTIVATED, Instant.now()));

        mockMvc.perform(get("/api/activations/1/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activated").value(true))
                .andExpect(jsonPath("$.feeDetailId").value(1))
                .andExpect(jsonPath("$.status").value("ACTIVATED"));
    }
}
