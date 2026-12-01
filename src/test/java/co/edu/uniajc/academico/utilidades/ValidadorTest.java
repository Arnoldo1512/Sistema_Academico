package co.edu.uniajc.academico.utilidades;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import co.edu.uniajc.academico.excepcion.ExcepcionServicio;
import org.junit.jupiter.api.Test;

class ValidadorTest {

    @Test
    void emailValidoEInvalido() {
        assertDoesNotThrow(() -> Validador.email("ana.ruiz@correo.edu.co"));
        assertThrows(ExcepcionServicio.class, () -> Validador.email("ana@"));
        assertThrows(ExcepcionServicio.class, () -> Validador.email(" "));
    }

    @Test
    void requeridoRechazaNuloYVacio() {
        assertThrows(ExcepcionServicio.class, () -> Validador.requerido(null, "nombre"));
        assertThrows(ExcepcionServicio.class, () -> Validador.requerido("  ", "nombre"));
    }

    @Test
    void enteroConvierteOLanzaError() {
        assertEquals(7, Validador.entero(" 7 ", "creditos"));
        assertThrows(ExcepcionServicio.class, () -> Validador.entero("abc", "creditos"));
    }

    @Test
    void decimalOpcionalAceptaComaYVacio() {
        assertEquals(3.5, Validador.decimalOpcional("3,5", "nota"));
        assertNull(Validador.decimalOpcional("", "nota"));
        assertThrows(ExcepcionServicio.class, () -> Validador.decimalOpcional("x", "nota"));
    }
}
