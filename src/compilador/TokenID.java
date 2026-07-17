package compilador;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class TokenID {

    public static final Map<String, Integer> tipoTokenIdMap;

    static {
        Map<String, Integer> tokens = new LinkedHashMap<>();

        tokens.put("PalabraReservada", 1);
        tokens.put("Identificador", 2);
        tokens.put("LlaveAbre", 3);
        tokens.put("LlaveCierra", 4);
        tokens.put("EspacioBlanco", 5);
        tokens.put("NombreMetodo", 6);
        tokens.put("ParentesisAbre", 7);
        tokens.put("ParentesisCierra", 8);
        tokens.put("TiposVariables", 9);
        tokens.put("TextoPantalla", 10);
        tokens.put("OperadoresLogicos", 11);
        tokens.put("PuntoYComa", 12);
        tokens.put("OperadoresRelacionales", 13);
        tokens.put("OperadoresAritmeticos", 14);
        tokens.put("CadenaTexto", 15);
        tokens.put("Comentario", 16);
        tokens.put("ComentarioLargoAbre", 17);
        tokens.put("ComentarioLargoCierra", 18);
        tokens.put("CorcheteAbre", 19);
        tokens.put("CorcheteCierra", 20);
        tokens.put("Numeros", 21);
        tokens.put("SimbolosEspeciales", 22);
        tokens.put("OperadorAsignacion", 23);
        tokens.put("Coma", 24);
        tokens.put("ErrorLexico", 99);

        tipoTokenIdMap = Collections.unmodifiableMap(tokens);
    }

    private TokenID() {
    }

    public static int obtenerId(String nombreToken) {
        if (nombreToken == null) {
            return 0;
        }

        return tipoTokenIdMap.getOrDefault(nombreToken, 0);
    }

    public static boolean existe(String nombreToken) {
        return nombreToken != null
                && tipoTokenIdMap.containsKey(nombreToken);
    }

    public static String obtenerNombre(int idToken) {
        for (Map.Entry<String, Integer> entrada : tipoTokenIdMap.entrySet()) {
            if (entrada.getValue() == idToken) {
                return entrada.getKey();
            }
        }

        return "Desconocido";
    }
}