package co.fixelevator.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordHasherTest {
    @Test
    void verifiesOnlyThePasswordUsedToCreateHash() {
        String hash = PasswordHasher.hash("Clave segura de prueba 2026");

        assertTrue(PasswordHasher.verify("Clave segura de prueba 2026", hash));
        assertFalse(PasswordHasher.verify("Otra clave incorrecta", hash));
    }

    @Test
    void rejectsMalformedHashes() {
        assertFalse(PasswordHasher.verify("Clave segura de prueba 2026", "not-a-hash"));
        assertFalse(PasswordHasher.verify(null, "not-a-hash"));
    }

    @Test
    void requiresAtLeastTwelveCharacters() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash("corta"));
    }

    @Test
    void rejectsPasswordsLongerThanSupportedInputLimit() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash("a".repeat(257)));
    }
}
