package co.edu.uniajc.academico.modelo;

import java.util.EnumSet;
import java.util.Set;

/** Roles del sistema y los módulos a los que puede acceder cada uno. */
public enum Rol {
    ADMIN("Administrador", EnumSet.of(Modulo.PROGRAMAS, Modulo.DOCENTES, Modulo.ESTUDIANTES,
            Modulo.MATERIAS, Modulo.MATRICULAS, Modulo.USUARIOS, Modulo.CALIFICAR, Modulo.HISTORIAL_CALIFICACIONES)),
    ADMINISTRATIVO("Administrativo", EnumSet.of(Modulo.PROGRAMAS, Modulo.DOCENTES, Modulo.ESTUDIANTES,
            Modulo.MATERIAS, Modulo.MATRICULAS)),
    PROFESOR("Profesor", EnumSet.of(Modulo.MIS_MATERIAS, Modulo.CALIFICAR)),
    ESTUDIANTE("Estudiante", EnumSet.of(Modulo.MIS_MATRICULAS, Modulo.MIS_CALIFICACIONES));

    private final String etiqueta;
    private final Set<Modulo> modulos;

    Rol(String etiqueta, Set<Modulo> modulos) {
        this.etiqueta = etiqueta;
        this.modulos = modulos;
    }

    public boolean puedeAcceder(Modulo modulo) { return modulos.contains(modulo); }
    public String etiqueta() { return etiqueta; }

    @Override public String toString() { return etiqueta; }
}
