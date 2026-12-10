package com.zenda.activation.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.zenda.activation.dto.ActivationRequest;
import com.zenda.activation.dto.ActivationResponse;
import com.zenda.activation.dto.ActivationStatusResponse;
import com.zenda.activation.entity.Activation;
import com.zenda.activation.entity.ActivationStatus;
import com.zenda.activation.entity.Student;
import com.zenda.activation.exception.DuplicateActivationException;
import com.zenda.activation.exception.ResourceNotFoundException;
import com.zenda.activation.mapper.ActivationMapper;
import com.zenda.activation.repository.ActivationRepository;
import com.zenda.activation.repository.StudentRepository;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ActivationServiceImplTest {

    @Mock
    private StudentRepository studentRepository;
    @Mock
    private ActivationRepository activationRepository;

    private ActivationServiceImpl activationService;

    @BeforeEach
    void setUp() {
        activationService = new ActivationServiceImpl(
                studentRepository,
                activationRepository,
                new ActivationMapper()
        );
    }

    @Test
    void activatePersistsRecordAndReturnsActivatedResponse() {
        Student student = new Student();
        student.setId(1L);
        ActivationRequest request = new ActivationRequest(
                1L,
                "KRISHNA KUMAR SINGH",
                "+919876543210",
                "student@gmail.com",
                "ABCDE1234F"
        );

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(activationRepository.existsByStudentId(1L)).thenReturn(false);
        when(activationRepository.save(any(Activation.class))).thenAnswer(invocation -> {
            Activation saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        ActivationResponse response = activationService.activate(request);

        assertThat(response.activationId()).isEqualTo(10L);
        assertThat(response.studentId()).isEqualTo(1L);
        assertThat(response.status()).isEqualTo(ActivationStatus.ACTIVATED);
        assertThat(response.name()).isEqualTo("KRISHNA KUMAR SINGH");
        assertThat(student.getFullName()).isEqualTo("KRISHNA KUMAR SINGH");
        assertThat(response.activatedAt()).isNotNull();
        verify(activationRepository).save(any(Activation.class));
        verify(studentRepository).save(student);
    }

    @Test
    void activateThrowsDuplicateExceptionWhenAlreadyActivated() {
        Student student = new Student();
        student.setId(1L);
        ActivationRequest request = new ActivationRequest(
                1L,
                "KRISHNA KUMAR SINGH",
                "+919876543210",
                "student@gmail.com",
                "ABCDE1234F"
        );

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(activationRepository.existsByStudentId(1L)).thenReturn(true);

        assertThatThrownBy(() -> activationService.activate(request))
                .isInstanceOf(DuplicateActivationException.class);
        verify(activationRepository, never()).save(any());
    }

    @Test
    void activateThrowsResourceNotFoundWhenStudentMissing() {
        ActivationRequest request = new ActivationRequest(
                99L,
                "KRISHNA KUMAR SINGH",
                "+919876543210",
                "student@gmail.com",
                "ABCDE1234F"
        );
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> activationService.activate(request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getActivationStatusReturnsNotActivatedWhenAbsent() {
        when(studentRepository.existsById(1L)).thenReturn(true);
        when(activationRepository.findByStudentId(1L)).thenReturn(Optional.empty());

        ActivationStatusResponse status = activationService.getActivationStatus(1L);

        assertThat(status.activated()).isFalse();
        assertThat(status.status()).isEqualTo(ActivationStatus.NOT_ACTIVATED);
    }

    @Test
    void getActivationStatusReturnsActivatedWhenPresent() {
        Activation activation = new Activation();
        activation.setStatus(ActivationStatus.ACTIVATED);
        activation.setActivatedAt(Instant.now());

        when(studentRepository.existsById(1L)).thenReturn(true);
        when(activationRepository.findByStudentId(1L)).thenReturn(Optional.of(activation));

        ActivationStatusResponse status = activationService.getActivationStatus(1L);

        assertThat(status.activated()).isTrue();
        assertThat(status.status()).isEqualTo(ActivationStatus.ACTIVATED);
    }
}
