package AnalizadorLexico.AccionesSemanticas;

import AnalizadorLexico.AnalizadorLexico;
import AnalizadorSintactico.Parser;

public class ASF extends AccionSemantica{
    public ASF(AnalizadorLexico al){
        super(al);
    }

    @Override
    public void ejecutar(char c) {
        c = '.';
        //System.out.println(c);
        //AS8.buscaTPR(al, c);
        al.setIdToken(Parser.PUNTO);
        al.retrocederIndice();
        al.retrocederIndice();
    }
}
