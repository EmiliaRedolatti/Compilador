%{
  package AnalizadorSintactico;
    import java.io.*;
    import java.util.ArrayList;
    import java.io.BufferedWriter;
    import AnalizadorLexico.AnalizadorLexico;
    import TablaSimbolos.TablaSimbolos;
    import ArbolSintactico.ArbolSintactico;
    import ArbolSintactico.Nodo;
    import java.util.List;

    import java.util.ArrayDeque;
    import java.util.Deque;
%}

%left MAS GUION             /* + y - binarios, asociatividad izquierda */
%left ASTERISCO BARRA       /* * y /, asociatividad izquierda */
%right UMINUS               /* - unario, asociatividad derecha, MÁXIMA PRIORIDAD */

%token PESOS PARENTESIS_1 PARENTESIS_2 ASTERISCO MAS COMA GUION PUNTO BARRA DOS_PUNTOS PUNTO_COMA MENOR IGUAL MAYOR GUION_BAJO LLAVE_1 LLAVE_2 UINT FLOAT CADENA IDENTIFICADOR CONSTANTE PUNTERO MAYOR_IGUAL MENOR_IGUAL IGUAL_IGUAL DISTINTO ASIGNACION IF ELSE ENDIF PRINT RETURN WHILE DO TRUNC CV
%%

programa
    : IDENTIFICADOR LLAVE_1 sentencias LLAVE_2 { addEstructura("Programa", al.getLinea()); AS.setRaiz(AS.crearNodo($1.sval, null, (Nodo)$3.obj)); Arboles.add(0,new ArbolSintactico(AS.getRaiz()));}
    | LLAVE_1 sentencias LLAVE_2 {addErrorSintactico("Falta nombre del programa" , al.getLinea()); }
    | IDENTIFICADOR sentencias LLAVE_2 {addErrorSintactico("Falta llave de inicio" , al.getLinea()); }
    | IDENTIFICADOR LLAVE_1 sentencias {addErrorSintactico("Falta llave de cierre" , al.getLinea()); }
    | IDENTIFICADOR sentencias {addErrorSintactico("Falta llave de inicio y cierre" , al.getLinea()); }
    | error {addErrorSintactico("Error en la declaracion del programa" , al.getLinea()); }
    ;

sentencias
    : sentencias sentencia { $$.obj = AS.crearNodo("Sentencias", (Nodo)$1.obj, (Nodo)$2.obj); }
    | sentencia {$$.obj = (Nodo)$1.obj;}
    | error PUNTO_COMA
    ;

sentencia
    : sentencia_declarativa PUNTO_COMA { $$.obj = (Nodo)$1.obj; }
    | sentencia_ejecutable PUNTO_COMA { $$.obj = (Nodo)$1.obj; }
    //| error PUNTO_COMA { addErrorSintactico("Sentencia invalida", al.getLinea()); }
    | sentencia_error
    ;

sentencia_error
    : sentencia_declarativa error { addErrorSintactico("Falta punto y coma", al.getLinea()); }
    | sentencia_ejecutable  error { addErrorSintactico("Falta punto y coma", al.getLinea()); }
    ;

sentencia_declarativa
    : declaracion_variables { addEstructura("Sentencia declarativa", al.getLinea()); $$.obj = (Nodo)$1.obj;}
    | declaracion_funcion { addEstructura("Declaracion de funcion", al.getLinea()); $$.obj = (Nodo)$1.obj;}
    ;

declaracion_variables
    : tipo lista_variables_dec { $$.obj = (Nodo)$2.obj; }
    ;

lista_variables_dec
    : lista_variables_dec COMA variable {$$ = $1; $$.sval += "," + $3.sval; $$.obj = AS.crearNodo("ListaVarDec", (Nodo)$3.obj, (Nodo)$1.obj);  if (!TS.existeSimbolo($3.sval+ambito)) {TS.actualizarSimbolo($3.sval, ambito, "nombre variable", "");} else {addErrorSemantico("La variable " + $3.sval + " ya fue declarada");};}
    | variable { $$ = $1; $$.obj = (Nodo)AS.crearHoja($1.sval + ambito); if (!TS.existeSimbolo($1.sval+ambito)) {TS.actualizarSimbolo($1.sval, ambito, "nombre variable", "");} else {addErrorSemantico("La variable " + $1.sval + " ya fue declarada");};}
    | lista_variables_dec variable { addErrorSintactico("Falta la coma", al.getLinea()); }
    ;

tipo
    : UINT {$$.sval = "uint";}
    ;

lista_variables
    : lista_variables COMA variable {$$ = $1; $$.sval += "," + $3.sval; $$.obj = AS.crearNodo("ListaVar", (Nodo)$3.obj, (Nodo)$1.obj);}
    | variable { $$ = $1; $$.obj = (Nodo)AS.crearHoja($1.sval + ambito); }
    | lista_variables variable { addErrorSintactico("Falta la coma", al.getLinea()); }
    ;

declaracion_funcion
    : tipo IDENTIFICADOR { ambitoStack.push(ambito); ambito = ambito + ":" + $2.sval; if(TS.existeSimbolo($2.sval + ambito)) {
                                                                                            addErrorSemantico("No se pueden declarar varias funciones con el mismo nombre en el mismo ambito");
                                                                                    } else {
                                                                                        TS.actualizarSimbolo($2.sval, ambitoStack.peek(), "nombre funcion", "");
                                                                                    }; TS.marcarFuncionEnConstruccion($2.sval + ambitoStack.peek());} PARENTESIS_1 parametros_formales PARENTESIS_2 cuerpo_funcion { $$.obj = AS.crearHoja($2.sval + ambitoStack.peek());
                                                                                                                                                                 Arboles.add(0, new ArbolSintactico(AS.crearNodo($2.sval + ambitoStack.peek(), (Nodo)$5.obj, (Nodo)$7.obj)));
                                                                                                                                                                 TS.setCantidadParams($2.sval + ambitoStack.peek(), $5.sval);
                                                                                                                                                                 TS.desmarcarFuncion($2.sval + ambitoStack.peek());
                                                                                                                                                                 ambito = ambitoStack.pop();
                                                                                                                                                             }
    | tipo  PARENTESIS_1 parametros_formales PARENTESIS_2 cuerpo_funcion    { addErrorSintactico("Falta nombre de la funcion", al.getLinea()); }
    ;

parametros_formales
    : parametro_formal { $$ = $1; $$.obj = AS.crearNodo("ParamForm", (Nodo)$1.obj, null); }
    | parametros_formales COMA parametro_formal { $$ = $1; $$.sval = $1.sval + "," + $3.sval; $$.obj = AS.crearNodo("ParamsForms", (Nodo)$3.obj, (Nodo)$1.obj); }
    ;

parametro_formal
    : tipo IDENTIFICADOR { $$ = $2; $$.obj = AS.crearHoja($2.sval + ambito); TS.setTipo($2.sval, $1.sval); TS.actualizarSimbolo($2.sval, ambito, "nombre parametro", "CVR");}
    | CV tipo IDENTIFICADOR { $$ = $3; $$.obj = AS.crearHoja($3.sval + ambito); TS.setTipo($3.sval, $2.sval); TS.actualizarSimbolo($3.sval, ambito, "nombre parametro", "CV"); }
    | tipo error    { addErrorSintactico("Falta nombre del parametro formal", al.getLinea()); }
    | CV tipo { addErrorSintactico("Falta nombre del parametro formal", al.getLinea()); }
    | IDENTIFICADOR { addErrorSintactico("Falta tipo del parametro formal", al.getLinea()); }
    | CV IDENTIFICADOR  { addErrorSintactico("Falta tipo del parametro formal", al.getLinea()); }
    ;

cuerpo_funcion
    : LLAVE_1 sentencias retorno LLAVE_2 { $$.obj = AS.crearNodo("cuerpo funcion", (Nodo)$2.obj, (Nodo)$3.obj); }
    | LLAVE_1 sentencias LLAVE_2 { addErrorSintactico("Falta return" , al.getLinea()); }
    | sentencias LLAVE_2 { addErrorSintactico("Falta llave de inicio en funcion" , al.getLinea()); }
    | LLAVE_1 sentencias error { addErrorSintactico("Falta llave de cierre en funcion" , al.getLinea()); }
    ;

sentencia_ejecutable
    : asignacion
    | invocacion_funcion
    | condicion_if
    | print
    | do_while
    | lambda_expr
    ;

retorno
    : RETURN PARENTESIS_1 expresion PARENTESIS_2 PUNTO_COMA { addEstructura("Retorno", al.getLinea()); $$.obj = AS.crearNodo("Return", (Nodo)$3.obj, null); }
    | RETURN error { addErrorSintactico("Falta valor de retorno", al.getLinea()); }
    ;

asignacion
    : variable ASIGNACION expresion { addEstructura("Asignacion", al.getLinea()); $$.obj = AS.crearNodo(getNombre(ASIGNACION), (Nodo)$1.obj, (Nodo)$3.obj); String nom = TS.existeSimboloEnAmbitos($1.sval, ambito); if(nom == null)  { addErrorSemantico("Variable no declarada");} else { TS.restarCantidadSimbolo($1.sval); ((Nodo)$1.obj).setLexema(nom);};}
    | lista_variables IGUAL lista_constantes {controlarAsignacionMultiple($1.sval, $3.sval, ambito, (Nodo)$1.obj); addEstructura("Asignacion multiple", al.getLinea()); $$.obj = AS.crearNodo(getNombre(IGUAL), (Nodo)$1.obj, (Nodo)$3.obj); }
    ;

lista_constantes
    : constante {$$ = $1; $$.obj = $1.obj; }
    | lista_constantes COMA constante { $$ = $1; $$.obj = AS.crearNodo("ListaConst", (Nodo)$3.obj, (Nodo)$1.obj); $$.sval += "," + $3.sval; }
    | lista_constantes constante { addErrorSintactico("Falta coma en lista de constantes", al.getLinea());}
    | lista_constantes COMA error { addErrorSintactico("Solo se pueden asignar constantes en las asignaciones multiples", al.getLinea());}
    | error { addErrorSintactico("Solo se pueden asignar constantes en las asignaciones multiples", al.getLinea());}
    ;

constante
    : CONSTANTE { $$ = $1; $$.obj = AS.crearHoja($1.sval); if (!chequearTipoUint($1.sval)) { addErrorSemantico("No se puede operar con flotantes");};}
    | GUION CONSTANTE {if (chequearTipoUint($2.sval)) { cambiarTabla($2.sval);}; $$ = $2; $$.sval = "-" + $2.sval; addErrorSemantico("Tipo incompatible");}
    ;

invocacion_funcion
    : IDENTIFICADOR PARENTESIS_1 parametros_reales PARENTESIS_2 { addEstructura("Invocacion a funcion", al.getLinea());  String simbolo = $1.sval.split(":")[0]; String s = TS.existeSimboloEnAmbitos(simbolo, ambito);
                                                                                                                         if(s == null) {
                                                                                                                         addErrorSemantico("La funcion "  + simbolo + " no está declarada en el ambíto ");
                                                                                                                         } else {
                                                                                                                         TS.restarCantidadSimbolo(simbolo);
                                                                                                                         $1.sval = s;
                                                                                                                         }; if (!ambito.endsWith(":" + simbolo) ) {AS.corregirAmbitoEnArbol(simbolo, (Nodo)$3.obj);};
                                                                                                                         $$.obj = AS.crearNodo("InvocFunc", (Nodo)AS.crearHoja(s), (Nodo)$3.obj);  if (!TS.funcionEnConstruccion($1.sval)) { ckParam($1.sval, $3.sval);};}
    | PARENTESIS_1 parametros_reales PARENTESIS_2 { addErrorSintactico("Falta nombre de la funcion", al.getLinea());}
    ;

parametros_reales
    : parametro_real { $$ = $1; $$.obj = AS.crearNodo("Param", (Nodo)$1.obj, null); }
    | parametros_reales COMA parametro_real { $$ = $1; $$.sval = $1.sval + "," + $3.sval; $$.obj = AS.crearNodo("Params", (Nodo)$3.obj, (Nodo)$1.obj); }
    ;

parametro_real
    : expresion PUNTERO variable { $$.sval = $1.sval + "->" + $3.sval;  $$.obj = AS.crearNodo(getNombre(PUNTERO), (Nodo)$1.obj, (Nodo)$3.obj); }
    | trunc PUNTERO variable { $$.sval = $1.sval + "->" + $3.sval; $$.obj = AS.crearNodo(getNombre(PUNTERO), (Nodo)$1.obj, (Nodo)$3.obj); }
    | expresion PUNTERO { addErrorSintactico("Falta el parametro formal", al.getLinea()); }
    ;

trunc
    : TRUNC PARENTESIS_1 CONSTANTE PARENTESIS_2 {$$ = $3; chequearTipoFloat($3.sval); $$.obj = AS.crearNodo("trunc", AS.crearHoja($3.sval), null);}
    | TRUNC PARENTESIS_1 GUION CONSTANTE PARENTESIS_2 {chequearTipoFloat($4.sval); addErrorSemantico("No se puede convertir negativos"); }
    | trunc_error
    ;

trunc_error
    : TRUNC PARENTESIS_1 PARENTESIS_2 {addErrorSintactico("Falta la constante en trunc", al.getLinea());}
    | TRUNC PARENTESIS_1 CONSTANTE {chequearTipoFloat($3.sval); addErrorSintactico("Falta parentesis de cierre", al.getLinea()); }
    | TRUNC PARENTESIS_1 GUION CONSTANTE {chequearTipoFloat($4.sval); addErrorSintactico("Falta parentesis de apertura", al.getLinea());}
    | TRUNC GUION CONSTANTE PARENTESIS_2 {chequearTipoFloat($3.sval); addErrorSintactico("Falta parentesis de apertura", al.getLinea());}
    | TRUNC CONSTANTE PARENTESIS_2 {chequearTipoFloat($2.sval); addErrorSintactico("Falta parentesis de apertura", al.getLinea());}
    | TRUNC GUION CONSTANTE {chequearTipoFloat($3.sval); addErrorSintactico("Faltan ambos parentesis", al.getLinea());}
    | TRUNC CONSTANTE {chequearTipoFloat($2.sval); addErrorSintactico("Faltan ambos parentesis", al.getLinea());}
    ;

condicion_if
    : IF PARENTESIS_1 condicion PARENTESIS_2 bloque_sentencias ELSE bloque_sentencias ENDIF { addEstructura("Sentencia if", al.getLinea()); $$.obj = AS.crearNodo(getNombre(IF), (Nodo)$3.obj, AS.crearNodo("cuerpo", AS.crearNodo("then", (Nodo)$5.obj, null), AS.crearNodo("else", (Nodo)$7.obj, null))) ;}
    | IF PARENTESIS_1 condicion PARENTESIS_2 bloque_sentencias ENDIF { addEstructura("Sentencia if", al.getLinea()); $$.obj = AS.crearNodo(getNombre(IF), (Nodo)$3.obj, AS.crearNodo("cuerpo", AS.crearNodo("then", (Nodo)$5.obj, null), null)); }
    | condicion_if_error
    ;

condicion_if_error
    : IF condicion PARENTESIS_2 bloque_sentencias ELSE bloque_sentencias ENDIF   { addErrorSintactico("Falta parentesis de inicio", al.getLinea()); }
    | IF condicion PARENTESIS_2 bloque_sentencias ENDIF  { addErrorSintactico("Falta parentesis de inicio", al.getLinea()); }
    | IF PARENTESIS_1 condicion  bloque_sentencias ELSE bloque_sentencias ENDIF   { addErrorSintactico("Falta parentesis de cierre", al.getLinea()); }
    | IF PARENTESIS_1 condicion  bloque_sentencias ENDIF  { addErrorSintactico("Falta parentesis de cierre", al.getLinea()); }
    | IF condicion  bloque_sentencias ELSE bloque_sentencias ENDIF   { addErrorSintactico("Falta parentesis de inicio y cierre", al.getLinea()); }
    | IF condicion  bloque_sentencias ENDIF  { addErrorSintactico("Falta parentesis de inicio y cierre", al.getLinea()); }
    | IF PARENTESIS_1 condicion PARENTESIS_2 bloque_sentencias ELSE bloque_sentencias  { addErrorSintactico("Falta endif", al.getLinea()); }
    | IF PARENTESIS_1 condicion PARENTESIS_2 bloque_sentencias { addErrorSintactico("Falta endif", al.getLinea()); }
    | IF PARENTESIS_1 error PARENTESIS_2 bloque_sentencias ELSE bloque_sentencias ENDIF { addErrorSintactico("Mal declarada la condicion", al.getLinea()); }
    | IF PARENTESIS_1 error PARENTESIS_2 bloque_sentencias ENDIF { addErrorSintactico("Mal declarada la condicion", al.getLinea()); }
    ;

bloque_sentencias
     : LLAVE_1 sentencias_ejecutable LLAVE_2 { $$.obj = $2.obj;}
     | LLAVE_1  LLAVE_2  { addErrorSintactico("Falta contenido en el bloque", al.getLinea()); }
     ;

sentencias_ejecutable
     : sentencias_ejecutable sentencia_ejecutable PUNTO_COMA { $$.obj = AS.crearNodo("SentEjecutables", (Nodo)$1.obj, (Nodo)$2.obj);}
     | sentencia_ejecutable PUNTO_COMA { $$.obj = (Nodo)$1.obj; }
     | sentencias_ejecutable sentencia_ejecutable error { addErrorSintactico("Falta punto y coma", al.getLinea()); }
     | sentencia_ejecutable error { addErrorSintactico("Falta punto y coma", al.getLinea()); }
    ;

condicion
    : expresion operador_relacional expresion { $$.obj = AS.crearNodo("Cond", AS.crearNodo($2.sval, (Nodo)$1.obj, (Nodo)$3.obj), null);}
    ;

operador_relacional
    : MAYOR {$$.sval = getNombre(MAYOR);}
    | MENOR {$$.sval = getNombre(MENOR);}
    | IGUAL_IGUAL  {$$.sval = getNombre(IGUAL_IGUAL);}
    | DISTINTO  {$$.sval = getNombre(DISTINTO);}
    | MENOR_IGUAL  {$$.sval = getNombre(MENOR_IGUAL);}
    | MAYOR_IGUAL  {$$.sval = getNombre(MAYOR_IGUAL);}
    ;

print
    : PRINT PARENTESIS_1 CADENA PARENTESIS_2 { addEstructura("Sentencia print", al.getLinea()); $$.obj = AS.crearNodo("print", (Nodo)AS.crearHoja($3.sval), null); TS.setUso($3.sval, "cadena"); }
    | PRINT PARENTESIS_1 expresion PARENTESIS_2 { addEstructura("Sentencia print", al.getLinea()); $$.obj = AS.crearNodo("print", (Nodo)$3.obj, null); }
    | PRINT PARENTESIS_1  PARENTESIS_2  { addErrorSintactico("Falta argumento en el Print", al.getLinea()); }
    ;

do_while
    : DO bloque_sentencias WHILE PARENTESIS_1 condicion PARENTESIS_2 { addEstructura("Sentencia while", al.getLinea()); $$.obj = AS.crearNodo("while", AS.crearNodo("cuerpo", (Nodo)$2.obj, null), AS.crearNodo("Condicion", (Nodo)$5.obj, null)); }
    | do_while_error
    ;

do_while_error
    : DO bloque_sentencias WHILE condicion PARENTESIS_2 { addErrorSintactico("Falta parentesis de inicio", al.getLinea()); }
    | DO bloque_sentencias WHILE PARENTESIS_1 condicion { addErrorSintactico("Falta parentesis de cierre", al.getLinea()); }
    | DO bloque_sentencias WHILE  condicion { addErrorSintactico("Falta parentesis de inicio y cierre", al.getLinea()); }
    | DO  WHILE PARENTESIS_1 condicion PARENTESIS_2 { addErrorSintactico("Falta cuerpo del do", al.getLinea()); }
    | DO bloque_sentencias PARENTESIS_1 condicion PARENTESIS_2 { addErrorSintactico("Falta el while", al.getLinea()); }
    ;

lambda_expr
    : PARENTESIS_1 tipo IDENTIFICADOR { contL++; ambitoStack.push(ambito); ambito = ":LAMBDA"+contL; TS.actualizarSimbolo($3.sval, ":LAMBDA"+contL, "argumento lambda","");} PARENTESIS_2 LLAVE_1 sentencias_ejecutable LLAVE_2 PARENTESIS_1 id_const PARENTESIS_2 { addEstructura("Sentencia lambda", al.getLinea()); $$.obj = AS.crearNodo("Lambda", AS.crearNodo(getNombre(ASIGNACION), AS.crearHoja($3.sval + ":LAMBDA" + contL), (Nodo)$10.obj), (Nodo)$7.obj);
                                                                                                                                                                                                                                                                    TS.setTipo($3.sval, $2.sval); ambito = ambitoStack.pop();}
    ;

id_const
    : variable { $$ = $1; }
    | CONSTANTE { $$.obj = AS.crearHoja($1.sval); }
    ;

expresion
    : termino
    | expresion MAS termino  { $$.obj = AS.crearNodo(getNombre(MAS), (Nodo)$1.obj, (Nodo)$3.obj); }
    | expresion GUION termino  { $$.obj = AS.crearNodo(getNombre(GUION), (Nodo)$1.obj, (Nodo)$3.obj); }
    | MAS termino { addErrorSintactico("Falta operando del lado derecho", al.getLinea()); }
    | expresion MAS error { addErrorSintactico("Falta operando del lado izquierdo", al.getLinea()); }
    | expresion GUION error { addErrorSintactico("Falta operando del lado izquierdo", al.getLinea()); }
    ;

termino
    : factor
    | termino ASTERISCO factor  { $$.obj = AS.crearNodo(getNombre(ASTERISCO), (Nodo)$1.obj, (Nodo)$3.obj); }
    | termino BARRA factor  { $$.obj = AS.crearNodo(getNombre(BARRA), (Nodo)$1.obj, (Nodo)$3.obj); }
    | ASTERISCO factor { addErrorSintactico("Falta operando del lado derecho", al.getLinea()); }
    | BARRA factor { addErrorSintactico("Falta operando del lado derecho", al.getLinea()); }
    | termino ASTERISCO error { addErrorSintactico("Falta operando del lado izquierdo", al.getLinea()); }
    | termino BARRA error { addErrorSintactico("Falta operando del lado izquierdo", al.getLinea()); }
    ;

factor
    : variable { String nom = TS.existeSimboloEnAmbitos($1.sval, ambito); if(nom == null) { addErrorSemantico("La variable " + $1.sval + " no se encuentra declarada en el ambito "); } else { TS.restarCantidadSimbolo($1.sval); ((Nodo)$1.obj).setLexema(nom);}; }
    | CONSTANTE  { $$.obj = AS.crearHoja($1.sval); if(!chequearTipoUint($1.sval)) { addErrorSemantico("No se pueden realizar operaciones con flotantes");}; }
    | invocacion_funcion
    | GUION CONSTANTE %prec UMINUS {if (chequearTipoUint($2.sval)) { addErrorSintactico("No se puede tener enteros negativos", al.getLinea());} else { cambiarTabla($2.sval);}; $$.obj = AS.crearHoja(getNombre(GUION) + $2.sval + ambito);}
    ;

variable
    : IDENTIFICADOR { $$ = $1; $$.obj = AS.crearHoja($1.sval + ambito); }
    | IDENTIFICADOR PUNTO IDENTIFICADOR {$$ = $3; String funcKey = TS.existeSimboloEnAmbitos($1.sval, ambitoStack.peek());
                                                   if (funcKey == null) {
                                                       addErrorSemantico("No existe el ámbito '" + $1.sval + "'");
                                                   } else {
                                                   String claveVar = "";
                                                   if (funcKey.equals(":MAIN")) {
                                                        claveVar = $3.sval + funcKey;
                                                   } else {
                                                       String ambitoFunc = funcKey.substring(funcKey.indexOf(":"));
                                                       claveVar = $3.sval + ambitoFunc + ":" + $1.sval;
                                                   }
                                                   $$.obj = AS.crearHoja(claveVar);
                                                   $$.sval = $3.sval;
                                                   if (!TS.existeSimbolo(claveVar)) {
                                                        addErrorSemantico("La variable '" + $3.sval + "' no existe en el ámbito '" + $1.sval + "'");
                                                   }}}
    ;

%%

AnalizadorLexico al;
String errores;
String erroresSem;
String warnings;
TablaSimbolos TS;
ArbolSintactico AS;
List<ArbolSintactico> Arboles;
String ambito;
String old;
private Deque<String> ambitoStack;
int contL;

public Parser(AnalizadorLexico al, TablaSimbolos TS, ArbolSintactico AS) {
  this();
  this.al = al;
  this.errores = "";
  this.erroresSem = "";
  this.warnings = "";
  this.estructuras= "";
  this.TS = TS;
  this.AS = AS;
  this.ambito= ":MAIN";
  this.old="";
  this.Arboles = new ArrayList<ArbolSintactico>();
  imprimirArboles();
  this.contL = 0;

  ambitoStack = new ArrayDeque<>();

}

public int yylex() {
  int token = al.yylex();
  yylval = new ParserVal();
  yylval.sval = al.getUltimoLexema();

  return token;
}

public void yyerror(String msg) {
    System.err.println(msg);
}


public void addErrorSintactico(String msg, int linea) {
  //System.out.print("Error sintactico en linea: " + linea + ": " + msg + "\n");
  errores = errores + "Error sintactico en linea: " + linea + ": " + msg + "\n";
}

public void addErrorSemantico(String msg) {
  //System.out.print("Error sintactico en linea: " + linea + ": " + msg + "\n");
  erroresSem = erroresSem + "Error semantico en linea: " + al.getLinea() + ": " + msg + "\n";
}


public void cambiarTabla (String simboloPos){
  String negativo = "-" + simboloPos;
  if (TS.existeSimbolo(negativo)){
    TS.sumaCantidadSimbolo(negativo);
  } else {
    TS.addSimbolo(negativo, "float");
  }
  TS.restarCantidadSimbolo(simboloPos);
}

public boolean chequearTipoUint (String simbolo){
  if (TS.getTipoSimbolo(simbolo) == "uint"){
    return true;
  }
  return false;
}
public boolean chequearTipoFloat (String simbolo) {
    if (TS.getTipoSimbolo(simbolo) != "float"){
        addErrorSintactico("El argumento de trunc debe ser un float", al.getLinea());
        return false;
      }
    return true;
}

public void controlarAsignacionMultiple(String listaVariables, String listaConstantes, String ambit, Nodo nodoAsignacion) {
    if (listaVariables == null || listaConstantes == null) {
        return; // No se puede hacer la comparación, así que salimos.
    }

    // Dividimos cada string en un array usando la coma como separador.
    String[] variables = listaVariables.split(",");
    String[] constantes = listaConstantes.split(",");

    // Obtenemos la cantidad de elementos contando el tamaño de cada array.
    int numVariables = variables.length;
    int numConstantes = constantes.length;

    // Comparamos las cantidades.
    if (numVariables > numConstantes) {
        addErrorSintactico("Asignación inválida: hay más variables que constantes", al.getLinea());
    }
    if (numVariables < numConstantes) {
        warnings = warnings + "Warning en linea " + al.getLinea() + ": " + "Hay mas constantes que variables, se perderan valores" + "\n";
    }
    for (int i=0; i<numVariables; i++) {
          String var = variables[i].trim();
        String s = TS.existeSimboloEnAmbitos(var, ambit);
        if (s == null) {
            addErrorSemantico("Varible no definida en el ámbito: " + var);
        }
        else {
            TS.restarCantidadSimbolo(variables[i]); //var?
            AS.reemplazarVariableEnArbol(nodoAsignacion, var, s);
        }
    }
}


public void guardarErrores(){
    try (BufferedWriter archivo = new BufferedWriter(new FileWriter("ErroresSS.txt"))) {
        if (!errores.isEmpty()) {
            archivo.write("------Errores Sintacticos------");
            archivo.newLine();
            archivo.write(errores.toString());
            archivo.write("-----------------------------");
            archivo.newLine();
        }
        if (!erroresSem.isEmpty()) {
            archivo.write("------Errores Semanticos------");
            archivo.newLine();
            archivo.write(erroresSem.toString());
            archivo.write("-----------------------------");
            archivo.newLine();
        }
        archivo.flush();
        System.out.println("\n");
    } catch (IOException e) {
            throw new RuntimeException(e);
    }
}
public void imprimirErroresSintacticos() {
    if (!errores.isEmpty()) {
        System.out.println("\n------Errores Sintacticos------");
        System.out.println(errores);
    }
     if (!warnings.isEmpty()) {
        System.out.println("\n------Warnings------");
        System.out.println(warnings);
    }
    if (!erroresSem.isEmpty()) {
         System.out.println("\n------Errores Semanticos------");
         System.out.println(erroresSem);
     }
}

String estructuras;
public void addEstructura(String msg, int linea) {
    estructuras = estructuras + msg + ": linea " + linea + "\n";
}

public void imprimirEstructuras() {
    System.out.println(estructuras);
}

public static String getNombre(int numero) {
    switch (numero) {
        case YYERRCODE: return "YYERRCODE";
        case IDENTIFICADOR: return "identificador";
        case CONSTANTE: return "constante";
        case MAYOR_IGUAL: return ">=";
        case MENOR_IGUAL: return "<=";
        case ASIGNACION: return ":=";
        case DISTINTO: return "!=";
        case IF: return "if";
        case ELSE: return "else";
        case ENDIF: return "endif";
        case RETURN: return "return";
        case PRINT: return "print";
        case DO: return "do";
        case WHILE: return "while";
        case TRUNC: return "trunc";
        case CV: return "cv";
        case MAS: return "+";
        case GUION: return "-";
        case ASTERISCO: return "*";
        case BARRA: return "/";
        case MENOR: return "<";
        case MAYOR: return ">";
        case IGUAL: return "=";
        case PUNTERO: return "->";
        case IGUAL_IGUAL: return "==";
        default:
            // Si el número está en el rango ASCII (0-255), convierte a carácter
            if (numero >= 0 && numero <= 255) {
            	char num = (char) numero;
                return String.valueOf(num);
            } else {
                return null;
            }
    }
}

public void imprimirArboles(){
    for (ArbolSintactico n: Arboles) {
        n.imprimirArbolBonito(n.getRaiz(),"", true);
    }
}
public List<ArbolSintactico> getArboles(){
    return new ArrayList(Arboles);
}
public void checkearFuncionAmbito(String simbolo) {
    String s = TS.existeSimboloEnAmbitos(simbolo, ambito);
    if(s == null) {
        addErrorSemantico("La funcion "  + simbolo+ " no está declarada en el ambíto ");
    } else {
        TS.restarCantidadSimbolo(simbolo);

    }
}

public void ckParam(String funcion, String parametros) {

     if (parametros == null ) {
                return; // No se puede hacer la comparación, así que salimos.
            }

        // Dividimos cada string en un array usando la coma como separador.
        String[] params = parametros.split(",");

     String nombreFuncion = funcion.split(":")[0];



     if (params.length == TS.getCantidadParametros(funcion)) {
        for (int i = 0; i < params.length; i++){
        String[] paramR = params[i].split("->");
            if (!TS.existeSimbolo(paramR[1] + ambito + ":" + nombreFuncion)) {
                addErrorSemantico("Parametro invalido " + params[i]);
                return;
            } else {
                if (TS.esCVR(paramR[1]+ ambito + ":" + nombreFuncion)) {
                    if ( paramR[0].matches("\\d+") || paramR[0].matches(".[+\\-/].*") || paramR[0].matches("[+-]?\\d+(\\.\\d+)?")) {
                        addErrorSemantico("En la funcion "+ nombreFuncion + " se espera un l-value, no se pueden pasar por CVR expresiones y/o constantes: " + paramR[0]);
                    }
                }
            TS.restarCantidadSimbolo(paramR[1]);
            }
        }
     } else {
        addErrorSemantico("La cantidad de parametros no coincide con los de la funcion");
     }
}

