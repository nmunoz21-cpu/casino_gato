package Datos;

import Modelo.Resultado;
import java.util.List;

/**
 * Interfaz que define el contrato para almacenar
 * y recuperar los resultados de la ruleta.
 *
 * Aplica el principio de inversion de dependencias (DIP).
 */
public interface IRepositorioResultados {

	/**
	 * Guarda un resultado en el repositorio.
	 */
	void guardarResultado(Resultado resultado);

	/**
	 * Recupera los resultados almacenados.
	 */
	List<Resultado> obtenerResultados();
}
