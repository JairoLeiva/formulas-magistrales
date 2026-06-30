// esta clase centraliza la validacion de datos en el servidor.
// los mensajes no estan escritos aqui: se leen del bundle messages.properties
// (mismo patron de Resource Bundle que en JSF: una clave, un mensaje, reutilizable en toda la app).
package com.farmacia.util;

import java.text.MessageFormat;
import java.util.ResourceBundle;

public class Validador {

    // el bundle se carga una sola vez, esta en src/main/resources/messages.properties
    private static final ResourceBundle BUNDLE = ResourceBundle.getBundle("messages");

    // arma un mensaje a partir de una clave del bundle, reemplazando {0}, {1}, etc.
    public static String msg(String clave, Object... args) {
        String patron = BUNDLE.getString(clave);
        return MessageFormat.format(patron, args);
    }

    public static boolean esTextoValido(String valor) {
        return valor != null && !valor.trim().isEmpty();
    }

    public static boolean esTextoValido(String valor, int minLen) {
        return valor != null && valor.trim().length() >= minLen;
    }

    // dni peruano: exactamente 8 digitos numericos
    public static boolean esDniValido(String dni) {
        return dni != null && dni.matches("\\d{8}");
    }

    public static boolean esEdadValida(Integer edad) {
        return edad != null && edad >= 0 && edad <= 120;
    }

    // cantidad/stock: numero positivo (o cero si permiteCero=true)
    public static boolean esNumeroValido(String valor, boolean permiteCero) {
        if (valor == null || valor.trim().isEmpty()) return false;
        try {
            double d = Double.parseDouble(valor);
            return permiteCero ? d >= 0 : d > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // convierte a entero sin lanzar excepcion si el valor viene vacio o mal formado
    public static Integer parseEnteroSeguro(String valor) {
        if (valor == null || valor.trim().isEmpty()) return null;
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // convierte a double sin lanzar excepcion si el valor viene vacio o mal formado
    public static Double parseDoubleSeguro(String valor) {
        if (valor == null || valor.trim().isEmpty()) return null;
        try {
            return Double.parseDouble(valor.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // convierte texto "yyyy-MM-dd" a java.sql.Date sin lanzar excepcion si viene vacio
    // o con un formato invalido. la fecha de entrega es opcional, por eso puede ser null.
    public static java.sql.Date parseFechaSegura(String valor) {
        if (valor == null || valor.trim().isEmpty()) return null;
        try {
            return java.sql.Date.valueOf(valor.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
