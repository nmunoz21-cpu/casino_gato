
package Launcher;

import Controlador.ResultadoController;
import Controlador.RuletaController;
import Controlador.SessionController;

import Datos.IRepositorioResultados;

import Modelo.Resultado;
import Modelo.Ruleta;

import Vista.VentanaLogin;

import javax.swing.SwingUtilities;
import java.util.List;

/**
 * Punto de entrada de Casino BlackCat.
 *
 * Configura las dependencias principales
 * y permite trabajar con el repositorio
 * correspondiente al usuario activo.
 */
public class Launcher {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // Sesion compartida
            SessionController session =
                    new SessionController();

            /*
             * LABORATORIO 08:
             *
             * Adaptador que delega las operaciones
             * al repositorio del usuario activo.
             *
             * De esta manera, Ruleta no necesita
             * conocer ni gestionar las sesiones.
             */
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
            Ruleta ruleta =
                    new Ruleta(repositorioActivo);

            // Controlador de la ruleta
            RuletaController ruletaController =
                    new RuletaController(ruleta, session);

            // Controlador del historial
            ResultadoController resultadoController =
                    new ResultadoController(session);

            // Ventana principal de inicio de sesion
            VentanaLogin ventanaLogin =
                    new VentanaLogin(
                            session,
                            ruletaController,
                            resultadoController
                    );

            ventanaLogin.mostrarVentana();
        });
    }
}
