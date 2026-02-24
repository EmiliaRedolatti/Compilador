package AnalizadorLexico.AccionesSemanticas;
import AnalizadorLexico.AnalizadorLexico;
import AnalizadorSintactico.Parser;

public class AS8 extends AccionSemantica {
    
    //Busca en la TPR y retrocede indice.

    public AS8(AnalizadorLexico al) {
        super(al);
    }

    @Override
    public void ejecutar(char c) {
        String actualToken = al.getLexema();
        al.retrocederIndice();
        int token = switch (actualToken) {
            case "-" -> Parser.GUION;
            case "=" -> Parser.IGUAL;
            case "if" -> Parser.IF;
            case "else" -> Parser.ELSE;
            case "endif" -> Parser.ENDIF;
            case "print" -> Parser.PRINT;
            case "return" -> Parser.RETURN;
            case "uint" -> Parser.UINT;
            case "float" -> Parser.FLOAT;
            case "while" -> Parser.WHILE;
            case "do" -> Parser.DO;
            case "trunc" -> Parser.TRUNC;
            case "cv" -> Parser.CV;
            case "<" -> Parser.MENOR;
            case ">" -> Parser.MAYOR;
            case "." -> Parser.PUNTO;
            default -> Parser.YYERRCODE;
            };

        AS8.buscaTPR(al, c);
        al.setIdToken(token);
        al.setTipoToken("Palabra reservada");
    }

    public static void buscaTPR(AnalizadorLexico al, char c) {
        String actualToken = al.getLexema();
        if(actualToken != null) {
            if (al.contieneTPR(actualToken)){
                //System.out.println("AS8 - Token palabra reservada procesada: " + actualToken);
            } else {
                //System.out.println("Error: Token no se encontro en la tabla de palabras reservadas. Se detuvo la compilacion ");
                al.addError(actualToken, c,"Token no se encontro en la tabla de palabras reservadas. Se detuvo la compilacion");
            }
        }
    }
}
