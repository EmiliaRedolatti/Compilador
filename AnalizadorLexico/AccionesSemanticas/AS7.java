package AnalizadorLexico.AccionesSemanticas;
import AnalizadorLexico.AnalizadorLexico;

public class AS7 extends AccionSemantica {

    //Agrega caracter e imprime por consola el comentario.

    public AS7(AnalizadorLexico al) {
        super(al);
    }
    public void ejecutar(char c) {
        String actualToken = al.getLexema();
        actualToken = actualToken.concat(Character.toString(c));
        al.setLexema(actualToken);
        System.err.println("Se encontró un comentario: " + al.getLexema());
        al.setComentario(true);
        al.setTipoToken("Comentario");
    }
}