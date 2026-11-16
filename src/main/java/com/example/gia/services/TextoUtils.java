package com.example.gia.services;

public class TextoUtils {
    

    public static String normalizar(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}
