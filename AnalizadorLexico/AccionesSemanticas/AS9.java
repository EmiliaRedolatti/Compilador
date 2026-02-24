package AnalizadorLexico.AccionesSemanticas;
import AnalizadorLexico.AnalizadorLexico;
import AnalizadorSintactico.Parser;

public class AS9 extends AccionSemantica {

    //Inicializa token y busca en la TPR.

    public AS9(AnalizadorLexico al) {
        super(al);
    }
    
    @Override
    public void ejecutar(char c) {
        String actualToken = "";
        actualToken = actualToken.concat(Character.toString(c));
        al.setLexema(actualToken);
        AS8.buscaTPR(al, c);
        //System.out.println("AS9");
        int token = switch (actualToken) {
            case "+" -> Parser.MAS;
            case "*" -> Parser.ASTERISCO;
            case "/" -> Parser.BARRA;
            case "(" -> Parser.PARENTESIS_1;
            case  ")" -> Parser.PARENTESIS_2;
            case "{" -> Parser.LLAVE_1;
            case  "}" -> Parser.LLAVE_2;
            case "_" -> Parser.GUION_BAJO;
            case ";" -> Parser.PUNTO_COMA;
            case "$" -> Parser.PESOS;
            case "," -> Parser.COMA;
            case "." -> Parser.PUNTO;
            default -> Parser.YYERRCODE;
            };
        al.setIdToken(token);
        al.setTipoToken("Palabra reservada");
    }
}
