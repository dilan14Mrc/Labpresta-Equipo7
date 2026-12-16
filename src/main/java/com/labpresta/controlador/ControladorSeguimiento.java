package com.labpresta.controlador;

import com.labpresta.modelo.Prestamo;
import com.labpresta.repositorio.Repositorio;
import com.labpresta.vista.VistaSeguimiento;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ControladorSeguimiento {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final VistaSeguimiento vista;
    private final Repositorio<Prestamo> repositorioPrestamos;

    public ControladorSeguimiento(VistaSeguimiento vista, Repositorio<Prestamo> repositorioPrestamos) {
        this.vista = vista;
        this.repositorioPrestamos = repositorioPrestamos;
        vista.getCmbFiltro().addActionListener(e -> cargar());
        cargar();
    }

    private void cargar() {
        LocalDate hoy = LocalDate.now();
        String filtro = (String) vista.getCmbFiltro().getSelectedItem();
        List<Prestamo> prestamos = repositorioPrestamos.listar();
        List<Prestamo> vencidos = ConsultaVencidos.listarVencidos(prestamos, hoy);

        int atrasados = 0;
        for (Prestamo p : prestamos) {
            if (p.estaAtrasado()) {
                atrasados++;
            }
        }
        vista.setResumen(vencidos.size(), atrasados);

        if ("Vencidos".equals(filtro)) {
            mostrarVencidos(vencidos, hoy);
        } else {
            mostrarPrestamos(prestamos, filtro, hoy);
        }
    }

    // Filtro "Vencidos": equipo, usuario, teléfono y días de atraso (HU-C4).
    private void mostrarVencidos(List<Prestamo> vencidos, LocalDate hoy) {
        vista.usarColumnasVencidos();
        vista.limpiar();
        String mensaje = ConsultaVencidos.mensajeLista(vencidos);
        if (!mensaje.isEmpty()) {
            vista.mostrarVacio(mensaje);
            return;
        }
        for (Prestamo p : vencidos) {
            ConsultaVencidos.FilaVencido fila = ConsultaVencidos.filaDe(p, hoy);
            vista.agregarFila(fila.codigoEquipo(), fila.nombreUsuario(),
                    fila.telefono(), fila.diasAtraso());
        }
        vista.mostrarTabla();
    }

    // Filtros "Todos" y "Atrasados": igual que en el sprint 1.
    private void mostrarPrestamos(List<Prestamo> prestamos, String filtro, LocalDate hoy) {
        vista.usarColumnasPrestamos();
        vista.limpiar();
        for (Prestamo p : prestamos) {
            boolean vencido = p.estaVencido(hoy);
            boolean atrasado = p.estaAtrasado();
            if ("Atrasados".equals(filtro) && !atrasado) {
                continue;
            }
            String estado;
            if (p.estaActivo()) {
                estado = vencido ? "VENCIDO" : "En plazo";
            } else {
                estado = atrasado ? "Devuelto con ATRASO" : "Devuelto a tiempo";
            }
            vista.agregarFila(
                    p.getEquipo().getCodigo(),
                    p.getUsuario().getNombreCompleto(),
                    String.valueOf(p.getUsuario().getTipo()),
                    p.getFechaPrestamo().format(FORMATO),
                    p.getFechaLimite().format(FORMATO),
                    p.estaActivo() ? "-" : p.getFechaDevolucion().format(FORMATO),
                    estado);
        }
        vista.mostrarTabla();
    }
}