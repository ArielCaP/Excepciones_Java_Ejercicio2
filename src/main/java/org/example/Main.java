package org.example;


import Excepciones.CuentaBloqueadaException;

import java.util.List;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        AutenticacionBasica ab = null;
        AutenticacionOTP ao = null;
        AutenticacionBiometrica abi = null;
        System.out.println("=== SISTEMA DE AUTENTICACION ===");
        System.out.println();
        System.out.println("=== Autenticacion Basica ===");
        try {
            ab = new AutenticacionBasica("admin", "admin123");
            ab.autenticar("admin", "admin123");
            ab.cerrarSesion();
            ab.autenticar("admin", "wrongpass");
        } catch (CuentaBloqueadaException e) {
            System.out.println(e.getMessage());
        }

        try {
            System.out.println();
            System.out.println("=== Autenticacion OTP ===");
            ao = new AutenticacionOTP("ariel.campoverde", "secure456");
            ao.autenticar("ariel.campoverde", "secure456");
            String codigo = ao.generarCodigoVerificacion();
            ao.verificarCodigo(codigo);
        } catch (CuentaBloqueadaException e) {
            System.out.println(e.getMessage());
        }

        try {
            System.out.println();
            System.out.println("=== Autenticacion Biometrica ===");
            abi = new AutenticacionBiometrica("maria.lopez", "huella123", "facial123");
            abi.autenticar("maria.lopez", "huella123");
        } catch (CuentaBloqueadaException e) {
            System.out.println(e.getMessage());
        }

        System.out.println();
        List<String> lista = ab.obtenerHistorial("admin");
        System.out.println("--- Historial de Usuario: admin ---");
        for (int i = 0; i < lista.size(); i++) {
            System.out.println(lista.get(i));
        }
        try {
            System.out.println();
            System.out.println("--- Prueba de bloqueo (usuario: carlos) ---");
            AutenticacionBasica ab1 = new AutenticacionBasica("carlos", "clave2026");
            for (int i = 1; i <= 4; i++) {
                ab1.autenticar("carlos", "clavemala");
                System.out.println("Intento " + i + ": Fallido - Intentos restantes " + (3 - ab.getIntentosFallidos()));
            }
        } catch (CuentaBloqueadaException e) {
            System.out.println("Intento 4: " + e.getMessage());
        }

        try {
            System.out.println();
            System.out.println("--- Prueba de Excepciones ---");
            AutenticacionBasica ab2 = new AutenticacionBasica("ariel", "123");
        } catch (IllegalArgumentException e) {
            System.out.println("[IllegalArgumentException] " + e.getMessage());
        }

        try {
            ab.cerrarSesion();
        } catch (IllegalStateException e) {
            System.out.println("[IllegalStateException] " + e.getMessage());
        }

        try {
            AutenticacionOTP ao2 = new AutenticacionOTP("admin", "123456789");
            ao2.verificarCodigo("123456");
        } catch (IllegalStateException e) {
            System.out.println("[IllegalStateException]" + e.getMessage());
        } catch (CuentaBloqueadaException e) {
            System.out.println("[CuentaBloqueadaException]" + e.getMessage());
        }

        try {
            AutenticacionOTP ao3 = new AutenticacionOTP("admin", "123456788");
            ao3.autenticar("admin", "123456788");
            ao3.generarCodigoVerificacion();
            ao3.verificarCodigo("12a");
        } catch (IllegalArgumentException e) {
            System.out.println("[IllegalArgumentException] " + e.getMessage());
        }catch (IllegalStateException e){
            System.out.println("[IllegalStateException] "+e.getMessage());
        }catch (CuentaBloqueadaException e){
        System.out.println("[CuentaBloqueadaException] "+e.getMessage());
        }finally{
            System.out.println("Fin del programa");
        }



    }
}
