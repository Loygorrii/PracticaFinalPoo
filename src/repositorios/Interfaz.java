package repositorios;

import java.util.List;

public interface Interfaz<T> {

    void anadir(T elemento);

    List<T> listar();
}