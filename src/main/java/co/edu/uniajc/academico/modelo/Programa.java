package co.edu.uniajc.academico.modelo;

public record Programa(int id, String nombre, int semestres) {
    @Override public String toString() { return nombre; }
}
