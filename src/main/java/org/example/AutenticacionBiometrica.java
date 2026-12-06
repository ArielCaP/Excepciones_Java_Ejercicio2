package org.example;

import Excepciones.CuentaBloqueadaException;
import Interfaces.Auditable;
import Interfaces.Autenticable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AutenticacionBiometrica implements Autenticable, Auditable {
    private String usuario;
    private String huellaDactilar;
    private String reconocimientoFacial;
    private boolean sesionActiva;
    private List<String> historial;

    public AutenticacionBiometrica(String usuario, String huellaDactilar, String reconocimientoFacial) {
        setUsuario(usuario);
        setHuellaDactilar(huellaDactilar);
        setReconocimientoFacial(reconocimientoFacial);
        historial=new ArrayList<>();
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        if(usuario==null|| usuario.trim().isEmpty()){
            throw new IllegalArgumentException("El usuario no puede estar vacio");
        }
        this.usuario = usuario;
    }

    public String getHuellaDactilar() {
        return huellaDactilar;
    }

    public void setHuellaDactilar(String huellaDactilar) {
        if(huellaDactilar==null|| huellaDactilar.trim().isEmpty()){
            throw new IllegalArgumentException("La huella dactilar no puede estar vacio");
        }
        this.huellaDactilar = huellaDactilar;
    }

    public String getReconocimientoFacial() {
        return reconocimientoFacial;
    }

    public void setReconocimientoFacial(String reconocimientoFacial) {
        if(reconocimientoFacial==null|| reconocimientoFacial.trim().isEmpty()){
            throw new IllegalArgumentException("El reconocimiento facial no puede estar vacio");
        }
        this.reconocimientoFacial = reconocimientoFacial;
    }

    @Override
    public boolean autenticar(String usuario, String credencial) throws CuentaBloqueadaException {
        if (usuario.equals(getUsuario())&&credencial.equals(huellaDactilar)) {
            sesionActiva=true;
            System.out.println("Usuario: "+usuario);
            System.out.println("Escanenadno huella digital.....");
            System.out.println("Huella verificada - Confianza: ALTA");
            System.out.println("Autenticacion biometrica exitosa");
            registrarIntento(usuario, true);
            return true;
        }else{
            sesionActiva=false;
            System.out.println("Usuario: "+usuario);
            System.out.println("Escanenadno huella digital.....");
            System.out.println("Huella verificada - Confianza: BAJA");
            System.out.println("Autenticacion biometrica fallida");
            registrarIntento(usuario, false);
            return false;
        }
    }

    @Override
    public void registrarIntento(String usuario, boolean exitoso) {
        LocalDateTime ahora = LocalDateTime.now();
        DateTimeFormatter formato=DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        String fecha = ahora.format(formato);
        String confianza;
        if(exitoso){
            confianza="alta";
            System.out.println("[AUDIT] Intento exitoso: "+usuario+" (Biometrica: "+confianza+") - "+fecha);
            historial.add("["+fecha+"] LOGIN EXITOSO");
        }else{
            confianza="baja";
            System.out.println("[AUDIT] Intento fallido: "+usuario+" (Biometrica: "+confianza+") - "+fecha);
            historial.add("["+fecha+"] LOGIN FALLIDO");
        }
    }

    @Override
    public void cerrarSesion() {
        if(!sesionActiva){
            throw new IllegalStateException("No existe una sesion activa para cerrad");
        }
        sesionActiva=false;
        System.out.println("Sesion cerrada: "+usuario);
    }

    @Override
    public boolean sesionActiva() {
        return sesionActiva;
    }

    @Override
    public List<String> obtenerHistorial(String usuario) {
        return historial;
    }
}


