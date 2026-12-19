package com.labpresta.controlador;

import com.labpresta.modelo.Usuario;
import java.text.Normalizer;

public class BuscadorUsuarios {

    public static boolean coincide(Usuario usuario, String texto) {
        String filtro = normalizar(texto);

        if (normalizar(usuario.getCedula()).startsWith(filtro)
                || filtro.isEmpty()) {
            return true;
        }

        return coincidePorNombre(usuario.getNombreCompleto(), filtro);
    }

    // Comprueba todas las palabras del filtro
    private static boolean coincidePorNombre(String nombreCompleto, String filtro) {
        String[] palabrasNombre = normalizar(nombreCompleto).split("\\s+");

        for (String palabraFiltro : filtro.split("\\s+")) {
            if (!empiezaAlgunaPalabra(palabrasNombre, palabraFiltro)) {
                return false;
            }
        }

        return true;
    }

    // Busca coincidencias por el inicio de cada palabra
    private static boolean empiezaAlgunaPalabra(String[] palabras, String inicio) {
        for (String palabra : palabras) {
            if (palabra.startsWith(inicio)) {
                return true;
            }
        }
        return false;
    }

    // Elimina tildes y convierte a minusculas
    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }

        String sinTildes = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");

        return sinTildes.toLowerCase();
    }
}