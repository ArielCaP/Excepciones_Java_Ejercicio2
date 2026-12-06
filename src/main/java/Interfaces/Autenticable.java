package Interfaces;

import Excepciones.CuentaBloqueadaException;

public interface Autenticable {
    public boolean autenticar(String usuario, String credencial) throws CuentaBloqueadaException;
    public void cerrarSesion();
    public boolean sesionActiva();
}
