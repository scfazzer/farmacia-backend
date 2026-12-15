package com.farmaciasalud.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "app.cors.additional-origins=http://192.168.1.13:8080")
class ApiIntegrationTest {

    @Autowired
    private WebApplicationContext wac;

    private MockMvc mockMvc;

    @Test
    void loginPreflightAcceptsOnlyTheConfiguredLanOrigin() throws Exception {
        mockMvc.perform(options("/api/auth/login")
                        .header("Origin", "http://192.168.1.13:8080")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://192.168.1.13:8080"));
        mockMvc.perform(options("/api/auth/login")
                        .header("Origin", "http://192.168.1.13:8081")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }

    @BeforeEach
    void setupMockMvc() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(wac)
                .apply(springSecurity())
                .build();
    }

    private String loginAsAdmin() throws Exception {
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"TestAdmin@2026"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();
        return JsonPath.read(res.getResponse().getContentAsString(), "$.token");
    }

    @Test
    void authLoginRejectsInvalidCredentials() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"wrong-password"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void keycloakDemoEndpointsWorkWithRoles() throws Exception {
        mockMvc.perform(get("/api/demo/public"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access").value("PUBLIC"));

        String token = loginAsAdmin();

        mockMvc.perform(get("/api/demo/empleado").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/demo/admin").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/demo/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(true));

        mockMvc.perform(get("/api/demo/me").with(jwt().jwt(j -> j.claim("preferred_username", "kc_user"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("kc_user"));
    }

    @Test
    void fullCrudAndDashboardAndValidationFlow() throws Exception {
        String token = loginAsAdmin();
        String auth = "Bearer " + token;

        // 1. Categoria CRUD
        MvcResult catRes = mockMvc.perform(post("/api/categorias")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"AnalgesicosTest","descripcion":"Para el dolor"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        Integer catId = JsonPath.read(catRes.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/categorias").header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(get("/api/categorias/" + catId).header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(get("/api/categorias/buscar?nombre=Analgesicos").header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(put("/api/categorias/" + catId)
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"AnalgesicosEdit","descripcion":"Actualizado"}
                                """))
                .andExpect(status().isOk());

        // 2. Proveedor CRUD
        MvcResult provRes = mockMvc.perform(post("/api/proveedores")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"FarmaProv","ruc":"20123456789","direccion":"Av 1","telefono":"999888777","email":"p@test.com"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        Integer provId = JsonPath.read(provRes.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/proveedores").header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(get("/api/proveedores/activos").header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(get("/api/proveedores/" + provId).header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(get("/api/proveedores/buscar?nombre=Farma").header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(put("/api/proveedores/" + provId)
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"FarmaProv2","ruc":"20123456789","direccion":"Av 2","telefono":"999888777","email":"p2@test.com"}
                                """))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/proveedores/" + provId + "/estado?activo=true").header("Authorization", auth))
                .andExpect(status().isOk());

        // 3. Cliente CRUD
        MvcResult cliRes = mockMvc.perform(post("/api/clientes")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Juan Perez","dni":"87654321","telefono":"987654321","email":"juan@test.com","direccion":"Lima"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        Integer cliId = JsonPath.read(cliRes.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/clientes").header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(get("/api/clientes/" + cliId).header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(get("/api/clientes/dni/87654321").header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(get("/api/clientes/buscar?nombre=Juan").header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(get("/api/clientes/" + cliId + "/historial").header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(put("/api/clientes/" + cliId)
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Juan Perez Edit","dni":"87654321","telefono":"987654321","email":"juan@test.com","direccion":"Surco"}
                                """))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/clientes/" + cliId + "/estado?activo=true").header("Authorization", auth))
                .andExpect(status().isOk());

        // 4. Usuario CRUD
        MvcResult usrRes = mockMvc.perform(post("/api/usuarios")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"cajero1","password":"Password123","nombreCompleto":"Cajero Uno","rol":"EMPLEADO"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        Integer usrId = JsonPath.read(usrRes.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/usuarios").header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(get("/api/usuarios/" + usrId).header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(put("/api/usuarios/" + usrId)
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"cajero1","nombreCompleto":"Cajero Actualizado","rol":"EMPLEADO"}
                                """))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/usuarios/" + usrId + "/estado?activo=false").header("Authorization", auth))
                .andExpect(status().isOk());

        // 5. Medicamento CRUD
        String fechaFutura = LocalDate.now().plusDays(20).toString();
        MvcResult medRes = mockMvc.perform(post("/api/medicamentos")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Paracetamol 500","principioActivo":"Paracetamol","presentacion":"Tabletas","concentracion":"500mg","precioVenta":12.5,"precioCompra":6.0,"stock":15,"stockMinimo":5,"fechaVencimiento":"%s","requiereReceta":false,"categoriaId":%d,"proveedorId":%d}
                                """.formatted(fechaFutura, catId, provId)))
                .andExpect(status().isCreated())
                .andReturn();
        Integer medId = JsonPath.read(medRes.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/medicamentos").header("Authorization", auth)).andExpect(status().isOk());
        MvcResult busqueda = mockMvc.perform(get("/api/medicamentos/buscar")
                        .param("q", "pArAcEtAmOl 500").header("Authorization", auth))
                .andExpect(status().isOk())
                .andReturn();
        List<Integer> encontrados = JsonPath.read(busqueda.getResponse().getContentAsString(), "$.contenido[*].id");
        assertTrue(encontrados.contains(medId));
        mockMvc.perform(get("/api/medicamentos/buscar")
                        .param("categoriaId", catId.toString())
                        .param("proveedorId", provId.toString())
                        .param("requiereReceta", "false")
                        .param("tamanio", "1")
                        .header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenido[0].id").value(medId))
                .andExpect(jsonPath("$.totalElementos").value(1));
        mockMvc.perform(get("/api/medicamentos/buscar")
                        .param("categoriaId", catId.toString())
                        .param("requiereReceta", "true")
                        .header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(0));
        mockMvc.perform(get("/api/medicamentos/" + medId).header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(get("/api/medicamentos/categoria/" + catId).header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(get("/api/medicamentos/proveedor/" + provId).header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(get("/api/medicamentos/stock-bajo").header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(get("/api/medicamentos/por-vencer?dias=30").header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(get("/api/medicamentos/receta?requiere=false").header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(patch("/api/medicamentos/" + medId)
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"precioVenta":13.0,"stock":20}
                                """))
                .andExpect(status().isOk());

        // 6. Venta CRUD & Anulacion
        MvcResult ventaRes = mockMvc.perform(post("/api/ventas")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clienteId":%d,"observacion":"Venta test","detalles":[{"medicamentoId":%d,"cantidad":2}]}
                                """.formatted(cliId, medId)))
                .andExpect(status().isCreated())
                .andReturn();
        Integer ventaId = JsonPath.read(ventaRes.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/ventas").header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(get("/api/ventas/" + ventaId).header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(get("/api/ventas/usuario/1").header("Authorization", auth)).andExpect(status().isOk());
        String desde = LocalDateTime.now().minusDays(1).withNano(0).toString();
        String hasta = LocalDateTime.now().plusDays(1).withNano(0).toString();
        mockMvc.perform(get("/api/ventas/reporte?desde=" + desde + "&hasta=" + hasta).header("Authorization", auth))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/ventas/" + ventaId + "/anular").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ANULADA"));

        // 7. Dashboard
        mockMvc.perform(get("/api/dashboard").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalClientes").exists());

        // 8. GlobalExceptionHandler (400 validation & 404 not found)
        mockMvc.perform(post("/api/categorias")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":""}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/categorias/999999").header("Authorization", auth))
                .andExpect(status().isNotFound());

        // 9. Delete medicamento & delete an unused categoria
        mockMvc.perform(delete("/api/medicamentos/" + medId).header("Authorization", auth))
                .andExpect(status().isOk());
        MvcResult emptyCat = mockMvc.perform(post("/api/categorias")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"CatTemporal","descripcion":"Para borrar"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        Integer emptyCatId = JsonPath.read(emptyCat.getResponse().getContentAsString(), "$.id");
        mockMvc.perform(delete("/api/categorias/" + emptyCatId).header("Authorization", auth))
                .andExpect(status().isOk());
    }
}
