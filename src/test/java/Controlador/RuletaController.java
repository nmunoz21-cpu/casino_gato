
package Controlador;

import Datos.RepositorioHistorial;
import Datos.RepositorioUsuarios;

import Modelo.ApuestaBase;
import Modelo.Resultado;
import Modelo.Ruleta;
import Modelo.Usuario;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Objects;

/**
 * Controlador encargado de coordinar las operaciones
 * de la ruleta y la persistencia de los datos.
 *
 */
public class RuletaController {

    // Modelo que ejecuta las rondas
    private final Ruleta ruleta;

    // Controlador de la sesion activa
    private final SessionController session;

    // Persistencia del saldo
    private final RepositorioUsuarios repositorioUsuarios;

    // Persistencia del historial existente (Lab 07)
    private final RepositorioHistorial repositorioHistorial;

    /**
     * Constructor del controlador.
     */
    public RuletaController(
            Ruleta ruleta,
            SessionController session) {

        this.ruleta = Objects.requireNonNull(
                ruleta,
                "La ruleta es obligatoria"
        );

        this.session = Objects.requireNonNull(
                session,
                "La sesion es obligatoria"
        );

        this.repositorioUsuarios =
                new RepositorioUsuarios();

        this.repositorioHistorial =
                new RepositorioHistorial();
    }

    /**
     * Ejecuta una ronda y registra sus resultados.
     *
     * La ruleta almacena el resultado mediante
     * IRepositorioResultados.
     *
     * El usuario solamente actualiza su saldo,
     * evitando guardar dos veces la misma ronda.
     */
    public Resultado realizarApuesta(ApuestaBase apuesta) {

        // Obtiene el usuario activo
        Usuario usuario = session.getUsuarioActual();

        // Ejecuta la ronda.
        // Ruleta guarda el resultado en el repositorio.
        Resultado resultado = ruleta.jugar(
                apuesta,
                usuario.getSaldo()
        );

        // Actualiza solamente el saldo.
        // NO registra nuevamente el resultado.
        usuario.actualizarSaldoDesdeResultado(resultado);

        try {

            // Guarda la lista completa del usuario.
            repositorioHistorial.guardarHistorial(
                    usuario.getUsername(),
                    usuario.getHistorial()
            );

            // Guarda el saldo actualizado
            repositorioUsuarios.guardarSaldo(
                    usuario.getUsername(),
                    usuario.getSaldo()
            );

        } catch (IOException ex) {

            throw new UncheckedIOException(
                    "La ronda se registro en memoria, "
                            + "pero no se pudieron guardar "
                            + "todos los datos",
                    ex
            );
        }

        return resultado;
    }

    /**
     * Deposita saldo en la cuenta activa.
     */
    public void depositar(int monto) {

        Usuario usuario = session.getUsuarioActual();

        // Aplica el deposito
        usuario.depositar(monto);

        try {

            // Guarda el saldo actualizado
            repositorioUsuarios.guardarSaldo(
                    usuario.getUsername(),
                    usuario.getSaldo()
            );

        } catch (IOException ex) {

            throw new UncheckedIOException(
                    "El deposito cambio el saldo en memoria, "
                            + "pero no pudo guardarse",
                    ex
            );
        }
    }

    /**
     * Consulta el saldo del usuario activo.
     */
    public int getSaldo() {

        return session.getUsuarioActual().getSaldo();
    }

    /**
     * Consulta el historial individual.
     */
    public List<Resultado> getHistorial() {

        return session.getUsuarioActual().getHistorial();
    }
}
