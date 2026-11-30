package com.example.gia.entities;

import java.util.List;

/*
 * Roles de acceso al sistema (actores). Cada rol define los modulos que puede
 * usar; los nombres de modulo coinciden con la ruta base de cada controller.
 * La matriz la aplica el front con la lista que devuelve el login.
 */
public enum RolUsuario {

    // Consulta y crea ventas de cajas fuertes
    GESTOR_VENTAS(List.of("venta", "cliente", "caja_fuerte", "modelo_caja_fuerte")),

    // Gestiona materiales y herramientas del almacen.
    // RN02: no incluye "proveedor" (solo el administrador los registra); el
    // select de proveedores de la compra se llena con GET /proveedor/buscar
    GESTOR_ALMACEN(List.of("herramienta", "material", "prestamo_herramienta",
            "solicitud_compra", "detalle_solicitud_compra", "compra", "detalle_compra")),

    // Registra las cajas fuertes fabricadas y los materiales usados
    GESTOR_PRODUCCION(List.of("caja_fuerte", "modelo_caja_fuerte", "lista_material", "lista_herramienta",
            "material", "herramienta")),

    // RN02: unico que registra empleados y proveedores y cambia roles; tiene acceso a todo
    ADMINISTRADOR(List.of("usuario", "empleado", "proveedor", "venta", "cliente", "caja_fuerte", "modelo_caja_fuerte",
            "lista_material", "lista_herramienta", "herramienta", "material", "prestamo_herramienta",
            "solicitud_compra", "detalle_solicitud_compra", "compra", "detalle_compra")),

    // Solo consulta: listados de empleados, ventas y compras para contabilidad.
    // RN02: no registra ni modifica nada, ni gestiona usuarios o proveedores
    CONTADOR(List.of("empleado", "venta", "compra"));

    private final List<String> modulos;

    RolUsuario(List<String> modulos) {
        this.modulos = modulos;
    }

    public List<String> getModulos() {
        return modulos;
    }
}
