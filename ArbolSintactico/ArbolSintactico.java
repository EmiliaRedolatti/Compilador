package ArbolSintactico;


public class ArbolSintactico extends Object{

    Nodo raiz;

    public ArbolSintactico() {
        this.raiz = null;
    }
    public ArbolSintactico(Nodo raiz) {
        this.raiz = raiz;
    }

    public Nodo crearNodo(String l, Nodo izq, Nodo der){
        Nodo n = new Nodo(l);
        n.izq = izq;
        n.der = der;
        /*if (izq != null && der != null) {
            System.out.println("Creando nodo " + l + " izq " + izq.getLexema() + " der " + der.getLexema());
        }*/
        return n;
    }

    public Nodo crearHoja(String l ){
        Nodo n = new Nodo(l);
        //System.out.println("Hoja "+l+" creado");
        return n;
    }

    public void setRaiz(Nodo n)  {
        raiz = n;
        //System.out.println("Raiz "+n.getLexema()+" creado");
    }

    public Nodo getRaiz() {
        return raiz;
    }

    public void imprimirArbolBonito(Nodo n, String prefijo, boolean esUltimo) {
        if (n == null) return;

        // 1. Imprime el conector y el lexema del nodo actual
        // Usa └── si es el último hijo, ├── si no lo es
        System.out.println(prefijo + (esUltimo ? "└── " : "├── ") + n.lexema);

        // 2. Determina si los hijos existen
        boolean tieneIzq = n.izq != null;
        boolean tieneDer = n.der != null;

        // 3. Calcula el prefijo para los hijos
        // Si el nodo actual era el último, sus hijos no necesitan la línea vertical |
        String nuevoPrefijo = prefijo + (esUltimo ? "    " : "│   ");

        // 4. Llama recursivamente

        // Si hay un hijo izquierdo...
        if (tieneIzq) {
            // Llámalo, y dile que es el último (true) SOLO SI el hijo derecho NO existe.
            imprimirArbolBonito(n.izq, nuevoPrefijo, !tieneDer);
        }

        // Si hay un hijo derecho...
        if (tieneDer) {
            // Llámalo, y dile que SIEMPRE es el último (true).
            imprimirArbolBonito(n.der, nuevoPrefijo, true);
        }
    }
    public static boolean esHoja(Nodo n){
        return n.izq == null && n.der == null;
    }
    // Método para corregir el ámbito en el árbol sintáctico (Post-procesamiento)
    public void corregirAmbitoEnArbol(String nombreFuncion, Nodo nodo) {
        if (nodo == null) return;

        // Si encontramos el nodo puntero "->", su hijo derecho es el nombre del parámetro formal
        if (nodo.getLexema().equals("->")) {
            Nodo hojaParametroFormal = nodo.getDer();

            // hojaParametroFormal tiene actualmente "NOMBRE:AMBITO_ACTUAL" (Ej: B:MAIN)
            // Necesitamos que sea "NOMBRE:AMBITO_ACTUAL:FUNCION" (Ej: B:MAIN:SUMAR)
            String valorActual = hojaParametroFormal.getLexema();
            String nuevoValor = valorActual + ":" + nombreFuncion;

            // Actualizamos el nodo hoja con el nuevo ámbito correcto
            hojaParametroFormal.setLexema(nuevoValor);
            return;
        }

        // Recorremos recursivamente los hijos (para navegar por los nodos "Params" y "Param")
        corregirAmbitoEnArbol(nombreFuncion, nodo.getIzq());
        corregirAmbitoEnArbol(nombreFuncion, nodo.getDer());
    }
    public void reemplazarVariableEnArbol(Nodo actual, String nombreOriginal, String nombreFinal) {
        if (actual == null) return;

        // Si querés solo hojas (mejor), chequeamos que no tenga hijos
        boolean esHoja = (actual.getIzq() == null && actual.getDer() == null);

        if (esHoja) {
            String lex = actual.getLexema();
            if (lex == null) lex = "";

            // Normalize: remover espacios
            String lexTrim = lex.trim();
            String nombreTrim = nombreOriginal.trim();

            // Comparaciones tolerantes:
            // 1) exact match (si nodo aún tiene "x")
            // 2) nodo contiene ambitos y termina con ":" + nombreOriginal  (ej "x:MAIN:foo" o "foo:x")
            // 3) si lex contiene nombreOriginal separado por ":" (split)
            boolean coincide = false;

            if (lexTrim.equals(nombreTrim)) {
                coincide = true;
            } else if (lexTrim.endsWith(":" + nombreTrim)) {
                coincide = true;
            } else {
                // separo por ":" y comparo la porción "simple" (última parte o la primera según tu convención)
                String[] partes = lexTrim.split(":");
                // comprobar si alguna parte es igual al nombreOriginal (más robusto)
                for (String p : partes) {
                    if (p.equals(nombreTrim)) {
                        coincide = true;
                        break;
                    }
                }
            }

            if (coincide) {
                actual.setLexema(nombreFinal);
                return; // si querés reemplazar solo la primera ocurrencia en este subárbol, podés return;
                // si querés reemplazar otras apariciones en el mismo subárbol NO hagas return aquí.
            }
        }

        // recorrer hijos
        reemplazarVariableEnArbol(actual.getIzq(), nombreOriginal, nombreFinal);
        reemplazarVariableEnArbol(actual.getDer(), nombreOriginal, nombreFinal);
    }


}