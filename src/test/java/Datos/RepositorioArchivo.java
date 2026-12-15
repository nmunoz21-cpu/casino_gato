package Datos;

import Modelo.*;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.IntFunction;

/**
 * Repositorio que almacena resultados
 * en un archivo de texto con formato CSV.
 *
 * Implementa el mismo contrato que
 * RepositorioEnMemoria.
 */
public class RepositorioArchivo
		implements IRepositorioResultados {

	// Clase encargada de leer y escribir archivos
	private final GestorArchivos gestorArchivos;

	// Nombre del archivo que almacenara resultados
	private final String nombreArchivo;

	// Permite reconstruir las diferentes apuestas
	private static final Map<String, IntFunction<ApuestaBase>>
			FABRICAS = Map.of(
			"ROJO", ApuestaRojo::new,
			"NEGRO", ApuestaNegro::new,
			"PAR", ApuestaPar::new,
			"IMPAR", ApuestaImpar::new
	);

	/**
	 * Constructor del repositorio.
	 *
	 * @param nombreArchivo archivo de almacenamiento
	 */
	public RepositorioArchivo(String nombreArchivo) {

		if (nombreArchivo == null
				|| nombreArchivo.isBlank()) {

			throw new IllegalArgumentException(
					"El nombre del archivo es obligatorio"
			);
		}

		this.gestorArchivos = new GestorArchivos();
		this.nombreArchivo = nombreArchivo;
	}

	/**
	 * Guarda un resultado en el archivo.
	 *
	 * Cada resultado ocupa una linea con
	 * seis campos separados por punto y coma.
	 */
	@Override
	public void guardarResultado(Resultado resultado) {

		Objects.requireNonNull(
				resultado,
				"El resultado es obligatorio"
		);

		String etiqueta = resultado.getApuesta()
				.getEtiqueta()
				.toUpperCase(Locale.ROOT);

		if (!FABRICAS.containsKey(etiqueta)) {
			throw new IllegalArgumentException(
					"Tipo de apuesta desconocido"
			);
		}

		// Convierte el resultado a una linea de texto
		String linea =
				resultado.getNumero() + ";" +
						resultado.isRojo() + ";" +
						etiqueta + ";" +
						resultado.getMonto() + ";" +
						resultado.isGano() + ";" +
						resultado.getSaldo();

		try {

			// Recupera el contenido anterior
			String contenido =
					gestorArchivos.leerTexto(nombreArchivo);

			if (!contenido.isEmpty()
					&& !contenido.endsWith("\n")) {
				contenido += "\n";
			}

			// Agrega el nuevo resultado
			contenido += linea + "\n";

			// Guarda el historial actualizado
			gestorArchivos.guardarTexto(
					nombreArchivo,
					contenido
			);

		} catch (IOException ex) {

			throw new UncheckedIOException(
					"No se pudo guardar el resultado",
					ex
			);
		}
	}

	/**
	 * Recupera los resultados guardados.
	 *
	 * Reconstruye los objetos ApuestaBase
	 * y Resultado desde el archivo.
	 */
	@Override
	public List<Resultado> obtenerResultados() {

		List<Resultado> resultados = new ArrayList<>();

		try {

			String contenido =
					gestorArchivos.leerTexto(nombreArchivo);

			// No hay rondas registradas
			if (contenido.isBlank()) {
				return resultados;
			}

			// Procesa los resultados uno por uno
			for (String linea : contenido.split("\\R")) {

				if (linea.isBlank()) {
					continue;
				}

				String[] datos = linea.split(";", -1);

				if (datos.length != 6) {
					throw new IOException(
							"Formato de resultado incorrecto"
					);
				}

				try {

					// Recupera los datos de cada ronda
					int numero =
							Integer.parseInt(datos[0]);

					boolean rojo =
							leerBooleano(datos[1]);

					String etiqueta = datos[2]
							.toUpperCase(Locale.ROOT);

					int monto =
							Integer.parseInt(datos[3]);

					boolean gano =
							leerBooleano(datos[4]);

					int saldo =
							Integer.parseInt(datos[5]);

					// Valida los valores recuperados
					if (numero < 0 || numero > 36
							|| monto <= 0 || saldo < 0) {

						throw new IllegalArgumentException(
								"Valores fuera de rango"
						);
					}

					// Reconstruye la apuesta concreta
					IntFunction<ApuestaBase> fabrica =
							FABRICAS.get(etiqueta);

					if (fabrica == null) {
						throw new IllegalArgumentException(
								"Tipo de apuesta desconocido"
						);
					}

					ApuestaBase apuesta =
							fabrica.apply(monto);

					// Reconstruye el resultado completo
					Resultado resultado = new Resultado(
							numero,
							rojo,
							apuesta,
							gano,
							saldo
					);

					resultados.add(resultado);

				} catch (IllegalArgumentException ex) {

					throw new IOException(
							"Datos de resultado incorrectos",
							ex
					);
				}
			}

			return resultados;

		} catch (IOException ex) {

			throw new UncheckedIOException(
					"No se pudo recuperar el historial",
					ex
			);
		}
	}

	/**
	 * Convierte un texto a boolean.
	 * Rechaza valores diferentes de true o false.
	 */
	private boolean leerBooleano(String texto) {

		if ("true".equalsIgnoreCase(texto)) {
			return true;
		}

		if ("false".equalsIgnoreCase(texto)) {
			return false;
		}

		throw new IllegalArgumentException(
				"Valor booleano incorrecto"
		);
	}
}
