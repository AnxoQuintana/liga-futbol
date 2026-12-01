package com.adat.liga_futbol.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "goles")
public class Gol {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "minuto", nullable = false)
    private Integer minuto;

    @Column(name = "penalti", nullable = false)
    private boolean dePenalti;

    @Column(name = "propia_puerta", nullable = false)
    private boolean enPropiaPuerta;

    @ManyToOne(optional = false)
    @JoinColumn(name = "partido_id", nullable = false)
    private Partido partido;

    @ManyToOne(optional = false)
    @JoinColumn(name = "goleador_id", nullable = false)
    private Jugador goleador;

    @ManyToOne
    @JoinColumn(name = "asistente_id", nullable = false)
    private Jugador asistente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "equipo_id", nullable = false)
    private Equipo equipo;

    public Gol(Long id, Integer minuto, boolean dePenalti, boolean enPropiaPuerta) {
        this.id = id;
        this.minuto = minuto;
        this.dePenalti = dePenalti;
        this.enPropiaPuerta = enPropiaPuerta;
    }

    public Gol() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getMinuto() {
        return minuto;
    }

    public void setMinuto(Integer minuto) {
        this.minuto = minuto;
    }

    public boolean isDePenalti() {
        return dePenalti;
    }

    public void setDePenalti(boolean dePenalti) {
        this.dePenalti = dePenalti;
    }

    public boolean isEnPropiaPuerta() {
        return enPropiaPuerta;
    }

    public void setEnPropiaPuerta(boolean enPropiaPuerta) {
        this.enPropiaPuerta = enPropiaPuerta;
    }

    public Partido getPartido() {
        return partido;
    }

    public void setPartido(Partido partido) {
        this.partido = partido;
    }

    public Jugador getGoleador() {
        return goleador;
    }

    public void setGoleador(Jugador goleador) {
        this.goleador = goleador;
    }

    public Jugador getAsistente() {
        return asistente;
    }

    public void setAsistente(Jugador asistente) {
        this.asistente = asistente;
    }

    public Equipo getEquipo() {
        return equipo;
    }

    public void setEquipo(Equipo equipo) {
        this.equipo = equipo;
    }

    @Override
    public String toString() {
        return "Gol [id=" + id + ", minuto=" + minuto + ", dePenalti=" + dePenalti + ", enPropiaPuerta="
                + enPropiaPuerta + "]";
    }
}
