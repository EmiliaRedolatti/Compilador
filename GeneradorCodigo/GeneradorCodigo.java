package GeneradorCodigo;

import ArbolSintactico.ArbolSintactico;
import TablaSimbolos.TablaSimbolos;
import ArbolSintactico.Nodo;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import java.util.HashMap;

public class GeneradorCodigo {
    StringBuilder codigo;
    List<ArbolSintactico> AS;

    private TablaSimbolos TS;
    private String funcionActual;
    private String identacion;

    // Variables que arman partes del archivo .wta
    private StringBuilder variablesGlobales = new StringBuilder();
    private StringBuilder actual = new StringBuilder();
    private StringBuilder inicioMain = new StringBuilder();
    private StringBuilder cuerpoMain = new StringBuilder();
    private StringBuilder varLocales = new StringBuilder();

    private ErrorHandler erroresEj;
    private HashMap<String, Integer> cadenas;
    private int contadorEtiquetas = 0;
    private int contadorAux = 1;
    private int contadorFunc = 1;

    private HashMap<String, Integer> funcionesId;

    public GeneradorCodigo(ArrayList<ArbolSintactico> Arboles, TablaSimbolos ts) {
        codigo = new StringBuilder();
        this.AS = Arboles;
        this.TS = ts;
        this.erroresEj = new ErrorHandler();
        this.identacion = "";
        this.cadenas = new HashMap();
        this.funcionesId = new HashMap();
    }

    public void generarCodigo() {
        File erroresLex = new File("ErroresLexicos.txt");
        String errL = "";

        try {
            errL = Files.readString(erroresLex.toPath());
        } catch (IOException e) {
            System.err.println("Error leyendo errores lexicos: " + e.getMessage());
            return;
        }
        File erroresSS = new File("ErroresSS.txt");
        String errSS = "";

        try {
            errSS = Files.readString(erroresSS.toPath());
        } catch (IOException e) {
            System.err.println("Error leyendo errores semanticos y sintactiocs: " + e.getMessage());
            return; // si no lo puedo leer, mejor no generar código
        }


        if (!errL.trim().isEmpty() || !errSS.trim().isEmpty()) {
            System.out.println("Se encontraron errores. No se generará código.");
            return;
        }

        System.out.println("No hay errores. Generando código ");


        this.escribir(this.variablesGlobales,"(module");
        this.escribir(this.variablesGlobales,"(import \"console\" \"log\" (func $log (param i32 i32)))");
        this.escribir(this.variablesGlobales,"(import \"js\" \"mem\" (memory 1))");
        this.escribir(this.variablesGlobales, "(import \"env\" \"console_log\" (func $console_log_i32 (param i32)))");
        this.escribir(this.variablesGlobales, "(import \"env\" \"exit\" (func $exit))");
        cargarErrores();
        cargarVarGlobales();
        cargarCadenas();
        ArbolSintactico main = AS.get(0);
        String funciones = "";

        String nombreMain = AS.get(0).getRaiz().getLexema(); // Probablemente sea "main" o el nombre de tu programa
        funcionesId.put(nombreMain, contadorFunc);
        contadorFunc++;

        for (int i=1; i<AS.size(); i++) {
            String nombre = AS.get(i).getRaiz().getLexema();
            funcionesId.put(nombre, contadorFunc);
            contadorFunc++;
        }
        contadorFunc = 2;

        for (int i=1; i<AS.size(); i++) {
            actual = new StringBuilder();
            varLocales = new StringBuilder();
            this.aumentarIdentacion();
            escribirFuncion(AS.get(i).getRaiz().getIzq(), AS.get(i).getRaiz().getLexema());
            funcionActual = AS.get(i).getRaiz().getLexema();
            String encabezado = actual.toString();
            actual = new StringBuilder();

            this.escribir(actual, "i32.const " + contadorFunc);
            this.escribir(actual, "global.get $funcionLlamadora");
            recursion("recursion");

            recorrer(AS.get(i).getRaiz().getDer());
            this.reducirIdentacion();
            contadorFunc++;
            String varLoc = varLocales.toString();
            escribir(actual, ")\n");
            String cuerpo = actual.toString();
            actual = new StringBuilder();
            escribir(actual, encabezado + varLoc + cuerpo);
            funciones = funciones + actual.toString();
        }


        actual = new StringBuilder();
        this.escribir(inicioMain,"(func $main");
        this.aumentarIdentacion();
        funcionActual = AS.get(0).getRaiz().getLexema();
        recorrer(main.getRaiz());
        this.reducirIdentacion();
        this.escribir(cuerpoMain, varLocales.toString());
        this.escribir(cuerpoMain, actual.toString());
        this.escribir(cuerpoMain,")");
        this.reducirIdentacion();
        this.escribir(cuerpoMain,"	(export \"main\" (func $main))");
        this.escribir(cuerpoMain,")");


        try (FileWriter fw = new FileWriter("programa.wat", false);
            BufferedWriter bw = new BufferedWriter(fw)) {
                bw.write(variablesGlobales.toString() + "\n" );
                bw.write(funciones + "\n");
                bw.write(inicioMain.toString() + "\n");
                bw.write(cuerpoMain.toString() + "\n");
                bw.newLine();
            // El archivo se sobrescribe en blanco al abrirse en modo no-apend (append = false)
        } catch (IOException e) {
            System.err.println("Error al vaciar el archivo: " + e.getMessage());
        }

    }

    public void recorrer(Nodo n) {
        if (n == null) return;

        String lexema = n.getLexema();
        boolean isControlFlowRoot = lexema.equals("if") || lexema.equals("while");

        if (!isControlFlowRoot) {
            if (n.getIzq()!=null && !ArbolSintactico.esHoja(n.getIzq())){
                recorrer(n.getIzq());
            }
            if (n.getDer()!=null && !ArbolSintactico.esHoja(n.getDer())){
                recorrer(n.getDer());
            }
        }
        traducir(n);
    }

    public void traducir(Nodo n) {
        String lex = n.getLexema();

        if (ArbolSintactico.esHoja(n)) {
            if (lex.matches("\\d+")) {
                // constante numérica
                escribir(actual, "i32.const " + lex);
            } else if (Character.isUpperCase(lex.charAt(0))) {
                // identificador (variable)
                escribir(actual, "global.get $" + lex);
            } else {
                System.err.println("ERROR: hoja desconocida: " + lex);
            }
            return;
        }
        switch (lex) {
            //------------------Asignaciones ------------------
            case ":=":
                String var = n.getIzq().getLexema();
                getGet(n.getDer().getLexema());
                this.escribir(actual, "global.set" + " $" + var);
                break;
            case "=":
                asignacionMultiple(n);
                break;

            //------------------Operaciones ------------------
            case "+":
                opAritmetica(n);
                int auxS = contadorAux++;
                this.escribir(actual, "i32.add");
                this.escribir(varLocales, "(local $AUX" + auxS + " i32)");
                this.escribir(actual, "local.set $AUX" + auxS);
                this.checkOverflow("local.get $AUX" + auxS , "0xFFFF","gt_u", "overflow positivo");
                this.escribir(actual, "local.get $AUX" + auxS);
                break;
            case "-":
                opAritmetica(n);
                int auxR = contadorAux++;
                this.escribir(actual, "i32.sub");
                this.escribir(varLocales, "(local $AUX" + auxR + " i32)");
                this.escribir(actual, "local.set $AUX" + auxR);
                this.escribir(actual, "local.get $AUX" + auxR);
                break;
            case "*":
                opAritmetica(n);
                int auxM = contadorAux++;
                this.escribir(actual, "i32.mul");
                this.escribir(varLocales, "(local $AUX" + auxM + " i32)");
                this.escribir(actual, "local.set $AUX" + auxM);
                this.escribir(actual, "local.get $AUX" + auxM);
                break;
            case "/":
                opAritmetica(n);
                int auxD = contadorAux++;
                int aux0 = contadorAux++;
                this.escribir(varLocales, "(local $AUX" + auxD + " i32)");
                this.escribir(varLocales, "(local $AUX" + aux0 + " i32)");
                this.escribir(actual, "local.set $AUX" + aux0);
                checkDivCero("local.get $AUX" + aux0, "Division por cero");
                this.escribir(actual, "local.get $AUX" + aux0);
                this.escribir(actual, "i32.div_u");
                this.escribir(actual, "local.set $AUX" + auxD);
                this.checkOverflow("local.get $AUX" + auxD , "0xFFFF","gt_u", "overflow positivo");
                this.escribir(actual, "local.get $AUX" + auxD);
                break;
 
            //------------------Comparadores ------------------
            case "<=": comparar(n,"le_u");
                break;
            case ">=": comparar(n, "ge_u");
                break;
            case "<": comparar(n, "lt_u");
                break;
            case ">": comparar(n, "gt_u");
                break;
            case "==": comparar(n, "eq");
                break;
            case "!=": comparar(n, "ne");
                break;
            //------------------IF------------------
            case "if": seleccion(n); 
                break;
            //-----------------WHILE------------------
            case "while": iteracion(n);
                break;
            //------------------Funciones------------------
            case "InvocFunc":
                String nombreFuncion = n.getIzq().getLexema();
                cargarParametrosEnPila(n.getDer());
                this.escribir(actual ,"i32.const " + this.funcionesId.get(funcionActual));
                this.escribir(actual, "global.set $funcionLlamadora");

                escribir(actual, "call $" + nombreFuncion);

                contadorAux++;
                escribir(varLocales, "(local $AUX" + contadorAux + " i32)");
                escribir(actual, "local.set $AUX" + contadorAux);

                actualizarVariablesCVR(n.getDer());

                escribir(actual, "local.get $AUX" + contadorAux);
                break;
            case "->": puntero(n); break;
            case "ListaParams":
                if(n.getIzq() != null) recorrer(n.getIzq());
                if(n.getDer() != null) recorrer(n.getDer());
                break;
            case "Return": retorno(n);
                break;
            case "print": print(n);
                break;
            default:
                break;
        }
    }
    
    private void getGet(String var) {
        if (TS.getUso(var) != null) {
            if (TS.getUso(var).equals("nombre variable") || TS.getUso(var).equals("nombre parametro") || TS.getUso(var).equals("argumento lambda")) {
                escribir(actual, "global.get" + " $" + var);
            }
        } else if(var.matches("\\d+")) {
            this.escribir(actual, "i32.const " + var);
        }
    }

    private void opAritmetica(Nodo n) {
        String var2 = n.getIzq().getLexema();
        String var3 = n.getDer().getLexema();
        if(TS.existeSimbolo(var2)){
            this.getGet(var2);
        }
        if(TS.existeSimbolo(var3)){
            this.getGet(var3);
        } 
    }

    private void checkDivCero(String get, String error){
        this.escribir(actual, get);
        this.escribir(actual, "i32.const 0");
        this.escribir(actual, "i32.eq");
        this.escribir(actual, "(if");
        this.aumentarIdentacion();
        this.escribir(actual,"(then");
        this.aumentarIdentacion();
        this.escribir(actual, "i32.const "+ erroresEj.getDir(error));
        this.escribir(actual, "i32.const "+ erroresEj.getSizeMsj(error));
        this.escribir(actual, "call $log");
        this.escribir(actual, "call $exit");
        this.reducirIdentacion();
        this.escribir(actual,")");
        this.reducirIdentacion();
        this.escribir(actual,")");
    }
    private void checkOverflow(String get, String rango, String lt_gt, String error) {
        this.escribir(actual, get);
        this.escribir(actual, "i32.const " + rango);
        this.escribir(actual, "i32." + lt_gt);
        this.escribir(actual,"(if");
        this.aumentarIdentacion();
        this.escribir(actual,"(then");
        this.aumentarIdentacion();
        this.escribir(actual, "i32.const "+ erroresEj.getDir(error));
        this.escribir(actual, "i32.const "+ erroresEj.getSizeMsj(error));
        this.escribir(actual, "call $log");
        this.escribir(actual, "call $exit");
        this.reducirIdentacion();
        this.escribir(actual,")");
        this.reducirIdentacion();
        this.escribir(actual,")");
    }

    public void escribir(StringBuilder archivo, String codigo) {
        archivo.append(identacion + codigo + "\n"); //agregar identado
    }

    public void cargarVarGlobales() {
        ArrayList<String> varGlobales = TS.getVariables();
        for (var var : varGlobales) {
            this.escribir(this.variablesGlobales,"(global $" + var +" (mut i32) (i32.const 0))");
        }
        this.escribir(this.variablesGlobales, "(global $funcionLlamadora (mut i32) (i32.const -1))");
        this.escribir(this.variablesGlobales, "(global $funcionActual (mut i32) (i32.const -1))");
    }


    public void escribirFuncion(Nodo nodoParams, String nombreFuncion) {
        actual.append("(func $" + nombreFuncion);

        if (nodoParams != null) {
            generarParametros(nodoParams);
        }

        actual.append(" (result i32)" + "\n");
    }

    private void generarParametros(Nodo nodo) {
        if (nodo == null) return;
        String lexema = nodo.getLexema();
        if (!lexema.equals("ParamsForms") && !lexema.equals("ParamForm") && !lexema.equals(",")) {
            actual.append(" (param $" + lexema + " i32)");
        }

        generarParametros(nodo.getIzq());
        generarParametros(nodo.getDer());
    }

    public void cargarErrores() {
        erroresEj.agregarError("overflow negativo", "\"Error en ejecucion: El resultado de una operacion sin signo dio negativo.\")");
        erroresEj.agregarError("overflow positivo", "\"Error en ejecucion: El resultado de una suma de enteros genero overflow.\")");
        erroresEj.agregarError("recursion", "\"Error en ejecucion: se realizo una recursion sobre una funcion.\")");
        erroresEj.agregarError("Division por cero", "\"Error en ejecucion: Se intentó dividir por cero.\")");
        for (String error : erroresEj.getErrores().keySet()) {
            this.escribir(this.variablesGlobales, "(data (i32.const " + erroresEj.getDir(error) + ")" +  erroresEj.getMsj(error));
        }
    }

    private void cargarCadenas() {
        ArrayList<String> cadenasTS = TS.getCadenas();
        int offset = 400; // offset seguro, después de errores
        for (String cadena : cadenasTS) {
            this.escribir(this.variablesGlobales, "(data (i32.const " + offset + ") " + cadena + ")");
            this.cadenas.put(cadena, offset);
            offset += cadena.length(); // avanzar el offset
        }
    }


    private void reducirIdentacion() {
        int ultimoTabulador = this.identacion.lastIndexOf("\t");
        if (ultimoTabulador != -1) {
            this.identacion = this.identacion.substring(0, ultimoTabulador) + this.identacion.substring(ultimoTabulador + 1);
        }
    }

    private void aumentarIdentacion() {
        this.identacion += "\t";
    }

    private void comparar(Nodo n, String condicion) {
        if(TS.existeSimbolo(n.getIzq().getLexema())){
            this.getGet(n.getIzq().getLexema());
        }
        if(TS.existeSimbolo(n.getDer().getLexema())){
            this.getGet(n.getDer().getLexema());
        } 
        this.escribir(actual, "i32." + condicion);
    }

   private void seleccion(Nodo n) {
        Nodo cuerpo = n.getDer();  
        Nodo condicion = n.getIzq();  

        recorrer(condicion);

        escribir(actual, "(if");
        aumentarIdentacion();

        escribir(actual, "(then");
        aumentarIdentacion();
        recorrer(cuerpo.getIzq()); // Cuerpo del THEN
        reducirIdentacion();
        escribir(actual, ")");

        if (cuerpo.getDer() != null) {
            escribir(actual, "(else");
            aumentarIdentacion();
            recorrer(cuerpo.getDer());
            reducirIdentacion();
            escribir(actual, ")");
        }

        reducirIdentacion();
        escribir(actual, ")");
    }

    private void print(Nodo n) {
        String var = n.getIzq().getLexema();
        if (Objects.equals(TS.getUso(var), "cadena")) {
            Integer offset = cadenas.get(var);
            Integer length = var.length();
            escribir(actual, "i32.const " + offset);
            escribir(actual, "i32.const " + length);
            this.escribir(actual,"call $log");
        } else {
            getGet(var);
            this.escribir(actual, "call $console_log_i32");
        }
    }


    private void iteracion(Nodo n) {
        Nodo cuerpo = n.getIzq();
        Nodo condicion = n.getDer();

        int indiceActual = contadorEtiquetas++;
        String labelOut = "$loopOut_" + indiceActual;
        String labelIn = "$loopIn_" + indiceActual;

        this.escribir(actual, "(block " + labelOut);
        this.aumentarIdentacion();

        this.escribir(actual, "(loop " + labelIn);
        this.aumentarIdentacion();

        recorrer(cuerpo);

        recorrer(condicion);
        this.escribir(actual, "br_if " + labelIn);

        this.reducirIdentacion();
        this.escribir(actual, ")");
        this.reducirIdentacion();
        this.escribir(actual, ")");
    }

    private void puntero(Nodo n) {
        if (n.getIzq().getLexema().equals("trunc")) {
            escribir(actual, "f32.const " + n.getIzq().getIzq().getLexema());
            escribir(actual, "i32.trunc_f32_u");
            //enmascara para que sea de 16 bits
            escribir(actual, "i32.const 0xFFFF");
            escribir(actual, "i32.and");
            contadorAux++;
            this.escribir(varLocales, "(local $AUX" + contadorAux + " i32)");
            escribir(actual, "local.set $AUX" + contadorAux);
            escribir(actual, "local.get $AUX" + contadorAux);
        } else if(!TS.existeSimbolo(n.getIzq().getLexema())) { //significa que es un operador
            recorrer(n.getIzq());
        } else {
            getGet(n.getIzq().getLexema());
        }
        escribir(actual, "global.set $" +  n.getDer().getLexema());
    }
    public void retorno(Nodo n) {
        if (!TS.existeSimbolo(n.getIzq().getLexema())) {
            recorrer(n.getIzq());
        } else {
            getGet(n.getIzq().getLexema());
        }
        escribir(actual, "return");
    }

    private void cargarParametrosEnPila(Nodo nodoParam) {
        if (nodoParam == null) return;

        if (nodoParam.getLexema().equals("Params")) {
            cargarParametrosEnPila(nodoParam.getDer());
            cargarParametrosEnPila(nodoParam.getIzq());
        }
        else if (nodoParam.getLexema().equals("Param")) {
            cargarParametrosEnPila(nodoParam.getIzq());
        }

        else if (nodoParam.getLexema().equals("->")) {
            String nombreVariableGlobal = nodoParam.getDer().getLexema();
            escribir(actual, "global.get $" + nombreVariableGlobal);
        }
    }

    private void actualizarVariablesCVR(Nodo nodoParam) {
        if (nodoParam == null) return;

        if (nodoParam.getLexema().equals("Params") || nodoParam.getLexema().equals("Param")) {
            actualizarVariablesCVR(nodoParam.getIzq());
            actualizarVariablesCVR(nodoParam.getDer());
        }
        else if (nodoParam.getLexema().equals("->")) {

            String variableOriginal = nodoParam.getIzq().getLexema();
            String parametroFormal = nodoParam.getDer().getLexema();

            if (TS.esCVR(parametroFormal)) {
                escribir(actual, "global.get $" + parametroFormal); // Valor modificado dentro de la función
                escribir(actual, "global.set $" + variableOriginal);
            }
        }
    }
    private void cargarLista(Nodo n, List<Nodo> lista) {
        if (n == null) return;

        cargarLista(n.getIzq(), lista);
        cargarLista(n.getDer(), lista);

        String lex = n.getLexema();
        if (!lex.equals("ListaVar") && !lex.equals("ListaConst")) {
            lista.add(n); // AGREGAMOS EL NODO ENTERO
        }
    }

    private void asignacionMultiple(Nodo n){

        Nodo vars = n.getIzq();
        Nodo cons = n.getDer();

        List <Nodo> listVars = new ArrayList<Nodo>();
        this.cargarLista(vars, listVars);
        Collections.reverse(listVars);

        List <Nodo> listCons = new ArrayList<Nodo>();
        this.cargarLista(cons, listCons);
        Collections.reverse(listCons);

        int min = listVars.size();

        for (int i = 0; i < min; i++) {
            Nodo var = listVars.get(i);
            Nodo valor = listCons.get(i);

            generarAsignacionSimple(var, valor);
        }
    }
    private void generarAsignacionSimple(Nodo var, Nodo valor) {

        String nombreVar = var.getLexema();
        String valorConst = valor.getLexema();

        this.escribir(actual, "i32.const " + valorConst);
        this.escribir(actual, "global.set $" + nombreVar);
    }

    private void recursion(String error) {
        escribir(actual, "i32.eq");
        this.escribir(actual, "(if");
        this.aumentarIdentacion();
        this.escribir(actual,"(then");
        this.aumentarIdentacion();
        this.escribir(actual, "i32.const "+ erroresEj.getDir(error));
        this.escribir(actual, "i32.const "+ erroresEj.getSizeMsj(error));
        this.escribir(actual, "call $log");
        this.escribir(actual, "call $exit");
        this.escribir(actual, "unreachable");
        this.reducirIdentacion();
        this.escribir(actual,")");
        this.reducirIdentacion();
        this.escribir(actual,")");
    }

}

