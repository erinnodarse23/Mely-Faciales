package com.melyfaciales.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "servicio_opciones")
public class ServicioOpcion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "servicio_id", nullable = false)
    private Servicio servicio;

    @Column(name = "nombre", length = 120, nullable = false)
    private String nombre;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "incluye", columnDefinition = "TEXT")
    private String incluye;

    @Column(name = "video_url", columnDefinition = "TEXT")
    private String videoUrl;

    @Column(name = "orden", nullable = false)
    private int orden;

    @Column(name = "activo", nullable = false)
    private boolean activo;

    @OneToMany(mappedBy = "opcion", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("orden ASC")
    private List<OpcionFoto> fotos = new ArrayList<>();

    protected ServicioOpcion() {
    }

    public ServicioOpcion(String nombre, String descripcion, String incluye, int orden, boolean activo) {
        this(nombre, descripcion, incluye, null, orden, activo);
    }

    public ServicioOpcion(String nombre, String descripcion, String incluye, String videoUrl,
                          int orden, boolean activo) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.incluye = incluye;
        this.videoUrl = videoUrl;
        this.orden = orden;
        this.activo = activo;
    }

    void setServicio(Servicio servicio) {
        this.servicio = servicio;
    }

    public void actualizar(String nombre, String descripcion, String incluye, int orden, boolean activo) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.incluye = incluye;
        this.orden = orden;
        this.activo = activo;
    }

    public void actualizarMedia(String videoUrl, List<String> urlsFotos) {
        this.videoUrl = videoUrl;
        this.fotos.clear();
        for (int i = 0; i < urlsFotos.size(); i++) {
            agregarFoto(new OpcionFoto(urlsFotos.get(i), i));
        }
    }

    public void agregarFoto(OpcionFoto foto) {
        this.fotos.add(foto);
        foto.setOpcion(this);
    }

    public UUID getId() {
        return id;
    }

    public Servicio getServicio() {
        return servicio;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getIncluye() {
        return incluye;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public int getOrden() {
        return orden;
    }

    public boolean isActivo() {
        return activo;
    }

    public List<OpcionFoto> getFotos() {
        return fotos;
    }

    public List<String> getFotoUrls() {
        return fotos.stream()
                .sorted(Comparator.comparingInt(OpcionFoto::getOrden))
                .map(OpcionFoto::getUrl)
                .toList();
    }
}
