package com.labpresta.controlador;

import com.labpresta.modelo.Prestamo;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ConsultaVencidos {
    public static List<Prestamo> listarVencidos(List<Prestamo> prestamos, LocalDate hoy) {
        return new ArrayList<>(prestamos); // todavía sin filtros, a propósito
    }
}