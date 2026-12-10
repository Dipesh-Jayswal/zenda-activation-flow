package com.zenda.activation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zenda.activation.dto.ActivationRequest;
import com.zenda.activation.entity.Activation;
import com.zenda.activation.entity.FeeDetail;
import com.zenda.activation.entity.School;
import com.zenda.activation.entity.Student;
import com.zenda.activation.repository.ActivationRepository;
import com.zenda.activation.repository.FeeDetailRepository;
import com.zenda.activation.repository.SchoolRepository;
import com.zenda.activation.repository.StudentRepository;
import com.zenda.activation.security.PanEncryptionService;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ActivationPersistenceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SchoolRepository schoolRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private FeeDetailRepository feeDetailRepository;

    @Autowired
    private ActivationRepository activationRepository;

    @Autowired
    private PanEncryptionService panEncryptionService;

    private Long studentId;
    private Long feeDetailId;

    @BeforeEach
    void setUp() {
        activationRepository.deleteAll();
        feeDetailRepository.deleteAll();
        studentRepository.deleteAll();
        schoolRepository.deleteAll();

        School school = new School();
        school.setName("Beaconhouse International School");
        school.setCode("BIS-TEST-01");
        school.setActive(true);
        school = schoolRepository.save(school);

        Student student = new Student();
        student.setSchool(school);
        student.setFullName("Jessica John Jones");
        student.setGrade("FS1 Acacia");
        student = studentRepository.save(student);

        FeeDetail fee = new FeeDetail();
        fee.setSchool(school);
        fee.setStudent(student);
        fee.setAnnualFee(new BigDecimal("340000.00"));
        fee.setCurrency("INR");
        fee.setInterestRate(BigDecimal.ZERO);
        fee.setCreditLineLabel("pre-approved credit line");
        fee.setPromoHeadline("Now pay your fee monthly with @");
        fee.setOfferCode("ZENDA-0PCT-1");
        fee.setActive(true);
        fee = feeDetailRepository.save(fee);

        studentId = student.getId();
        feeDetailId = fee.getId();
    }

    @Test
    void fullActivationFlowPersistsEncryptedPanStatusAndRejectsDuplicates() throws Exception {
        mockMvc.perform(get("/api/dashboard/" + studentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activationStatus").value("NOT_ACTIVATED"))
                .andExpect(jsonPath("$.feeDetails.id").value(feeDetailId))
                .andExpect(jsonPath("$.feeDetails.active").value(true));

        ActivationRequest request = new ActivationRequest(
                studentId,
                feeDetailId,
                "KRISHNA KUMAR SINGH",
                "+918329230391",
                "xyz@gmail.com",
                "EEAPS6789R"
        );

        mockMvc.perform(post("/api/activations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ACTIVATED"))
                .andExpect(jsonPath("$.feeDetailId").value(feeDetailId))
                .andExpect(jsonPath("$.pan").doesNotExist());

        assertThat(activationRepository.existsByStudentIdAndFeeDetailId(studentId, feeDetailId)).isTrue();
        Activation persisted = activationRepository.findByStudentId(studentId).orElseThrow();
        assertThat(persisted.getPan()).startsWith("ENC:v1:");
        assertThat(persisted.getPan()).isNotEqualTo("EEAPS6789R");
        assertThat(panEncryptionService.decrypt(persisted.getPan())).isEqualTo("EEAPS6789R");

        mockMvc.perform(get("/api/activations/" + studentId + "/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activated").value(true))
                .andExpect(jsonPath("$.status").value("ACTIVATED"));

        mockMvc.perform(get("/api/dashboard/" + studentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activationStatus").value("ACTIVATED"))
                .andExpect(jsonPath("$.student.fullName").value("KRISHNA KUMAR SINGH"));

        mockMvc.perform(post("/api/activations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }
}
