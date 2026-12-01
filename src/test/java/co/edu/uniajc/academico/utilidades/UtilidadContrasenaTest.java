package co.edu.uniajc.academico.utilidades;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class UtilidadContrasenaTest {

    @Test
    void hashNoContieneLaContrasenaEnTextoPlano() {
        String h = UtilidadContrasena.hash("Secreta123");
        assertFalse(h.contains("Secreta123"));
    }

    @Test
    void mismaContrasenaGeneraHashesDistintosPorLaSal() {
        assertNotEquals(UtilidadContrasena.hash("Secreta123"), UtilidadContrasena.hash("Secreta123"));
    }

    @Test
    void verificarAceptaLaContrasenaCorrecta() {
        String h = UtilidadContrasena.hash("Secreta123");
        assertTrue(UtilidadContrasena.verificar("Secreta123", h));
    }

    @Test
    void verificarRechazaContrasenaIncorrectaOFormatoInvalido() {
        String h = UtilidadContrasena.hash("Secreta123");
        assertFalse(UtilidadContrasena.verificar("otra", h));
        assertFalse(UtilidadContrasena.verificar("Secreta123", "texto-sin-formato"));
        assertFalse(UtilidadContrasena.verificar(null, h));
    }
}
