package org.example;

import Excepciones.CuentaBloqueadaException;
import Interfaces.Auditable;
import Interfaces.Autenticable;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AutenticacionBasica implements Autenticable, Auditable {
    private String usuario;
    private String password;
    private boolean sesionActiva;
    private int intentosFallidos;
    private List<String> historial;

    public AutenticacionBasica(String usuario, String password) {
        setUsuario(usuario);
        setPassword(password);
        historial = new ArrayList<>();
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        if(usuario==null || usuario.trim().isEmpty()) {
            throw new IllegalArgumentException("El usuario no puede estar vacio");
        }
        this.usuario = usuario;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if(password==null ||password.length() < 8){
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres");
        }
        this.password = password;
    }

    public boolean isSesionActiva() {
        return sesionActiva;
    }

    public int getIntentosFallidos() {
        return intentosFallidos;
    }

    public List<String> getHistorial() {
        return historial;
    }

    @Override
    public boolean autenticar(String usuario, String credencial) throws CuentaBloqueadaException {
        if(intentosFallidos>=3){
            throw new CuentaBloqueadaException("CUENTA BLOQUEADA ("+getUsuario()+") - Contacte al administrador");
        }
        if(usuario.equals(getUsuario()) && credencial.equals(password)){
            System.out.println("Usuario: "+usuario+" / Password: "+credencial);
            intentosFallidos=0;
            sesionActiva=true;
            System.out.println("Autenticacion exitosa");
            registrarIntento(usuario,true);
            return true;

        }else{
            System.out.println("Usuario: "+usuario+" / Password: "+credencial);
            intentosFallidos++;
            sesionActiva=false;
            System.out.println("Autenticacion fallida");
            registrarIntento(usuario,false);
            return false;
        }
    }

    @Override
    public void cerrarSesion() {
        if(!sesionActiva){
            throw new IllegalStateException("No existe una sesión activa para cerrar");
        }else{
            sesionActiva=false;
            System.out.println("Sesison cerrada: "+usuario);
        }
    }

    @Override
    public boolean sesionActiva() {
        return sesionActiva;
    }

    @Override
    public void registrarIntento(String usuario, boolean exitoso) {
        LocalDateTime ahora = LocalDateTime.now();
        DateTimeFormatter formato=DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        String fecha = ahora.format(formato);
        if(exitoso){
            System.out.println("[AUDIT] Intento exitoso: "+usuario+" - "+fecha);
            historial.add("["+fecha+"] LOGIN EXITOSO");
        }else{
            System.out.println("[AUDIT] Intento fallido: "+usuario+" - "+fecha);
            historial.add("["+fecha+"] LOGIN FALLIDO");
        }
    }

    @Override
    public List<String> obtenerHistorial(String usuario) {
        return historial;
    }
}
