package com.melyfaciales.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.melyfaciales.domain.Administradora;
import com.melyfaciales.domain.Rol;
import com.melyfaciales.infrastructure.security.IntentosAcceso;
import com.melyfaciales.repository.AdministradoraRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.http.HttpHeaders;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AccesoWebTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AdministradoraRepository administradoraRepository;

    @Autowired
    private IntentosAcceso intentosAcceso;

    @BeforeEach
    void setUp() {
        intentosAcceso.limpiar();
        if (administradoraRepository.findByUsuario("mely").isEmpty()) {
            administradoraRepository.save(new Administradora("mely", "Mely", Rol.ADMIN));
        }
    }

    @Test
    void accesoMuestraFormularioConPasswordYSinUsuarioDeTexto() throws Exception {
        MvcResult result = mockMvc.perform(get("/acceso"))
                .andExpect(status().isOk())
                .andReturn();

        String html = result.getResponse().getContentAsString();
        assertThat(html).contains("name=\"clave\"");
        assertThat(html).contains("type=\"password\"");
        assertThat(html).contains("name=\"usuario\"");
        assertThat(html).contains("type=\"hidden\"");
        assertThat(html).contains("name=\"_csrf\"");
        assertThat(html).contains("name=\"volver\"");
        assertThat(html).doesNotContain("id=\"usuario\"");
    }

    @Test
    void accesoPriorizaVolverSobreReferer() throws Exception {
        MvcResult result = mockMvc.perform(get("/acceso")
                        .param("volver", "/servicios?x=1")
                        .header("Referer", "http://localhost:5173/resenas"))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(result.getModelAndView().getModel().get("volver")).isEqualTo("/servicios?x=1");
    }

    @Test
    void accesoTomaElOrigenDelReferer() throws Exception {
        MvcResult result = mockMvc.perform(get("/acceso")
                        .header("Referer", "http://localhost:5173/resenas?tab=1"))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(result.getModelAndView().getModel().get("volver")).isEqualTo("/resenas?tab=1");
    }

    @Test
    void accesoDescartaOrigenesInseguros() throws Exception {
        MvcResult result = mockMvc.perform(get("/acceso").param("volver", "//evil.com"))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(result.getModelAndView().getModel().get("volver")).isEqualTo("/");

        result = mockMvc.perform(get("/acceso").param("volver", "/acceso"))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(result.getModelAndView().getModel().get("volver")).isEqualTo("/");

        result = mockMvc.perform(get("/acceso").param("volver", "/servicios%0d%0aSet-Cookie:%20x=1"))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(result.getModelAndView().getModel().get("volver")).isEqualTo("/");
    }

    @Test
    void accesoQuitaElContextoDelReferer() throws Exception {
        MvcResult result = mockMvc.perform(get("/app/acceso")
                        .contextPath("/app")
                        .header("Referer", "http://localhost:8080/app/servicios?x=1"))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(result.getModelAndView().getModel().get("volver")).isEqualTo("/servicios?x=1");
    }

    @Test
    void loginCorrectoSinOrigenRedirigeARaiz() throws Exception {
        MvcResult result = mockMvc.perform(post("/acceso")
                        .with(csrf())
                        .param("usuario", "mely")
                        .param("clave", "clave-de-prueba"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();

        assertLocationRelativa(result, "/");
    }

    @Test
    void loginCorrectoRedirigeAlOrigen() throws Exception {
        MvcResult result = mockMvc.perform(post("/acceso")
                        .with(csrf())
                        .param("usuario", "mely")
                        .param("clave", "clave-de-prueba")
                        .param("volver", "/servicios?x=1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/servicios?x=1"))
                .andReturn();

        assertLocationRelativa(result, "/servicios?x=1");
    }

    @Test
    void loginCorrectoConOrigenExternoRedirigeARaiz() throws Exception {
        MvcResult result = mockMvc.perform(post("/acceso")
                        .with(csrf())
                        .param("usuario", "mely")
                        .param("clave", "clave-de-prueba")
                        .param("volver", "//evil.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();

        assertLocationRelativa(result, "/");
    }

    @Test
    void loginCorrectoConContextoRedirigeAlOrigenRelativoAlContexto() throws Exception {
        MvcResult result = mockMvc.perform(post("/app/acceso")
                        .contextPath("/app")
                        .with(csrf())
                        .param("usuario", "mely")
                        .param("clave", "clave-de-prueba")
                        .param("volver", "/app/servicios?x=1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/servicios?x=1"))
                .andReturn();

        assertLocationRelativa(result, "/servicios?x=1");
    }

    @Test
    void loginIncorrectoRedirigeAAccesoConError() throws Exception {
        MvcResult result = mockMvc.perform(post("/acceso")
                        .with(csrf())
                        .param("usuario", "mely")
                        .param("clave", "mala"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/acceso?error"))
                .andReturn();

        assertLocationRelativa(result, "/acceso?error");
    }

    @Test
    void loginIncorrectoConservaElOrigen() throws Exception {
        MvcResult result = mockMvc.perform(post("/acceso")
                        .with(csrf())
                        .param("usuario", "mely")
                        .param("clave", "mala")
                        .param("volver", "/servicios?x=1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/acceso?error&volver=%2Fservicios%3Fx%3D1"))
                .andReturn();

        assertLocationRelativa(result, "/acceso?error&volver=%2Fservicios%3Fx%3D1");
    }

    @Test
    void panelAnonimoRedirigeAAcceso() throws Exception {
        mockMvc.perform(get("/panel"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/acceso"));
    }

    @Test
    void panelConAdminAutenticadoResponde200() throws Exception {
        mockMvc.perform(get("/panel").with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void postSinCsrfEsRechazado() throws Exception {
        mockMvc.perform(post("/acceso")
                        .param("usuario", "mely")
                        .param("clave", "clave-de-prueba"))
                .andExpect(status().isForbidden());
    }

    @Test
    void bloqueoTrasIntentosFallidosRedirigeAAccesoConError() throws Exception {
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/acceso")
                            .with(csrf())
                            .param("usuario", "mely")
                            .param("clave", "mala"));
        }

        mockMvc.perform(post("/acceso")
                        .with(csrf())
                        .param("usuario", "mely")
                        .param("clave", "clave-de-prueba"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/acceso?error"));
    }

    @Test
    void logoutConSesionDevuelve204YDesactivaLaSesion() throws Exception {
        MvcResult login = mockMvc.perform(post("/acceso")
                        .with(csrf())
                        .param("usuario", "mely")
                        .param("clave", "clave-de-prueba"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();

        org.springframework.mock.web.MockHttpSession session =
                (org.springframework.mock.web.MockHttpSession) login.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(post("/salir")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/panel"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/acceso"));
    }

    @Test
    void apiPublicaSinAutenticacion() throws Exception {
        mockMvc.perform(get("/api/servicios")).andExpect(status().isOk());
        mockMvc.perform(get("/api/resenas")).andExpect(status().isOk());
    }

    @Test
    void sesionAdminAnonimaDevuelve401Json() throws Exception {
        mockMvc.perform(get("/api/admin/sesion"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("No autenticado"));
    }

    @Test
    void sesionAdminConUsuarioNormalDevuelve403Json() throws Exception {
        mockMvc.perform(get("/api/admin/sesion").with(user("ana").roles("USER")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensaje").value("Acceso denegado"));
    }

    @Test
    void sesionAdminConAdminDevuelve200() throws Exception {
        mockMvc.perform(get("/api/admin/sesion").with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticada").value(true));
    }

    @Test
    void apiUuidInvalidoDevuelve400() throws Exception {
        mockMvc.perform(get("/api/servicios/no-es-uuid")).andExpect(status().isBadRequest());
    }

    @Test
    void apiDetallePublico() throws Exception {
        mockMvc.perform(get("/api/servicios/00000000-0000-0000-0000-000000000099"))
                .andExpect(status().isNotFound());
    }

    @Test
    void apiEscrituraProtegida() throws Exception {
        mockMvc.perform(post("/api/resenas"))
                .andExpect(status().isForbidden());
    }

    @Test
    void logoutInvalidaSesion() throws Exception {
        MvcResult login = mockMvc.perform(post("/acceso")
                        .with(csrf())
                        .param("usuario", "mely")
                        .param("clave", "clave-de-prueba"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();

        org.springframework.mock.web.MockHttpSession session = (org.springframework.mock.web.MockHttpSession) login.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(post("/salir")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        assertThat(session.isInvalid()).isTrue();

        mockMvc.perform(get("/panel"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/acceso"));
    }

    @Test
    void panelContieneCsrf() throws Exception {
        MvcResult result = mockMvc.perform(get("/panel").with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(result.getResponse().getContentAsString()).contains("name=\"_csrf\"");
    }

    private void assertLocationRelativa(MvcResult result, String esperado) {
        String location = result.getResponse().getHeader(HttpHeaders.LOCATION);
        assertThat(location).isEqualTo(esperado);
        assertThat(location).doesNotContain("localhost:8080");
        assertThat(location).doesNotContain("http://");
        assertThat(location).doesNotContain("https://");
    }
}
