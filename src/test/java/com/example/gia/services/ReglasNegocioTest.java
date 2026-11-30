package com.example.gia.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.gia.entities.CajaFuerteEntity;
import com.example.gia.entities.CargoEmpleado;
import com.example.gia.entities.ClienteEntity;
import com.example.gia.entities.CompraEntity;
import com.example.gia.entities.DetalleCompraEntity;
import com.example.gia.entities.EmpleadoEntity;
import com.example.gia.entities.EstadoCajaFuerte;
import com.example.gia.entities.HerramientaEntity;
import com.example.gia.entities.MaterialEntity;
import com.example.gia.entities.ModeloCajaFuerteEntity;
import com.example.gia.entities.PrestamoHerramientaEntity;
import com.example.gia.entities.RolUsuario;
import com.example.gia.entities.TipoArticulo;
import com.example.gia.entities.TipoMaterial;
import com.example.gia.entities.VentaEntity;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.repositories.CajaFuerteRepository;
import com.example.gia.repositories.ClienteRepository;
import com.example.gia.repositories.DetalleCompraRepository;
import com.example.gia.repositories.EmpleadoRepository;
import com.example.gia.repositories.HerramientaRepository;
import com.example.gia.repositories.MaterialRepository;
import com.example.gia.repositories.ModeloCajaFuerteRepository;
import com.example.gia.repositories.PrestamoHerramientaRepository;
import com.example.gia.repositories.UsuarioRepository;
import com.example.gia.repositories.VentaRepository;

/*
 * Pruebas unitarias de las reglas de negocio. Los repositorios se simulan con
 * Mockito, por lo que no se necesita base de datos.
 */
class ReglasNegocioTest {

    private static CajaFuerteEntity caja(String serial, EstadoCajaFuerte estado) {
        CajaFuerteEntity caja = new CajaFuerteEntity();
        caja.setSerial(serial);
        caja.setEstado(estado);
        return caja;
    }

    @Nested
    @ExtendWith(MockitoExtension.class)
    class RN01_RolDelEmpleado {
        @Mock EmpleadoRepository empleadoRepository;
        @Mock UsuarioRepository usuarioRepository;
        @InjectMocks EmpleadoService service;

        private EmpleadoEntity empleado(RolUsuario rol) {
            EmpleadoEntity e = new EmpleadoEntity();
            e.setNombre("Ana"); e.setEmail("ana@gia.com"); e.setTelefono("300");
            e.setCedula("123"); e.setCargo(CargoEmpleado.TORNERO); e.setRol(rol);
            return e;
        }

        @Test
        void noSeCreaEmpleadoSinRol() {
            assertThatThrownBy(() -> service.createEmpleado(empleado(null)))
                    .isInstanceOf(IllegalOperationException.class).hasMessageContaining("rol");
            verify(empleadoRepository, never()).save(any());
        }

        @Test
        void seCreaEmpleadoConRol() throws Exception {
            when(empleadoRepository.save(any())).thenAnswer(i -> i.getArgument(0));
            assertThat(service.createEmpleado(empleado(RolUsuario.GESTOR_ALMACEN)).getRol())
                    .isEqualTo(RolUsuario.GESTOR_ALMACEN);
        }

        @Test
        void noSeQuitaElRolAlUltimoAdministrador() {
            EmpleadoEntity admin = empleado(RolUsuario.ADMINISTRADOR);
            when(empleadoRepository.findById(1L)).thenReturn(Optional.of(admin));
            when(empleadoRepository.countByRol(RolUsuario.ADMINISTRADOR)).thenReturn(1L);
            EmpleadoEntity cambio = new EmpleadoEntity();
            cambio.setRol(RolUsuario.GESTOR_VENTAS);
            assertThatThrownBy(() -> service.updateEmpleado(1L, cambio))
                    .hasMessageContaining("ultimo administrador");
        }
    }

    @Test
    void RN02_almacenNoGestionaProveedoresNiEmpleados() {
        assertThat(RolUsuario.GESTOR_ALMACEN.getModulos()).doesNotContain("proveedor", "empleado", "usuario");
        assertThat(RolUsuario.GESTOR_VENTAS.getModulos()).doesNotContain("proveedor", "empleado", "usuario");
        assertThat(RolUsuario.GESTOR_PRODUCCION.getModulos()).doesNotContain("proveedor", "empleado", "usuario");
        assertThat(RolUsuario.ADMINISTRADOR.getModulos()).contains("proveedor", "empleado", "usuario");
    }

    @Test
    void elContadorSoloConsultaEmpleadosVentasYCompras() {
        assertThat(RolUsuario.CONTADOR.getModulos()).containsExactlyInAnyOrder("empleado", "venta", "compra");
        assertThat(RolUsuario.CONTADOR.getModulos()).doesNotContain("proveedor", "usuario");
    }

    @Nested
    @ExtendWith(MockitoExtension.class)
    class RN03_MaterialExistente {
        @Mock MaterialRepository materialRepository;
        @InjectMocks MaterialService service;

        @Test
        void seIncrementaLaCantidadEnVezDeCrearOtro() throws Exception {
            MaterialEntity existente = new MaterialEntity();
            existente.setId(5L); existente.setNombre("Lamina 2mm"); existente.setCantidad(10);
            when(materialRepository.findFirstByNombreIgnoreCase("lamina 2mm")).thenReturn(existente);
            when(materialRepository.save(any())).thenAnswer(i -> i.getArgument(0));

            MaterialEntity entrada = new MaterialEntity();
            entrada.setNombre(" lamina 2mm "); entrada.setTipo(TipoMaterial.ACERO); entrada.setCantidad(4);
            MaterialEntity resultado = service.createMaterial(entrada);

            assertThat(resultado.getId()).isEqualTo(5L);
            assertThat(resultado.getCantidad()).isEqualTo(14);
        }
    }

    @Nested
    @ExtendWith(MockitoExtension.class)
    class RN04_PrestamoDeHerramientas {
        @Mock PrestamoHerramientaRepository prestamoRepository;
        @Mock EmpleadoRepository empleadoRepository;
        @Mock HerramientaRepository herramientaRepository;
        @InjectMocks PrestamoHerramientaService service;

        private PrestamoHerramientaEntity prestamo() {
            EmpleadoEntity e = new EmpleadoEntity(); e.setId(1L);
            HerramientaEntity h = new HerramientaEntity(); h.setId(2L);
            PrestamoHerramientaEntity p = new PrestamoHerramientaEntity();
            p.setFechaPrestamo(LocalDate.of(2026, 11, 1)); p.setEmpleado(e); p.setHerramienta(h);
            return p;
        }

        private void herramientaCon(int cantidad, long prestadas) {
            HerramientaEntity h = new HerramientaEntity(); h.setId(2L); h.setNombre("Taladro"); h.setCantidad(cantidad);
            when(empleadoRepository.findById(1L)).thenReturn(Optional.of(new EmpleadoEntity()));
            when(herramientaRepository.findById(2L)).thenReturn(Optional.of(h));
            when(prestamoRepository.countByHerramientaIdAndFechaDevolucionIsNull(2L)).thenReturn(prestadas);
        }

        @Test
        void noSePrestaSiTodasLasUnidadesEstanPrestadas() {
            herramientaCon(2, 2);
            assertThatThrownBy(() -> service.createPrestamoHerramienta(prestamo()))
                    .hasMessageContaining("No hay unidades disponibles");
        }

        @Test
        void elPrestamoNoDescuentaDelInventario() throws Exception {
            herramientaCon(2, 1);
            when(prestamoRepository.save(any())).thenAnswer(i -> i.getArgument(0));
            PrestamoHerramientaEntity guardado = service.createPrestamoHerramienta(prestamo());
            assertThat(guardado.getHerramienta().getCantidad()).isEqualTo(2);
            assertThat(guardado.getFechaDevolucion()).isNull();
            verify(herramientaRepository, never()).save(any());
        }

        @Test
        void laDevolucionCierraElPrestamoUnaSolaVez() throws Exception {
            PrestamoHerramientaEntity abierto = prestamo();
            when(prestamoRepository.findById(9L)).thenReturn(Optional.of(abierto));
            when(prestamoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

            service.devolverHerramienta(9L, LocalDate.of(2026, 11, 5));
            assertThat(abierto.getFechaDevolucion()).isEqualTo(LocalDate.of(2026, 11, 5));
            assertThatThrownBy(() -> service.devolverHerramienta(9L, null)).hasMessageContaining("ya fue devuelta");
        }

        @Test
        void noSeDevuelveAntesDeLaFechaDelPrestamo() {
            when(prestamoRepository.findById(9L)).thenReturn(Optional.of(prestamo()));
            assertThatThrownBy(() -> service.devolverHerramienta(9L, LocalDate.of(2026, 10, 1)))
                    .hasMessageContaining("anterior");
        }
    }

    @Nested
    @ExtendWith(MockitoExtension.class)
    class RN06_RN07_DetallesDeCompra {
        @Mock DetalleCompraRepository detalleCompraRepository;
        @InjectMocks DetalleCompraService service;

        private DetalleCompraEntity detalle(String nombre, double cantidad) {
            DetalleCompraEntity d = new DetalleCompraEntity();
            d.setNombreArticulo(nombre); d.setTipo(TipoArticulo.MATERIAL); d.setCantidad(cantidad); d.setPrecio(1000.0);
            return d;
        }

        @Test
        void RN07_laCantidadDebeSerMayorQueCero() {
            assertThatThrownBy(() -> service.validarDetalle(detalle("Lamina", 0)))
                    .hasMessageContaining("mayor a cero");
        }

        @Test
        void RN06_noSeRepiteUnArticuloEnLaMismaCompra() {
            DetalleCompraEntity yaEnCompra = detalle("Lamina 2mm", 3); yaEnCompra.setId(1L);
            when(detalleCompraRepository.findByCompraId(7L)).thenReturn(List.of(yaEnCompra));
            CompraEntity compra = new CompraEntity(); compra.setId(7L);
            DetalleCompraEntity nuevo = detalle("LAMINA 2MM", 2); nuevo.setCompra(compra);

            assertThatThrownBy(() -> service.createDetalleCompra(nuevo)).hasMessageContaining("ya esta en esta compra");
        }

        @Test
        void RN07_tambienAlEditar() {
            DetalleCompraEntity existente = detalle("Lamina", 3); existente.setId(1L);
            when(detalleCompraRepository.findById(1L)).thenReturn(Optional.of(existente));
            DetalleCompraEntity cambio = new DetalleCompraEntity(); cambio.setCantidad(-2.0);
            assertThatThrownBy(() -> service.updateDetalleCompra(1L, cambio)).hasMessageContaining("mayor a cero");
        }
    }

    @Nested
    @ExtendWith(MockitoExtension.class)
    class RN08_RN09_CajaFuerte {
        @Mock CajaFuerteRepository cajaFuerteRepository;
        @Mock ModeloCajaFuerteRepository modeloCajaFuerteRepository;
        @InjectMocks CajaFuerteService service;

        private CajaFuerteEntity nueva(String referencia) {
            ModeloCajaFuerteEntity m = new ModeloCajaFuerteEntity(); m.setReferencia(referencia);
            CajaFuerteEntity c = new CajaFuerteEntity();
            c.setModelo(m); c.setObservaciones("ok"); c.setPrecio(1.0); c.setEstado(EstadoCajaFuerte.VENDIDA);
            return c;
        }

        @Test
        void RN08_elModeloDebeExistir() {
            when(modeloCajaFuerteRepository.findById("NO-EXISTE")).thenReturn(Optional.empty());
            assertThatThrownBy(() -> service.createCajaFuerte(nueva("NO-EXISTE"))).hasMessageContaining("no existe");
        }

        @Test
        void RN09_unaCajaNuevaIniciaEnProduccion() throws Exception {
            when(modeloCajaFuerteRepository.findById("M1")).thenReturn(Optional.of(new ModeloCajaFuerteEntity()));
            when(cajaFuerteRepository.save(any())).thenAnswer(i -> i.getArgument(0));
            assertThat(service.createCajaFuerte(nueva("M1")).getEstado()).isEqualTo(EstadoCajaFuerte.EN_FABRICACION);
        }

        @Test
        void RN09_existeElEstadoDefectuosa() throws Exception {
            when(cajaFuerteRepository.findBySerial("CF-1"))
                    .thenReturn(Optional.of(caja("CF-1", EstadoCajaFuerte.EN_FABRICACION)));
            when(cajaFuerteRepository.save(any())).thenAnswer(i -> i.getArgument(0));
            CajaFuerteEntity cambio = new CajaFuerteEntity(); cambio.setEstado(EstadoCajaFuerte.DEFECTUOSA);
            assertThat(service.updateCajaFuerte("CF-1", cambio).getEstado()).isEqualTo(EstadoCajaFuerte.DEFECTUOSA);
        }

        @Test
        void RN11_noSeMarcaVendidaSinUnaVenta() {
            when(cajaFuerteRepository.findBySerial("CF-1"))
                    .thenReturn(Optional.of(caja("CF-1", EstadoCajaFuerte.DISPONIBLE)));
            CajaFuerteEntity cambio = new CajaFuerteEntity(); cambio.setEstado(EstadoCajaFuerte.VENDIDA);
            assertThatThrownBy(() -> service.updateCajaFuerte("CF-1", cambio)).hasMessageContaining("venta");
        }
    }

    @Nested
    @ExtendWith(MockitoExtension.class)
    class RN10_RN11_Ventas {
        @Mock VentaRepository ventaRepository;
        @Mock ClienteRepository clienteRepository;
        @Mock CajaFuerteRepository cajaFuerteRepository;
        @InjectMocks VentaService service;

        private VentaEntity venta(String... seriales) {
            ClienteEntity cliente = new ClienteEntity(); cliente.setIdentificacion("900");
            VentaEntity v = new VentaEntity();
            v.setFecha(LocalDate.of(2026, 11, 29)); v.setCliente(cliente);
            List<CajaFuerteEntity> cajas = new ArrayList<>();
            for (String s : seriales) {
                cajas.add(caja(s, null));
            }
            v.setCajasFuertes(cajas);
            return v;
        }

        @Test
        void RN10_soloSeVendenCajasDisponibles() {
            when(clienteRepository.findByIdentificacion("900")).thenReturn(new ClienteEntity());
            when(cajaFuerteRepository.findBySerial("CF-1"))
                    .thenReturn(Optional.of(caja("CF-1", EstadoCajaFuerte.EN_FABRICACION)));
            assertThatThrownBy(() -> service.createVenta(venta("CF-1"))).hasMessageContaining("no se puede vender");
            verify(ventaRepository, never()).save(any());
        }

        @Test
        void RN11_alVenderLaCajaPasaAVendida() throws Exception {
            CajaFuerteEntity disponible = caja("CF-1", EstadoCajaFuerte.DISPONIBLE);
            when(clienteRepository.findByIdentificacion("900")).thenReturn(new ClienteEntity());
            when(cajaFuerteRepository.findBySerial("CF-1")).thenReturn(Optional.of(disponible));
            when(ventaRepository.save(any())).thenAnswer(i -> i.getArgument(0));

            service.createVenta(venta("CF-1"));
            assertThat(disponible.getEstado()).isEqualTo(EstadoCajaFuerte.VENDIDA);
        }

        @Test
        void alAnularLaVentaLaCajaVuelveADisponible() throws Exception {
            CajaFuerteEntity vendida = caja("CF-1", EstadoCajaFuerte.VENDIDA);
            VentaEntity existente = new VentaEntity(); existente.setCajasFuertes(new ArrayList<>(List.of(vendida)));
            when(ventaRepository.findById(3L)).thenReturn(Optional.of(existente));

            service.deleteVenta(3L);
            assertThat(vendida.getEstado()).isEqualTo(EstadoCajaFuerte.DISPONIBLE);
        }

        @Test
        void alEditarLaVentaSeLiberanYVendenLasCajasCorrectas() throws Exception {
            CajaFuerteEntity quitada = caja("CF-1", EstadoCajaFuerte.VENDIDA);
            CajaFuerteEntity agregada = caja("CF-2", EstadoCajaFuerte.DISPONIBLE);
            VentaEntity existente = new VentaEntity(); existente.setCajasFuertes(new ArrayList<>(List.of(quitada)));
            when(ventaRepository.findById(3L)).thenReturn(Optional.of(existente));
            when(cajaFuerteRepository.findBySerial("CF-2")).thenReturn(Optional.of(agregada));
            when(ventaRepository.save(any())).thenAnswer(i -> i.getArgument(0));

            VentaEntity cambio = new VentaEntity(); cambio.setCajasFuertes(List.of(caja("CF-2", null)));
            service.updateVenta(3L, cambio);
            assertThat(quitada.getEstado()).isEqualTo(EstadoCajaFuerte.DISPONIBLE);
            assertThat(agregada.getEstado()).isEqualTo(EstadoCajaFuerte.VENDIDA);
        }
    }
}
