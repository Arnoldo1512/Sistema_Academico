package co.edu.uniajc.academico.excepcion;

/** Error de acceso a datos (envuelve SQLException). */
public class ExcepcionDAO extends RuntimeException {
    public ExcepcionDAO(String mensaje, Throwable causa) { super(mensaje, causa); }
}
