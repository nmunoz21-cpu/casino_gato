package Modelo;

import Datos.IRepositorioResultados;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Clase encargada de calcular las estadisticas
 * de los resultados registrados.
 *
 * LABORATORIO 08:
 * Utiliza IRepositorioResultados para consultar
 * el historial sin depender directamente de Usuario
 * ni de una implementacion concreta.
 *
 * Aplica el principio de inversion de dependencias (DIP).
 */
public class Estadisticas {

	// Contrato que permite recuperar resultados
	private final IRepositorioResultados repositorio;

	/**
	 * Constructor con inyeccion de dependencias.
	 *
	 * @param repositorio repositorio de resultados
	 */
	public Estadisticas(IRepositorioResultados repositorio) {

		this.repositorio = Objects.requireNonNull(
				repositorio,
				"El repositorio es obligatorio"
		);
	}

	/**
	 * Obtiene el historial mediante la interfaz.
	 */
	private List<Resultado> obtenerHistorial() {
		return repositorio.obtenerResultados();
	}

	/**
	 * Calcula la cantidad total de rondas.
	 */
	public int calcularTotalJugadas() {
		return obtenerHistorial().size();
	}

	/**
	 * Calcula la cantidad total de victorias.
	 */
	public int calcularVictorias() {

		int victorias = 0;

		for (Resultado resultado : obtenerHistorial()) {

			if (resultado.isGano()) {
				victorias++;
			}
		}

		return victorias;
	}

	/**
	 * Calcula el porcentaje de victorias.
	 */
	public double calcularPorcentajeVictorias() {

		List<Resultado> historial = obtenerHistorial();

		if (historial.isEmpty()) {
			return 0.0;
		}

		int victorias = 0;

		for (Resultado resultado : historial) {

			if (resultado.isGano()) {
				victorias++;
			}
		}

		return victorias * 100.0 / historial.size();
	}

	/**
	 * Calcula la mayor racha de victorias
	 * consecutivas.
	 */
	public int calcularRachaMaxima() {

		int rachaActual = 0;
		int rachaMaxima = 0;

		for (Resultado resultado : obtenerHistorial()) {

			if (resultado.isGano()) {

				rachaActual++;

				if (rachaActual > rachaMaxima) {
					rachaMaxima = rachaActual;
				}

			} else {
				rachaActual = 0;
			}
		}

		return rachaMaxima;
	}

	/**
	 * Determina la apuesta mas frecuente
	 * utilizando su etiqueta.
	 *
	 * Si no existen resultados, devuelve null.
	 */
	public String calcularTipoMasJugado() {

		Map<String, Integer> conteo =
				new LinkedHashMap<>();

		// Cuenta las apariciones de cada etiqueta
		for (Resultado resultado : obtenerHistorial()) {

			String etiqueta =
					resultado.getApuesta().getEtiqueta();

			conteo.put(
					etiqueta,
					conteo.getOrDefault(etiqueta, 0) + 1
			);
		}

		String masJugado = null;
		int mayorCantidad = 0;

		// Busca la etiqueta mas frecuente
		for (Map.Entry<String, Integer> entrada
				: conteo.entrySet()) {

			if (entrada.getValue() > mayorCantidad) {

				mayorCantidad = entrada.getValue();
				masJugado = entrada.getKey();
			}
		}

		return masJugado;
	}
}
