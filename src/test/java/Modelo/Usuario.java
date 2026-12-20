package Modelo;

import Datos.IRepositorioResultados;
import Datos.RepositorioEnMemoria;

import java.util.List;
import java.util.Objects;

/**
 * Representa un usuario de Casino BlackCat.
 *
 * Administra sus datos personales, saldo
 * y acceso a los resultados individuales.
 *
 * LABORATORIO 08:
 * Utiliza IRepositorioResultados para consultar
 * y registrar resultados mediante una abstraccion.
 */
public class Usuario {

    // Datos de la cuenta
    private final String username;
    private final String clave;
    private String nombre;

    // Saldo individual
    private int saldo;

    // Repositorio individual de resultados
    private IRepositorioResultados repositorioResultados;

    // Estadisticas asociadas al repositorio
    private Estadisticas estadisticas;

    /**
     * Constructor del usuario.
     */
    public Usuario(String username,
                   String clave,
                   String nombre) {

        this.username = Objects.requireNonNull(
                username,
                "El username es obligatorio"
        );

        this.clave = Objects.requireNonNull(
                clave,
                "La clave no puede ser nula"
        );

        setNombre(nombre);

        // Saldo inicial del usuario
        this.saldo = 1000;

        // LAB 08:
        // Cada usuario comienza con su propio
        // repositorio de resultados en memoria.
        this.repositorioResultados =
                new RepositorioEnMemoria();

        // Las estadisticas utilizan el mismo
        // repositorio individual del usuario.
        this.estadisticas = new Estadisticas(
                repositorioResultados
        );
    }

    /**
     * Devuelve el identificador del usuario.
     */
    public String getUsername() {
        return username;
    }

    /**
     * Devuelve el nombre del usuario.
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Modifica el nombre del usuario.
     */
    public void setNombre(String nuevoNombre) {

        if (nuevoNombre == null ||
                nuevoNombre.isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre no puede estar vacio"
            );
        }

        this.nombre = nuevoNombre.trim();
    }

    /**
     * Comprueba las credenciales del objeto.
     *
     * La autenticacion principal del sistema
     * utiliza RepositorioCuentas.
     */
    public boolean validarCredenciales(
            String username,
            String clave) {

        return this.username.equalsIgnoreCase(username)
                && this.clave.equals(clave);
    }

    /**
     * Devuelve el saldo actual.
     */
    public int getSaldo() {
        return saldo;
    }

    /**
     * Agrega un deposito al saldo.
     */
    public void depositar(int monto) {

        if (monto <= 0) {
            throw new IllegalArgumentException(
                    "El monto debe ser positivo"
            );
        }

        // Evita superar el limite de Integer
        if (monto > Integer.MAX_VALUE - saldo) {
            throw new IllegalArgumentException(
                    "El saldo supera el valor permitido"
            );
        }

        saldo += monto;
    }

    /**
     * Registra un resultado y actualiza
     * el saldo del usuario.
     *
     * Durante esta etapa de integracion,
     * conserva la compatibilidad con
     * RuletaController del Lab 07.
     */
    public void agregarResultado(Resultado resultado) {

        Objects.requireNonNull(
                resultado,
                "El resultado es obligatorio"
        );

        if (resultado.getSaldo() < 0) {
            throw new IllegalArgumentException(
                    "El saldo no puede ser negativo"
            );
        }

        // Registra el resultado utilizando
        // la interfaz del repositorio.
        repositorioResultados.guardarResultado(
                resultado
        );

        // Actualiza el saldo individual
        saldo = resultado.getSaldo();
    }

    /**
     * Restaura el saldo previamente guardado.
     */
    public void restaurarSaldo(int saldoGuardado) {

        if (saldoGuardado < 0) {
            throw new IllegalArgumentException(
                    "El saldo guardado no puede ser negativo"
            );
        }

        saldo = saldoGuardado;
    }

    /**
     * Restaura el historial persistente.
     *
     * Construye un repositorio nuevo para
     * evitar duplicar resultados cuando
     * el usuario vuelve a iniciar sesion.
     *
     * Tambien actualiza las estadisticas
     * para utilizar el repositorio restaurado.
     *
     * Este metodo es de compatibilidad
     * mientras migramos SessionController.
     */
    public void restaurarHistorial(
            List<Resultado> historialGuardado) {

        Objects.requireNonNull(
                historialGuardado,
                "El historial no puede ser nulo"
        );

        // Crea un repositorio temporal vacio
        IRepositorioResultados nuevoRepositorio =
                new RepositorioEnMemoria();

        // Recupera todos los resultados guardados
        for (Resultado resultado : historialGuardado) {

            nuevoRepositorio.guardarResultado(
                    Objects.requireNonNull(
                            resultado,
                            "El historial contiene resultados nulos"
                    )
            );
        }

        // Reemplaza el repositorio individual
        repositorioResultados = nuevoRepositorio;

        // Las estadisticas deben consultar
        // este mismo repositorio restaurado.
        estadisticas = new Estadisticas(
                repositorioResultados
        );
    }

    /**
     * Devuelve el historial individual.
     *
     * La lista devuelta es una copia
     * que no puede modificarse externamente.
     */
    public List<Resultado> getHistorial() {

        return List.copyOf(
                repositorioResultados.obtenerResultados()
        );
    }

    /**
     * Devuelve las estadisticas del usuario.
     */
    public Estadisticas getEstadisticas() {
        return estadisticas;
    }

    /**
     * Devuelve el repositorio individual.
     *
     * Permitira que los componentes del
     * sistema compartan la misma fuente
     * de resultados durante la integracion.
     */
    public IRepositorioResultados getRepositorioResultados() {
        return repositorioResultados;
    }


    /**
     * LABORATORIO 08:
     *
     * Actualiza el saldo a partir de un resultado
     * que ya fue guardado por Ruleta.
     *
     * No vuelve a guardar el resultado,
     * evitando registros duplicados.
     */
    public void actualizarSaldoDesdeResultado(
            Resultado resultado) {

        if (resultado == null) {
            throw new IllegalArgumentException(
                    "El resultado es obligatorio"
            );
        }

        if (resultado.getSaldo() < 0) {
            throw new IllegalArgumentException(
                    "El saldo no puede ser negativo"
            );
        }

        // Actualiza solamente el saldo
        this.saldo = resultado.getSaldo();
    }

    /**

     * Cambia el repositorio del usuario.
     *
     * Conserva los resultados anteriores
     * y conecta las estadisticas al nuevo repositorio.
     *
     * Usuario no decide si utilizar memoria
     * o archivo. Esa decision viene de Launcher.
     */
    public void cambiarRepositorio(
            IRepositorioResultados nuevoRepositorio) {

        if (nuevoRepositorio == null) {
            throw new IllegalArgumentException(
                    "El repositorio es obligatorio"
            );
        }

        if (this.repositorioResultados == nuevoRepositorio) {
            return;
        }

        // Recupera los resultados actuales
        List<Resultado> historialAnterior =
                getHistorial();

        // Evita copiar sobre resultados existentes
        if (!nuevoRepositorio.obtenerResultados().isEmpty()) {
            throw new IllegalArgumentException(
                    "El repositorio de destino debe estar vacio"
            );
        }

        // Copia las rondas al repositorio seleccionado
        for (Resultado resultado : historialAnterior) {
            nuevoRepositorio.guardarResultado(resultado);
        }

        // Cambia el repositorio del usuario
        this.repositorioResultados = nuevoRepositorio;

        // Actualiza las estadisticas para consultar
        // exactamente el mismo repositorio
        this.estadisticas =
                new Estadisticas(nuevoRepositorio);
    }


}
