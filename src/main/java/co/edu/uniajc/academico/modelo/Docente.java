package co.edu.uniajc.academico.modelo;

public record Docente(int id, String documento, String nombres, String apellidos, String email) {
    @Override public String toString() { return nombres + " " + apellidos; }
}
