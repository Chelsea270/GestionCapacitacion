package org.test.gestioncapacitacion.models;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Matricula {
    private final int idMatricula;
    private final Curso curso;          // relación: cada matrícula pertenece a UN curso
    private final String participante;
    private final String correo;
    private final LocalDate fechaMatricula;
    private final BigDecimal montoPagado;
    private final String estado;

    public Matricula(int idMatricula, Curso curso, String participante, String correo,
                     LocalDate fechaMatricula, BigDecimal montoPagado, String estado) {
        this.idMatricula = idMatricula;
        this.curso = curso;
        this.participante = participante;
        this.correo = correo;
        this.fechaMatricula = fechaMatricula;
        this.montoPagado = montoPagado;
        this.estado = estado;
    }

    public int getIdMatricula() { return idMatricula; }
    public Curso getCurso() { return curso; }
    public String getParticipante() { return participante; }
    public String getCorreo() { return correo; }
    public LocalDate getFechaMatricula() { return fechaMatricula; }
    public BigDecimal getMontoPagado() { return montoPagado; }
    public String getEstado() { return estado; }
}
