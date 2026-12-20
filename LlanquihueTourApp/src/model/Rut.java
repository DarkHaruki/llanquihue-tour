package model;

import exceptions.RutInvalidoException;
import java.util.Locale;

/** Identificador inmutable. Se guarda sin puntos y con guion. */
public record Rut(String valor) {
    public Rut {
        if (valor == null) throw new RutInvalidoException();
        String s = valor.strip().toUpperCase(Locale.ROOT);
        if (!s.matches("(?:[1-9][0-9]{0,7}|[1-9][0-9]?(?:[.][0-9]{3}){2})-?[0-9K]"))
            throw new RutInvalidoException();
        s = s.replace(".", "").replace("-", "");
        String cuerpo = s.substring(0, s.length() - 1);
        // Módulo 11 con factores de 2 a 7, desde la derecha.
        int suma = 0;
        for (int i = 0; i < cuerpo.length(); i++) {
            int digito = cuerpo.charAt(cuerpo.length() - 1 - i) - '0';
            suma += digito * (2 + i % 6);
        }
        if ("0K987654321".charAt(suma % 11) != s.charAt(s.length() - 1))
            throw new RutInvalidoException();
        valor = cuerpo + "-" + s.charAt(s.length() - 1);
    }

    @Override public String toString() { return valor; }
}
