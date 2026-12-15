package Launcher;

import Controlador.ResultadoController;
import Controlador.RuletaController;
import Controlador.SessionController;

import Datos.IRepositorioResultados;
import Datos.RepositorioEnMemoria;

import Modelo.Ruleta;

import Vista.VentanaLogin;

import javax.swing.SwingUtilities;

/**
 * Clase principal de Casino BlackCat.
 *
 * Inicializa los componentes del sistema
 * y conecta las dependencias necesarias
 * para iniciar la aplicacion.
 */
public class Launcher {

    // Inicia la aplicacion Casino BlackCat
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // Crea la sesion compartida
            SessionController session =
                    new SessionController();

            // LABORATORIO 08:
            // Crea un repositorio utilizando la interfaz.
            // Por ahora utilizamos almacenamiento en memoria.
            IRepositorioResultados repositorio =
                    new RepositorioEnMemoria();

            // INYECCION DE DEPENDENCIAS:
            // La ruleta recibe el repositorio mediante
            // su constructor, sin conocer su implementacion.
            Ruleta ruleta = new Ruleta(repositorio);

            // Conecta la ruleta con la sesion
            RuletaController ruletaController =
                    new RuletaController(ruleta, session);

            // Permite consultar el historial
            // del usuario que inicio sesion
            ResultadoController resultadoController =
                    new ResultadoController(session);

            // Abre la ventana de inicio de sesion
            // utilizando los controladores compartidos
            VentanaLogin ventanaLogin =
                    new VentanaLogin(
                            session,
                            ruletaController,
                            resultadoController
                    );

            // Muestra la interfaz principal
            ventanaLogin.mostrarVentana();

        });
    }
}
