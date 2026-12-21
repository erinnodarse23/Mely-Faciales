package com.melyfaciales.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "servicios")
public class Servicio {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "nombre", length = 120, nullable = false)
    private String nombre;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "incluye", columnDefinition = "TEXT")
    private String incluye;

    @Column(name = "imagen_url", columnDefinition = "TEXT")
    private String imagenUrl;

    @Column(name = "video_url", columnDefinition = "TEXT")
    private String videoUrl;

    @Column(name = "precio", precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(name = "orden", nullable = false)
    private int orden;

    @Column(name = "activo", nullable = false)
    private boolean activo;

    @OneToMany(mappedBy = "servicio", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("orden ASC")
    private List<ServicioOpcion> opciones = new ArrayList<>();

    @OneToMany(mappedBy = "servicio", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("orden ASC")
    private List<ServicioFoto> fotos = new ArrayList<>();

    protected Servicio() {
    }

    public Servicio(String nombre, String descripcion, String imagenUrl, BigDecimal precio, boolean activo) {
        this(nombre, descripcion, null, imagenUrl, null, precio, 0, activo);
    }

    public Servicio(String nombre, String descripcion, String incluye, String imagenUrl, String videoUrl,
                    BigDecimal precio, int orden, boolean activo) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.incluye = incluye;
        this.imagenUrl = imagenUrl;
        this.videoUrl = videoUrl;
        this.precio = precio;
        this.orden = orden;
        this.activo = activo;
    }

    public void actualizarContenido(String descripcion, String imagenUrl, BigDecimal precio, boolean activo) {
        this.descripcion = descripcion;
        this.imagenUrl = imagenUrl;
        this.precio = precio;
        this.activo = activo;
    }

    public void actualizar(String nombre, String descripcion, String incluye, String imagenUrl, String videoUrl,
                           BigDecimal precio, int orden, boolean activo) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.incluye = incluye;
        this.imagenUrl = imagenUrl;
        this.videoUrl = videoUrl;
        this.precio = precio;
        this.orden = orden;
        this.activo = activo;
    }

    public void reemplazarOpciones(List<ServicioOpcion> nuevas) {
        this.opciones.clear();
        if (nuevas != null) {
            nuevas.forEach(this::agregarOpcion);
        }
    }

    public void agregarOpcion(ServicioOpcion opcion) {
        this.opciones.add(opcion);
        opcion.setServicio(this);
    }

    public void agregarFoto(ServicioFoto foto) {
        this.fotos.add(foto);
        foto.setServicio(this);
    }

    public void limpiarFotos() {
        this.fotos.clear();
    }

    public void desactivar() {
        this.activo = false;
    }

    public UUID getId() {
        return id;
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

    public String getImagenUrl() {
        return imagenUrl;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public int getOrden() {
        return orden;
    }

    public boolean isActivo() {
        return activo;
    }

    public List<ServicioOpcion> getOpciones() {
        return opciones;
    }

    public List<ServicioFoto> getFotos() {
        return fotos;
    }

    public List<String> getFotoUrls() {
        return fotos.stream()
                .sorted(Comparator.comparingInt(ServicioFoto::getOrden))
                .map(ServicioFoto::getUrl)
                .toList();
    }
}
