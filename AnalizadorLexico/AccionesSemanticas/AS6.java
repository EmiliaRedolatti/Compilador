package AnalizadorLexico.AccionesSemanticas;
import AnalizadorLexico.AnalizadorLexico;
import AnalizadorSintactico.Parser;

public class AS6 extends AccionSemantica {

    // Verifica que el identificador tenga como máximo 20 caracteres.
    // Si es más largo, se trunca y se inserta igualmente en la TS.

    public static final int MAX_LONGITUD = 20;

    public AS6(AnalizadorLexico al) {
        super(al);
    }

    @Override
    public void ejecutar(char c) {
        this.ejecutarStatic();
    }
    public static void ejecutarStatic() {
        String actualToken = al.getLexema();

        if (actualToken.length() > MAX_LONGITUD) {
            // Truncar el identificador
            String truncado = actualToken.substring(0, MAX_LONGITUD);
            //System.out.println("Advertencia: identificador demasiado largo, truncado a: " + truncado);

            // Reemplazar el lexema por el truncado
            al.setLexema(truncado);
            actualToken = truncado;
            al.addError(actualToken,  al.getLinea(), "Advertencia: identificador demasiado largo");
        }

        // Inserta (o actualiza) en la tabla de símbolos y retrocede el índice
        al.retrocederIndice();
        al.insertarTS(actualToken, "identificador");
        al.setIdToken(Parser.IDENTIFICADOR);
        al.setTipoToken("Identificador");
    }
}