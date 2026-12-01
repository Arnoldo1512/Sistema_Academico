package co.edu.uniajc.academico.servicio;

import co.edu.uniajc.academico.dao.UsuarioDAO;
import co.edu.uniajc.academico.dao.implementacion.UsuarioDAOImplementacion;
import co.edu.uniajc.academico.excepcion.ExcepcionServicio;
import co.edu.uniajc.academico.modelo.Rol;
import co.edu.uniajc.academico.modelo.Usuario;
import co.edu.uniajc.academico.utilidades.UtilidadContrasena;
import co.edu.uniajc.academico.utilidades.Validador;
import java.util.List;
import java.util.Optional;

public class ServicioAutenticacion {
    public static final String ADMIN_USER = "admin";
    public static final String ADMIN_PASS = "Admin123*";

    private final UsuarioDAO dao;

    public ServicioAutenticacion() { this(new UsuarioDAOImplementacion()); }
    public ServicioAutenticacion(UsuarioDAO dao) { this.dao = dao; }

    public Optional<Usuario> autenticar(String nombreUsuario, String password) {
        if (nombreUsuario == null || password == null) return Optional.empty();
        return dao.buscarPorUsername(nombreUsuario.trim())
                .filter(u -> UtilidadContrasena.verificar(password, u.hashContrasena()));
    }

    /**
     * Crea un usuario. Un PROFESOR debe estar vinculado a un docente y un ESTUDIANTE a un estudiante;
     * los demás roles no llevan vínculo.
     */
    public Usuario registrar(String nombreUsuario, String password, Rol rol, Integer docenteId, Integer estudianteId) {
        Validador.requerido(nombreUsuario, "usuario");
        validarClave(password);
        if (rol == null) throw new ExcepcionServicio("Seleccione un rol.");
        if (rol == Rol.PROFESOR && docenteId == null) {
            throw new ExcepcionServicio("Un usuario con rol Profesor debe estar vinculado a un docente.");
        }
        if (rol == Rol.ESTUDIANTE && estudianteId == null) {
            throw new ExcepcionServicio("Un usuario con rol Estudiante debe estar vinculado a un estudiante.");
        }
        if (dao.buscarPorUsername(nombreUsuario.trim()).isPresent()) {
            throw new ExcepcionServicio("Ya existe un usuario con ese nombre.");
        }
        return dao.insertar(new Usuario(0, nombreUsuario.trim(), UtilidadContrasena.hash(password), rol,
                rol == Rol.PROFESOR ? docenteId : null,
                rol == Rol.ESTUDIANTE ? estudianteId : null));
    }

    public record Credenciales(String usuario, String clave) {}
    public Credenciales generar(Rol rol, Integer docenteId, Integer estudianteId) {
        String nombres;
        String apellidos;
        if (rol == Rol.ESTUDIANTE && estudianteId != null) {
            var persona = new co.edu.uniajc.academico.dao.implementacion.EstudianteDAOImplementacion().buscarPorId(estudianteId).orElseThrow(() -> new ExcepcionServicio("Estudiante no encontrado."));
            nombres = persona.nombres(); apellidos = persona.apellidos();
        } else if (rol == Rol.PROFESOR && docenteId != null) {
            var persona = new co.edu.uniajc.academico.dao.implementacion.DocenteDAOImplementacion().buscarPorId(docenteId).orElseThrow(() -> new ExcepcionServicio("Docente no encontrado."));
            nombres = persona.nombres(); apellidos = persona.apellidos();
        } else { throw new ExcepcionServicio("Seleccione la persona vinculada o indique sus nombres y apellidos."); }
        return generar(rol, docenteId, estudianteId, nombres, apellidos);
    }

    public Credenciales generar(Rol rol, Integer docenteId, Integer estudianteId, String nombres, String apellidos) {
        if (rol == null) throw new ExcepcionServicio("Seleccione un rol.");
        if (dao.listar().stream().anyMatch(u -> (docenteId != null && docenteId.equals(u.docenteId())) || (estudianteId != null && estudianteId.equals(u.estudianteId()))))
            throw new ExcepcionServicio("La persona ya tiene una cuenta vinculada.");
        String base = baseUsuario(nombres, apellidos);
        String dominio = switch (rol) {
            case PROFESOR -> "@docente";
            case ESTUDIANTE -> "@estudiante";
            case ADMIN -> "@administrador";
            case ADMINISTRATIVO -> "@administrativo";
        };
        String nombre = base.substring(0, Math.min(base.length(), 50 - dominio.length())) + dominio;
        for (int i = 2; dao.buscarPorUsername(nombre).isPresent(); i++) {
            String numero = String.valueOf(i);
            nombre = base.substring(0, Math.min(base.length(), 50 - dominio.length() - numero.length())) + numero + dominio;
        }
        byte[] bytes = new byte[18]; new java.security.SecureRandom().nextBytes(bytes);
        String clave = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        registrar(nombre, clave, rol, docenteId, estudianteId);
        return new Credenciales(nombre, clave);
    }

    private static String baseUsuario(String nombres, String apellidos) {
        Validador.requerido(nombres, "nombres");
        Validador.requerido(apellidos, "apellidos");
        String inicial = normalizar(nombres.strip().split("\\s+")[0]);
        String apellido = normalizar(apellidos.strip().split("\\s+")[0]);
        if (inicial.isEmpty() || apellido.isEmpty()) throw new ExcepcionServicio("Ingrese nombres y apellidos válidos.");
        return inicial.substring(0, 1) + apellido;
    }
    private static String normalizar(String texto) {
        return java.text.Normalizer.normalize(texto, java.text.Normalizer.Form.NFD)
                .toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z]", "");
    }

    public void cambiarClave(int usuarioId, String nuevaClave) {
        validarClave(nuevaClave);
        dao.actualizarClave(usuarioId, UtilidadContrasena.hash(nuevaClave));
    }

    /** No permite que un usuario se elimine a sí mismo (evita quedarse sin acceso). */
    public void eliminar(int usuarioId, int usuarioActualId) {
        if (usuarioId == usuarioActualId) {
            throw new ExcepcionServicio("No puede eliminar su propio usuario.");
        }
        dao.eliminar(usuarioId);
    }

    public List<Usuario> listar() { return dao.listar(); }

    /** Crea el administrador inicial (con contraseña hasheada) si la tabla está vacía. */
    public void asegurarAdmin() {
        if (dao.contar() == 0) registrar(ADMIN_USER, ADMIN_PASS, Rol.ADMIN, null, null);
    }

    private void validarClave(String clave) {
        if (clave == null || clave.length() < 8) {
            throw new ExcepcionServicio("La contraseña debe tener al menos 8 caracteres.");
        }
    }
}
