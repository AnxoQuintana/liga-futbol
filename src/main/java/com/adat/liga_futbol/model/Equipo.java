package com.adat.liga_futbol.model;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "equipos")
public class Equipo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "ciudad", nullable = false)
    private String ciudad;

    @Column(name = "anio_fundacion", nullable = false)
    private Integer anioFundacion;

    @Column(name = "escudo_url")
    private String escudoURL;

    @ManyToOne(optional = false)
    @JoinColumn(name = "estadio_id", nullable = false)
    private Estadio estadio;

    @OneToOne
    @JoinColumn(name = "entrenador_id", unique = true, nullable = false)
    private Entrenador entrenador;

    @OneToMany(mappedBy = "equipo")
    private List<Contrato> contratos;

    // IA
    @OneToMany(mappedBy = "equipo_local")
    private List<Partido> partidos_local;

    // IA
    @OneToMany(mappedBy = "equipo_visitante")
    private List<Partido> partidos_visitante;

    @OneToMany(mappedBy = "equipo")
    private List<Gol> goles;

    public Equipo() {
    }

    public Equipo(Long id, String nombre, String ciudad, Integer anioFundacion, String escudoURL) {
        this.id = id;
        this.nombre = nombre;
        this.ciudad = ciudad;
        this.anioFundacion = anioFundacion;
        this.escudoURL = escudoURL;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public Integer getAnioFundacion() {
        return anioFundacion;
    }

    public void setAnioFundacion(Integer anioFundacion) {
        this.anioFundacion = anioFundacion;
    }

    public String getEscudoURL() {
        return escudoURL;
    }

    public void setEscudoURL(String escudoURL) {
        this.escudoURL = escudoURL;
    }

    public Estadio getEstadio() {
        return estadio;
    }

    public void setEstadio(Estadio estadio) {
        this.estadio = estadio;
    }

    public Entrenador getEntrenador() {
        return entrenador;
    }

    public void setEntrenador(Entrenador entrenador) {
        this.entrenador = entrenador;
    }

    public List<Contrato> getContratos() {
        return contratos;
    }

    public void setContratos(List<Contrato> contratos) {
        this.contratos = contratos;
    }

    public List<Partido> getPartidosLocal() {
        return partidos_local;
    }

    public void setPartidosLocal(List<Partido> partidos_local) {
        this.partidos_local = partidos_local;
    }

    public List<Partido> getPartidosVisitante() {
        return partidos_visitante;
    }

    public void setPartidosVisitante(List<Partido> partidos_visitante) {
        this.partidos_visitante = partidos_visitante;
    }

    public List<Gol> getGoles() {
        return goles;
    }

    public void setGoles(List<Gol> goles) {
        this.goles = goles;
    }

    @Override
    public String toString() {
        String nomEstadio = (estadio != null) ? estadio.getNombre() : "Sin estadio";
        String nomEntrenador = (entrenador != null)
                ? entrenador.getNombre() + " " + entrenador.getApellidos()
                : "Sin entrenador";
        
        return String.format("Equipo { id = %d, nombre = '%s', ciudad = '%s', fundacion = %d, estadio = '%s', entrenador = '%s' }",
                id, nombre, ciudad, anioFundacion, nomEstadio, nomEntrenador);
    }
}
