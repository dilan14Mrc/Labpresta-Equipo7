package com.labpresta.controlador;

import com.labpresta.modelo.Usuario;
import java.text.Normalizer;

public class BuscadorUsuarios {


public static boolean coincide(Usuario usuario, String texto) {
    if (normalizar(usuario.getCedula()).startsWith(normalizar(texto))) {
        return true;
    }
    String filtro = normalizar(texto);

    if (filtro.isEmpty()) {
        return true;
    }

    String[] palabrasFiltro = filtro.split("\\s+");
    String[] palabrasNombre = normalizar(usuario.getNombreCompleto()).split("\\s+");

    for (String palabraFiltro : palabrasFiltro) {
        boolean encontrada = false;

        for (String palabraNombre : palabrasNombre) {
            if (palabraNombre.startsWith(palabraFiltro)) {
                encontrada = true;
                break;
            }
        }

        if (!encontrada) {
            return false;
        }
    }

    return true;
}

    private static String normalizar(String texto) {
    if (texto == null) {
        return "";
    }
    String sinTildes = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "");
    return sinTildes.toLowerCase();
    }
}