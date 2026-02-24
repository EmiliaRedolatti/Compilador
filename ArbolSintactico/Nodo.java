package ArbolSintactico;

public class Nodo extends Object {
    String lexema;
    Nodo der;
    Nodo izq;

    public Nodo(String l) {
        this.lexema = l;
        this.der = null;
        this.izq = null;
    }

    public String getLexema () {
        return this.lexema;
    }
    public Nodo getDer () {
        return this.der;
    }
    public Nodo getIzq () {
        return this.izq;
    }
    public void setLexema (String l) {
        this.lexema = l;
    }

}
