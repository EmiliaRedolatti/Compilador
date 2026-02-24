package AnalizadorLexico.AccionesSemanticas;
import AnalizadorLexico.AnalizadorLexico;
import AnalizadorSintactico.Parser;

public class AS2 extends AccionSemantica {

    // Agrega el caracter y verifica rango uint (trunca si se va de rango)
    public static int minUInt = 0;
    public static int maxUInt = (int) Math.pow(2, 16) - 1; // 2^16 - 1

    public AS2(AnalizadorLexico al) {
        super(al);
    }

    @Override
    public void ejecutar(char c) {
        String actualToken = al.getLexema();
        int valor;

        try {
            valor = Integer.parseInt(actualToken);
        } catch (NumberFormatException e) {
            // Si el número es demasiado grande para parsear, lo truncamos directamente
            valor = maxUInt;
            //System.out.println("Advertencia: Número demasiado grande, truncado a " + maxUInt);
        }

        if (valor < minUInt) {
            //System.out.println("Advertencia: " + actualToken + " fuera de rango, truncado a " + minUInt);
            valor = minUInt;
            al.addError(String.valueOf(valor), al.getLinea(), "Advertencia, entero fuera de rango");
        } else if (valor > maxUInt) {
            //System.out.println("Advertencia: " + actualToken + " fuera de rango, truncado a " + maxUInt);
            valor = maxUInt;
            al.addError(String.valueOf(valor), al.getLinea(), "Advertencia, entero fuera de rango");
        }

        // Actualiza el lexema con el valor truncado
        String truncado = String.valueOf(valor);
        al.insertarTS(truncado, "uint");
        al.setLexema(truncado);
        al.setIdToken(Parser.CONSTANTE);
        al.setTipoToken("Identificador");
    }
}
