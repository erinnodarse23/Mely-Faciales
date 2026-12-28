package com.melyfaciales.service;

import com.melyfaciales.domain.ResultadoCaso;
import com.melyfaciales.domain.ResultadoSesion;
import com.melyfaciales.dto.request.ResultadoCasoRequest;
import com.melyfaciales.dto.request.ResultadoSesionRequest;
import com.melyfaciales.dto.response.ResultadoCasoResponse;
import com.melyfaciales.dto.response.ResultadoSesionResponse;
import com.melyfaciales.infrastructure.MediaStorage;
import com.melyfaciales.repository.ResultadoCasoRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ResultadoService implements GestionResultados {

    private static final Logger log = LoggerFactory.getLogger(ResultadoService.class);
    private static final int MAX_SESIONES = 10;

    private final ResultadoCasoRepository casos;
    private final MediaStorage media;

    public ResultadoService(ResultadoCasoRepository casos, MediaStorage media) {
        this.casos = casos;
        this.media = media;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResultadoCasoResponse> listarActivos() {
        return casos.findByActivoTrueOrderByOrdenAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ResultadoCasoResponse obtenerActivo(UUID id) {
        ResultadoCaso caso = casos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Caso de resultados no encontrado"));
        if (!caso.isActivo()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Caso de resultados no encontrado");
        }
        return toResponse(caso);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResultadoCasoResponse> listarAdmin() {
        return casos.findAll().stream()
                .sorted(Comparator.comparingInt(ResultadoCaso::getOrden))
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ResultadoCasoResponse obtenerAdmin(UUID id) {
        return toResponse(buscar(id));
    }

    @Override
    @Transactional
    public ResultadoCasoResponse crear(ResultadoCasoRequest datos,
                                      byte[] fotoAntes, String nombreFotoAntes,
                                      List<byte[]> fotosSesiones, List<String> nombresFotosSesiones) {
        String titulo = normalizarTitulo(datos.titulo());
        String comentario = normalizarObligatorio(datos.comentarioAntes(), "El comentario de antes es obligatorio");
        List<ResultadoSesionRequest> sesiones = validarSesionesBase(datos.sesiones());
        Archivo archivoAntes = archivo(fotoAntes, nombreFotoAntes, 0);
        if (archivoAntes == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La foto de antes es obligatoria");
        }
        List<Archivo> archivosSesiones = archivos(fotosSesiones, nombresFotosSesiones);
        validarConteo(sesiones.size(), archivosSesiones.size(),
                "Faltan fotos de sesión", "Sobran fotos de sesión");
        for (ResultadoSesionRequest sesion : sesiones) {
            if (sesion.id() != null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Las sesiones nuevas no deben tener id");
            }
        }
        int orden = datos.orden() == null ? 0 : datos.orden();
        boolean activo = datos.activo() == null || datos.activo();

        List<String> urlsNuevas = new ArrayList<>();
        try {
            String fotoAntesUrl = media.guardarFoto(archivoAntes.contenido(), archivoAntes.nombre());
            urlsNuevas.add(fotoAntesUrl);
            ResultadoCaso caso = new ResultadoCaso(titulo, comentario, fotoAntesUrl, orden, activo);
            for (int i = 0; i < sesiones.size(); i++) {
                String descripcion = normalizarObligatorio(sesiones.get(i).descripcion(),
                        "La descripción de la sesión es obligatoria");
                String fotoUrl = media.guardarFoto(archivosSesiones.get(i).contenido(),
                        archivosSesiones.get(i).nombre());
                urlsNuevas.add(fotoUrl);
                caso.agregarSesion(new ResultadoSesion(descripcion, fotoUrl, i));
            }
            return toResponse(casos.save(caso));
        } catch (RuntimeException e) {
            urlsNuevas.forEach(this::eliminarMediaNuevaSiFalla);
            throw e;
        }
    }

    @Override
    @Transactional
    public ResultadoCasoResponse actualizar(UUID id, ResultadoCasoRequest datos,
                                            byte[] fotoAntes, String nombreFotoAntes,
                                            List<byte[]> fotosSesiones, List<String> nombresFotosSesiones) {
        ResultadoCaso caso = buscar(id);
        String titulo = normalizarTitulo(datos.titulo());
        String comentario = normalizarObligatorio(datos.comentarioAntes(), "El comentario de antes es obligatorio");
        List<ResultadoSesionRequest> sesiones = validarSesionesBase(datos.sesiones());
        Archivo archivoAntes = archivo(fotoAntes, nombreFotoAntes, 0);
        List<Archivo> archivosSesiones = archivos(fotosSesiones, nombresFotosSesiones);

        Map<UUID, ResultadoSesion> existentes = new HashMap<>();
        for (ResultadoSesion sesion : caso.getSesiones()) {
            existentes.put(sesion.getId(), sesion);
        }
        Set<UUID> conservadas = new HashSet<>();
        List<SesionResuelta> resueltas = new ArrayList<>();
        int fotosEsperadas = 0;
        for (ResultadoSesionRequest sesion : sesiones) {
            String descripcion = normalizarObligatorio(sesion.descripcion(),
                    "La descripción de la sesión es obligatoria");
            ResultadoSesion actual = null;
            boolean reemplazaFoto = true;
            if (sesion.id() != null) {
                actual = existentes.get(sesion.id());
                if (actual == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La sesión no pertenece al caso");
                }
                if (!conservadas.add(sesion.id())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La sesión está repetida");
                }
                reemplazaFoto = Boolean.TRUE.equals(sesion.nuevaFoto());
            }
            if (reemplazaFoto) {
                fotosEsperadas++;
            }
            resueltas.add(new SesionResuelta(actual, descripcion, reemplazaFoto));
        }
        validarConteo(fotosEsperadas, archivosSesiones.size(),
                "Faltan fotos de sesión", "Sobran fotos de sesión");

        int indiceArchivo = 0;
        List<String> fotosAnteriores = new ArrayList<>();
        List<String> urlsNuevas = new ArrayList<>();
        try {
            String fotoAntesFinal = caso.getFotoAntesUrl();
            if (archivoAntes != null) {
                fotoAntesFinal = media.guardarFoto(archivoAntes.contenido(), archivoAntes.nombre());
                urlsNuevas.add(fotoAntesFinal);
                fotosAnteriores.add(caso.getFotoAntesUrl());
            }
            for (SesionResuelta resuelta : resueltas) {
                if (resuelta.reemplazaFoto()) {
                    Archivo archivo = archivosSesiones.get(indiceArchivo++);
                    resuelta.setFotoUrl(media.guardarFoto(archivo.contenido(), archivo.nombre()));
                    urlsNuevas.add(resuelta.fotoUrl());
                    if (resuelta.existente() != null) {
                        fotosAnteriores.add(resuelta.existente().getFotoUrl());
                    }
                } else {
                    resuelta.setFotoUrl(resuelta.existente().getFotoUrl());
                }
            }
            for (ResultadoSesion actual : new ArrayList<>(caso.getSesiones())) {
                if (!conservadas.contains(actual.getId())) {
                    fotosAnteriores.add(actual.getFotoUrl());
                    caso.quitarSesion(actual);
                }
            }
            for (int i = 0; i < resueltas.size(); i++) {
                SesionResuelta resuelta = resueltas.get(i);
                if (resuelta.existente() != null) {
                    resuelta.existente().actualizar(resuelta.descripcion(), resuelta.fotoUrl(), i);
                } else {
                    caso.agregarSesion(new ResultadoSesion(resuelta.descripcion(), resuelta.fotoUrl(), i));
                }
            }
            caso.actualizar(titulo, comentario, fotoAntesFinal,
                    datos.orden() == null ? caso.getOrden() : datos.orden(),
                    datos.activo() == null ? caso.isActivo() : datos.activo());
            ResultadoCaso guardado = casos.save(caso);
            fotosAnteriores.stream().distinct().forEach(this::eliminarMediaTrasCommit);
            return toResponse(guardado);
        } catch (RuntimeException e) {
            urlsNuevas.forEach(this::eliminarMediaNuevaSiFalla);
            throw e;
        }
    }

    @Override
    @Transactional
    public void eliminar(UUID id) {
        ResultadoCaso caso = buscar(id);
        List<String> rutas = new ArrayList<>();
        rutas.add(caso.getFotoAntesUrl());
        caso.getSesiones().forEach(sesion -> rutas.add(sesion.getFotoUrl()));
        casos.delete(caso);
        rutas.stream().distinct().forEach(this::eliminarMediaTrasCommit);
    }

    private ResultadoCaso buscar(UUID id) {
        return casos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Caso de resultados no encontrado"));
    }

    private List<ResultadoSesionRequest> validarSesionesBase(List<ResultadoSesionRequest> sesiones) {
        if (sesiones == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La lista de sesiones es obligatoria");
        }
        if (sesiones.size() > MAX_SESIONES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Máximo 10 sesiones por caso");
        }
        for (ResultadoSesionRequest sesion : sesiones) {
            if (sesion == null || sesion.nuevaFoto() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La sesión es inválida");
            }
        }
        return sesiones;
    }

    private void validarConteo(int esperados, int recibidos, String falta, String sobra) {
        if (recibidos < esperados) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    falta + ": se esperaban " + esperados + " y se recibieron " + recibidos + ".");
        }
        if (recibidos > esperados) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    sobra + ": se esperaban " + esperados + " y se recibieron " + recibidos + ".");
        }
    }

    private String normalizarTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            return null;
        }
        return titulo.trim();
    }

    private String normalizarObligatorio(String valor, String mensaje) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
        }
        return valor.trim();
    }

    private record Archivo(byte[] contenido, String nombre) {
    }

    private static final class SesionResuelta {
        private final ResultadoSesion existente;
        private final String descripcion;
        private final boolean reemplazaFoto;
        private String fotoUrl;

        SesionResuelta(ResultadoSesion existente, String descripcion, boolean reemplazaFoto) {
            this.existente = existente;
            this.descripcion = descripcion;
            this.reemplazaFoto = reemplazaFoto;
        }

        ResultadoSesion existente() {
            return existente;
        }

        String descripcion() {
            return descripcion;
        }

        boolean reemplazaFoto() {
            return reemplazaFoto;
        }

        String fotoUrl() {
            return fotoUrl;
        }

        void setFotoUrl(String fotoUrl) {
            this.fotoUrl = fotoUrl;
        }
    }

    private Archivo archivo(byte[] contenido, String nombre, int indice) {
        if (contenido == null || contenido.length == 0) {
            return null;
        }
        return new Archivo(contenido, nombreFoto(nombre, indice));
    }

    private List<Archivo> archivos(List<byte[]> contenidos, List<String> nombres) {
        List<Archivo> resultado = new ArrayList<>();
        if (contenidos == null) {
            return resultado;
        }
        for (int i = 0; i < contenidos.size(); i++) {
            Archivo archivo = archivo(contenidos.get(i),
                    nombres != null && i < nombres.size() ? nombres.get(i) : null, i);
            if (archivo != null) {
                resultado.add(archivo);
            }
        }
        return resultado;
    }

    private String nombreFoto(String nombre, int indice) {
        if (nombre != null && !nombre.isBlank()) {
            return nombre;
        }
        return "foto-" + (indice + 1) + ".jpg";
    }

    private ResultadoCasoResponse toResponse(ResultadoCaso caso) {
        List<ResultadoSesionResponse> sesiones = caso.getSesionesOrdenadas().stream()
                .map(s -> new ResultadoSesionResponse(s.getId(), s.getDescripcion(), s.getFotoUrl(), s.getOrden()))
                .toList();
        return new ResultadoCasoResponse(
                caso.getId(),
                caso.getTitulo(),
                caso.getComentarioAntes(),
                caso.getFotoAntesUrl(),
                caso.getOrden(),
                caso.isActivo(),
                sesiones);
    }

    private void eliminarMediaNuevaSiFalla(String rutaNueva) {
        if (rutaNueva == null || rutaNueva.isBlank()) {
            return;
        }
        try {
            media.eliminar(rutaNueva);
        } catch (RuntimeException ex) {
            log.warn("No se pudo limpiar media nueva {}: {}", rutaNueva, ex.getMessage());
        }
    }

    private void eliminarMediaTrasCommit(String ruta) {
        if (ruta == null || ruta.isBlank()) {
            return;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    try {
                        media.eliminar(ruta);
                    } catch (RuntimeException e) {
                        log.warn("No se pudo eliminar media anterior {}: {}", ruta, e.getMessage());
                    }
                }
            });
        } else {
            try {
                media.eliminar(ruta);
            } catch (RuntimeException e) {
                log.warn("No se pudo eliminar media anterior {}: {}", ruta, e.getMessage());
            }
        }
    }
}
