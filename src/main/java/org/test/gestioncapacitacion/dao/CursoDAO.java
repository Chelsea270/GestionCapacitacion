package org.test.gestioncapacitacion.dao;

import org.test.gestioncapacitacion.models.Curso;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CursoDAO {

    /** Busca un curso por su código único. Devuelve null si no existe. */
    public Curso buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT id_curso, codigo, nombre, duracion_horas, precio "
                   + "FROM academico.cursos WHERE codigo = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);   // parámetro, NUNCA concatenado

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Curso(
                            rs.getInt("id_curso"),
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getInt("duracion_horas"),
                            rs.getBigDecimal("precio"));
                }
                return null;
            }
        }
    }

    /** Cuenta cuántas matrículas tiene un curso. */
    public int contarMatriculas(int idCurso) throws SQLException {
        String sql = "SELECT COUNT(*) FROM academico.matriculas WHERE id_curso = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCurso);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();               // COUNT(*) siempre devuelve una fila
                return rs.getInt(1);
            }
        }
    }
}
