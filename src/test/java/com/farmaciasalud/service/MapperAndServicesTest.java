package com.farmaciasalud.service;

import com.farmaciasalud.dto.request.*;
import com.farmaciasalud.exception.BusinessException;
import com.farmaciasalud.exception.ResourceNotFoundException;
import com.farmaciasalud.model.*;
import com.farmaciasalud.repository.*;
import com.farmaciasalud.service.impl.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MapperAndServicesTest {

    @Mock private CategoriaRepository catRepo;
    @Mock private ProveedorRepository provRepo;
    @Mock private ClienteRepository cliRepo;
    @Mock private VentaRepository ventaRepo;
    @Mock private MedicamentoRepository medRepo;
    @Mock private UsuarioRepository usrRepo;
    @Mock private PasswordEncoder passEncoder;
    @Mock private IMedicamentoService medService;

    private final Mapper mapper = new Mapper();

    @Test
    void mapperMapsAllEntities() {
        Categoria cat = new Categoria();
        cat.setId(1L); cat.setNombre("Cat"); cat.setDescripcion("Desc");

        Proveedor prov = new Proveedor();
        prov.setId(2L); prov.setNombre("Prov"); prov.setRuc("20100055948"); prov.setActivo(true);

        Cliente cli = new Cliente();
        cli.setId(3L); cli.setNombre("Cli"); cli.setDni("12345678"); cli.setActivo(true);

        Usuario usr = new Usuario();
        usr.setId(4L); usr.setUsername("admin"); usr.setNombreCompleto("Admin"); usr.setRol(Usuario.Rol.ADMIN); usr.setActivo(true);

        Medicamento med = new Medicamento();
        med.setId(5L); med.setNombre("Med"); med.setPrecioVenta(10.0); med.setStock(2); med.setStockMinimo(5);
        med.setCategoria(cat); med.setProveedor(prov); med.setActivo(true);

        Venta v = new Venta();
        v.setId(6L); v.setEstado(Venta.EstadoVenta.COMPLETADA); v.setTotalVenta(20.0);
        v.setCliente(cli); v.setUsuario(usr); v.setFechaVenta(LocalDateTime.now());
        DetalleVenta dv = new DetalleVenta();
        dv.setId(7L); dv.setMedicamento(med); dv.setCantidad(2); dv.setPrecioUnitario(10.0); dv.setSubtotal(20.0);
        v.setDetalles(List.of(dv));

        assertThat(mapper.toResponse(cat).getNombre()).isEqualTo("Cat");
        assertThat(mapper.toResponse(prov).getRuc()).isEqualTo("20100055948");
        assertThat(mapper.toResponse(cli).getDni()).isEqualTo("12345678");
        assertThat(mapper.toResponse(usr).getRol()).isEqualTo("ADMIN");
        assertThat(mapper.toResponse(med).getStockBajo()).isTrue();
        assertThat(mapper.toResponse(v).getDetalles()).hasSize(1);
    }

    @Test
    void categoriaAndProveedorAndClienteBusinessRules() {
        CategoriaServiceImpl catSvc = new CategoriaServiceImpl(catRepo, mapper);
        when(catRepo.existsByNombreIgnoreCase("Dup")).thenReturn(true);
        CategoriaRequest catReq = new CategoriaRequest();
        catReq.setNombre("Dup");
        assertThatThrownBy(() -> catSvc.crear(catReq)).isInstanceOf(BusinessException.class);
        when(catRepo.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> catSvc.obtenerPorId(99L)).isInstanceOf(ResourceNotFoundException.class);

        ProveedorServiceImpl provSvc = new ProveedorServiceImpl(provRepo, mapper);
        when(provRepo.existsByRuc("20100055948")).thenReturn(true);
        ProveedorRequest provReq = new ProveedorRequest();
        provReq.setRuc("20100055948");
        assertThatThrownBy(() -> provSvc.crear(provReq)).isInstanceOf(BusinessException.class);

        ClienteServiceImpl cliSvc = new ClienteServiceImpl(cliRepo, ventaRepo, mapper);
        when(cliRepo.existsByDni("12345678")).thenReturn(true);
        ClienteRequest cliReq = new ClienteRequest();
        cliReq.setDni("12345678");
        assertThatThrownBy(() -> cliSvc.crear(cliReq)).isInstanceOf(BusinessException.class);
        when(cliRepo.findByDni("00000000")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> cliSvc.obtenerPorDni("00000000")).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void medicamentoAndUsuarioAndVentaBusinessRules() {
        MedicamentoServiceImpl medSvc = new MedicamentoServiceImpl(medRepo, catRepo, provRepo, mapper);
        MedicamentoRequest medReq = new MedicamentoRequest();
        medReq.setPrecioVenta(-1.0);
        assertThatThrownBy(() -> medSvc.crear(medReq)).isInstanceOf(BusinessException.class);

        medReq.setPrecioVenta(10.0);
        medReq.setFechaVencimiento(LocalDate.now().minusDays(1));
        assertThatThrownBy(() -> medSvc.crear(medReq)).isInstanceOf(BusinessException.class);

        Medicamento med = new Medicamento();
        med.setId(1L); med.setNombre("Med"); med.setStock(2); med.setStockMinimo(5); med.setActivo(true);
        when(medRepo.findById(1L)).thenReturn(Optional.of(med));
        assertThatThrownBy(() -> medSvc.reducirStock(1L, 10)).isInstanceOf(BusinessException.class);
        medSvc.devolverStock(1L, 3);
        assertThat(med.getStock()).isEqualTo(5);

        UsuarioServiceImpl usrSvc = new UsuarioServiceImpl(usrRepo, passEncoder, mapper);
        UsuarioRequest usrReq = new UsuarioRequest();
        usrReq.setUsername("u1");
        when(usrRepo.existsByUsername("u1")).thenReturn(true);
        assertThatThrownBy(() -> usrSvc.crear(usrReq)).isInstanceOf(BusinessException.class);

        when(usrRepo.existsByUsername("u2")).thenReturn(false);
        usrReq.setUsername("u2");
        usrReq.setPassword(" ");
        assertThatThrownBy(() -> usrSvc.crear(usrReq)).isInstanceOf(BusinessException.class);

        VentaServiceImpl ventaSvc = new VentaServiceImpl(ventaRepo, usrRepo, cliRepo, medRepo, medService, mapper);
        Venta v = new Venta();
        v.setId(1L); v.setEstado(Venta.EstadoVenta.ANULADA);
        when(ventaRepo.findById(1L)).thenReturn(Optional.of(v));
        assertThatThrownBy(() -> ventaSvc.anular(1L)).isInstanceOf(BusinessException.class);

        when(usrRepo.findByUsername("missing")).thenReturn(Optional.empty());
        VentaRequest vReq = new VentaRequest();
        assertThatThrownBy(() -> ventaSvc.registrar(vReq, "missing")).isInstanceOf(ResourceNotFoundException.class);
    }
}
