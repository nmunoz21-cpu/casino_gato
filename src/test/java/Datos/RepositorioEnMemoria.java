package Datos;

import Modelo.Resultado;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Implementacion de IRepositorioResultados
 * que conserva los resultados en memoria.
 *
 * Los datos permanecen disponibles mientras
 * el objeto repositorio exista.
 */
public class RepositorioEnMemoria
		implements IRepositorioResultados {

	// Lista donde se almacenan los resultados
	private final List<Resultado> resultados;

	/**
	 * Constructor del repositorio.
	 */
	public RepositorioEnMemoria() {

		// Inicializa el historial vacio
		this.resultados = new ArrayList<>();
	}

	/**
	 * Guarda un resultado en memoria.
	 *
	 * @param resultado resultado de una ronda
	 */
	@Override
	public void guardarResultado(Resultado resultado) {

		// No permite almacenar resultados nulos
		Objects.requireNonNull(
				resultado,
				"El resultado no puede ser nulo"
		);

		// Agrega el resultado a la lista
		resultados.add(resultado);
	}

	/**
	 * Recupera los resultados almacenados.
	 *
	 * Devuelve una copia para evitar que otras
	 * clases modifiquen directamente el historial.
	 */
	@Override
	public List<Resultado> obtenerResultados() {

		return new ArrayList<>(resultados);
	}
}
