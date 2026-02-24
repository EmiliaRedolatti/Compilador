package AnalizadorLexico.AccionesSemanticas;
import AnalizadorLexico.AnalizadorLexico;
import AnalizadorSintactico.Parser;

public class AS4 extends AccionSemantica {

    // Verifica rango del float, agrega a la TS (si no está) y retrocede el índice.
    float minF = 3.40E-38f;
    float maxF =  3.40E38f;

    public AS4(AnalizadorLexico al) {
        super(al);
    }

    @Override
    public void ejecutar(char c) {
        String actualToken = al.getLexema();

        if (".".equals(actualToken)) {
            al.retrocederIndice();
            int token = switch (actualToken) {
                case "." -> Parser.PUNTO;
                default -> Parser.YYERRCODE;
            };
            al.setIdToken(token);
            AS8.buscaTPR(al, c);
        } else
            try {
                // Reemplaza la "F" por "e" para notación científica
                String floatToken = actualToken.replace("F", "e");

                // Parsear a float
                float resultado = Float.parseFloat(floatToken);

                // Verificar rango y truncar si es necesario
                if (resultado == 0.0f) {
                    resultado = 0.0f;
                    System.out.println(resultado+ "HOLAAA???");
                }else if (resultado < minF) {
                    //System.out.printf("Advertencia: %s fuera de rango, truncado a %.2e%n", actualToken, minF);
                    resultado = minF;
                    al.addError(String.valueOf(resultado), al.getLinea(), "Advertencia, float fuera de rango");
                } else if (resultado > maxF) {
                    //System.out.printf("Advertencia: %s fuera de rango, truncado a %.2e%n", actualToken, maxF);
                    resultado = maxF;
                    al.addError(String.valueOf(resultado), al.getLinea(), "Advertencia, float fuera de rango");
                }

                // Actualiza el lexema con el valor truncado o válido
                String truncado = String.valueOf(resultado);
                al.setLexema(truncado);
                al.insertarTS(truncado, "float");
                al.setIdToken(Parser.CONSTANTE);
                al.setTipoToken("Constante");
                al.retrocederIndice(); // Retrocede el índice para procesar el siguiente caracter correctamente


                //System.out.println("AS4 - Número flotante aceptado: " + truncado);

            } catch (NumberFormatException e) {
                System.out.println("Error: No se pudo parsear el número flotante: " + actualToken);
                al.setIdToken(Parser.YYERRCODE);
                al.setTipoToken("Error");
                al.addError(actualToken, al.getLinea(), "No se pudo parsear el número flotante");
            }

    }
}
