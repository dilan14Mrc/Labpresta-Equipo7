package com.labpresta.controlador;

import com.labpresta.modelo.Usuario;

public class BuscadorUsuarios {

    public static boolean coincide(Usuario usuario, String texto) {
        String filtro = texto.trim().toLowerCase();
        for (String palabra : usuario.getNombreCompleto().toLowerCase().split("\\s+")) {
            if (palabra.startsWith(filtro)) {
                return true;
            }
        }
        return false;
    }
}