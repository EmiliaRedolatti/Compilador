package AnalizadorLexico.AccionesSemanticas;
import AnalizadorLexico.AnalizadorLexico;
import AnalizadorSintactico.Parser;

public class AS3 extends AccionSemantica {

    //Agrega caracter y inserta en la TS (si no esta)

    public AS3(AnalizadorLexico al) {
        super(al);
    }

    @Override
    public void ejecutar(char c) {
        String actualToken = al.getLexema();
        actualToken = actualToken.concat(Character.toString(c));
        al.setLexema(actualToken);
        al.insertarTS(actualToken, "String");
        al.setIdToken(Parser.CADENA);
        al.setTipoToken("Cadena");
    }
}
