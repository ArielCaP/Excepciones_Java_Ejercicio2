package org.example;

import Excepciones.CuentaBloqueadaException;
import Interfaces.Auditable;
import Interfaces.Autenticable;
import Interfaces.MultiFactor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AutenticacionOTP implements Autenticable, MultiFactor, Auditable {
    private String usuario;
    private String password;
    private String codigoOTP;
    private int intentosRestantes;
    private boolean sesionActiva;
    private List<String> historial;
    private boolean credencialesValidas;

    public AutenticacionOTP(String usuario, String password) {
        setUsuario(usuario);
        setPassword(password);
        intentosRestantes = 3;
        historial=new ArrayList<>();
    }

    public void setUsuario(String usuario) {
        if(usuario==null || usuario.trim().isEmpty()) {
            throw new IllegalArgumentException("El usuario no puede estar vacio");
        }
        this.usuario = usuario;
    }

    public void setPassword(String password) {
        if(password==null ||password.length() < 8){
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres");
        }
        this.password = password;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getPassword() {
        return password;
    }

    public String getCodigoOTP() {
        return codigoOTP;
    }

    public int getIntentosRestantes() {
        return intentosRestantes;
    }

    public boolean isSesionActiva() {
        return sesionActiva;
    }

    public List<String> getHistorial() {
        return historial;
    }

    @Override
    public boolean autenticar(String usuario, String credencial) throws CuentaBloqueadaException {
        if(usuario.equals(getUsuario()) && credencial.equals(getPassword())){
            System.out.println("Usuario: "+usuario+" / Password: "+credencial);
            credencialesValidas=true;
            return true;
        }else{
            System.out.println("Usuario: "+usuario+" / Password: "+credencial);
            credencialesValidas=false;
            return false;
        }
    }

    @Override
    public String generarCodigoVerificacion() {
        if (!credencialesValidas){
            throw new IllegalStateException("No se genera codigo por credenciales invalidas");
        }else{
            Random rand = new Random();
            int numero=rand.nextInt(900000)+100000;
            codigoOTP=String.valueOf(numero);
            System.out.println("Codigo OTP generado: "+codigoOTP);
            System.out.println("Codigo enviado por SMS");
            return codigoOTP;
        }


    }

    @Override
    public boolean verificarCodigo(String codigo) throws CuentaBloqueadaException {
        System.out.println("Ingresando codigo: "+codigo);
        if (codigoOTP==null){
            throw new IllegalStateException("No se ha generado ningún código OTP");

        }
        if(codigo==null ||codigo.length()!=6){
            throw new IllegalArgumentException("El código debe tener 6 dígitos: "+codigo);
        }
        if(intentosRestantes<=0){
            throw new CuentaBloqueadaException("No quedan mas intentos");
        }
        intentosRestantes--;
        if(codigo.equals(codigoOTP)){
            sesionActiva=true;
            System.out.println("Codigo verificado correctamente");
            System.out.println("Autenticacion OTP exitosa");
            registrarIntento(usuario,true);
            return true;
        }else{
            sesionActiva=false;
            System.out.println("Codigo incorrecto, no verificado");
            registrarIntento(usuario,false);
            return false;
        }

    }

    @Override
    public int intntosRestantes() {
        return intentosRestantes;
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
    public void registrarIntento(String usuario, boolean exitoso) {
        LocalDateTime ahora = LocalDateTime.now();
        DateTimeFormatter formato=DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        String fecha = ahora.format(formato);
        if(exitoso){
            System.out.println("[AUDIT] Intento exitoso: "+usuario+" (OTP) - "+fecha);
            historial.add("["+fecha+"] LOGIN EXITOSO");
        }else{
            System.out.println("[AUDIT] Intento fallido: "+usuario+" (OTP) - "+fecha);
            historial.add("["+fecha+"] LOGIN FALLIDO");
        }

    }

    @Override
    public List<String> obtenerHistorial(String usuario) {
        return historial;
    }
}
