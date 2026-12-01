package co.edu.uniajc.academico.excepcion;

/** Error de regla de negocio o validación. El mensaje es apto para mostrar al usuario. */
public class ExcepcionServicio extends RuntimeException {
    public ExcepcionServicio(String mensaje) { super(mensaje); }
}
