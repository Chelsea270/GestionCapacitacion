package org.test.gestioncapacitacion.models;

import java.math.BigDecimal;

public class Curso {
    private final int idCurso;
    private final String codigo;
    private final String nombre;
    private final int duracionHoras;
    private final BigDecimal precio;   // NUMERIC(10,2) → BigDecimal

    public Curso(int idCurso, String codigo, String nombre, int duracionHoras, BigDecimal precio) {
        this.idCurso = idCurso;
        this.codigo = codigo;
        this.nombre = nombre;
        this.duracionHoras = duracionHoras;
        this.precio = precio;
    }

    public int getIdCurso() { return idCurso; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public int getDuracionHoras() { return duracionHoras; }
    public BigDecimal getPrecio() { return precio; }
}
