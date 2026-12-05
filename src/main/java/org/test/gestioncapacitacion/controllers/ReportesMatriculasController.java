package org.test.gestioncapacitacion.controllers;

import org.test.gestioncapacitacion.dao.CursoDAO;
import org.test.gestioncapacitacion.models.Curso;
import org.test.gestioncapacitacion.services.ReporteService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class ReportesMatriculasController {

    private static final int LONGITUD_MAXIMA_CODIGO = 15;   // igual que VARCHAR(15)

    @FXML private TextField txtCodigoCurso;

    private final CursoDAO cursoDAO = new CursoDAO();
    private final ReporteService reporteService = new ReporteService();

    // ---------- Reporte 1 ----------
    @FXML
    private void onGenerarReporteGeneral() {
        // No usa el TextField: funciona sin importar lo que tenga escrito
        try {
            reporteService.mostrarReporteGeneral();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexión",
                    "No se pudo conectar a la base de datos.\n" + e.getMessage());
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al generar el reporte",
                    "Ocurrió un problema al generar el reporte general.\n" + e.getMessage());
        }
    }

    // ---------- Reporte 2 ----------
    @FXML
    private void onGenerarReportePorCurso() {
        // Recuperar el texto y eliminar espacios exteriores
        String codigo = txtCodigoCurso.getText() == null ? "" : txtCodigoCurso.getText().trim();

        // Validación 1: no vacío
        if (codigo.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato requerido",
                    "Ingrese el código del curso (ejemplo: CUR-001).");
            return;
        }

        // Validación 2: máximo 15 caracteres
        if (codigo.length() > LONGITUD_MAXIMA_CODIGO) {
            mostrarAlerta(Alert.AlertType.WARNING, "Código demasiado largo",
                    "El código del curso no puede superar " + LONGITUD_MAXIMA_CODIGO
                    + " caracteres (ingresó " + codigo.length() + ").");
            return;
        }

        try {
            // Validación 3: el código existe
            Curso curso = cursoDAO.buscarPorCodigo(codigo);
            if (curso == null) {
                mostrarAlerta(Alert.AlertType.WARNING, "Curso no encontrado",
                        "No existe un curso con el código " + codigo + ".");
                return;
            }

            // Validación 4: el curso tiene matrículas
            if (cursoDAO.contarMatriculas(curso.getIdCurso()) == 0) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Sin matrículas",
                        "El curso " + curso.getCodigo() + " - " + curso.getNombre()
                        + " no tiene matrículas registradas.");
                return;
            }

            // Todo válido: generar el reporte enviando el código como String
            reporteService.mostrarReportePorCurso(codigo);

        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexión",
                    "No se pudo consultar la base de datos.\n" + e.getMessage());
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al generar el reporte",
                    "Ocurrió un problema al generar el reporte del curso.\n" + e.getMessage());
        }
    }

    // ---------- Utilidad ----------
    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
