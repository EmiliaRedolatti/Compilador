package AnalizadorLexico.AccionesSemanticas;
import AnalizadorLexico.AnalizadorLexico;

public abstract class AccionSemantica {

    //Definer tokens a partir de 257
    
    public static AnalizadorLexico al;
    
    public AccionSemantica(AnalizadorLexico al) {
        AccionSemantica.al = al;
    };
    public abstract void ejecutar(char c);

}
