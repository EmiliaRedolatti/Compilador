package AnalizadorLexico.AccionesSemanticas;
import AnalizadorLexico.AnalizadorLexico;

public class ASE extends AccionSemantica {
    public ASE(AnalizadorLexico al) {
        super(al);
    }
    public void ejecutar(char c) {
        // Acción semántica de error genérico
        System.err.println("Error léxico en linea " + al.getLinea());
        //guardar estado de error en el analizador léxico si es necesario
        String actualToken = al.getLexema() + Character.toString(c);
        al.addError(actualToken, al.getLinea(), "Error general");
    }
    
}
