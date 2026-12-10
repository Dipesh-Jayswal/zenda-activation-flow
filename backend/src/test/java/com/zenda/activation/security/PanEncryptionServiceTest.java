package com.zenda.activation.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class PanEncryptionServiceTest {

    private final PanEncryptionService service = new PanEncryptionService("zenda-test-secret-key-2026-32byte");

    @Test
    void encryptProducesPrefixedCiphertextAndRoundTrips() {
        String encrypted1 = service.encrypt("abcde1234f");
        String encrypted2 = service.encrypt("ABCDE1234F");

        assertThat(encrypted1).startsWith("ENC:v1:");
        assertThat(encrypted1).doesNotContain("ABCDE1234F");
        assertThat(encrypted1).isNotEqualTo(encrypted2);
        assertThat(service.isEncrypted(encrypted1)).isTrue();
        assertThat(service.decrypt(encrypted1)).isEqualTo("ABCDE1234F");
        assertThat(service.decrypt(encrypted2)).isEqualTo("ABCDE1234F");
    }

    @Test
    void encryptRejectsBlankInput() {
        assertThatThrownBy(() -> service.encrypt(" "))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
