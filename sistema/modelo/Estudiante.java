package co.edu.uniajc.academico.modelo;

public record Estudiante(int id, String codigo, String nombres, String apellidos, String email,
                         int programaId, String programaNombre, int semestre) {
    @Override public String toString() { return "Sem. " + semestre + " | " + codigo + " - " + nombres + " " + apellidos; }
}
