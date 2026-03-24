package com.cinemax.util;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void hashPassword_returnsSameHashForSameInput() {
        String hash1 = PasswordUtil.hashPassword("secret");
        String hash2 = PasswordUtil.hashPassword("secret");
        assertThat(hash1).isEqualTo(hash2);
    }

    @Test
    void hashPassword_returnsDifferentHashForDifferentInput() {
        String hash1 = PasswordUtil.hashPassword("secret");
        String hash2 = PasswordUtil.hashPassword("other");
        assertThat(hash1).isNotEqualTo(hash2);
    }

    @Test
    void hashPassword_returnsHexString() {
        String hash = PasswordUtil.hashPassword("test");
        assertThat(hash).matches("[a-f0-9]{32}");
    }

    @Test
    void verifyPassword_returnsTrueForCorrectPassword() {
        String hash = PasswordUtil.hashPassword("mypassword");
        assertThat(PasswordUtil.verifyPassword("mypassword", hash)).isTrue();
    }

    @Test
    void verifyPassword_returnsFalseForWrongPassword() {
        String hash = PasswordUtil.hashPassword("mypassword");
        assertThat(PasswordUtil.verifyPassword("wrong", hash)).isFalse();
    }
}
