package AnalizadorLexico.AccionesSemanticas;
import AnalizadorLexico.AnalizadorLexico;
import AnalizadorSintactico.Parser;

public class AS5 extends AccionSemantica {

    //Agrega caracter y busca en TPR

    public AS5(AnalizadorLexico al) {
        super(al);
    }

    @Override
    public void ejecutar(char c) {
        String actualToken = al.getLexema();
        actualToken = actualToken.concat(Character.toString(c));
        al.setLexema(actualToken);
        AS8.buscaTPR(al, c);

        int token = switch (actualToken) {
            case "->" -> Parser.PUNTERO;
            case "==" -> Parser.IGUAL_IGUAL;
            case "=!" -> Parser.DISTINTO;
            case ":=" -> Parser.ASIGNACION;
            case "<=" -> Parser.MENOR_IGUAL;
            case ">=" -> Parser.MAYOR_IGUAL;
            default -> Parser.YYERRCODE; // o alguna constante para indicar error
        };
        al.setIdToken(token);
        al.setTipoToken("Palabra reservada");
    }
}