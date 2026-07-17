package compilador;

import java.util.LinkedHashMap;
import java.util.Map;

public final class CodigosEjemplos {

    private static final Map<String, String> EJEMPLOS = new LinkedHashMap<>();

    static {
        EJEMPLOS.put(
                "Programa mínimo aceptado",
                "class programa {\n"
                + "    void ICO() {\n"
                + "    }\n"
                + "}"
        );

        EJEMPLOS.put(
                "Declaración de variables",
                "class variables {\n"
                + "    int limite = 100;\n"
                + "    string titulo = \"Ejemplo de variables\";\n"
                + "\n"
                + "    void ICO() {\n"
                + "        int edad = 18;\n"
                + "        string nombre = \"Adrian\";\n"
                + "\n"
                + "        Pantalla(titulo);\n"
                + "        Pantalla(nombre);\n"
                + "        Pantalla(edad);\n"
                + "    }\n"
                + "}"
        );

        EJEMPLOS.put(
                "Operaciones aritméticas",
                "public class calculadora {\n"
                + "    public void ICO() {\n"
                + "        int numero1 = 10;\n"
                + "        int numero2 = 5;\n"
                + "        int resultado;\n"
                + "\n"
                + "        resultado = (numero1 + numero2) * 2 - 4 / 2;\n"
                + "\n"
                + "        Pantalla(\"El resultado es: \" + resultado);\n"
                + "    }\n"
                + "}"
        );

        EJEMPLOS.put(
                "Prioridad de operaciones",
                "class prioridad {\n"
                + "    void ICO() {\n"
                + "        int resultado1;\n"
                + "        int resultado2;\n"
                + "\n"
                + "        resultado1 = 5 + 3 * 2;\n"
                + "        resultado2 = (5 + 3) * 2;\n"
                + "\n"
                + "        Pantalla(\"Sin parentesis: \" + resultado1);\n"
                + "        Pantalla(\"Con parentesis: \" + resultado2);\n"
                + "    }\n"
                + "}"
        );

        EJEMPLOS.put(
                "Condición if",
                "class condicion {\n"
                + "    void ICO() {\n"
                + "        int edad = 18;\n"
                + "\n"
                + "        if (edad >= 18) {\n"
                + "            Pantalla(\"Es mayor de edad\");\n"
                + "        }\n"
                + "    }\n"
                + "}"
        );

        EJEMPLOS.put(
                "Condición if y else",
                "class decisiones {\n"
                + "    void ICO() {\n"
                + "        int calificacion = 8;\n"
                + "\n"
                + "        if (calificacion >= 6) {\n"
                + "            Pantalla(\"Materia aprobada\");\n"
                + "        } else {\n"
                + "            Pantalla(\"Materia reprobada\");\n"
                + "        }\n"
                + "    }\n"
                + "}"
        );

        EJEMPLOS.put(
                "Números negativos",
                "class negativos {\n"
                + "    void ICO() {\n"
                + "        int temperatura = -5;\n"
                + "        int resultado;\n"
                + "\n"
                + "        resultado = temperatura * 2;\n"
                + "\n"
                + "        Pantalla(\"Temperatura: \" + temperatura);\n"
                + "        Pantalla(\"Resultado: \" + resultado);\n"
                + "    }\n"
                + "}"
        );

        EJEMPLOS.put(
                "Cadenas y concatenación",
                "class cadenas {\n"
                + "    void ICO() {\n"
                + "        string nombre = \"Jaime Adrian\";\n"
                + "        string carrera = \"Ingenieria en Computacion\";\n"
                + "        int semestre = 10;\n"
                + "\n"
                + "        Pantalla(\"Nombre: \" + nombre);\n"
                + "        Pantalla(\"Carrera: \" + carrera);\n"
                + "        Pantalla(\"Semestre: \" + semestre);\n"
                + "    }\n"
                + "}"
        );

        EJEMPLOS.put(
                "Asignaciones posteriores",
                "class asignaciones {\n"
                + "    void ICO() {\n"
                + "        int contador;\n"
                + "        string mensaje;\n"
                + "\n"
                + "        contador = 10;\n"
                + "        mensaje = \"Valor asignado\";\n"
                + "\n"
                + "        Pantalla(mensaje);\n"
                + "        Pantalla(contador);\n"
                + "\n"
                + "        contador = contador + 5;\n"
                + "\n"
                + "        Pantalla(\"Nuevo valor: \" + contador);\n"
                + "    }\n"
                + "}"
        );

        EJEMPLOS.put(
                "Bloques anidados",
                "class bloques {\n"
                + "    void ICO() {\n"
                + "        int numero = 20;\n"
                + "\n"
                + "        {\n"
                + "            Pantalla(\"Inicio del bloque\");\n"
                + "\n"
                + "            if (numero > 10) {\n"
                + "                Pantalla(\"El numero es mayor que diez\");\n"
                + "            }\n"
                + "\n"
                + "            Pantalla(\"Fin del bloque\");\n"
                + "        }\n"
                + "    }\n"
                + "}"
        );

        EJEMPLOS.put(
                "Comentarios",
                "class comentarios {\n"
                + "    void ICO() {\n"
                + "        /* Este es un comentario\n"
                + "           de varias lineas */\n"
                + "\n"
                + "        int numero = 7;\n"
                + "\n"
                + "        // Este es un comentario de una linea\n"
                + "        Pantalla(\"Numero: \" + numero);\n"
                + "    }\n"
                + "}"
        );

        EJEMPLOS.put(
                "Error léxico",
                "class programa {\n"
                + "    void ICO() {\n"
                + "        int edad = 18;\n"
                + "        edad = edad @ 2;\n"
                + "    }\n"
                + "}"
        );

        EJEMPLOS.put(
                "Error sintáctico: falta punto y coma",
                "class errores {\n"
                + "    void ICO() {\n"
                + "        int edad = 18\n"
                + "        Pantalla(edad);\n"
                + "    }\n"
                + "}"
        );

        EJEMPLOS.put(
                "Error sintáctico: llave faltante",
                "class errores {\n"
                + "    void ICO() {\n"
                + "        int edad = 18;\n"
                + "        Pantalla(edad);\n"
                + "}"
        );

        EJEMPLOS.put(
                "Error semántico: variable no declarada",
                "class errores {\n"
                + "    void ICO() {\n"
                + "        resultado = 10 + 5;\n"
                + "        Pantalla(resultado);\n"
                + "    }\n"
                + "}"
        );

        EJEMPLOS.put(
                "Error semántico: variable duplicada",
                "class errores {\n"
                + "    void ICO() {\n"
                + "        int edad = 18;\n"
                + "        int edad = 20;\n"
                + "\n"
                + "        Pantalla(edad);\n"
                + "    }\n"
                + "}"
        );

        EJEMPLOS.put(
                "Error semántico: tipos incompatibles",
                "class errores {\n"
                + "    void ICO() {\n"
                + "        int edad = \"dieciocho\";\n"
                + "        Pantalla(edad);\n"
                + "    }\n"
                + "}"
        );

        EJEMPLOS.put(
                "Error semántico: operación incorrecta",
                "class errores {\n"
                + "    void ICO() {\n"
                + "        string nombre = \"Adrian\";\n"
                + "        int resultado;\n"
                + "\n"
                + "        resultado = nombre * 2;\n"
                + "\n"
                + "        Pantalla(resultado);\n"
                + "    }\n"
                + "}"
        );

        EJEMPLOS.put(
                "Error semántico: división entre cero",
                "class errores {\n"
                + "    void ICO() {\n"
                + "        int resultado;\n"
                + "\n"
                + "        resultado = 20 / 0;\n"
                + "\n"
                + "        Pantalla(resultado);\n"
                + "    }\n"
                + "}"
        );

        EJEMPLOS.put(
                "Error por método principal incorrecto",
                "class errores {\n"
                + "    void principal() {\n"
                + "        Pantalla(\"Hola\");\n"
                + "    }\n"
                + "}"
        );
    }

    private CodigosEjemplos() {
    }

    public static String[] obtenerTitulos() {
        return EJEMPLOS.keySet().toArray(new String[0]);
    }

    public static String obtenerCodigo(String titulo) {
        if (titulo == null) {
            return "";
        }

        return EJEMPLOS.getOrDefault(titulo, "");
    }

    public static boolean existe(String titulo) {
        return titulo != null && EJEMPLOS.containsKey(titulo);
    }
}