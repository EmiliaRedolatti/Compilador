package AnalizadorLexico.AccionesSemanticas;
import AnalizadorLexico.AnalizadorLexico;

public class ASI extends AccionSemantica {
    public ASI(AnalizadorLexico al) {
        super(al);
    }
    public void ejecutar(char c) {
        //System.out.println("ASI - ignoro caracter: '" + c + "'");
    }
    
}
