package AnalizadorLexico.AccionesSemanticas;
import AnalizadorLexico.AnalizadorLexico;

public class AS1 extends AccionSemantica {

    //Inicializa (si no lo esta) y agrega caracter.

    public AS1(AnalizadorLexico al) {
        super(al);
    }

    @Override
    public void ejecutar(char c) {
        AS1.agregarCaracter(c);
    }

    public static void agregarCaracter(char c) {
        String actualToken = al.getLexema();
        if (actualToken == null) actualToken = "";
            actualToken = actualToken.concat(Character.toString(c));
            al.setLexema(actualToken);
            //System.out.println("AS2 Agrega caracter al token: " + al.getLexema());
    }

}

