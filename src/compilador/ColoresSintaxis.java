package compilador;

import java.awt.Color;
import java.awt.Component;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JTable;
import javax.swing.JTextPane;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

public final class ColoresSintaxis {

    private static final Color TEXTO_NORMAL = new Color(35, 38, 45);
    private static final Color FONDO_EDITOR = new Color(250, 250, 252);
    private static final Color SELECCION = new Color(210, 226, 255);

    private static final Map<String, Color> COLORES_TEXTO = new HashMap<>();
    private static final Map<String, Color> COLORES_FONDO_TABLA = new HashMap<>();

    static {
        registrar("PalabraReservada", new Color(123, 31, 162), new Color(243, 229, 245));
        registrar("TiposVariables", new Color(21, 101, 192), new Color(227, 242, 253));
        registrar("Identificador", new Color(55, 71, 79), new Color(236, 239, 241));
        registrar("NombreMetodo", new Color(230, 81, 0), new Color(251, 233, 231));
        registrar("TextoPantalla", new Color(0, 121, 107), new Color(224, 242, 241));
        registrar("CadenaTexto", new Color(46, 125, 50), new Color(232, 245, 233));
        registrar("Numeros", new Color(198, 40, 40), new Color(255, 235, 238));
        registrar("OperadorAsignacion", new Color(94, 53, 177), new Color(237, 231, 246));
        registrar("OperadoresAritmeticos", new Color(173, 20, 87), new Color(252, 228, 236));
        registrar("OperadoresRelacionales", new Color(173, 20, 87), new Color(252, 228, 236));
        registrar("OperadoresLogicos", new Color(173, 20, 87), new Color(252, 228, 236));
        registrar("LlaveAbre", new Color(0, 77, 64), new Color(224, 242, 241));
        registrar("LlaveCierra", new Color(0, 77, 64), new Color(224, 242, 241));
        registrar("ParentesisAbre", new Color(69, 90, 100), new Color(236, 239, 241));
        registrar("ParentesisCierra", new Color(69, 90, 100), new Color(236, 239, 241));
        registrar("PuntoYComa", new Color(69, 90, 100), new Color(236, 239, 241));
        registrar("Coma", new Color(69, 90, 100), new Color(236, 239, 241));
        registrar("ErrorLexico", new Color(183, 28, 28), new Color(255, 205, 210));
    }

    private ColoresSintaxis() {
    }

    private static void registrar(String token, Color texto, Color fondo) {
        COLORES_TEXTO.put(token, texto);
        COLORES_FONDO_TABLA.put(token, fondo);
    }

    public static void resaltarCodigo(
            JTextPane editor,
            List<AnalizadorLexico.Token> tokens
    ) {
        if (editor == null) {
            return;
        }

        StyledDocument documento = editor.getStyledDocument();
        String texto = editor.getText();

        SimpleAttributeSet normal = new SimpleAttributeSet();
        StyleConstants.setForeground(normal, TEXTO_NORMAL);
        StyleConstants.setBackground(normal, FONDO_EDITOR);
        StyleConstants.setBold(normal, false);
        StyleConstants.setItalic(normal, false);

        documento.setCharacterAttributes(
                0,
                documento.getLength(),
                normal,
                true
        );

        resaltarComentarios(documento, texto);

        if (tokens == null) {
            return;
        }

        for (AnalizadorLexico.Token token : tokens) {
            int inicio = calcularOffset(
                    texto,
                    token.getLinea(),
                    token.getColumna()
            );

            if (inicio < 0 || inicio >= texto.length()) {
                continue;
            }

            int longitud = Math.min(
                    token.getLexema().length(),
                    texto.length() - inicio
            );

            if (longitud <= 0) {
                continue;
            }

            SimpleAttributeSet estilo = crearEstilo(token.getNombreToken());

            documento.setCharacterAttributes(
                    inicio,
                    longitud,
                    estilo,
                    true
            );
        }
    }

    public static void limpiarResaltado(JTextPane editor) {
        if (editor == null) {
            return;
        }

        StyledDocument documento = editor.getStyledDocument();

        SimpleAttributeSet normal = new SimpleAttributeSet();
        StyleConstants.setForeground(normal, TEXTO_NORMAL);
        StyleConstants.setBackground(normal, FONDO_EDITOR);
        StyleConstants.setBold(normal, false);
        StyleConstants.setItalic(normal, false);

        documento.setCharacterAttributes(
                0,
                documento.getLength(),
                normal,
                true
        );
    }

    public static void configurarTabla(JTable tabla) {
        if (tabla == null) {
            return;
        }

        RenderizadorTokens renderizador = new RenderizadorTokens();

        for (int columna = 0; columna < tabla.getColumnCount(); columna++) {
            tabla.getColumnModel()
                    .getColumn(columna)
                    .setCellRenderer(renderizador);
        }

        tabla.setRowHeight(25);
        tabla.setShowHorizontalLines(true);
        tabla.setShowVerticalLines(true);
        tabla.setGridColor(new Color(220, 223, 228));
        tabla.setSelectionBackground(SELECCION);
        tabla.setSelectionForeground(TEXTO_NORMAL);
    }

    public static Color obtenerColorTexto(String tipoToken) {
        return COLORES_TEXTO.getOrDefault(tipoToken, TEXTO_NORMAL);
    }

    public static Color obtenerColorFondo(String tipoToken) {
        return COLORES_FONDO_TABLA.getOrDefault(
                tipoToken,
                Color.WHITE
        );
    }

    private static SimpleAttributeSet crearEstilo(String tipoToken) {
        SimpleAttributeSet estilo = new SimpleAttributeSet();

        StyleConstants.setForeground(
                estilo,
                obtenerColorTexto(tipoToken)
        );

        StyleConstants.setBackground(
                estilo,
                "ErrorLexico".equals(tipoToken)
                        ? obtenerColorFondo(tipoToken)
                        : FONDO_EDITOR
        );

        StyleConstants.setBold(
                estilo,
                "PalabraReservada".equals(tipoToken)
                        || "TiposVariables".equals(tipoToken)
                        || "NombreMetodo".equals(tipoToken)
                        || "TextoPantalla".equals(tipoToken)
                        || "ErrorLexico".equals(tipoToken)
        );

        return estilo;
    }

    private static void resaltarComentarios(
            StyledDocument documento,
            String texto
    ) {
        Pattern comentarios = Pattern.compile(
                "//[^\\r\\n]*|/\\*[\\s\\S]*?(?:\\*/|\\z)"
        );

        Matcher matcher = comentarios.matcher(texto);

        SimpleAttributeSet estilo = new SimpleAttributeSet();
        StyleConstants.setForeground(
                estilo,
                new Color(117, 117, 117)
        );
        StyleConstants.setBackground(estilo, FONDO_EDITOR);
        StyleConstants.setItalic(estilo, true);

        while (matcher.find()) {
            documento.setCharacterAttributes(
                    matcher.start(),
                    matcher.end() - matcher.start(),
                    estilo,
                    true
            );
        }
    }

    private static int calcularOffset(
            String texto,
            int lineaObjetivo,
            int columnaObjetivo
    ) {
        if (lineaObjetivo < 1 || columnaObjetivo < 1) {
            return -1;
        }

        int linea = 1;
        int indice = 0;

        while (indice < texto.length() && linea < lineaObjetivo) {
            char actual = texto.charAt(indice);

            if (actual == '\r') {
                if (indice + 1 < texto.length()
                        && texto.charAt(indice + 1) == '\n') {
                    indice++;
                }

                linea++;
            } else if (actual == '\n') {
                linea++;
            }

            indice++;
        }

        if (linea != lineaObjetivo) {
            return -1;
        }

        return Math.min(
                indice + columnaObjetivo - 1,
                texto.length()
        );
    }

    private static final class RenderizadorTokens
            extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable tabla,
                Object valor,
                boolean seleccionado,
                boolean tieneFoco,
                int fila,
                int columna
        ) {
            Component componente = super.getTableCellRendererComponent(
                    tabla,
                    valor,
                    seleccionado,
                    tieneFoco,
                    fila,
                    columna
            );

            String tipoToken = "";

            if (fila >= 0
                    && fila < tabla.getRowCount()
                    && tabla.getColumnCount() > 1) {
                Object valorToken = tabla.getValueAt(fila, 1);

                if (valorToken != null) {
                    tipoToken = valorToken.toString();
                }
            }

            if (seleccionado) {
                componente.setBackground(SELECCION);
                componente.setForeground(TEXTO_NORMAL);
            } else {
                componente.setBackground(
                        obtenerColorFondo(tipoToken)
                );
                componente.setForeground(
                        obtenerColorTexto(tipoToken)
                );
            }

            setHorizontalAlignment(
                    columna == 0 || columna == 3
                            ? CENTER
                            : LEFT
            );

            setFont(
                    getFont().deriveFont(
                            "ErrorLexico".equals(tipoToken)
                                    ? java.awt.Font.BOLD
                                    : java.awt.Font.PLAIN
                    )
            );

            return componente;
        }
    }
}