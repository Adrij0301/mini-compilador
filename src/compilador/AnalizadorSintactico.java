package compilador;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JTextArea;

public class AnalizadorSintactico {

    private static final String[][] PRODUCCIONES = {
        {"1", "Program", "ClassDeclaration"},
        {"2", "ClassDeclaration", "PublicOpt class IDENTIF { ClassMembers MainMethod }"},
        {"3", "PublicOpt", "public"},
        {"4", "PublicOpt", "ε"},
        {"5", "ClassMembers", "LocalVar ClassMembers"},
        {"6", "ClassMembers", "ε"},
        {"7", "MainMethod", "PublicOpt void ICO ( ) Block"},
        {"8", "Block", "{ BlockStatements }"},
        {"9", "BlockStatements", "BlockStatement BlockStatements"},
        {"10", "BlockStatements", "ε"},
        {"11", "BlockStatement", "LocalVar"},
        {"12", "BlockStatement", "Assignment"},
        {"13", "BlockStatement", "PrintStatement"},
        {"14", "BlockStatement", "IfStatement"},
        {"15", "BlockStatement", "Block"},
        {"16", "BlockStatement", ";"},
        {"17", "BlockStatement", "ExpressionStatement"},
        {"18", "LocalVar", "Type IDENTIF InitializationOpt ;"},
        {"19", "Type", "int"},
        {"20", "Type", "string"},
        {"21", "InitializationOpt", "= Expression"},
        {"22", "InitializationOpt", "ε"},
        {"23", "Assignment", "IDENTIF = Expression ;"},
        {"24", "PrintStatement", "Pantalla ( Expression ) ;"},
        {"25", "IfStatement", "if ( Condition ) Block ElseOpt"},
        {"26", "ElseOpt", "else Block"},
        {"27", "ElseOpt", "ε"},
        {"28", "Condition", "Expression RelationalOperator Expression"},
        {"29", "RelationalOperator", ">"},
        {"30", "RelationalOperator", "<"},
        {"31", "RelationalOperator", ">="},
        {"32", "RelationalOperator", "<="},
        {"33", "RelationalOperator", "=="},
        {"34", "RelationalOperator", "!="},
        {"35", "Expression", "Term ExpressionTail"},
        {"36", "ExpressionTail", "+ Term ExpressionTail"},
        {"37", "ExpressionTail", "- Term ExpressionTail"},
        {"38", "ExpressionTail", "ε"},
        {"39", "Term", "Unary TermTail"},
        {"40", "TermTail", "* Unary TermTail"},
        {"41", "TermTail", "/ Unary TermTail"},
        {"42", "TermTail", "ε"},
        {"43", "Unary", "- Unary"},
        {"44", "Unary", "Factor"},
        {"45", "Factor", "INTEGER"},
        {"46", "Factor", "TEXT"},
        {"47", "Factor", "IDENTIF"},
        {"48", "Factor", "( Expression )"}
    };

    private final JTextArea textoSintactico;
    private final LinkedHashMap<String, Simbolo> tablaSimbolos;
    private final List<String> codigoIntermedio;
    private final List<String> codigoObjeto;
    private final List<String> advertencias;
    private final IdentityHashMap<LiteralExpr, String> etiquetasCadenas;

    private List<AnalizadorLexico.Token> tokens;
    private int actual;
    private int estado;
    private int siguienteEstado;
    private int temporal;
    private int etiqueta;
    private int cadena;
    private int pasoDesplazamiento;
    private int pasoReduccion;
    private Programa programa;

    public AnalizadorSintactico(JTextArea textoSintactico) {
        this.textoSintactico = textoSintactico;
        this.tablaSimbolos = new LinkedHashMap<>();
        this.codigoIntermedio = new ArrayList<>();
        this.codigoObjeto = new ArrayList<>();
        this.advertencias = new ArrayList<>();
        this.etiquetasCadenas = new IdentityHashMap<>();
    }

    public void analizarSintaxis(String codigo) {
        reiniciar();
        mostrarEncabezadoPrincipal();

        if (codigo == null || codigo.trim().isEmpty()) {
            AnalizadorLexico.Token token =
                    new AnalizadorLexico.Token("EOF", "$", 1, 1);

            reportarError(
                    "sintáctico",
                    0,
                    token,
                    "class",
                    "No se ingresó código para analizar"
            );

            return;
        }

        AnalizadorLexico analizadorLexico =
                new AnalizadorLexico();

        List<AnalizadorLexico.Token> resultadoLexico =
                analizadorLexico.analizarTexto(codigo);

        for (int i = 0; i < resultadoLexico.size(); i++) {
            AnalizadorLexico.Token token =
                    resultadoLexico.get(i);

            if (token.esError()) {
                reportarError(
                        "léxico",
                        i,
                        token,
                        "un elemento válido del lenguaje",
                        token.getMensajeError() == null
                                ? "Se encontró un error léxico"
                                : token.getMensajeError()
                );

                return;
            }
        }

        tokens = new ArrayList<>(resultadoLexico);
        agregarFinDeEntrada(codigo);

        textoSintactico.append("RECORRIDO\n");
        textoSintactico.append(
                " "
        );
        agregarSeparador();

        try {
            programa = programa();
            consumirFin();
            reducir(1, "Program -> ClassDeclaration");
        } catch (ErrorCompilacion error) {
            reportarError(
                    "sintáctico",
                    error.posicion,
                    error.token,
                    error.esperado,
                    error.getMessage()
            );

            return;
        }

        mostrarResultadoSintacticoCorrecto();

        try {
            analizarSemantica(programa);
        } catch (ErrorCompilacion error) {
            reportarError(
                    "semántico",
                    error.posicion,
                    error.token,
                    error.esperado,
                    error.getMessage()
            );

            return;
        }

        generarCodigoIntermedio(programa);
        generarCodigoObjeto(programa);

        try {
            guardarCodigoObjeto();
        } catch (IOException error) {
            AnalizadorLexico.Token token = tokenFinal();

            reportarError(
                    "generación",
                    Math.max(0, tokens.size() - 1),
                    token,
                    "acceso de escritura en COD_OBJ.asm",
                    "No fue posible crear el archivo COD_OBJ.asm: "
                    + error.getMessage()
            );

            return;
        }

        mostrarResultadoFinal();
    }

    public Map<String, Simbolo> getTablaSimbolos() {
        return new LinkedHashMap<>(tablaSimbolos);
    }

    public List<String> getCodigoIntermedio() {
        return new ArrayList<>(codigoIntermedio);
    }

    public List<String> getCodigoObjeto() {
        return new ArrayList<>(codigoObjeto);
    }

    public static String[][] obtenerProducciones() {
        String[][] copia =
                new String[PRODUCCIONES.length][3];

        for (int i = 0; i < PRODUCCIONES.length; i++) {
            System.arraycopy(
                    PRODUCCIONES[i],
                    0,
                    copia[i],
                    0,
                    3
            );
        }

        return copia;
    }

    private void reiniciar() {
        textoSintactico.setText("");

        tablaSimbolos.clear();
        codigoIntermedio.clear();
        codigoObjeto.clear();
        advertencias.clear();
        etiquetasCadenas.clear();

        tokens = new ArrayList<>();
        actual = 0;
        estado = 0;
        siguienteEstado = 1;
        temporal = 0;
        etiqueta = 0;
        cadena = 0;
        pasoDesplazamiento = 0;
        pasoReduccion = 0;
        programa = null;
    }

    private void agregarFinDeEntrada(String codigo) {
        int linea = 1;
        int columna = 1;

        for (int i = 0; i < codigo.length(); i++) {
            char caracter = codigo.charAt(i);

            if (caracter == '\r') {
                if (i + 1 < codigo.length()
                        && codigo.charAt(i + 1) == '\n') {
                    i++;
                }

                linea++;
                columna = 1;
            } else if (caracter == '\n') {
                linea++;
                columna = 1;
            } else if (caracter == '\t') {
                columna += 4;
            } else {
                columna++;
            }
        }

        tokens.add(
                new AnalizadorLexico.Token(
                        "EOF",
                        "$",
                        linea,
                        columna
                )
        );
    }

    private Programa programa() {
        DeclaracionClase declaracionClase =
                declaracionClase();

        return new Programa(declaracionClase);
    }

    private DeclaracionClase declaracionClase() {
        boolean publica = publicoOpcional();

        consumirLexema("class", "class");

        AnalizadorLexico.Token nombre =
                consumirTipo(
                        "Identificador",
                        "identificador de la clase"
                );

        consumirLexema("{", "{");

        List<VarDecl> variablesClase =
                new ArrayList<>();

        while (esTipoVariable()) {
            variablesClase.add(variableLocal());

            reducir(
                    5,
                    "ClassMembers -> LocalVar ClassMembers"
            );
        }

        reducir(
                6,
                "ClassMembers -> ε"
        );

        MetodoPrincipal metodo =
                metodoPrincipal();

        consumirLexema("}", "}");

        reducir(
                2,
                "ClassDeclaration -> PublicOpt class "
                + "IDENTIF { ClassMembers MainMethod }"
        );

        return new DeclaracionClase(
                publica,
                nombre,
                variablesClase,
                metodo
        );
    }

    private boolean publicoOpcional() {
        if (coincidirLexema("public")) {
            reducir(
                    3,
                    "PublicOpt -> public"
            );

            return true;
        }

        reducir(
                4,
                "PublicOpt -> ε"
        );

        return false;
    }

    private MetodoPrincipal metodoPrincipal() {
        boolean publico = publicoOpcional();

        consumirLexema("void", "void");

        AnalizadorLexico.Token nombre =
                consumirLexema("ICO", "ICO");

        consumirLexema("(", "(");
        consumirLexema(")", ")");

        Bloque bloque = bloque();

        reducir(
                7,
                "MainMethod -> PublicOpt void ICO ( ) Block"
        );

        return new MetodoPrincipal(
                publico,
                nombre,
                bloque
        );
    }

    private Bloque bloque() {
        AnalizadorLexico.Token apertura =
                consumirLexema("{", "{");

        List<Sentencia> sentencias =
                new ArrayList<>();

        while (!verificarLexema("}") && !esFin()) {
            sentencias.add(sentencia());

            reducir(
                    9,
                    "BlockStatements -> "
                    + "BlockStatement BlockStatements"
            );
        }

        reducir(
                10,
                "BlockStatements -> ε"
        );

        consumirLexema("}", "}");

        reducir(
                8,
                "Block -> { BlockStatements }"
        );

        return new Bloque(
                apertura,
                sentencias
        );
    }

    private Sentencia sentencia() {
        if (esTipoVariable()) {
            VarDecl declaracion =
                    variableLocal();

            reducir(
                    11,
                    "BlockStatement -> LocalVar"
            );

            return declaracion;
        }

        if (verificarLexema(";")) {
            AnalizadorLexico.Token token =
                    avanzar();

            reducir(
                    16,
                    "BlockStatement -> ;"
            );

            return new Vacia(token);
        }

        if (verificarLexema("{")) {
            Bloque resultado = bloque();

            reducir(
                    15,
                    "BlockStatement -> Block"
            );

            return resultado;
        }

        if (verificarLexema("if")) {
            IfStmt resultado =
                    sentenciaIf();

            reducir(
                    14,
                    "BlockStatement -> IfStatement"
            );

            return resultado;
        }

        if (verificarLexema("Pantalla")) {
            PrintStmt resultado =
                    sentenciaPantalla();

            reducir(
                    13,
                    "BlockStatement -> PrintStatement"
            );

            return resultado;
        }

        if (verificarTipo("Identificador")
                && verificarSiguienteLexema("=")) {
            AssignStmt resultado =
                    asignacion();

            reducir(
                    12,
                    "BlockStatement -> Assignment"
            );

            return resultado;
        }

        if (iniciaExpresion()) {
            AnalizadorLexico.Token token =
                    tokenActual();

            Expr expresion = expresion();

            consumirLexema(";", ";");

            reducir(
                    17,
                    "BlockStatement -> ExpressionStatement"
            );

            return new ExprStmt(
                    token,
                    expresion
            );
        }

        throw errorActual(
                "int, string, identificador, "
                + "Pantalla, if, { o ;",
                "No se reconoce el inicio de la sentencia"
        );
    }

    private VarDecl variableLocal() {
        AnalizadorLexico.Token tipo =
                tipo();

        AnalizadorLexico.Token nombre =
                consumirTipo(
                        "Identificador",
                        "identificador de variable"
                );

        Expr inicializador = null;

        if (coincidirLexema("=")) {
            inicializador = expresion();

            reducir(
                    21,
                    "InitializationOpt -> = Expression"
            );
        } else {
            reducir(
                    22,
                    "InitializationOpt -> ε"
            );
        }

        consumirLexema(";", ";");

        reducir(
                18,
                "LocalVar -> Type IDENTIF "
                + "InitializationOpt ;"
        );

        return new VarDecl(
                tipo,
                nombre,
                inicializador
        );
    }

    private AnalizadorLexico.Token tipo() {
        if (verificarLexema("int")) {
            AnalizadorLexico.Token token =
                    avanzar();

            reducir(
                    19,
                    "Type -> int"
            );

            return token;
        }

        if (verificarLexema("string")) {
            AnalizadorLexico.Token token =
                    avanzar();

            reducir(
                    20,
                    "Type -> string"
            );

            return token;
        }

        throw errorActual(
                "int o string",
                "Se esperaba un tipo de dato"
        );
    }

    private AssignStmt asignacion() {
        AnalizadorLexico.Token nombre =
                consumirTipo(
                        "Identificador",
                        "identificador"
                );

        AnalizadorLexico.Token operador =
                consumirLexema("=", "=");

        Expr valor = expresion();

        consumirLexema(";", ";");

        reducir(
                23,
                "Assignment -> IDENTIF = Expression ;"
        );

        return new AssignStmt(
                nombre,
                operador,
                valor
        );
    }

    private PrintStmt sentenciaPantalla() {
        AnalizadorLexico.Token palabra =
                consumirLexema(
                        "Pantalla",
                        "Pantalla"
                );

        consumirLexema("(", "(");

        Expr valor = expresion();

        consumirLexema(")", ")");
        consumirLexema(";", ";");

        reducir(
                24,
                "PrintStatement -> "
                + "Pantalla ( Expression ) ;"
        );

        return new PrintStmt(
                palabra,
                valor
        );
    }

    private IfStmt sentenciaIf() {
        AnalizadorLexico.Token palabra =
                consumirLexema("if", "if");

        consumirLexema("(", "(");

        Expr condicion = condicion();

        consumirLexema(")", ")");

        Bloque entonces = bloque();
        Bloque sino = null;

        if (coincidirLexema("else")) {
            sino = bloque();

            reducir(
                    26,
                    "ElseOpt -> else Block"
            );
        } else {
            reducir(
                    27,
                    "ElseOpt -> ε"
            );
        }

        reducir(
                25,
                "IfStatement -> "
                + "if ( Condition ) Block ElseOpt"
        );

        return new IfStmt(
                palabra,
                condicion,
                entonces,
                sino
        );
    }

    private Expr condicion() {
        Expr izquierda = expresion();

        if (!esOperadorRelacional(
                tokenActual().getLexema()
        )) {
            throw errorActual(
                    ">, <, >=, <=, == o !=",
                    "La condición requiere "
                    + "un operador relacional"
            );
        }

        AnalizadorLexico.Token operador =
                avanzar();

        reducirOperadorRelacional(
                operador.getLexema()
        );

        Expr derecha = expresion();

        reducir(
                28,
                "Condition -> Expression "
                + "RelationalOperator Expression"
        );

        return new BinaryExpr(
                izquierda,
                operador,
                derecha
        );
    }

    private void reducirOperadorRelacional(
            String operador
    ) {
        if (operador.equals(">")) {
            reducir(
                    29,
                    "RelationalOperator -> >"
            );
        } else if (operador.equals("<")) {
            reducir(
                    30,
                    "RelationalOperator -> <"
            );
        } else if (operador.equals(">=")) {
            reducir(
                    31,
                    "RelationalOperator -> >="
            );
        } else if (operador.equals("<=")) {
            reducir(
                    32,
                    "RelationalOperator -> <="
            );
        } else if (operador.equals("==")) {
            reducir(
                    33,
                    "RelationalOperator -> =="
            );
        } else {
            reducir(
                    34,
                    "RelationalOperator -> !="
            );
        }
    }

    private Expr expresion() {
        Expr resultado = termino();

        boolean redujoCola = false;

        while (verificarLexema("+")
                || verificarLexema("-")) {
            AnalizadorLexico.Token operador =
                    avanzar();

            Expr derecha = termino();

            resultado = new BinaryExpr(
                    resultado,
                    operador,
                    derecha
            );

            if (operador.getLexema().equals("+")) {
                reducir(
                        36,
                        "ExpressionTail -> "
                        + "+ Term ExpressionTail"
                );
            } else {
                reducir(
                        37,
                        "ExpressionTail -> "
                        + "- Term ExpressionTail"
                );
            }

            redujoCola = true;
        }

        if (!redujoCola) {
            reducir(
                    38,
                    "ExpressionTail -> ε"
            );
        }

        reducir(
                35,
                "Expression -> Term ExpressionTail"
        );

        return resultado;
    }

    private Expr termino() {
        Expr resultado = unario();

        boolean redujoCola = false;

        while (verificarLexema("*")
                || verificarLexema("/")) {
            AnalizadorLexico.Token operador =
                    avanzar();

            Expr derecha = unario();

            resultado = new BinaryExpr(
                    resultado,
                    operador,
                    derecha
            );

            if (operador.getLexema().equals("*")) {
                reducir(
                        40,
                        "TermTail -> * Unary TermTail"
                );
            } else {
                reducir(
                        41,
                        "TermTail -> / Unary TermTail"
                );
            }

            redujoCola = true;
        }

        if (!redujoCola) {
            reducir(
                    42,
                    "TermTail -> ε"
            );
        }

        reducir(
                39,
                "Term -> Unary TermTail"
        );

        return resultado;
    }

    private Expr unario() {
        if (verificarLexema("-")) {
            AnalizadorLexico.Token operador =
                    avanzar();

            Expr derecha = unario();

            reducir(
                    43,
                    "Unary -> - Unary"
            );

            return new UnaryExpr(
                    operador,
                    derecha
            );
        }

        Expr resultado = factor();

        reducir(
                44,
                "Unary -> Factor"
        );

        return resultado;
    }

    private Expr factor() {
        if (verificarTipo("Numeros")) {
            AnalizadorLexico.Token token =
                    avanzar();

            reducir(
                    45,
                    "Factor -> INTEGER"
            );

            return new LiteralExpr(
                    token,
                    "int",
                    Integer.valueOf(
                            token.getLexema()
                    )
            );
        }

        if (verificarTipo("CadenaTexto")) {
            AnalizadorLexico.Token token =
                    avanzar();

            reducir(
                    46,
                    "Factor -> TEXT"
            );

            return new LiteralExpr(
                    token,
                    "string",
                    decodificarCadena(
                            token.getLexema()
                    )
            );
        }

        if (verificarTipo("Identificador")) {
            AnalizadorLexico.Token token =
                    avanzar();

            reducir(
                    47,
                    "Factor -> IDENTIF"
            );

            return new VariableExpr(token);
        }

        if (coincidirLexema("(")) {
            AnalizadorLexico.Token apertura =
                    anterior();

            Expr resultado = expresion();

            consumirLexema(")", ")");

            reducir(
                    48,
                    "Factor -> ( Expression )"
            );

            return new GroupExpr(
                    apertura,
                    resultado
            );
        }

        throw errorActual(
                "número, cadena, identificador o (",
                "Se esperaba una expresión válida"
        );
    }

    private void consumirFin() {
        if (!esFin()) {
            throw errorActual(
                    "fin de entrada",
                    "Se encontró código después "
                    + "del cierre de la clase"
            );
        }
    }

    private AnalizadorLexico.Token consumirLexema(
            String lexema,
            String esperado
    ) {
        if (verificarLexema(lexema)) {
            return avanzar();
        }

        throw errorActual(
                esperado,
                "Se esperaba '" + esperado + "'"
        );
    }

    private AnalizadorLexico.Token consumirTipo(
            String tipo,
            String esperado
    ) {
        if (verificarTipo(tipo)) {
            return avanzar();
        }

        throw errorActual(
                esperado,
                "Se esperaba " + esperado
        );
    }

    private boolean coincidirLexema(
            String lexema
    ) {
        if (!verificarLexema(lexema)) {
            return false;
        }

        avanzar();
        return true;
    }

    private AnalizadorLexico.Token avanzar() {
        AnalizadorLexico.Token token =
                tokenActual();

        int estadoAnterior = estado;
        int nuevoEstado = siguienteEstado++;

        actual++;
        estado = nuevoEstado;
        pasoDesplazamiento++;

        textoSintactico.append(
                "DESPLAZAMIENTO "
                + pasoDesplazamiento
                + "\n"
        );

        textoSintactico.append(
                "estado --> "
                + estadoAnterior
                + " a "
                + nuevoEstado
                + "\n"
        );

        textoSintactico.append(
                "simbolo --> "
                + simbolo(token)
                + "\n"
        );

        textoSintactico.append(
                "lexema --> "
                + token.getLexema()
                + "\n"
        );

        textoSintactico.append(
                "ubicacion --> linea "
                + token.getLinea()
                + ", columna "
                + token.getColumna()
                + "\n"
        );

        textoSintactico.append(
                "accion --> se consumio el simbolo "
                + "y se avanzo al siguiente estado\n"
        );

        agregarSeparadorCorto();

        return token;
    }

    private void reducir(
            int regla,
            String produccion
    ) {
        pasoReduccion++;

        textoSintactico.append(
                "REDUCCION "
                + pasoReduccion
                + "\n"
        );

        textoSintactico.append(
                "regla --> "
                + regla
                + "\n"
        );

        textoSintactico.append(
                "estructura reconocida --> "
                + traducirProduccion(produccion)
                + "\n"
        );

        textoSintactico.append(
                "accion --> los elementos anteriores "
                + "forman una estructura valida\n"
        );

        agregarSeparadorCorto();
    }

    private String simbolo(
            AnalizadorLexico.Token token
    ) {
        if (token == null) {
            return "fin de entrada";
        }

        if (token.getNombreToken()
                .equals("Identificador")) {
            return "IDENTIFICADOR";
        }

        if (token.getNombreToken()
                .equals("Numeros")) {
            return "ENTERO";
        }

        if (token.getNombreToken()
                .equals("CadenaTexto")) {
            return "TEXTO";
        }

        if (token.getNombreToken()
                .equals("EOF")) {
            return "fin de entrada";
        }

        return token.getLexema();
    }

    private String traducirProduccion(
            String produccion
    ) {
        return produccion
                .replace(
                        "ClassDeclaration",
                        "Declaracion de clase"
                )
                .replace(
                        "ClassMembers",
                        "Miembros de la clase"
                )
                .replace(
                        "MainMethod",
                        "Metodo principal"
                )
                .replace(
                        "BlockStatements",
                        "Lista de instrucciones"
                )
                .replace(
                        "BlockStatement",
                        "Instruccion"
                )
                .replace(
                        "InitializationOpt",
                        "Inicializacion opcional"
                )
                .replace(
                        "ExpressionStatement",
                        "Sentencia de expresion"
                )
                .replace(
                        "PrintStatement",
                        "Impresion en pantalla"
                )
                .replace(
                        "IfStatement",
                        "Condicion if"
                )
                .replace(
                        "RelationalOperator",
                        "Operador relacional"
                )
                .replace(
                        "ExpressionTail",
                        "Continuacion de expresion"
                )
                .replace(
                        "TermTail",
                        "Continuacion de termino"
                )
                .replace(
                        "PublicOpt",
                        "Public opcional"
                )
                .replace(
                        "LocalVar",
                        "Declaracion de variable"
                )
                .replace(
                        "Assignment",
                        "Asignacion"
                )
                .replace(
                        "ElseOpt",
                        "Else opcional"
                )
                .replace(
                        "Condition",
                        "Condicion"
                )
                .replace(
                        "Expression",
                        "Expresion"
                )
                .replace(
                        "Program",
                        "Programa"
                )
                .replace(
                        "Block",
                        "Bloque"
                )
                .replace(
                        "Type",
                        "Tipo"
                )
                .replace(
                        "Term",
                        "Termino"
                )
                .replace(
                        "Unary",
                        "Unario"
                )
                .replace(
                        "Factor",
                        "Valor"
                )
                .replace(
                        "IDENTIF",
                        "IDENTIFICADOR"
                )
                .replace(
                        "INTEGER",
                        "ENTERO"
                )
                .replace(
                        "TEXT",
                        "TEXTO"
                )
                .replace(
                        "ε",
                        "vacio"
                );
    }

    private boolean verificarLexema(
            String lexema
    ) {
        return tokenActual()
                .getLexema()
                .equals(lexema);
    }

    private boolean verificarTipo(
            String tipo
    ) {
        return tokenActual()
                .getNombreToken()
                .equals(tipo);
    }

    private boolean verificarSiguienteLexema(
            String lexema
    ) {
        if (actual + 1 >= tokens.size()) {
            return false;
        }

        return tokens.get(actual + 1)
                .getLexema()
                .equals(lexema);
    }

    private boolean esTipoVariable() {
        return verificarLexema("int")
                || verificarLexema("string");
    }

    private boolean iniciaExpresion() {
        return verificarTipo("Numeros")
                || verificarTipo("CadenaTexto")
                || verificarTipo("Identificador")
                || verificarLexema("(")
                || verificarLexema("-");
    }

    private boolean esFin() {
        return verificarTipo("EOF");
    }

    private boolean esOperadorRelacional(
            String lexema
    ) {
        return lexema.equals(">")
                || lexema.equals("<")
                || lexema.equals(">=")
                || lexema.equals("<=")
                || lexema.equals("==")
                || lexema.equals("!=");
    }

    private AnalizadorLexico.Token tokenActual() {
        if (actual >= tokens.size()) {
            return tokenFinal();
        }

        return tokens.get(actual);
    }

    private AnalizadorLexico.Token anterior() {
        return tokens.get(
                Math.max(0, actual - 1)
        );
    }

    private AnalizadorLexico.Token tokenFinal() {
        if (tokens == null || tokens.isEmpty()) {
            return new AnalizadorLexico.Token(
                    "EOF",
                    "$",
                    1,
                    1
            );
        }

        return tokens.get(
                tokens.size() - 1
        );
    }

    private ErrorCompilacion errorActual(
            String esperado,
            String mensaje
    ) {
        return new ErrorCompilacion(
                mensaje,
                tokenActual(),
                actual,
                esperado
        );
    }

    private void reportarError(
            String tipo,
            int posicion,
            AnalizadorLexico.Token token,
            String esperado,
            String detalle
    ) {
        agregarSeparador();

        textoSintactico.append(
                "ANALISIS DETENIDO\n"
        );

        agregarSeparador();

        textoSintactico.append(
                "error encontrado\n"
        );

        textoSintactico.append(
                "posicion --> "
                + posicion
                + "\n"
        );

        textoSintactico.append(
                "simbolo --> "
                + token.getLexema()
                + "\n"
        );

        textoSintactico.append(
                "linea --> "
                + token.getLinea()
                + "\n"
        );

        textoSintactico.append(
                "columna --> "
                + token.getColumna()
                + "\n"
        );

        textoSintactico.append(
                "tipo de error --> "
                + tipo
                + "\n"
        );

        textoSintactico.append(
                "esperado --> "
                + esperado
                + "\n"
        );

        textoSintactico.append(
                "Error --> "
                + detalle
                + "\n"
        );

        textoSintactico.append(
                "cadena rechazada\n"
        );

        agregarSeparador();

        textoSintactico.append(
                "El proceso se detuvo exactamente "
                + "debido a que hay un error.\n"
        );
    }

    private void analizarSemantica(
            Programa programaAnalizado
    ) {
        agregarSeparador();

        textoSintactico.append(
                "VALIDACION SEMANTICA\n"
        );

        agregarSeparador();

        textoSintactico.append(
                " "
                + ""
        );

        for (VarDecl declaracion
                : programaAnalizado.clase.variablesClase) {
            analizarDeclaracion(
                    declaracion,
                    "clase"
            );
        }

        analizarBloque(
                programaAnalizado.clase.metodo.bloque,
                "ICO"
        );

        textoSintactico.append(
                "resultado --> correcto\n"
        );

        textoSintactico.append(
                "No se encontraron errores "
                + "\n\n\n"
        );
    }

    private void analizarBloque(
            Bloque bloque,
            String ambito
    ) {
        for (Sentencia sentencia
                : bloque.sentencias) {
            analizarSentencia(
                    sentencia,
                    ambito
            );
        }
    }

    private void analizarSentencia(
            Sentencia sentencia,
            String ambito
    ) {
        if (sentencia instanceof VarDecl) {
            analizarDeclaracion(
                    (VarDecl) sentencia,
                    ambito
            );

            return;
        }

        if (sentencia instanceof AssignStmt) {
            AssignStmt asignacion =
                    (AssignStmt) sentencia;

            Simbolo simbolo =
                    buscarSimbolo(
                            asignacion.nombre
                    );

            ResultadoTipo valor =
                    analizarExpr(
                            asignacion.valor
                    );

            validarAsignacion(
                    simbolo.tipo,
                    valor.tipo,
                    asignacion.operador
            );

            simbolo.inicializado = true;
            simbolo.valor = valor.constante;

            return;
        }

        if (sentencia instanceof PrintStmt) {
            analizarExpr(
                    ((PrintStmt) sentencia).valor
            );

            return;
        }

        if (sentencia instanceof IfStmt) {
            IfStmt condicional =
                    (IfStmt) sentencia;

            ResultadoTipo condicion =
                    analizarExpr(
                            condicional.condicion
                    );

            if (!condicion.tipo.equals("boolean")) {
                throw errorSemantico(
                        condicional.token,
                        "expresión booleana",
                        "La condición de if debe producir "
                        + "un valor booleano"
                );
            }

            analizarBloque(
                    condicional.entonces,
                    ambito + ".if"
            );

            if (condicional.sino != null) {
                analizarBloque(
                        condicional.sino,
                        ambito + ".else"
                );
            }

            return;
        }

        if (sentencia instanceof Bloque) {
            analizarBloque(
                    (Bloque) sentencia,
                    ambito + ".bloque"
            );

            return;
        }

        if (sentencia instanceof ExprStmt) {
            analizarExpr(
                    ((ExprStmt) sentencia).expresion
            );
        }
    }

    private void analizarDeclaracion(
            VarDecl declaracion,
            String ambito
    ) {
        String nombre =
                declaracion.nombre.getLexema();

        if (tablaSimbolos.containsKey(nombre)) {
            Simbolo anterior =
                    tablaSimbolos.get(nombre);

            throw errorSemantico(
                    declaracion.nombre,
                    "identificador no declarado previamente",
                    "La variable '"
                    + nombre
                    + "' ya fue declarada en la línea "
                    + anterior.linea
            );
        }

        String tipo =
                declaracion.tipo.getLexema();

        Object valor = tipo.equals("int")
                ? Integer.valueOf(0)
                : "";

        boolean inicializado = false;

        if (declaracion.inicializador != null) {
            ResultadoTipo resultado =
                    analizarExpr(
                            declaracion.inicializador
                    );

            validarAsignacion(
                    tipo,
                    resultado.tipo,
                    declaracion.nombre
            );

            valor = resultado.constante;
            inicializado = true;
        }

        Simbolo simbolo = new Simbolo(
                nombre,
                tipo,
                valor,
                declaracion.nombre.getLinea(),
                declaracion.nombre.getColumna(),
                ambito,
                inicializado
        );

        tablaSimbolos.put(
                nombre,
                simbolo
        );
    }

    private ResultadoTipo analizarExpr(
            Expr expresion
    ) {
        if (expresion instanceof LiteralExpr) {
            LiteralExpr literal =
                    (LiteralExpr) expresion;

            expresion.tipoInferido =
                    literal.tipo;

            expresion.constante =
                    literal.valor;

            return new ResultadoTipo(
                    literal.tipo,
                    literal.valor
            );
        }

        if (expresion instanceof VariableExpr) {
            VariableExpr variable =
                    (VariableExpr) expresion;

            Simbolo simbolo =
                    buscarSimbolo(
                            variable.token
                    );

            if (!simbolo.inicializado) {
                advertencias.add(
                        "La variable '"
                        + simbolo.nombre
                        + "' se utiliza sin una asignación "
                        + "explícita en la línea "
                        + variable.token.getLinea()
                        + "; se usará su valor predeterminado"
                );
            }

            expresion.tipoInferido =
                    simbolo.tipo;

            expresion.constante =
                    simbolo.valor;

            return new ResultadoTipo(
                    simbolo.tipo,
                    simbolo.valor
            );
        }

        if (expresion instanceof GroupExpr) {
            ResultadoTipo resultado =
                    analizarExpr(
                            ((GroupExpr) expresion).expresion
                    );

            expresion.tipoInferido =
                    resultado.tipo;

            expresion.constante =
                    resultado.constante;

            return resultado;
        }

        if (expresion instanceof UnaryExpr) {
            UnaryExpr unario =
                    (UnaryExpr) expresion;

            ResultadoTipo derecha =
                    analizarExpr(
                            unario.derecha
                    );

            if (!derecha.tipo.equals("int")) {
                throw errorSemantico(
                        unario.operador,
                        "operando int",
                        "El operador unario '-' "
                        + "solo puede aplicarse a valores int"
                );
            }

            Object constante =
                    derecha.constante instanceof Integer
                    ? Integer.valueOf(
                            -((Integer) derecha.constante)
                                    .intValue()
                    )
                    : null;

            expresion.tipoInferido = "int";
            expresion.constante = constante;

            return new ResultadoTipo(
                    "int",
                    constante
            );
        }

        BinaryExpr binaria =
                (BinaryExpr) expresion;

        ResultadoTipo izquierda =
                analizarExpr(
                        binaria.izquierda
                );

        ResultadoTipo derecha =
                analizarExpr(
                        binaria.derecha
                );

        String operador =
                binaria.operador.getLexema();

        ResultadoTipo resultado;

        if (esOperadorRelacional(operador)) {
            resultado = analizarRelacion(
                    binaria.operador,
                    operador,
                    izquierda,
                    derecha
            );
        } else {
            resultado = analizarOperacion(
                    binaria.operador,
                    operador,
                    izquierda,
                    derecha
            );
        }

        expresion.tipoInferido =
                resultado.tipo;

        expresion.constante =
                resultado.constante;

        return resultado;
    }

    private ResultadoTipo analizarOperacion(
            AnalizadorLexico.Token token,
            String operador,
            ResultadoTipo izquierda,
            ResultadoTipo derecha
    ) {
        if (operador.equals("+")
                && (izquierda.tipo.equals("string")
                || derecha.tipo.equals("string"))) {
            Object constante = null;

            if (izquierda.constante != null
                    && derecha.constante != null) {
                constante =
                        String.valueOf(
                                izquierda.constante
                        )
                        + String.valueOf(
                                derecha.constante
                        );
            }

            return new ResultadoTipo(
                    "string",
                    constante
            );
        }

        if (!izquierda.tipo.equals("int")
                || !derecha.tipo.equals("int")) {
            throw errorSemantico(
                    token,
                    "operandos int",
                    "El operador '"
                    + operador
                    + "' requiere operandos int"
            );
        }

        if (operador.equals("/")
                && derecha.constante instanceof Integer
                && ((Integer) derecha.constante)
                        .intValue() == 0) {
            throw errorSemantico(
                    token,
                    "divisor diferente de cero",
                    "División entre cero"
            );
        }

        Object constante = null;

        if (izquierda.constante instanceof Integer
                && derecha.constante instanceof Integer) {
            int a =
                    ((Integer) izquierda.constante)
                            .intValue();

            int b =
                    ((Integer) derecha.constante)
                            .intValue();

            if (operador.equals("+")) {
                constante = Integer.valueOf(a + b);
            } else if (operador.equals("-")) {
                constante = Integer.valueOf(a - b);
            } else if (operador.equals("*")) {
                constante = Integer.valueOf(a * b);
            } else if (operador.equals("/")) {
                constante = Integer.valueOf(a / b);
            }
        }

        return new ResultadoTipo(
                "int",
                constante
        );
    }

    private ResultadoTipo analizarRelacion(
            AnalizadorLexico.Token token,
            String operador,
            ResultadoTipo izquierda,
            ResultadoTipo derecha
    ) {
        if (operador.equals("==")
                || operador.equals("!=")) {
            if (!izquierda.tipo.equals(
                    derecha.tipo
            )) {
                throw errorSemantico(
                        token,
                        "operandos del mismo tipo",
                        "No se pueden comparar valores "
                        + izquierda.tipo
                        + " y "
                        + derecha.tipo
                );
            }
        } else if (!izquierda.tipo.equals("int")
                || !derecha.tipo.equals("int")) {
            throw errorSemantico(
                    token,
                    "operandos int",
                    "El operador relacional '"
                    + operador
                    + "' requiere operandos int"
            );
        }

        Object constante = null;

        if (izquierda.constante != null
                && derecha.constante != null) {
            boolean valor;

            if (operador.equals("==")) {
                valor =
                        izquierda.constante.equals(
                                derecha.constante
                        );
            } else if (operador.equals("!=")) {
                valor =
                        !izquierda.constante.equals(
                                derecha.constante
                        );
            } else {
                int a =
                        ((Integer) izquierda.constante)
                                .intValue();

                int b =
                        ((Integer) derecha.constante)
                                .intValue();

                if (operador.equals(">")) {
                    valor = a > b;
                } else if (operador.equals("<")) {
                    valor = a < b;
                } else if (operador.equals(">=")) {
                    valor = a >= b;
                } else {
                    valor = a <= b;
                }
            }

            constante =
                    Boolean.valueOf(valor);
        }

        return new ResultadoTipo(
                "boolean",
                constante
        );
    }

    private void validarAsignacion(
            String tipoDestino,
            String tipoValor,
            AnalizadorLexico.Token token
    ) {
        if (!tipoDestino.equals(tipoValor)) {
            throw errorSemantico(
                    token,
                    "valor de tipo " + tipoDestino,
                    "No se puede asignar un valor "
                    + tipoValor
                    + " a una variable "
                    + tipoDestino
            );
        }
    }

    private Simbolo buscarSimbolo(
            AnalizadorLexico.Token token
    ) {
        Simbolo simbolo =
                tablaSimbolos.get(
                        token.getLexema()
                );

        if (simbolo == null) {
            throw errorSemantico(
                    token,
                    "variable declarada",
                    "La variable '"
                    + token.getLexema()
                    + "' no ha sido declarada"
            );
        }

        return simbolo;
    }

    private ErrorCompilacion errorSemantico(
            AnalizadorLexico.Token token,
            String esperado,
            String mensaje
    ) {
        int posicion =
                tokens.indexOf(token);

        if (posicion < 0) {
            posicion = actual;
        }

        return new ErrorCompilacion(
                mensaje,
                token,
                posicion,
                esperado
        );
    }

    private void generarCodigoIntermedio(
            Programa programaAnalizado
    ) {
        codigoIntermedio.clear();

        temporal = 0;
        etiqueta = 0;

        codigoIntermedio.add(
                "CLASS "
                + programaAnalizado.clase.nombre
                        .getLexema()
        );

        for (VarDecl declaracion
                : programaAnalizado.clase.variablesClase) {
            generarSentenciaIntermedia(
                    declaracion
            );
        }

        codigoIntermedio.add("METHOD ICO");

        generarBloqueIntermedio(
                programaAnalizado.clase.metodo.bloque
        );

        codigoIntermedio.add("END METHOD");
        codigoIntermedio.add("END CLASS");
    }

    private void generarBloqueIntermedio(
            Bloque bloque
    ) {
        for (Sentencia sentencia
                : bloque.sentencias) {
            generarSentenciaIntermedia(
                    sentencia
            );
        }
    }

    private void generarSentenciaIntermedia(
            Sentencia sentencia
    ) {
        if (sentencia instanceof VarDecl) {
            VarDecl declaracion =
                    (VarDecl) sentencia;

            String valor =
                    declaracion.tipo.getLexema()
                            .equals("int")
                    ? "0"
                    : "\"\"";

            if (declaracion.inicializador != null) {
                valor = generarExprIntermedia(
                        declaracion.inicializador
                );
            }

            codigoIntermedio.add(
                    declaracion.nombre.getLexema()
                    + " = "
                    + valor
            );

            return;
        }

        if (sentencia instanceof AssignStmt) {
            AssignStmt asignacion =
                    (AssignStmt) sentencia;

            codigoIntermedio.add(
                    asignacion.nombre.getLexema()
                    + " = "
                    + generarExprIntermedia(
                            asignacion.valor
                    )
            );

            return;
        }

        if (sentencia instanceof PrintStmt) {
            codigoIntermedio.add(
                    "PRINT "
                    + generarExprIntermedia(
                            ((PrintStmt) sentencia).valor
                    )
            );

            return;
        }

        if (sentencia instanceof IfStmt) {
            IfStmt condicional =
                    (IfStmt) sentencia;

            String etiquetaSino =
                    nuevaEtiquetaIntermedia();

            String etiquetaFin =
                    nuevaEtiquetaIntermedia();

            String condicion =
                    generarExprIntermedia(
                            condicional.condicion
                    );

            codigoIntermedio.add(
                    "IF_FALSE "
                    + condicion
                    + " GOTO "
                    + etiquetaSino
            );

            generarBloqueIntermedio(
                    condicional.entonces
            );

            if (condicional.sino != null) {
                codigoIntermedio.add(
                        "GOTO "
                        + etiquetaFin
                );

                codigoIntermedio.add(
                        etiquetaSino + ":"
                );

                generarBloqueIntermedio(
                        condicional.sino
                );

                codigoIntermedio.add(
                        etiquetaFin + ":"
                );
            } else {
                codigoIntermedio.add(
                        etiquetaSino + ":"
                );
            }

            return;
        }

        if (sentencia instanceof Bloque) {
            generarBloqueIntermedio(
                    (Bloque) sentencia
            );

            return;
        }

        if (sentencia instanceof ExprStmt) {
            generarExprIntermedia(
                    ((ExprStmt) sentencia).expresion
            );
        }
    }

    private String generarExprIntermedia(
            Expr expresion
    ) {
        if (expresion.constante != null) {
            if (expresion.tipoInferido
                    .equals("string")) {
                return "\""
                        + escaparIntermedio(
                                String.valueOf(
                                        expresion.constante
                                )
                        )
                        + "\"";
            }

            if (expresion.tipoInferido
                    .equals("boolean")) {
                return ((Boolean) expresion.constante)
                        .booleanValue()
                        ? "1"
                        : "0";
            }

            return String.valueOf(
                    expresion.constante
            );
        }

        if (expresion instanceof VariableExpr) {
            return ((VariableExpr) expresion)
                    .token
                    .getLexema();
        }

        if (expresion instanceof GroupExpr) {
            return generarExprIntermedia(
                    ((GroupExpr) expresion).expresion
            );
        }

        if (expresion instanceof UnaryExpr) {
            String derecha =
                    generarExprIntermedia(
                            ((UnaryExpr) expresion).derecha
                    );

            String resultado =
                    nuevoTemporal();

            codigoIntermedio.add(
                    resultado
                    + " = -"
                    + derecha
            );

            return resultado;
        }

        BinaryExpr binaria =
                (BinaryExpr) expresion;

        String izquierda =
                generarExprIntermedia(
                        binaria.izquierda
                );

        String derecha =
                generarExprIntermedia(
                        binaria.derecha
                );

        String resultado =
                nuevoTemporal();

        codigoIntermedio.add(
                resultado
                + " = "
                + izquierda
                + " "
                + binaria.operador.getLexema()
                + " "
                + derecha
        );

        return resultado;
    }

    private String nuevoTemporal() {
        temporal++;
        return "t" + temporal;
    }

    private String nuevaEtiquetaIntermedia() {
        etiqueta++;
        return "L" + etiqueta;
    }

    private void generarCodigoObjeto(
            Programa programaAnalizado
    ) {
        codigoObjeto.clear();
        etiquetasCadenas.clear();
        cadena = 0;

        recolectarCadenas(
                programaAnalizado
        );

        codigoObjeto.add(".model small");
        codigoObjeto.add(".stack 100h");
        codigoObjeto.add(".data");
        codigoObjeto.add(
                "    _salto db 13,10,'$'"
        );
        codigoObjeto.add(
                "    _tmp_string db 256 dup('$')"
        );
        codigoObjeto.add(
                "    _tmp_num db 16 dup('$')"
        );

        for (Simbolo simbolo
                : tablaSimbolos.values()) {
            if (simbolo.tipo.equals("int")) {
                codigoObjeto.add(
                        "    "
                        + simbolo.nombre
                        + " dw 0"
                );
            } else {
                codigoObjeto.add(
                        "    "
                        + simbolo.nombre
                        + " db 256 dup('$')"
                );
            }
        }

        for (Map.Entry<LiteralExpr, String> entrada
                : etiquetasCadenas.entrySet()) {
            LiteralExpr literal =
                    entrada.getKey();

            codigoObjeto.add(
                    "    "
                    + entrada.getValue()
                    + " "
                    + bytesCadena(
                            String.valueOf(
                                    literal.valor
                            )
                    )
            );
        }

        codigoObjeto.add(".code");
        codigoObjeto.add("main proc");
        codigoObjeto.add("    mov ax, @data");
        codigoObjeto.add("    mov ds, ax");

        for (VarDecl declaracion
                : programaAnalizado.clase.variablesClase) {
            generarSentenciaAsm(
                    declaracion
            );
        }

        generarBloqueAsm(
                programaAnalizado.clase.metodo.bloque
        );

        codigoObjeto.add("    mov ax, 4C00h");
        codigoObjeto.add("    int 21h");
        codigoObjeto.add("main endp");

        agregarRutinasAsm();

        codigoObjeto.add("end main");
    }

    private void recolectarCadenas(
            Programa programaAnalizado
    ) {
        for (VarDecl declaracion
                : programaAnalizado.clase.variablesClase) {
            recolectarCadenasSentencia(
                    declaracion
            );
        }

        recolectarCadenasBloque(
                programaAnalizado.clase.metodo.bloque
        );
    }

    private void recolectarCadenasBloque(
            Bloque bloque
    ) {
        for (Sentencia sentencia
                : bloque.sentencias) {
            recolectarCadenasSentencia(
                    sentencia
            );
        }
    }

    private void recolectarCadenasSentencia(
            Sentencia sentencia
    ) {
        if (sentencia instanceof VarDecl) {
            VarDecl declaracion =
                    (VarDecl) sentencia;

            if (declaracion.inicializador != null) {
                recolectarCadenasExpr(
                        declaracion.inicializador
                );
            }
        } else if (sentencia instanceof AssignStmt) {
            recolectarCadenasExpr(
                    ((AssignStmt) sentencia).valor
            );
        } else if (sentencia instanceof PrintStmt) {
            recolectarCadenasExpr(
                    ((PrintStmt) sentencia).valor
            );
        } else if (sentencia instanceof IfStmt) {
            IfStmt condicional =
                    (IfStmt) sentencia;

            recolectarCadenasExpr(
                    condicional.condicion
            );

            recolectarCadenasBloque(
                    condicional.entonces
            );

            if (condicional.sino != null) {
                recolectarCadenasBloque(
                        condicional.sino
                );
            }
        } else if (sentencia instanceof Bloque) {
            recolectarCadenasBloque(
                    (Bloque) sentencia
            );
        } else if (sentencia instanceof ExprStmt) {
            recolectarCadenasExpr(
                    ((ExprStmt) sentencia).expresion
            );
        }
    }

    private void recolectarCadenasExpr(
            Expr expresion
    ) {
        if (expresion instanceof LiteralExpr) {
            LiteralExpr literal =
                    (LiteralExpr) expresion;

            if (literal.tipo.equals("string")
                    && !etiquetasCadenas.containsKey(
                            literal
                    )) {
                cadena++;

                etiquetasCadenas.put(
                        literal,
                        "_cadena" + cadena
                );
            }
        } else if (expresion instanceof BinaryExpr) {
            BinaryExpr binaria =
                    (BinaryExpr) expresion;

            recolectarCadenasExpr(
                    binaria.izquierda
            );

            recolectarCadenasExpr(
                    binaria.derecha
            );
        } else if (expresion instanceof UnaryExpr) {
            recolectarCadenasExpr(
                    ((UnaryExpr) expresion).derecha
            );
        } else if (expresion instanceof GroupExpr) {
            recolectarCadenasExpr(
                    ((GroupExpr) expresion).expresion
            );
        }
    }

    private void generarBloqueAsm(
            Bloque bloque
    ) {
        for (Sentencia sentencia
                : bloque.sentencias) {
            generarSentenciaAsm(
                    sentencia
            );
        }
    }

    private void generarSentenciaAsm(
            Sentencia sentencia
    ) {
        if (sentencia instanceof VarDecl) {
            VarDecl declaracion =
                    (VarDecl) sentencia;

            if (declaracion.inicializador == null) {
                return;
            }

            if (declaracion.tipo
                    .getLexema()
                    .equals("int")) {
                generarEnteroAX(
                        declaracion.inicializador
                );

                codigoObjeto.add(
                        "    mov ["
                        + declaracion.nombre.getLexema()
                        + "], ax"
                );
            } else {
                generarCadenaTemporal(
                        declaracion.inicializador
                );

                codigoObjeto.add(
                        "    lea si, _tmp_string"
                );

                codigoObjeto.add(
                        "    lea di, "
                        + declaracion.nombre.getLexema()
                );

                codigoObjeto.add(
                        "    call copiar_cadena"
                );
            }

            return;
        }

        if (sentencia instanceof AssignStmt) {
            AssignStmt asignacion =
                    (AssignStmt) sentencia;

            Simbolo simbolo =
                    tablaSimbolos.get(
                            asignacion.nombre.getLexema()
                    );

            if (simbolo.tipo.equals("int")) {
                generarEnteroAX(
                        asignacion.valor
                );

                codigoObjeto.add(
                        "    mov ["
                        + simbolo.nombre
                        + "], ax"
                );
            } else {
                generarCadenaTemporal(
                        asignacion.valor
                );

                codigoObjeto.add(
                        "    lea si, _tmp_string"
                );

                codigoObjeto.add(
                        "    lea di, "
                        + simbolo.nombre
                );

                codigoObjeto.add(
                        "    call copiar_cadena"
                );
            }

            return;
        }

        if (sentencia instanceof PrintStmt) {
            Expr valor =
                    ((PrintStmt) sentencia).valor;

            if (valor.tipoInferido.equals("int")
                    || valor.tipoInferido
                            .equals("boolean")) {
                generarEnteroAX(valor);

                codigoObjeto.add(
                        "    call imprimir_numero"
                );
            } else {
                generarCadenaTemporal(valor);

                codigoObjeto.add(
                        "    lea dx, _tmp_string"
                );

                codigoObjeto.add(
                        "    call imprimir_cadena"
                );
            }

            codigoObjeto.add(
                    "    lea dx, _salto"
            );

            codigoObjeto.add(
                    "    call imprimir_cadena"
            );

            return;
        }

        if (sentencia instanceof IfStmt) {
            IfStmt condicional =
                    (IfStmt) sentencia;

            String sino =
                    nuevaEtiquetaAsm();

            String fin =
                    nuevaEtiquetaAsm();

            generarEnteroAX(
                    condicional.condicion
            );

            codigoObjeto.add(
                    "    cmp ax, 0"
            );

            codigoObjeto.add(
                    "    je " + sino
            );

            generarBloqueAsm(
                    condicional.entonces
            );

            if (condicional.sino != null) {
                codigoObjeto.add(
                        "    jmp " + fin
                );

                codigoObjeto.add(
                        sino + ":"
                );

                generarBloqueAsm(
                        condicional.sino
                );

                codigoObjeto.add(
                        fin + ":"
                );
            } else {
                codigoObjeto.add(
                        sino + ":"
                );
            }

            return;
        }

        if (sentencia instanceof Bloque) {
            generarBloqueAsm(
                    (Bloque) sentencia
            );

            return;
        }

        if (sentencia instanceof ExprStmt) {
            Expr expresion =
                    ((ExprStmt) sentencia).expresion;

            if (expresion.tipoInferido
                    .equals("string")) {
                generarCadenaTemporal(
                        expresion
                );
            } else {
                generarEnteroAX(
                        expresion
                );
            }
        }
    }

    private void generarEnteroAX(
            Expr expresion
    ) {
        if (expresion instanceof LiteralExpr) {
            LiteralExpr literal =
                    (LiteralExpr) expresion;

            if (literal.tipo.equals("int")) {
                codigoObjeto.add(
                        "    mov ax, "
                        + literal.valor
                );
            } else if (literal.tipo
                    .equals("boolean")) {
                codigoObjeto.add(
                        "    mov ax, "
                        + (((Boolean) literal.valor)
                                .booleanValue()
                        ? "1"
                        : "0")
                );
            }

            return;
        }

        if (expresion instanceof VariableExpr) {
            codigoObjeto.add(
                    "    mov ax, ["
                    + ((VariableExpr) expresion)
                            .token
                            .getLexema()
                    + "]"
            );

            return;
        }

        if (expresion instanceof GroupExpr) {
            generarEnteroAX(
                    ((GroupExpr) expresion).expresion
            );

            return;
        }

        if (expresion instanceof UnaryExpr) {
            generarEnteroAX(
                    ((UnaryExpr) expresion).derecha
            );

            codigoObjeto.add(
                    "    neg ax"
            );

            return;
        }

        BinaryExpr binaria =
                (BinaryExpr) expresion;

        generarEnteroAX(
                binaria.izquierda
        );

        codigoObjeto.add(
                "    push ax"
        );

        generarEnteroAX(
                binaria.derecha
        );

        codigoObjeto.add(
                "    mov bx, ax"
        );

        codigoObjeto.add(
                "    pop ax"
        );

        String operador =
                binaria.operador.getLexema();

        if (operador.equals("+")) {
            codigoObjeto.add(
                    "    add ax, bx"
            );
        } else if (operador.equals("-")) {
            codigoObjeto.add(
                    "    sub ax, bx"
            );
        } else if (operador.equals("*")) {
            codigoObjeto.add(
                    "    imul bx"
            );
        } else if (operador.equals("/")) {
            codigoObjeto.add(
                    "    cwd"
            );

            codigoObjeto.add(
                    "    idiv bx"
            );
        } else {
            generarRelacionAsm(
                    operador
            );
        }
    }

    private void generarRelacionAsm(
            String operador
    ) {
        String verdadero =
                nuevaEtiquetaAsm();

        String fin =
                nuevaEtiquetaAsm();

        codigoObjeto.add(
                "    cmp ax, bx"
        );

        if (operador.equals(">")) {
            codigoObjeto.add(
                    "    jg " + verdadero
            );
        } else if (operador.equals("<")) {
            codigoObjeto.add(
                    "    jl " + verdadero
            );
        } else if (operador.equals(">=")) {
            codigoObjeto.add(
                    "    jge " + verdadero
            );
        } else if (operador.equals("<=")) {
            codigoObjeto.add(
                    "    jle " + verdadero
            );
        } else if (operador.equals("==")) {
            codigoObjeto.add(
                    "    je " + verdadero
            );
        } else {
            codigoObjeto.add(
                    "    jne " + verdadero
            );
        }

        codigoObjeto.add(
                "    mov ax, 0"
        );

        codigoObjeto.add(
                "    jmp " + fin
        );

        codigoObjeto.add(
                verdadero + ":"
        );

        codigoObjeto.add(
                "    mov ax, 1"
        );

        codigoObjeto.add(
                fin + ":"
        );
    }

    private void generarCadenaTemporal(
            Expr expresion
    ) {
        codigoObjeto.add(
                "    lea di, _tmp_string"
        );

        codigoObjeto.add(
                "    call limpiar_cadena"
        );

        agregarParteCadena(
                expresion
        );
    }

    private void agregarParteCadena(
            Expr expresion
    ) {
        if (expresion instanceof GroupExpr) {
            agregarParteCadena(
                    ((GroupExpr) expresion).expresion
            );

            return;
        }

        if (expresion instanceof BinaryExpr
                && ((BinaryExpr) expresion)
                        .operador
                        .getLexema()
                        .equals("+")
                && expresion.tipoInferido
                        .equals("string")) {
            BinaryExpr binaria =
                    (BinaryExpr) expresion;

            agregarParteCadena(
                    binaria.izquierda
            );

            agregarParteCadena(
                    binaria.derecha
            );

            return;
        }

        if (expresion.tipoInferido
                .equals("string")) {
            if (expresion instanceof LiteralExpr) {
                String etiquetaLiteral =
                        etiquetasCadenas.get(
                                (LiteralExpr) expresion
                        );

                codigoObjeto.add(
                        "    lea si, "
                        + etiquetaLiteral
                );
            } else if (expresion
                    instanceof VariableExpr) {
                codigoObjeto.add(
                        "    lea si, "
                        + ((VariableExpr) expresion)
                                .token
                                .getLexema()
                );
            } else {
                String constante =
                        expresion.constante == null
                        ? ""
                        : String.valueOf(
                                expresion.constante
                        );

                String etiquetaLiteral =
                        registrarCadenaGenerada(
                                constante
                        );

                codigoObjeto.add(
                        "    lea si, "
                        + etiquetaLiteral
                );
            }

            codigoObjeto.add(
                    "    lea di, _tmp_string"
            );

            codigoObjeto.add(
                    "    call concatenar_cadena"
            );
        } else {
            generarEnteroAX(
                    expresion
            );

            codigoObjeto.add(
                    "    lea di, _tmp_num"
            );

            codigoObjeto.add(
                    "    call numero_a_cadena"
            );

            codigoObjeto.add(
                    "    lea si, _tmp_num"
            );

            codigoObjeto.add(
                    "    lea di, _tmp_string"
            );

            codigoObjeto.add(
                    "    call concatenar_cadena"
            );
        }
    }

    private String registrarCadenaGenerada(
            String valor
    ) {
        cadena++;

        String nombre =
                "_cadena" + cadena;

        int indiceData =
                codigoObjeto.indexOf(".code");

        String declaracion =
                "    "
                + nombre
                + " "
                + bytesCadena(valor);

        if (indiceData >= 0) {
            codigoObjeto.add(
                    indiceData,
                    declaracion
            );
        } else {
            codigoObjeto.add(
                    declaracion
            );
        }

        return nombre;
    }

    private String nuevaEtiquetaAsm() {
        etiqueta++;
        return "_L" + etiqueta;
    }

    private String bytesCadena(
            String valor
    ) {
        byte[] bytes =
                valor.getBytes(
                        StandardCharsets.UTF_8
                );

        StringBuilder resultado =
                new StringBuilder("db ");

        for (int i = 0; i < bytes.length; i++) {
            if (i > 0) {
                resultado.append(',');
            }

            resultado.append(
                    bytes[i] & 0xFF
            );
        }

        if (bytes.length > 0) {
            resultado.append(',');
        }

        resultado.append("'$'");

        return resultado.toString();
    }

    private void agregarRutinasAsm() {
        codigoObjeto.add("imprimir_cadena proc");
        codigoObjeto.add("    push ax");
        codigoObjeto.add("    mov ah, 09h");
        codigoObjeto.add("    int 21h");
        codigoObjeto.add("    pop ax");
        codigoObjeto.add("    ret");
        codigoObjeto.add("imprimir_cadena endp");

        codigoObjeto.add("limpiar_cadena proc");
        codigoObjeto.add("    mov byte ptr [di], '$'");
        codigoObjeto.add("    ret");
        codigoObjeto.add("limpiar_cadena endp");

        codigoObjeto.add("copiar_cadena proc");
        codigoObjeto.add("    push ax");
        codigoObjeto.add("_copiar_loop:");
        codigoObjeto.add("    lodsb");
        codigoObjeto.add("    stosb");
        codigoObjeto.add("    cmp al, '$'");
        codigoObjeto.add("    jne _copiar_loop");
        codigoObjeto.add("    pop ax");
        codigoObjeto.add("    ret");
        codigoObjeto.add("copiar_cadena endp");

        codigoObjeto.add("concatenar_cadena proc");
        codigoObjeto.add("    push ax");
        codigoObjeto.add("    push di");
        codigoObjeto.add("_buscar_fin:");
        codigoObjeto.add("    cmp byte ptr [di], '$'");
        codigoObjeto.add("    je _concatenar_copiar");
        codigoObjeto.add("    inc di");
        codigoObjeto.add("    jmp _buscar_fin");
        codigoObjeto.add("_concatenar_copiar:");
        codigoObjeto.add("    lodsb");
        codigoObjeto.add("    stosb");
        codigoObjeto.add("    cmp al, '$'");
        codigoObjeto.add("    jne _concatenar_copiar");
        codigoObjeto.add("    pop di");
        codigoObjeto.add("    pop ax");
        codigoObjeto.add("    ret");
        codigoObjeto.add("concatenar_cadena endp");

        codigoObjeto.add("numero_a_cadena proc");
        codigoObjeto.add("    push ax");
        codigoObjeto.add("    push bx");
        codigoObjeto.add("    push cx");
        codigoObjeto.add("    push dx");
        codigoObjeto.add("    cmp ax, 0");
        codigoObjeto.add("    jge _numero_positivo");
        codigoObjeto.add("    mov byte ptr [di], '-'");
        codigoObjeto.add("    inc di");
        codigoObjeto.add("    neg ax");
        codigoObjeto.add("_numero_positivo:");
        codigoObjeto.add("    xor cx, cx");
        codigoObjeto.add("    mov bx, 10");
        codigoObjeto.add("    cmp ax, 0");
        codigoObjeto.add("    jne _numero_dividir");
        codigoObjeto.add("    mov byte ptr [di], '0'");
        codigoObjeto.add("    inc di");
        codigoObjeto.add("    jmp _numero_fin");
        codigoObjeto.add("_numero_dividir:");
        codigoObjeto.add("    xor dx, dx");
        codigoObjeto.add("    div bx");
        codigoObjeto.add("    push dx");
        codigoObjeto.add("    inc cx");
        codigoObjeto.add("    cmp ax, 0");
        codigoObjeto.add("    jne _numero_dividir");
        codigoObjeto.add("_numero_escribir:");
        codigoObjeto.add("    pop dx");
        codigoObjeto.add("    add dl, '0'");
        codigoObjeto.add("    mov [di], dl");
        codigoObjeto.add("    inc di");
        codigoObjeto.add("    loop _numero_escribir");
        codigoObjeto.add("_numero_fin:");
        codigoObjeto.add("    mov byte ptr [di], '$'");
        codigoObjeto.add("    pop dx");
        codigoObjeto.add("    pop cx");
        codigoObjeto.add("    pop bx");
        codigoObjeto.add("    pop ax");
        codigoObjeto.add("    ret");
        codigoObjeto.add("numero_a_cadena endp");

        codigoObjeto.add("imprimir_numero proc");
        codigoObjeto.add("    push dx");
        codigoObjeto.add("    lea di, _tmp_num");
        codigoObjeto.add("    call numero_a_cadena");
        codigoObjeto.add("    lea dx, _tmp_num");
        codigoObjeto.add("    call imprimir_cadena");
        codigoObjeto.add("    pop dx");
        codigoObjeto.add("    ret");
        codigoObjeto.add("imprimir_numero endp");
    }

    private void guardarCodigoObjeto()
            throws IOException {
        Path ruta =
                Paths.get("COD_OBJ.asm");

        Files.write(
                ruta,
                codigoObjeto,
                StandardCharsets.UTF_8
        );
    }

    private void mostrarResultadoFinal() {
        agregarSeparador();

        if (!advertencias.isEmpty()) {
            textoSintactico.append(
                    "ADVERTENCIAS\n"
            );

            agregarSeparador();

            for (String advertencia
                    : advertencias) {
                textoSintactico.append(
                        "- "
                        + advertencia
                        + "\n"
                );
            }

            agregarSeparador();
        }

        textoSintactico.append(
                "RESULTADO FINAL\n"
        );

        agregarSeparador();

        textoSintactico.append(
                "analisis lexico --> correcto\n"
        );

        textoSintactico.append(
                "analisis sintactico --> correcto\n"
        );

        textoSintactico.append(
                "analisis semantico --> correcto\n"
        );

        textoSintactico.append(
                "cadena --> aceptada\n"
        );

        textoSintactico.append(
                "resultado --> el programa cumple "
                + "las reglas del lenguaje\n"
        );

        agregarSeparador();

        textoSintactico.append(
                "COMPILACION FINALIZADA CORRECTAMENTE\n"
        );
    }

    private void mostrarEncabezadoPrincipal() {
        textoSintactico.append(
                "ANALISIS DEL CODIGO\n"
        );

        agregarSeparador();

        textoSintactico.append(
                "El analizador recorre todo el codigo "
                + "de izquierda a derecha.\n"
        );

        textoSintactico.append(
                ""
        );

        textoSintactico.append(
                " "
                + ""
        );

        agregarSeparador();
    }

    private void mostrarResultadoSintacticoCorrecto() {
        agregarSeparador();

        textoSintactico.append(
                "RESULTADO SINTACTICO\n"
        );

        agregarSeparador();

        textoSintactico.append(
                "desplazamientos realizados --> "
                + pasoDesplazamiento
                + "\n"
        );

        textoSintactico.append(
                "reducciones realizadas --> "
                + pasoReduccion
                + "\n"
        );

        textoSintactico.append(
                "cadena --> aceptada\n"
        );

        textoSintactico.append(
                "La estructura del código es correcta.\n"
        );
    }

    private void agregarSeparador() {
        textoSintactico.append(
                "--------------------------------------------------\n"
        );
    }

    private void agregarSeparadorCorto() {
        textoSintactico.append(
                "------------------------------\n"
        );
    }

    private String decodificarCadena(
            String lexema
    ) {
        if (lexema.length() < 2) {
            return "";
        }

        String contenido =
                lexema.substring(
                        1,
                        lexema.length() - 1
                );

        StringBuilder resultado =
                new StringBuilder();

        boolean escape = false;

        for (int i = 0;
                i < contenido.length();
                i++) {
            char caracter =
                    contenido.charAt(i);

            if (escape) {
                if (caracter == 'n') {
                    resultado.append('\n');
                } else if (caracter == 't') {
                    resultado.append('\t');
                } else if (caracter == 'r') {
                    resultado.append('\r');
                } else if (caracter == '"') {
                    resultado.append('"');
                } else if (caracter == '\\') {
                    resultado.append('\\');
                } else {
                    resultado.append(caracter);
                }

                escape = false;
            } else if (caracter == '\\') {
                escape = true;
            } else {
                resultado.append(caracter);
            }
        }

        if (escape) {
            resultado.append('\\');
        }

        return resultado.toString();
    }

    private String escaparIntermedio(
            String valor
    ) {
        return valor
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    public static final class Simbolo {

        private final String nombre;
        private final String tipo;
        private Object valor;
        private final int linea;
        private final int columna;
        private final String ambito;
        private boolean inicializado;

        private Simbolo(
                String nombre,
                String tipo,
                Object valor,
                int linea,
                int columna,
                String ambito,
                boolean inicializado
        ) {
            this.nombre = nombre;
            this.tipo = tipo;
            this.valor = valor;
            this.linea = linea;
            this.columna = columna;
            this.ambito = ambito;
            this.inicializado = inicializado;
        }

        public String getNombre() {
            return nombre;
        }

        public String getTipo() {
            return tipo;
        }

        public Object getValor() {
            return valor;
        }

        public int getLinea() {
            return linea;
        }

        public int getColumna() {
            return columna;
        }

        public String getAmbito() {
            return ambito;
        }

        public boolean isInicializado() {
            return inicializado;
        }
    }

    private static final class ErrorCompilacion
            extends RuntimeException {

        private final AnalizadorLexico.Token token;
        private final int posicion;
        private final String esperado;

        private ErrorCompilacion(
                String mensaje,
                AnalizadorLexico.Token token,
                int posicion,
                String esperado
        ) {
            super(mensaje);

            this.token = token;
            this.posicion = posicion;
            this.esperado = esperado;
        }
    }

    private static final class ResultadoTipo {

        private final String tipo;
        private final Object constante;

        private ResultadoTipo(
                String tipo,
                Object constante
        ) {
            this.tipo = tipo;
            this.constante = constante;
        }
    }

    private static final class Programa {

        private final DeclaracionClase clase;

        private Programa(
                DeclaracionClase clase
        ) {
            this.clase = clase;
        }
    }

    private static final class DeclaracionClase {

        private final boolean publica;
        private final AnalizadorLexico.Token nombre;
        private final List<VarDecl> variablesClase;
        private final MetodoPrincipal metodo;

        private DeclaracionClase(
                boolean publica,
                AnalizadorLexico.Token nombre,
                List<VarDecl> variablesClase,
                MetodoPrincipal metodo
        ) {
            this.publica = publica;
            this.nombre = nombre;
            this.variablesClase = variablesClase;
            this.metodo = metodo;
        }
    }

    private static final class MetodoPrincipal {

        private final boolean publico;
        private final AnalizadorLexico.Token nombre;
        private final Bloque bloque;

        private MetodoPrincipal(
                boolean publico,
                AnalizadorLexico.Token nombre,
                Bloque bloque
        ) {
            this.publico = publico;
            this.nombre = nombre;
            this.bloque = bloque;
        }
    }

    private abstract static class Sentencia {

        private final AnalizadorLexico.Token token;

        private Sentencia(
                AnalizadorLexico.Token token
        ) {
            this.token = token;
        }
    }

    private static final class Bloque
            extends Sentencia {

        private final List<Sentencia> sentencias;

        private Bloque(
                AnalizadorLexico.Token token,
                List<Sentencia> sentencias
        ) {
            super(token);

            this.sentencias = sentencias;
        }
    }

    private static final class VarDecl
            extends Sentencia {

        private final AnalizadorLexico.Token tipo;
        private final AnalizadorLexico.Token nombre;
        private final Expr inicializador;

        private VarDecl(
                AnalizadorLexico.Token tipo,
                AnalizadorLexico.Token nombre,
                Expr inicializador
        ) {
            super(tipo);

            this.tipo = tipo;
            this.nombre = nombre;
            this.inicializador = inicializador;
        }
    }

    private static final class AssignStmt
            extends Sentencia {

        private final AnalizadorLexico.Token nombre;
        private final AnalizadorLexico.Token operador;
        private final Expr valor;

        private AssignStmt(
                AnalizadorLexico.Token nombre,
                AnalizadorLexico.Token operador,
                Expr valor
        ) {
            super(nombre);

            this.nombre = nombre;
            this.operador = operador;
            this.valor = valor;
        }
    }

    private static final class PrintStmt
            extends Sentencia {

        private final Expr valor;

        private PrintStmt(
                AnalizadorLexico.Token token,
                Expr valor
        ) {
            super(token);

            this.valor = valor;
        }
    }

    private static final class IfStmt
            extends Sentencia {

        private final AnalizadorLexico.Token token;
        private final Expr condicion;
        private final Bloque entonces;
        private final Bloque sino;

        private IfStmt(
                AnalizadorLexico.Token token,
                Expr condicion,
                Bloque entonces,
                Bloque sino
        ) {
            super(token);

            this.token = token;
            this.condicion = condicion;
            this.entonces = entonces;
            this.sino = sino;
        }
    }

    private static final class Vacia
            extends Sentencia {

        private Vacia(
                AnalizadorLexico.Token token
        ) {
            super(token);
        }
    }

    private static final class ExprStmt
            extends Sentencia {

        private final Expr expresion;

        private ExprStmt(
                AnalizadorLexico.Token token,
                Expr expresion
        ) {
            super(token);

            this.expresion = expresion;
        }
    }

    private abstract static class Expr {

        private final AnalizadorLexico.Token token;
        private String tipoInferido;
        private Object constante;

        private Expr(
                AnalizadorLexico.Token token
        ) {
            this.token = token;
        }
    }

    private static final class LiteralExpr
            extends Expr {

        private final String tipo;
        private final Object valor;

        private LiteralExpr(
                AnalizadorLexico.Token token,
                String tipo,
                Object valor
        ) {
            super(token);

            this.tipo = tipo;
            this.valor = valor;
        }
    }

    private static final class VariableExpr
            extends Expr {

        private final AnalizadorLexico.Token token;

        private VariableExpr(
                AnalizadorLexico.Token token
        ) {
            super(token);

            this.token = token;
        }
    }

    private static final class UnaryExpr
            extends Expr {

        private final AnalizadorLexico.Token operador;
        private final Expr derecha;

        private UnaryExpr(
                AnalizadorLexico.Token operador,
                Expr derecha
        ) {
            super(operador);

            this.operador = operador;
            this.derecha = derecha;
        }
    }

    private static final class BinaryExpr
            extends Expr {

        private final Expr izquierda;
        private final AnalizadorLexico.Token operador;
        private final Expr derecha;

        private BinaryExpr(
                Expr izquierda,
                AnalizadorLexico.Token operador,
                Expr derecha
        ) {
            super(operador);

            this.izquierda = izquierda;
            this.operador = operador;
            this.derecha = derecha;
        }
    }

    private static final class GroupExpr
            extends Expr {

        private final Expr expresion;

        private GroupExpr(
                AnalizadorLexico.Token token,
                Expr expresion
        ) {
            super(token);

            this.expresion = expresion;
        }
    }
}