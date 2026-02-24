package AnalizadorLexico;

import AnalizadorLexico.AccionesSemanticas.*;
import AnalizadorSintactico.Parser;
import TablaSimbolos.TablaSimbolos;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;


public class AnalizadorLexico {
    private TablaSimbolos TS;
    private Set<String> TPR;
    private static int linea=1;
    private static int conteoToken=0;

    private int idToken;
    private String tipoToken;

    private static AccionSemantica[][] matrizAS;
    private static Integer[][] matrizE;
    private String entrada;
    private String lexema; 
    private int estadoActual;
    private int indice;
    private boolean error;
    private File programa;
    private BufferedWriter tokensDevueltos;
    private StringBuilder tokensError;
    private boolean comentario;
    private String ultimoLexema;
    
    
    public AnalizadorLexico(String ruta, TablaSimbolos TS) {
        this.TS = TS;
        this.inicializarTPR();
        this.entrada = "";
        this.estadoActual = 0;
        this.indice = 0;
        this.error = false;
        matrizAS = this.inicializarMatrizAS();
        matrizE = this.inicializarMatrizEstados();
        idToken = 0;


        if (!ruta.endsWith(".txt")) {
            System.err.println("Error: Solo se aceptan archivos con extensión .txt");
            this.error = true;
            return;
        }
		this.programa = new File(ruta);
        try {
            this.entrada = new String(Files.readAllBytes(this.programa.toPath()));
        } catch (IOException e) {
            System.err.println("Error leyendo el archivo: " + e.getMessage());
            this.error = true;
        }

         try {
        tokensDevueltos = new BufferedWriter(new FileWriter("tokens.txt"));
        } catch (IOException e) {
            System.err.println("Error creando archivo de tokens: " + e.getMessage());
            this.error = true;
        }

        tokensError = new StringBuilder();

    }
    
    private Integer[][] inicializarMatrizEstados() {
        // llenar la matriz de estados
        matrizE = new Integer[][]{
            //    l   L   d  'U'  'I' 'F'  #   %   .   "  <   >   =    -  :   +    !  cc  \n  $ 'bl tab' ', _ ; ( ) { } * /' 
        /*  0 */ {14, 11,  1, -1, -1, -1,  8, -1,  3,  7, 12, 12, 13,  6, 15, -1, -1, -1,  0, -1,  0,           -1},
        /*  1 */ {-1, -1,  1,  2, -1, -1, -1, -1,  3, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,           -1},
        /*  2 */ {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,           -1},
        /*  3 */ {-1, -1,  4, -1, -1,  5, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,           -1},
        /*  4 */ {-1, -1,  4, -1, -1,  5, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,           -1},
        /*  5 */ {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,  4, -1,  4, -1, -1, -1, -1, -1,           -1},
        /*  6 */ {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,           -1},
        /*  7 */ { 7,  7,  7,  7,  7,  7,  7,  7,  7, -1,  7,  7,  7,  7,  7,  7,  7,  7,  0,  7,  7,            7},
        /*  8 */ {-1, -1, -1, -1, -1, -1,  9, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,           -1},
        /*  9 */ { 9,  9,  9,  9,  9,  9, 10,  9,  9,  9,  9,  9,  9,  9,  9,  9,  9,  9,  9,  9,  9,            9},
        /* 10 */ {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,  9, -1, -1, -1,           -1},
        /* 11 */ {-1, 11, 11, -1, -1, -1, -1, 11, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,           -1},
        /* 12 */ {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,           -1},
        /* 13 */ {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,           -1},
        /* 14 */ {14, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,           -1},
        /* 15 */ {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,           -1},
        };
        return matrizE;
    }
    private AccionSemantica[][] inicializarMatrizAS() {
        AccionSemantica AS1 = new AS1(this);
        AccionSemantica AS2 = new AS2(this);
        AccionSemantica AS3 = new AS3(this);
        AccionSemantica AS4 = new AS4(this);
        AccionSemantica AS5 = new AS5(this);
        AccionSemantica AS6 = new AS6(this);
        AccionSemantica AS7 = new AS7(this);
        AccionSemantica AS8 = new AS8(this);
        AccionSemantica AS9 = new AS9(this);
        AccionSemantica ASE = new ASE(this);
        AccionSemantica ASI = new ASI(this);
        AccionSemantica ASF = new ASF(this);


        // llenar la matriz de acciones semanticas
        matrizAS = new AccionSemantica[][]{
            //     l    L    d   'U'  'I'  'F'    #    %     .     "    <    >    =    -    :    +    !    cc   \n    $  'bl tab' ', _ ; ( ) { } * /' 
        /*  0 */ {AS1, AS1, AS1, ASE, ASE, ASE,  AS1, ASE,  AS1,  AS1, AS1, AS1, AS1, AS1, AS1,  AS9, ASE,  ASE, ASI, AS9,  ASI,          AS9},
        /*  1 */ {ASE, ASE, AS1, ASI, ASE, ASE,  ASE, ASE,  AS1,  ASE, ASE, ASE, ASE, ASE, ASE,  ASE, ASE,  ASE, ASE, ASE,  ASE,          ASE},
        /*  2 */ {ASE, ASE, ASE, ASE, AS2, ASE,  ASE, ASE,  ASE,  ASE, ASE, ASE, ASE, ASE, ASE,  ASE, ASE,  ASE, ASE, ASE,  ASE,          ASE},
        /*  3 */ {AS4, AS4, AS1, AS4, AS4, AS1,  AS4, AS4,  AS4,  AS4, AS4, AS4, AS4, AS4, AS4,  AS4, AS4,  AS4, AS4, AS4,  AS4,          AS4},
        /*  4 */ {AS4, AS4, AS1, AS4, AS4, AS1,  AS4, AS4,  AS4,  AS4, AS4, AS4, AS4, AS4, AS4,  AS4, AS4,  AS4, AS4, AS4,  AS4,          AS4},
        /*  5 */ {ASE, ASF, ASE, ASF, ASF, ASF,  ASE, ASE,  ASE,  ASE, ASE, ASE, ASE, AS1, ASE,  AS1, ASE,  ASE, ASE, ASE,  ASE,          ASE},
        /*  6 */ {AS8, AS8, AS8, AS8, AS8, AS8,  AS8, AS8,  AS8,  AS8, AS8, AS5, AS8, AS8, AS8,  AS8, AS8,  AS8, AS8, AS8,  AS8,          AS8},
        /*  7 */ {AS1, AS1, AS1, AS1, AS1, AS1,  AS1, AS1,  AS1,  AS3, AS1, AS1, AS1, AS1, AS1,  AS1, AS1,  AS1, AS1, AS1,  AS1,          AS1},
        /*  8 */ {ASE, ASE, ASE, ASE, ASE, ASE,  AS1, ASE,  ASE,  ASE, ASE, ASE, ASE, ASE, ASE,  ASE, ASE,  ASE, ASE, ASE,  ASE,          ASE},
        /*  9 */ {AS1, AS1, AS1, AS1, AS1, AS1,  AS1, AS1,  AS1,  AS1, AS1, AS1, AS1, AS1, AS1,  AS1, AS1,  AS1, AS1, AS1,  AS1,          AS1},
        /* 10 */ {AS1, AS1, AS1, AS1, AS1, AS1,  AS7, AS1,  AS1,  AS1, AS1, AS1, AS1, AS1, AS1,  AS1, AS1,  AS1, AS1, AS1,  AS1,          AS1},
        /* 11 */ {AS6, AS1, AS1, AS6, AS6, AS6,  AS6, AS1,  AS6,  AS6, AS6, AS6, AS6, AS6, AS6,  AS6, AS6,  AS6, AS6, AS6,  AS6,          AS6},
        /* 12 */ {AS8, AS8, AS8, AS8, AS8, AS8,  AS8, AS8,  AS8,  AS8, AS8, AS8, AS5, AS8, AS8,  AS8, AS8,  AS8, AS8, AS8,  AS8,          AS8},
        /* 13 */ {AS8, AS8, AS8, AS8, AS8, AS8,  AS8, AS8,  AS8,  AS8, AS8, AS8, AS5, AS8, AS8,  AS8, AS5,  AS8, AS8, AS8,  AS8,          AS8},
        /* 14 */ {AS1, AS8, AS8, AS8, AS8, AS8,  AS8, AS8,  AS8,  AS8, AS8, AS8, AS8, AS8, AS8,  AS8, AS8,  AS8, AS8, AS8,  AS8,          AS8},
        /* 15 */ {ASE, ASE, ASE, ASE, ASE, ASE,  ASE, ASE,  ASE,  ASE, ASE, ASE, AS5, ASE, ASE,  ASE, ASE,  ASE, ASE, ASE,  ASE,          ASE},
        };
        return matrizAS;
    }

    private void inicializarTPR() {
        // llenar la tabla de palabras reservadas
        this.TPR = new HashSet();
        TPR.add("if");
        TPR.add("else");
        TPR.add("endif");
        TPR.add("print");
        TPR.add("return");
        TPR.add("uint"); //2
        TPR.add("float"); //5
        TPR.add("while"); //14
        TPR.add("do"); //14
        TPR.add("trunc"); //31
        TPR.add("+");
        TPR.add("-");
        TPR.add("*");
        TPR.add("/");
        TPR.add("=");
        TPR.add(":=");
        TPR.add(">=");
        TPR.add("<=");
        TPR.add(">");
        TPR.add("<");
        TPR.add("==");
        TPR.add("=!");
        TPR.add("(");
        TPR.add(")");
        TPR.add("{");
        TPR.add("}");
        TPR.add("_");
        TPR.add(";");
        TPR.add("->");
        TPR.add("$");
        TPR.add("cv");
        TPR.add(",");
        TPR.add(".");
    }

    public int getColumna(char c) {
        if (Character.isLetter(c)) {
            if (Character.isLowerCase(c)) {
                return 0; // l
            } else {
                if (estadoActual == 0 || estadoActual == 11) {
                    return 1; // L
                } else {
                        return switch (c) {
                            case 'U' -> 3; // 'U'
                            case 'I' -> 4; // 'I'
                            case 'F' -> 5; // 'F'
                            default  -> 1; // L
                        };
                }
            }
        } else if (Character.isDigit(c)) {
            return 2; // d
        } else {
            return switch (c) {
                case '#' -> 6; // #
                case '%' -> 7; // %
                case '.' -> 8; // .
                case '"' -> 9; // "
                case '<' -> 10; // <
                case '>' -> 11; // >
                case '=' -> 12; // =
                case '-' -> 13; // -
                case ':' -> 14; // :
                case '+' -> 15; // +
                case '!' -> 16; // !
                case '\n' -> 18; // \n
                case '$' -> 19; // $
                case ' ', '\t' -> 20; // 'bl tab'
                case ',', '_', ';', '(', ')', '{', '}', '*', '/' -> 21; // varios
                default -> 17; // cc
            };
        }
    }

    public int yylex() {
        if (this.entrada == null || this.entrada.isEmpty()) {
            System.err.println("Error: El archivo está vacío o no se pudo leer.");
            return 0; // fin de archivo
        }

        while (!finArchivo()) {
            while (estadoActual != -1 && !finArchivo()) {
                char carActual = this.entrada.charAt(this.indice);

                if (carActual == '\r') { // Windows
                    this.indice++;
                    continue;
                }
                if (carActual == '\n') {
                    linea++;
                    //System.out.println("Linea: " + linea);
                }

                //System.out.println("Estado actual: " + estadoActual + ", Carácter actual: '" + carActual + "'");
                int col = getColumna(carActual);

                AccionSemantica accion = matrizAS[estadoActual][col];
                accion.ejecutar(carActual);

                estadoActual = matrizE[estadoActual][col];

                // avanzar solo si no es estado final
                if (estadoActual != -1) {
                    this.indice++;
                }
            }

            // si llegamos a un estado final, devolver el token
            if (estadoActual == -1) {
                if(comentario){
                    this.comentario = false;
                    estadoActual = 0;
                    lexema = "";
                    idToken = 0;
                    conteoToken++;
                    this.adelantarIndice();
                    continue;
                }
                int token = idToken;  // token reconocido
                //System.out.println("Lexema: " + lexema + "\nToken: " + token);
                // Guardar en archivo
                try {
                    tokensDevueltos.write(tipoToken + " '" + lexema + "'" + "\t\tToken: " + token + "\t\tLínea: " + linea );
                    tokensDevueltos.newLine();
                    tokensDevueltos.flush();  // asegura que se escriba inmediatamente
                } catch (IOException e) {
                    System.err.println("Error escribiendo token: " + e.getMessage());
                }

                if (idToken == Parser.IDENTIFICADOR || idToken == Parser.CADENA || idToken == Parser.CONSTANTE){
                    ultimoLexema = lexema;
                } else {
                    ultimoLexema = null;
                }

                // reinicio para siguiente token
                estadoActual = 0;
                lexema = "";
                idToken = 0;
                conteoToken++;
                this.adelantarIndice();
                return token;
            }
        //System.out.println("Tokens error: " + tokensError.toString());
        //System.out.println("Tokens devueltos: " + tokensDevueltos);
        }
        
        return 0; // fin de archivo
    }

    public boolean finArchivo() {
        return this.indice >= this.entrada.length();
    }

    public void setLexema(String lexema) {
        this.lexema = lexema;
    }
    public String getLexema() {
        return this.lexema;
    }
    public TablaSimbolos getTablaSimbolos() {
        return this.TS;
    }
    public int getIdToken() {
        //aca va el case q usa el parser
        return -1;
    }
    public void setIdToken(int id) {
        this.idToken = id;
    }
    public void retrocederIndice(){
        this.indice--;
    }
    public void adelantarIndice(){
        this.indice++;
    }
    public int getLinea() {
        return linea;
    }
    public boolean contieneTPR(String lexema) {
        return this.TPR.contains(lexema);
    }

    public void insertarTS(String lex, String tipo) {
        if (!TS.existeSimbolo(lex)) {
            TS.addSimbolo(lex, tipo);
            //System.out.println("Nuevo símbolo agregado a TS: " + lex);
        } else {
            //System.out.println("Símbolo ya existente en TS: " + lex);
            //TS.sumaCantidadSimbolo(lex);
        }
    }
    public void addError(String lexema, int linea, String error) {
        tokensError.append("Error léxico ").append(": '").append(error).append(" en linea ").append(linea).append(". Lexema: ").append(lexema).append("'\n");
        this.error = true; // Marca que hubo un error
    }

    public void setComentario(boolean b){ this.comentario = b; }

    public String getUltimoLexema(){
        return ultimoLexema;
    }

    public void setTipoToken(String tipoToken) {
        this.tipoToken= tipoToken;
    }

    public void guardarImprimirErrores() {
        try (BufferedWriter archivoEL = new BufferedWriter(new FileWriter("ErroresLexicos.txt"))) {
            if (!tokensError.isEmpty()) {
                archivoEL.write("------Errores Lexicos------");
                archivoEL.newLine();
                archivoEL.write(tokensError.toString());
                archivoEL.write("-----------------------------");
                archivoEL.newLine();
            }
            archivoEL.flush(); // Opcional: forza la escritura del buffer. Se llama automáticamente al cerrar.
            System.out.println("\n");
            try (Stream<String> stream = Files.lines(Paths.get("ErroresLexicos.txt"))) {
                stream.forEach(System.out::println); // Imprime cada línea en la consola.
            } catch (IOException e) {
                System.err.println("Error al leer el archivo para imprimirlo: " + e.getMessage());
            }
            System.out.println("\n");

        } catch (IOException e) {
            System.err.println("Error al escribir en el archivo '" + "ErroresLexicos.txt" + "': " + e.getMessage());
        }
    }
    public void imprimirProgramaEntrada(){
        System.out.println(entrada);
    }
}