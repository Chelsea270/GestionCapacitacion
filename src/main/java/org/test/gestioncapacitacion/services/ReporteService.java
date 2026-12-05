package org.test.gestioncapacitacion.services;

import org.test.gestioncapacitacion.dao.ConexionBD;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

import javax.swing.SwingUtilities;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class ReporteService {

    private static final String RUTA_GENERAL = "/reports/reporte_general_matriculas.jrxml";
    private static final String RUTA_CURSO   = "/reports/reporte_matriculas_curso.jrxml";

    /** Reporte 1: sin parámetros. */
    public void mostrarReporteGeneral() throws JRException, SQLException, IOException {
        generarYMostrar(RUTA_GENERAL, new HashMap<>(), "Reporte general de matrículas");
    }

    /** Reporte 2: envía P_CODIGO_CURSO como String. */
    public void mostrarReportePorCurso(String codigoCurso) throws JRException, SQLException, IOException {
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("P_CODIGO_CURSO", codigoCurso);   // mismo nombre y tipo (String) que en el JRXML
        generarYMostrar(RUTA_CURSO, parametros, "Matrículas del curso " + codigoCurso);
    }

    private void generarYMostrar(String ruta, Map<String, Object> parametros, String titulo)
            throws JRException, SQLException, IOException {

        try (InputStream jrxml = getClass().getResourceAsStream(ruta);
             Connection con = ConexionBD.obtenerConexion()) {

            if (jrxml == null) {
                throw new JRException("No se encontró el archivo del reporte: " + ruta);
            }

            // 1. Compilar: .jrxml → JasperReport
            JasperReport reporte = JasperCompileManager.compileReport(jrxml);

            // 2. Llenar: ejecuta la consulta del JRXML con la conexión y los parámetros
            JasperPrint impresion = JasperFillManager.fillReport(reporte, parametros, con);

            // 3. Mostrar en el visor (Swing). false = cerrar el visor NO cierra la app
            SwingUtilities.invokeLater(() -> {
                JasperViewer viewer = new JasperViewer(impresion, false);
                viewer.setTitle(titulo);
                viewer.setVisible(true);
            });
        }
    }
}
