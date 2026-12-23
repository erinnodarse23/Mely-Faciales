package com.melyfaciales.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "resenas")
public class Resena {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "servicio_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_resenas_servicio"))
    private Servicio servicio;

    @Column(name = "nombre_clienta", length = 80, nullable = false)
    private String nombreClienta;

    @Column(name = "apellido_clienta", length = 80, nullable = false)
    private String apellidoCliente;

    @Column(name = "valoracion", nullable = false,
            columnDefinition = "INTEGER CHECK (valoracion BETWEEN 1 AND 5)")
    private int valoracion;

    @Column(name = "comentario", columnDefinition = "TEXT", nullable = false)
    private String comentario;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "estado", length = 20, nullable = false,
            columnDefinition = "VARCHAR(20) CHECK (estado = 'PUBLICADA')")
    private EstadoResena estado;

    @Column(name = "fecha", nullable = false)
    private Instant fecha;

    @Column(name = "ip_envio", length = 45)
    private String ipEnvio;

    @Column(name = "huella_persona", length = 64)
    private String huellaPersona;

    @Column(name = "editable_hasta")
    private Instant editableHasta;

    @Column(name = "token_edicion_hash", length = 64)
    private String tokenEdicionHash;

    @OneToMany(mappedBy = "resena", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("orden ASC")
    private List<ResenaFoto> fotos = new ArrayList<>();

    @OneToMany(mappedBy = "resena", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<ResenaServicio> servicios = new LinkedHashSet<>();

    @OneToMany(mappedBy = "resena", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<ResenaOpcion> opciones = new LinkedHashSet<>();

    protected Resena() {
    }

    public Resena(Servicio servicio, String nombreClienta, String apellidoCliente, int valoracion,
                  String comentario, EstadoResena estado) {
        this.servicio = servicio;
        this.nombreClienta = nombreClienta;
        this.apellidoCliente = apellidoCliente;
        this.valoracion = valoracion;
        this.comentario = comentario;
        this.estado = estado;
        this.fecha = Instant.now();
    }

    public void publicar() {
        this.estado = EstadoResena.PUBLICADA;
    }

    public void registrarEnvio(String ipEnvio, String huellaPersona) {
        this.ipEnvio = ipEnvio;
        this.huellaPersona = huellaPersona;
    }

    public void configurarEdicion(Instant editableHasta, String tokenEdicionHash) {
        this.editableHasta = editableHasta;
        this.tokenEdicionHash = tokenEdicionHash;
    }

    public boolean esEditableEn(Instant momento) {
        return editableHasta != null && !momento.isAfter(editableHasta);
    }

    public void actualizarContenido(Servicio principal, String nombreClienta, String apellidoCliente,
                                    int valoracion, String comentario,
                                    List<Servicio> servicios, List<ServicioOpcion> opciones) {
        this.servicio = principal;
        this.nombreClienta = nombreClienta;
        this.apellidoCliente = apellidoCliente;
        this.valoracion = valoracion;
        this.comentario = comentario;
        this.servicios.clear();
        servicios.forEach(this::agregarServicio);
        this.opciones.clear();
        opciones.forEach(this::agregarOpcion);
    }

    public void reemplazarFotos(List<ResenaFoto> fotosNuevas) {
        this.fotos.clear();
        fotosNuevas.forEach(this::agregarFoto);
    }

    public void agregarFoto(ResenaFoto foto) {
        this.fotos.add(foto);
        foto.setResena(this);
    }

    public void agregarServicio(Servicio servicio) {
        this.servicios.add(new ResenaServicio(this, servicio));
    }

    public void agregarOpcion(ServicioOpcion opcion) {
        this.opciones.add(new ResenaOpcion(this, opcion));
    }

    public UUID getId() {
        return id;
    }

    public Servicio getServicio() {
        return servicio;
    }

    public String getNombreClienta() {
        return nombreClienta;
    }

    public String getApellidoCliente() {
        return apellidoCliente;
    }

    public int getValoracion() {
        return valoracion;
    }

    public String getComentario() {
        return comentario;
    }

    public EstadoResena getEstado() {
        return estado;
    }

    public Instant getFecha() {
        return fecha;
    }

    public String getIpEnvio() {
        return ipEnvio;
    }

    public String getHuellaPersona() {
        return huellaPersona;
    }

    public Instant getEditableHasta() {
        return editableHasta;
    }

    public String getTokenEdicionHash() {
        return tokenEdicionHash;
    }

    public List<ResenaFoto> getFotos() {
        return fotos;
    }

    public List<String> getFotoUrls() {
        return fotos.stream()
                .sorted(Comparator.comparingInt(ResenaFoto::getOrden))
                .map(ResenaFoto::getUrl)
                .distinct()
                .toList();
    }

    public List<String> getServicios() {
        return servicios.stream()
                .map(relacion -> relacion.getServicio().getNombre())
                .sorted()
                .toList();
    }

    public List<String> getOpciones() {
        return opciones.stream()
                .map(relacion -> relacion.getOpcion().getNombre())
                .distinct()
                .sorted()
                .toList();
    }
}
