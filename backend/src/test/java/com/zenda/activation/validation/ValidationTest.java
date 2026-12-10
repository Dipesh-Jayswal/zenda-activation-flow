package com.zenda.activation.validation;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ValidationTest {

    private final PhoneValidator phoneValidator = new PhoneValidator();
    private final EmailComValidator emailValidator = new EmailComValidator();
    private final PanValidator panValidator = new PanValidator();
    private final NameValidator nameValidator = new NameValidator();

    @ParameterizedTest
    @ValueSource(strings = {"+919876543210", "+918329230391", "+910000000000"})
    void phoneShouldAcceptValidIndianMobileNumbers(String phone) {
        assertThat(phoneValidator.isValid(phone, null)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "9876543210",
            "+91987654321",
            "+9198765432101",
            "+9198765abcde",
            "+91 9876543210",
            "+14155552671"
    })
    void phoneShouldRejectInvalidFormats(String phone) {
        assertThat(phoneValidator.isValid(phone, null)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"user@gmail.com", "dipesh@example.com", "student.name+1@zenda.com"})
    void emailShouldAcceptValidDotComAddresses(String email) {
        assertThat(emailValidator.isValid(email, null)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"user@gmail", "user@example.in", "invalid-email", "user@.com", "user@site..com"})
    void emailShouldRejectNonDotComOrMalformedAddresses(String email) {
        assertThat(emailValidator.isValid(email, null)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"ABCDE1234F", "EEAPS6789R"})
    void panShouldAcceptValidFormat(String pan) {
        assertThat(panValidator.isValid(pan, null)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"abcde1234f", "ABCD1234F", "ABCDE123F", "12345ABCDE", "ABCDE12345"})
    void panShouldRejectInvalidFormat(String pan) {
        assertThat(panValidator.isValid(pan, null)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"KRISHNA KUMAR SINGH", "Jessica John Jones", "Aarav"})
    void nameShouldAcceptLettersAndSpaces(String name) {
        assertThat(nameValidator.isValid(name, null)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"KRISHNA@SINGH", "John_Doe", "Jane-123", "User$Name", "Name123"})
    void nameShouldRejectSpecialCharactersAndDigits(String name) {
        assertThat(nameValidator.isValid(name, null)).isFalse();
    }

    @Test
    void validatorsDeferBlankChecksToNotBlankAnnotation() {
        assertThat(phoneValidator.isValid(null, null)).isTrue();
        assertThat(emailValidator.isValid("  ", null)).isTrue();
        assertThat(panValidator.isValid("", null)).isTrue();
        assertThat(nameValidator.isValid("  ", null)).isTrue();
    }
}
