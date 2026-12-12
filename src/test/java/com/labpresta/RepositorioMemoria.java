package com.labpresta;

import com.labpresta.repositorio.Repositorio;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class RepositorioMemoria<T> implements Repositorio<T> {
    private final List<T> datos = new ArrayList<>();
    private final Function<T, String> clave;

    public RepositorioMemoria(Function<T, String> clave) {
        this.clave = clave;
    }

    @Override
    public List<T> listar() {
        return new ArrayList<>(datos);
    }

    @Override
    public void guardar(T entidad) {
        String k = clave.apply(entidad);
        for (int i = 0; i < datos.size(); i++) {
            if (clave.apply(datos.get(i)).equals(k)) {
                datos.set(i, entidad);
                return;
            }
        }
        datos.add(entidad);
    }

    @Override
    public T buscar(String c) {
        for (T t : datos) {
            if (clave.apply(t).equals(c)) {
                return t;
            }
        }
        return null;
    }
}