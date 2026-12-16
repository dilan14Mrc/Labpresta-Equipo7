package com.labpresta.controlador;

import com.labpresta.modelo.Prestamo;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ConsultaVencidos {

    public static final String MENSAJE_SIN_VENCIDOS = "No hay préstamos vencidos";

    public static List<Prestamo> listarVencidos(List<Prestamo> prestamos, LocalDate hoy) {
        List<Prestamo> resultado = new ArrayList<>();
        for (Prestamo p : prestamos) {
            if (p.estaVencido(hoy)) {
                resultado.add(p);
            }
        }
        resultado.sort(Comparator.comparingLong((Prestamo p)
                -> p.diasDeAtraso(hoy)).reversed());
        return resultado;
    }

    public record FilaVencido(String codigoEquipo, String nombreUsuario, String telefono, long diasAtraso) {}

    public static FilaVencido filaDe(Prestamo p, LocalDate hoy) {
        return new FilaVencido(p.getEquipo().getCodigo(),
                p.getUsuario().getNombreCompleto(),
                p.getUsuario().getTelefono(),
                p.diasDeAtraso(hoy));
    }

    public static String mensajeLista(List<Prestamo> vencidos) {
        return vencidos.isEmpty() ? MENSAJE_SIN_VENCIDOS : "";
    }
}