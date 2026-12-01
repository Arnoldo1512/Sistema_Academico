package co.edu.uniajc.academico.modelo;

/** docenteId se usa si el rol es PROFESOR; estudianteId si es ESTUDIANTE (null en los demás). */
public record Usuario(int id, String nombreUsuario, String hashContrasena, Rol rol, Integer docenteId, Integer estudianteId) { }
