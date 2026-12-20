
package Launcher;

import Controlador.ResultadoController;
import Controlador.RuletaController;
import Controlador.SessionController;

import Datos.IRepositorioResultados;
import Datos.RepositorioArchivo;
import Datos.RepositorioEnMemoria;

import Modelo.Resultado;
import Modelo.Ruleta;

import Vista.VentanaLogin;

import javax.swing.SwingUtilities;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Inicia Casino BlackCat y configura
 * las dependencias de la aplicacion.
 */
public class Launcher {

    // LAB 08: seleccion del repositorio
    // false = memoria
    // true = archivo
    private static final boolean USAR_ARCHIVO = true;

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // Selecciona la implementacion
            Supplier<IRepositorioResultados> fabrica =
                    USAR_ARCHIVO
                            ? () -> new RepositorioArchivo(
                            "lab08_" + UUID.randomUUID() + ".txt"
                    )
                            : RepositorioEnMemoria::new;

            // Crea la sesion con la configuracion
            SessionController session =
                    new SessionController(fabrica);

            // Delega al repositorio del usuario activo
            IRepositorioResultados repositorioActivo =
                    new IRepositorioResultados() {

                        @Override
                        public void guardarResultado(
                                Resultado resultado) {

                            session.getUsuarioActual()
                                    .getRepositorioResultados()
                                    .guardarResultado(resultado);
                        }

                        @Override
                        public List<Resultado> obtenerResultados() {

                            return session.getUsuarioActual()
                                    .getRepositorioResultados()
                                    .obtenerResultados();
                        }
                    };

            // Inyeccion de dependencias
            Ruleta ruleta = new Ruleta(repositorioActivo);

            // Controladores
            RuletaController ruletaController =
                    new RuletaController(ruleta, session);

            ResultadoController resultadoController =
                    new ResultadoController(session);

            // Ventana principal
            VentanaLogin ventanaLogin =
                    new VentanaLogin(
                            session,
                            ruletaController,
                            resultadoController
                    );

            System.out.println(
                    "Modo de repositorio: " +
                            (USAR_ARCHIVO ? "ARCHIVO" : "MEMORIA")
            );

            ventanaLogin.mostrarVentana();
        });
    }
}
