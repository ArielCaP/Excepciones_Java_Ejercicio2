package Interfaces;

import Excepciones.CuentaBloqueadaException;

public interface MultiFactor {
    public String generarCodigoVerificacion();
    public boolean verificarCodigo(String codigo) throws CuentaBloqueadaException;
    public int intntosRestantes();
}
