package Interfaces;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public interface Auditable {
    public void registrarIntento(String usuario, boolean exitoso);
    List<String> obtenerHistorial(String usuario);
}
