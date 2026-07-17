package compilador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class AnalizadorLexico {

    private static final Set<String> PALABRAS_RESERVADAS = Set.of(
            "class",
            "void",
            "if",
            "else",
            "public"
    );

    private static final Set<String> TIPOS_VARIABLES = Set.of(
            "int",
            "string"
    );

    public List<Token> analizarTexto(String texto) {
        if (texto == null || texto.isEmpty()) {
            return Collections.emptyList();
        }

        List<Token> tokens = new ArrayList<>();
        int indice = 0;
        int linea = 1;
        int columna = 1;

        while (indice < texto.length()) {
            char actual = texto.charAt(indice);

            if (Character.isWhitespace(actual)) {
                if (actual == '\r') {
                    if (indice + 1 < texto.length()
                            && texto.charAt(indice + 1) == '\n') {
                        indice++;
                    }

                    linea++;
                    columna = 1;
                } else if (actual == '\n') {
                    linea++;
                    columna = 1;
                } else if (actual == '\t') {
                    columna += 4;
                } else {
                    columna++;
                }

                indice++;
                continue;
            }

            if (actual == '/' && indice + 1 < texto.length()) {
                char siguiente = texto.charAt(indice + 1);

                if (siguiente == '/') {
                    indice += 2;
                    columna += 2;

                    while (indice < texto.length()
                            && texto.charAt(indice) != '\n'
                            && texto.charAt(indice) != '\r') {
                        indice++;
                        columna++;
                    }

                    continue;
                }

                if (siguiente == '*') {
                    int lineaInicio = linea;
                    int columnaInicio = columna;

                    indice += 2;
                    columna += 2;

                    boolean cerrado = false;

                    while (indice < texto.length()) {
                        if (texto.charAt(indice) == '*'
                                && indice + 1 < texto.length()
                                && texto.charAt(indice + 1) == '/') {
                            indice += 2;
                            columna += 2;
                            cerrado = true;
                            break;
                        }

                        char comentarioActual = texto.charAt(indice);

                        if (comentarioActual == '\r') {
                            if (indice + 1 < texto.length()
                                    && texto.charAt(indice + 1) == '\n') {
                                indice++;
                            }

                            linea++;
                            columna = 1;
                        } else if (comentarioActual == '\n') {
                            linea++;
                            columna = 1;
                        } else if (comentarioActual == '\t') {
                            columna += 4;
                        } else {
                            columna++;
                        }

                        indice++;
                    }

                    if (!cerrado) {
                        tokens.add(new Token(
                                "ErrorLexico",
                                "/*",
                                lineaInicio,
                                columnaInicio,
                                "Comentario de bloque sin cierre"
                        ));
                    }

                    continue;
                }
            }

            if (actual == '"') {
                int inicio = indice;
                int lineaInicio = linea;
                int columnaInicio = columna;

                indice++;
                columna++;

                boolean cerrado = false;
                boolean escape = false;

                while (indice < texto.length()) {
                    char caracter = texto.charAt(indice);

                    if (caracter == '\r' || caracter == '\n') {
                        break;
                    }

                    if (escape) {
                        escape = false;
                        indice++;
                        columna++;
                        continue;
                    }

                    if (caracter == '\\') {
                        escape = true;
                        indice++;
                        columna++;
                        continue;
                    }

                    if (caracter == '"') {
                        indice++;
                        columna++;
                        cerrado = true;
                        break;
                    }

                    indice++;
                    columna++;
                }

                String lexema = texto.substring(inicio, indice);

                if (cerrado) {
                    tokens.add(new Token(
                            "CadenaTexto",
                            lexema,
                            lineaInicio,
                            columnaInicio
                    ));
                } else {
                    tokens.add(new Token(
                            "ErrorLexico",
                            lexema,
                            lineaInicio,
                            columnaInicio,
                            "Cadena de texto sin comillas de cierre"
                    ));
                }

                continue;
            }

            if (Character.isLetter(actual)) {
                int inicio = indice;
                int columnaInicio = columna;

                while (indice < texto.length()
                        && Character.isLetterOrDigit(texto.charAt(indice))) {
                    indice++;
                    columna++;
                }

                String lexema = texto.substring(inicio, indice);
                String tipoToken = clasificarPalabra(lexema);

                if (tipoToken.equals("ErrorLexico")) {
                    tokens.add(new Token(
                            tipoToken,
                            lexema,
                            linea,
                            columnaInicio,
                            "Identificador o palabra no válida"
                    ));
                } else {
                    tokens.add(new Token(
                            tipoToken,
                            lexema,
                            linea,
                            columnaInicio
                    ));
                }

                continue;
            }

            if (Character.isDigit(actual)) {
                int inicio = indice;
                int columnaInicio = columna;

                while (indice < texto.length()
                        && Character.isDigit(texto.charAt(indice))) {
                    indice++;
                    columna++;
                }

                tokens.add(new Token(
                        "Numeros",
                        texto.substring(inicio, indice),
                        linea,
                        columnaInicio
                ));

                continue;
            }

            int columnaInicio = columna;

            String operadorDoble = indice + 1 < texto.length()
                    ? texto.substring(indice, indice + 2)
                    : "";

            if (operadorDoble.equals("==")
                    || operadorDoble.equals("!=")
                    || operadorDoble.equals(">=")
                    || operadorDoble.equals("<=")) {
                tokens.add(new Token(
                        "OperadoresRelacionales",
                        operadorDoble,
                        linea,
                        columnaInicio
                ));

                indice += 2;
                columna += 2;
                continue;
            }

            if (operadorDoble.equals("&&")
                    || operadorDoble.equals("||")) {
                tokens.add(new Token(
                        "OperadoresLogicos",
                        operadorDoble,
                        linea,
                        columnaInicio
                ));

                indice += 2;
                columna += 2;
                continue;
            }

            String tipoToken = clasificarSimbolo(actual);

            if (tipoToken != null) {
                tokens.add(new Token(
                        tipoToken,
                        String.valueOf(actual),
                        linea,
                        columnaInicio
                ));
            } else {
                tokens.add(new Token(
                        "ErrorLexico",
                        String.valueOf(actual),
                        linea,
                        columnaInicio,
                        "Símbolo no reconocido por el lenguaje"
                ));
            }

            indice++;
            columna++;
        }

        return tokens;
    }

    public boolean contieneErrores(List<Token> tokens) {
        if (tokens == null) {
            return false;
        }

        for (Token token : tokens) {
            if (token.esError()) {
                return true;
            }
        }

        return false;
    }

    private String clasificarPalabra(String lexema) {
        if (TIPOS_VARIABLES.contains(lexema)) {
            return "TiposVariables";
        }

        if (PALABRAS_RESERVADAS.contains(lexema)) {
            return "PalabraReservada";
        }

        if (lexema.equals("Pantalla")) {
            return "TextoPantalla";
        }

        if (lexema.equals("ICO")) {
            return "NombreMetodo";
        }

        if (lexema.matches("[a-z][a-z0-9]*")) {
            return "Identificador";
        }

        return "ErrorLexico";
    }

    private String clasificarSimbolo(char simbolo) {
        switch (simbolo) {
            case '{':
                return "LlaveAbre";

            case '}':
                return "LlaveCierra";

            case '(':
                return "ParentesisAbre";

            case ')':
                return "ParentesisCierra";

            case ';':
                return "PuntoYComa";

            case '=':
                return "OperadorAsignacion";

            case '+':
            case '-':
            case '*':
            case '/':
                return "OperadoresAritmeticos";

            case '<':
            case '>':
                return "OperadoresRelacionales";

            default:
                return null;
        }
    }

    public static final class Token {

        private final String nombreToken;
        private final String lexema;
        private final int linea;
        private final int posicionInicio;
        private final String mensajeError;

        public Token(
                String nombreToken,
                String lexema,
                int linea
        ) {
            this(
                    nombreToken,
                    lexema,
                    linea,
                    -1,
                    null
            );
        }

        public Token(
                String nombreToken,
                String lexema,
                int linea,
                int posicionInicio
        ) {
            this(
                    nombreToken,
                    lexema,
                    linea,
                    posicionInicio,
                    null
            );
        }

        public Token(
                String nombreToken,
                String lexema,
                int linea,
                int posicionInicio,
                String mensajeError
        ) {
            this.nombreToken = nombreToken;
            this.lexema = lexema;
            this.linea = linea;
            this.posicionInicio = posicionInicio;
            this.mensajeError = mensajeError;
        }

        public String getNombreToken() {
            return nombreToken;
        }

        public String getLexema() {
            return lexema;
        }

        public int getLinea() {
            return linea;
        }

        public int getPosicionInicio() {
            return posicionInicio;
        }

        public int getColumna() {
            return posicionInicio;
        }

        public String getMensajeError() {
            return mensajeError;
        }

        public boolean esError() {
            return "ErrorLexico".equals(nombreToken);
        }
    }
}
