package co.edu.uniajc.academico.modelo;

public record Materia(int id, String codigo, String nombre, int creditos, int programaId, Integer docenteId, int semestre) {
    @Override public String toString() { return "Sem. " + semestre + " | " + codigo + " - " + nombre + (docenteId == null ? " (sin docente asignado)" : ""); }
}
