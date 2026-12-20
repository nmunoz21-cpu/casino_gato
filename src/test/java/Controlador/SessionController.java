
package Controlador;

import Datos.IRepositorioResultados;
import Datos.RepositorioCuentas;
import Datos.RepositorioEnMemoria;
import Datos.RepositorioHistorial;
import Datos.RepositorioUsuarios;

import Modelo.Resultado;
import Modelo.Usuario;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Controlador encargado del registro,
 * inicio y cierre de sesion.
 *
 * Recupera el saldo y el historial individual
 * del usuario al iniciar sesion.
 *
 * LABORATORIO 08:
 * Recibe una fabrica de repositorios desde Launcher
 * para permitir intercambiar las implementaciones.
 */
public class SessionController {

    // Repositorio para autenticar cuentas
    private final RepositorioCuentas repositorioCuentas;

    // Repositorio para recuperar el saldo
    private final RepositorioUsuarios repositorioUsuarios;

    // Persistencia del historial del Lab 07
    private final RepositorioHistorial repositorioHistorial;

    // LAB 08: fabrica recibida desde Launcher
    private final Supplier<IRepositorioResultados>
            fabricaRepositorios;

    // Usuarios cargados durante la ejecucion
    private final Map<String, Usuario> usuariosEnMemoria;

    // Usuario con sesion activa
    private Usuario usuarioActual;

    /**
     * Constructor predeterminado.
     *
     * Mantiene compatibilidad con el sistema
     * utilizando repositorios en memoria.
     */
    public SessionController() {
        this(RepositorioEnMemoria::new);
    }

    /**
     * LABORATORIO 08:
     * Constructor con inyeccion de dependencias.
     *
     * Launcher decide que implementacion utilizar.
     */
    public SessionController(
            Supplier<IRepositorioResultados> fabricaRepositorios) {

        this.fabricaRepositorios = Objects.requireNonNull(
                fabricaRepositorios,
                "La fabrica de repositorios es obligatoria"
        );

        this.repositorioCuentas =
                new RepositorioCuentas();

        this.repositorioUsuarios =
                new RepositorioUsuarios();

        this.repositorioHistorial =
                new RepositorioHistorial();

        this.usuariosEnMemoria = new HashMap<>();

        this.usuarioActual = null;
    }

    /**
     * Registra una nueva cuenta.
     */
    public void registrarUsuario(
            String username,
            String clave,
            String nombre) {

        try {

            repositorioCuentas.registrarCuenta(
                    username,
                    clave,
                    nombre
            );

        } catch (IOException ex) {

            throw new IllegalStateException(
                    "No se pudo registrar la cuenta",
                    ex
            );
        }
    }

    /**
     * Inicia sesion y recupera los datos.
     *
     * LAB 08:
     * Configura el repositorio seleccionado
     * desde Launcher para el usuario autenticado.
     */
    public boolean iniciarSesion(
            String username,
            String clave) {

        // Desactiva cualquier sesion anterior
        usuarioActual = null;

        try {

            // Autentica las credenciales
            RepositorioCuentas.CuentaGuardada cuenta =
                    repositorioCuentas.autenticar(
                            username,
                            clave
                    );

            if (cuenta == null) {
                return false;
            }

            // Recupera los datos de la cuenta
            String usernameGuardado =
                    cuenta.getUsername();

            String nombreGuardado =
                    cuenta.getNombre();

            String identificador =
                    usernameGuardado.toLowerCase(
                            Locale.ROOT
                    );

            // Busca un usuario ya cargado
            Usuario usuario =
                    usuariosEnMemoria.get(identificador);

            if (usuario == null) {

                // Las credenciales ya fueron verificadas
                usuario = new Usuario(
                        usernameGuardado,
                        "",
                        nombreGuardado
                );
            }

            // Recupera el saldo del Lab 07
            int saldoGuardado =
                    repositorioUsuarios.cargarSaldo(
                            usernameGuardado,
                            usuario.getSaldo()
                    );

            // Recupera el historial del Lab 07
            List<Resultado> historialGuardado =
                    repositorioHistorial.cargarHistorial(
                            usernameGuardado
                    );

            // Restaura el historial sin duplicaciones
            usuario.restaurarHistorial(
                    historialGuardado
            );

            /*
             * LABORATORIO 08:
             *
             * Solicita el repositorio configurado
             * por Launcher.
             *
             * Puede ser RepositorioEnMemoria
             * o RepositorioArchivo.
             */
            IRepositorioResultados nuevoRepositorio =
                    Objects.requireNonNull(
                            fabricaRepositorios.get(),
                            "La fabrica devolvio un repositorio nulo"
                    );

            // Transfiere el historial al repositorio
            // elegido y actualiza las estadisticas.
            usuario.cambiarRepositorio(
                    nuevoRepositorio
            );

            // Restaura el saldo del usuario
            usuario.restaurarSaldo(
                    saldoGuardado
            );

            // Conserva el usuario en memoria
            usuariosEnMemoria.put(
                    identificador,
                    usuario
            );

            // Activa la sesion
            usuarioActual = usuario;

            return true;

        } catch (IOException ex) {

            throw new IllegalStateException(
                    "No se pudieron recuperar los datos del usuario",
                    ex
            );
        }
    }

    /**
     * Comprueba si hay una sesion activa.
     */
    public boolean hayUsuario() {
        return usuarioActual != null;
    }

    /**
     * Devuelve el usuario autenticado.
     */
    public Usuario getUsuarioActual() {

        if (!hayUsuario()) {
            throw new IllegalStateException(
                    "No hay una sesion activa"
            );
        }

        return usuarioActual;
    }

    /**
     * Devuelve el nombre del usuario.
     */
    public String getNombreUsuario() {

        return hayUsuario()
                ? usuarioActual.getNombre()
                : "";
    }

    /**
     * Devuelve el identificador del usuario.
     */
    public String getUsername() {

        return hayUsuario()
                ? usuarioActual.getUsername()
                : "";
    }

    /**
     * Modifica el nombre del usuario activo.
     */
    public void cambiarNombre(String nuevoNombre) {

        getUsuarioActual().setNombre(nuevoNombre);
    }

    /**
     * Cierra la sesion sin eliminar
     * los archivos persistentes.
     */
    public void cerrarSesion() {

        usuarioActual = null;
    }
}
