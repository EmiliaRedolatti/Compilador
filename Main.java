
import AnalizadorLexico.AnalizadorLexico;
import AnalizadorSintactico.Parser;
import ArbolSintactico.ArbolSintactico;
import GeneradorCodigo.GeneradorCodigo;
import TablaSimbolos.TablaSimbolos;
import java.util.List;

import java.util.ArrayList;


public class Main {
    public static void main(String[] args) {

        if (args.length == 0) {
            System.out.println("Por favor, ingrese el nombre del archivo a analizar.");
            System.exit(1);
        }

        TablaSimbolos TS = new TablaSimbolos();
        ArbolSintactico AS = new ArbolSintactico();
        String prueba = args[0];
        String ruta = "src/codes/" + prueba;
        AnalizadorLexico al = new AnalizadorLexico(ruta, TS);
        Parser parser = new Parser(al, TS, AS);
        parser.run();
        al.imprimirProgramaEntrada();
        al.guardarImprimirErrores();
        parser.imprimirErroresSintacticos();
        //TS.guardarImprimirTS();

        //parser.imprimirEstructuras();
        ArrayList<ArbolSintactico> Arboles = (ArrayList<ArbolSintactico>) parser.getArboles();
        //AS.imprimirArbolBonito(AS.getRaiz(), "", true);
        parser.imprimirArboles();
        parser.guardarErrores();
        GeneradorCodigo GC = new GeneradorCodigo(Arboles, TS);
        GC.generarCodigo();
    }

}