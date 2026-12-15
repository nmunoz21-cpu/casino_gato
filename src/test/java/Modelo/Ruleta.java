
package Modelo;

import Datos.IRepositorioResultados;

import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Modelo encargado de ejecutar las rondas de ruleta.
 *
 * Utiliza IRepositorioResultados para almacenar
 * los resultados sin depender de una implementacion
 * concreta de persistencia.
 *
 * Aplica el principio de inversion de dependencias (DIP).
 */
public class Ruleta {

    // Generador de numeros aleatorios
    private final Random random;

    // Interfaz encargada de almacenar los resultados
    private final IRepositorioResultados repositorio;

    // Numeros rojos de la ruleta europea
    private static final List<Integer> NUMEROS_ROJOS = List.of(
            1, 3, 5, 7, 9, 12, 14, 16, 18,
            19, 21, 23, 25, 27, 30, 32, 34, 36
    );

    /**
     * Constructor que recibe el repositorio.
     *
     * No necesita conocer si los resultados
     * se almacenan en memoria o en archivos.
     *
     * @param repositorio implementacion del contrato
     */
    public Ruleta(IRepositorioResultados repositorio) {

        this.repositorio = Objects.requireNonNull(
                repositorio,
                "El repositorio es obligatorio"
        );

        this.random = new Random();
    }

    /**
     * Genera un numero aleatorio entre 0 y 36.
     *
     * @return numero generado
     */
    private int girar() {
        return random.nextInt(37);
    }

    /**
     * Comprueba si un numero pertenece
     * al conjunto de numeros rojos.
     *
     * @param numero numero generado
     * @return true si corresponde al color rojo
     */
    private boolean esRojo(int numero) {
        return NUMEROS_ROJOS.contains(numero);
    }

    /**
     * Ejecuta una ronda utilizando polimorfismo.
     *
     * La apuesta decide si acierta y el repositorio
     * se encarga de almacenar el resultado.
     *
     * @param apuesta objeto que hereda de ApuestaBase
     * @param saldoUsuario saldo actual del usuario
     * @return resultado de la ronda
     */
    public Resultado jugar(ApuestaBase apuesta,
                           int saldoUsuario) {

        // Comprueba que exista una apuesta
        if (apuesta == null) {
            throw new IllegalArgumentException(
                    "Debes seleccionar una apuesta"
            );
        }

        int monto = apuesta.getMonto();

        // Comprueba el saldo disponible
        if (saldoUsuario < 0 || monto > saldoUsuario) {
            throw new IllegalArgumentException(
                    "Saldo insuficiente"
            );
        }

        // Evita superar el limite permitido
        if ((long) saldoUsuario + monto >
                Integer.MAX_VALUE) {

            throw new IllegalArgumentException(
                    "La posible ganancia supera el limite"
            );
        }

        // Genera el resultado una sola vez
        int numero = girar();

        // Determina el color del numero
        boolean rojo = esRojo(numero);

        String color = numero == 0
                ? "Verde"
                : (rojo ? "Rojo" : "Negro");

        // POLIMORFISMO:
        // Cada subclase determina si acierta
        boolean gano = apuesta.acierta(numero, color);

        // Calcula el saldo resultante
        int nuevoSaldo = gano
                ? saldoUsuario + monto
                : saldoUsuario - monto;

        // Construye el resultado
        Resultado resultado = new Resultado(
                numero,
                rojo,
                apuesta,
                gano,
                nuevoSaldo
        );

        // LAB 08:
        // Delega el almacenamiento al repositorio
        repositorio.guardarResultado(resultado);

        return resultado;
    }

    /**
     * Recupera los resultados desde el repositorio.
     *
     * Devuelve una copia no modificable
     * del historial almacenado.
     *
     * @return resultados registrados
     */
    public List<Resultado> getHistorial() {

        return List.copyOf(
                repositorio.obtenerResultados()
        );
    }
}
