//### This file created by BYACC 1.8(/Java extension  1.15)
//### Java capabilities added 7 Jan 97, Bob Jamison
//### Updated : 27 Nov 97  -- Bob Jamison, Joe Nieten
//###           01 Jan 98  -- Bob Jamison -- fixed generic semantic constructor
//###           01 Jun 99  -- Bob Jamison -- added Runnable support
//###           06 Aug 00  -- Bob Jamison -- made state variables class-global
//###           03 Jan 01  -- Bob Jamison -- improved flags, tracing
//###           16 May 01  -- Bob Jamison -- added custom stack sizing
//###           04 Mar 02  -- Yuval Oren  -- improved java performance, added options
//###           14 Mar 02  -- Tomas Hurka -- -d support, static initializer workaround
//### Please send bug reports to tom@hukatronic.cz
//### static char yysccsid[] = "@(#)yaccpar	1.8 (Berkeley) 01/20/90";






//#line 2 "gramatica.y"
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
//#line 30 "Parser.java"




public class Parser
{

boolean yydebug;        //do I want debug output?
int yynerrs;            //number of errors so far
int yyerrflag;          //was there an error?
int yychar;             //the current working character

//########## MESSAGES ##########
//###############################################################
// method: debug
//###############################################################
void debug(String msg)
{
  if (yydebug)
    System.out.println(msg);
}

//########## STATE STACK ##########
final static int YYSTACKSIZE = 500;  //maximum stack size
int statestk[] = new int[YYSTACKSIZE]; //state stack
int stateptr;
int stateptrmax;                     //highest index of stackptr
int statemax;                        //state when highest index reached
//###############################################################
// methods: state stack push,pop,drop,peek
//###############################################################
final void state_push(int state)
{
  try {
		stateptr++;
		statestk[stateptr]=state;
	 }
	 catch (ArrayIndexOutOfBoundsException e) {
     int oldsize = statestk.length;
     int newsize = oldsize * 2;
     int[] newstack = new int[newsize];
     System.arraycopy(statestk,0,newstack,0,oldsize);
     statestk = newstack;
     statestk[stateptr]=state;
  }
}
final int state_pop()
{
  return statestk[stateptr--];
}
final void state_drop(int cnt)
{
  stateptr -= cnt; 
}
final int state_peek(int relative)
{
  return statestk[stateptr-relative];
}
//###############################################################
// method: init_stacks : allocate and prepare stacks
//###############################################################
final boolean init_stacks()
{
  stateptr = -1;
  val_init();
  return true;
}
//###############################################################
// method: dump_stacks : show n levels of the stacks
//###############################################################
void dump_stacks(int count)
{
int i;
  System.out.println("=index==state====value=     s:"+stateptr+"  v:"+valptr);
  for (i=0;i<count;i++)
    System.out.println(" "+i+"    "+statestk[i]+"      "+valstk[i]);
  System.out.println("======================");
}


//########## SEMANTIC VALUES ##########
//public class ParserVal is defined in ParserVal.java


String   yytext;//user variable to return contextual strings
ParserVal yyval; //used to return semantic vals from action routines
ParserVal yylval;//the 'lval' (result) I got from yylex()
ParserVal valstk[];
int valptr;
//###############################################################
// methods: value stack push,pop,drop,peek.
//###############################################################
void val_init()
{
  valstk=new ParserVal[YYSTACKSIZE];
  yyval=new ParserVal();
  yylval=new ParserVal();
  valptr=-1;
}
void val_push(ParserVal val)
{
  if (valptr>=YYSTACKSIZE)
    return;
  valstk[++valptr]=val;
}
ParserVal val_pop()
{
  if (valptr<0)
    return new ParserVal();
  return valstk[valptr--];
}
void val_drop(int cnt)
{
int ptr;
  ptr=valptr-cnt;
  if (ptr<0)
    return;
  valptr = ptr;
}
ParserVal val_peek(int relative)
{
int ptr;
  ptr=valptr-relative;
  if (ptr<0)
    return new ParserVal();
  return valstk[ptr];
}
final ParserVal dup_yyval(ParserVal val)
{
  ParserVal dup = new ParserVal();
  dup.ival = val.ival;
  dup.dval = val.dval;
  dup.sval = val.sval;
  dup.obj = val.obj;
  return dup;
}
//#### end semantic value section ####
public final static short MAS=257;
public final static short GUION=258;
public final static short ASTERISCO=259;
public final static short BARRA=260;
public final static short UMINUS=261;
public final static short PESOS=262;
public final static short PARENTESIS_1=263;
public final static short PARENTESIS_2=264;
public final static short COMA=265;
public final static short PUNTO=266;
public final static short DOS_PUNTOS=267;
public final static short PUNTO_COMA=268;
public final static short MENOR=269;
public final static short IGUAL=270;
public final static short MAYOR=271;
public final static short GUION_BAJO=272;
public final static short LLAVE_1=273;
public final static short LLAVE_2=274;
public final static short UINT=275;
public final static short FLOAT=276;
public final static short CADENA=277;
public final static short IDENTIFICADOR=278;
public final static short CONSTANTE=279;
public final static short PUNTERO=280;
public final static short MAYOR_IGUAL=281;
public final static short MENOR_IGUAL=282;
public final static short IGUAL_IGUAL=283;
public final static short DISTINTO=284;
public final static short ASIGNACION=285;
public final static short IF=286;
public final static short ELSE=287;
public final static short ENDIF=288;
public final static short PRINT=289;
public final static short RETURN=290;
public final static short WHILE=291;
public final static short DO=292;
public final static short TRUNC=293;
public final static short CV=294;
public final static short YYERRCODE=256;
final static short yylhs[] = {                           -1,
    0,    0,    0,    0,    0,    0,    1,    1,    1,    2,
    2,    2,    5,    5,    3,    3,    6,    9,    9,    9,
    8,   11,   11,   11,   12,    7,    7,   13,   13,   15,
   15,   15,   15,   15,   15,   14,   14,   14,   14,    4,
    4,    4,    4,    4,    4,   16,   16,   17,   17,   24,
   24,   24,   24,   24,   25,   25,   18,   18,   26,   26,
   27,   27,   27,   28,   28,   28,   29,   29,   29,   29,
   29,   29,   29,   19,   19,   19,   32,   32,   32,   32,
   32,   32,   32,   32,   32,   32,   31,   31,   33,   33,
   33,   33,   30,   34,   34,   34,   34,   34,   34,   20,
   20,   20,   21,   21,   35,   35,   35,   35,   35,   36,
   22,   37,   37,   23,   23,   23,   23,   23,   23,   38,
   38,   38,   38,   38,   38,   38,   39,   39,   39,   39,
   10,   10,
};
final static short yylen[] = {                            2,
    4,    3,    3,    3,    2,    1,    2,    1,    2,    2,
    2,    1,    2,    2,    1,    1,    2,    3,    1,    2,
    1,    3,    1,    2,    0,    7,    5,    1,    3,    2,
    3,    2,    2,    1,    2,    4,    3,    2,    3,    1,
    1,    1,    1,    1,    1,    5,    2,    3,    3,    1,
    3,    2,    3,    1,    1,    2,    4,    3,    1,    3,
    3,    3,    2,    4,    5,    1,    3,    3,    4,    4,
    3,    3,    2,    8,    6,    1,    7,    5,    7,    5,
    6,    4,    7,    5,    8,    6,    3,    2,    3,    2,
    3,    2,    3,    1,    1,    1,    1,    1,    1,    4,
    4,    3,    6,    1,    5,    5,    4,    5,    5,    0,
   11,    1,    1,    1,    3,    3,    2,    3,    3,    1,
    3,    3,    2,    2,    3,    3,    1,    1,    1,    2,
    1,    3,
};
final static short yydefred[] = {                         0,
    6,    0,    0,    0,    0,    0,   21,    0,    0,    0,
    0,    0,    8,    0,    0,   12,   15,   16,    0,    0,
    0,   40,   41,   42,   43,   44,   45,   76,  104,    0,
    0,    9,    0,    0,    0,    0,    0,  128,    0,    0,
  127,  129,    0,    0,   59,    0,   66,    0,  120,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    2,    7,
   13,   10,   14,   11,    0,    0,    0,   19,    0,    0,
    0,    0,   24,    0,    3,    0,  130,  123,  124,    0,
    0,    0,  110,    0,    0,    0,   58,    0,    0,    0,
    0,    0,  132,    0,    0,    0,   95,   94,   99,   98,
   96,   97,    0,    0,    0,  102,    0,    0,   88,    0,
    0,    0,    0,    0,   34,    0,    0,    0,   28,    0,
    0,   20,    0,   22,   54,    0,   55,    0,   50,    1,
    0,    0,   67,    0,   71,    0,  118,    0,  119,    0,
   61,   60,   62,  125,  121,  126,  122,   57,    0,    0,
    0,    0,    0,    0,   82,  100,  101,   92,   90,   87,
    0,    0,    0,    0,    0,   35,    0,   32,   30,    0,
    0,    0,   18,   56,    0,   52,   70,    0,   64,    0,
    0,    0,    0,   80,    0,   78,    0,   91,   89,  108,
  109,    0,  105,   31,    0,    0,   27,   29,    0,   53,
   51,   65,    0,    0,   86,    0,   75,    0,    0,   81,
  103,    0,   38,    0,    0,    0,    0,   79,   77,   39,
   37,    0,    0,   26,    0,   85,   74,   47,    0,   36,
    0,    0,  113,  112,    0,    0,  111,   46,
};
final static short yydgoto[] = {                          4,
  196,   13,   14,   15,   16,   17,   18,   19,   67,   41,
   21,  120,  118,  197,  119,  223,   22,   42,   24,   25,
   26,   27,   43,  128,  129,   44,   45,   46,   47,   54,
   58,   28,  111,  103,   29,  136,  235,   48,   49,
};
final static short yysindex[] = {                      -179,
    0,  -22,  -54,    0, -238, -135,    0,   81, -112, -219,
 -242, -222,    0, -182, -127,    0,    0,    0, -223, -239,
  -82,    0,    0,    0,    0,    0,    0,    0,    0,  -22,
   27,    0,  257, -169,  -19,  -19,  -32,    0,  -99, -147,
    0,    0, -165, -163,    0, -142,    0,  -98,    0,  -32,
 -118, -124,  195, -207,  226,   46, -121, -254,    0,    0,
    0,    0,    0,    0,  -13,  -96, -227,    0,  234, -102,
 -243,  -96,    0,   29,    0,  -98,    0,    0,    0,  -94,
   50,  -77,    0, -236,  209, -102,    0,  -32, -102, -175,
  -79,   85,    0,  -69,  175, -191,    0,    0,    0,    0,
    0,    0,  234,  -67,   91,    0,  -56,  112,    0, -119,
   65,  234,  234,  251,    0,   88, -231,  135,    0,  -40,
 -102,    0,  154,    0,    0,  -42,    0, -167,    0,    0,
  -15,  -28,    0,    4,    0,   12,    0,  -98,    0,  -98,
    0,    0,    0,    0,    0,    0,    0,    0,  -67,  -67,
  134,  154,  155,  -67,    0,    0,    0,    0,    0,    0,
  -38,   14,   23,  -32,   42,    0,  -21,    0,    0,  -23,
  -13,  -13,    0,    0, -161,    0,    0,   63,    0,   18,
  173,  183,  -67,    0,  -67,    0,   22,    0,    0,    0,
    0,   69,    0,    0,  -22,   48,    0,    0,  198,    0,
    0,    0, -178,  -67,    0,  -67,    0,   43,   54,    0,
    0, -100,    0,  -23,   67,   77,   83,    0,    0,    0,
    0, -136,  100,    0,  117,    0,    0,    0,  234,    0,
  196,  133,    0,    0,  128,  127,    0,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,   15,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,   47,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  401,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,  104,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,  -20,  -14,    0,    0,    0,
    0,  263,    0,  413,    0,  125,    0,    0,    0,    0,
    0,  136,    0,    0,    0,  216,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,   21,    0,    0,    0,    0,   26,    0,    0,
  138,    0,    0,  140,    0,    0,    0,  146,    0,  167,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  -53,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,   80,    0,  231,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,  157,    0,    0,
    0,   90,    0,    0,    0,    0,    0,    0,    0,    0,
    0,   96,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,   99,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,
};
final static short yygindex[] = {                         0,
    9,   -5,    0,  -50,    0,    0,    0,   10,    0,   -2,
    0,    0,  262,  225,  270,    0,    0,    2,    0,    0,
    0,    0,   -7,    0, -125,  395,  366,    0,    0,  -34,
  -33,    0,  279,    0,    0,    0,    0,  -25,   -1,
};
final static int YYTABLESIZE=541;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         20,
   20,   53,  176,   23,   23,  110,   60,   76,  113,   20,
   12,   31,  125,   23,  126,   40,   68,   96,   73,  137,
  105,   34,   35,   36,  168,   60,   37,   20,   20,   32,
   56,   23,   23,   78,   79,  127,  114,  121,   74,   65,
    6,    8,   38,   55,   95,   69,  169,  108,   57,  201,
   72,   59,    7,   20,   66,    8,  104,   23,  138,  140,
  161,  123,  151,    9,  122,   56,   10,  124,   60,   11,
  153,   20,  150,   61,  117,   23,    1,  162,  163,  165,
  144,   56,   34,  141,    6,   62,  143,   37,  145,  147,
  126,   84,   85,    2,  200,  152,  126,  175,    3,    8,
   87,   88,    8,   38,   53,   53,   53,    9,   20,   77,
   10,  127,   23,   11,   86,  181,  182,  127,  173,  228,
  187,   33,   34,   35,   36,  167,  229,   37,   63,  192,
   83,   94,   33,   34,   35,   36,  158,   89,   37,    7,
   64,  112,    8,   38,   33,   34,   35,   36,  159,  208,
   52,  209,  110,    8,   38,  220,   95,   39,   80,   93,
   90,   91,    6,   81,  161,    8,   38,   20,   39,   51,
  216,   23,  217,  221,    7,   72,  146,    8,   34,   82,
  117,  117,   70,   37,  131,    9,  135,   71,   10,  222,
   60,   11,   20,   20,  149,   72,   23,   23,    8,   38,
   20,    5,   93,  212,   23,   56,   60,  156,    6,   20,
   93,   20,   20,   23,   93,   23,   23,  188,   30,   93,
    7,  232,  172,    8,   33,   34,   35,   36,  234,  189,
   37,    9,    5,    5,   10,  131,  174,   11,   34,    6,
    6,   17,   25,   37,  131,    8,   38,  131,  177,  195,
  178,    7,    7,   17,    8,    8,  194,  131,    8,   38,
   39,    7,    9,    9,  115,   10,   10,  179,   11,   11,
  131,  131,  131,  131,  131,  180,   48,  190,  131,  131,
  116,   49,  131,  131,  131,  131,  191,  131,   48,    6,
  203,    6,  131,   49,  131,  131,  131,  131,  131,  131,
   75,    7,  130,    7,    8,  193,    8,  132,    6,  210,
    6,   23,    9,  133,    9,   10,   23,   10,   11,  109,
   11,  213,    7,    8,   23,    8,  202,    6,  134,    6,
  218,    9,  211,    9,   10,  107,   10,   11,  160,   11,
  225,  219,    8,   50,    8,   84,   51,  107,  148,   88,
    9,  106,    9,   10,   83,   10,   11,   84,   11,  114,
  114,  114,    7,  106,  226,  166,   83,  114,   84,   85,
  227,  114,  114,  230,  114,  157,  114,  154,  155,  231,
  117,  117,  117,  114,  114,  114,  114,  114,  117,   84,
   85,  237,  117,  117,  238,  117,  236,  117,  170,  171,
    5,  115,  115,  115,  117,  117,  117,  117,  117,  115,
   84,   85,    4,  115,  115,   73,  115,   72,  115,   68,
  183,  184,  116,  116,  116,  115,  115,  115,  115,  115,
  116,   84,   85,  199,  116,  116,   69,  116,  224,  116,
  198,  185,  186,   97,   92,   98,  116,  116,  116,  116,
  116,   84,   85,  142,   86,   99,  100,  101,  102,  204,
  205,  214,  171,   97,  139,   98,   34,   35,   36,  206,
  207,   37,    0,   72,  233,   99,  100,  101,  102,   63,
   63,  215,   33,   34,   35,   36,    8,   38,   37,  106,
   33,   34,   35,   36,   33,   33,   37,    0,    0,    0,
    0,    0,  107,    8,   38,    0,    0,   33,   34,   35,
   36,    8,   38,  164,   34,   35,   36,    0,  131,   37,
    0,    0,    0,    0,    0,    0,  131,  131,    8,   38,
  131,    0,  131,    0,    8,   38,    0,    0,    0,    0,
  131,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                          2,
    3,    9,  128,    2,    3,   56,   12,   33,  263,   12,
    2,    3,  256,   12,  258,    6,   19,   52,   21,  256,
   54,  258,  259,  260,  256,   31,  263,   30,   31,  268,
  273,   30,   31,   35,   36,  279,  291,  265,   30,  263,
  263,  278,  279,  263,   52,  285,  278,   55,  291,  175,
  278,  274,  275,   56,  278,  278,  264,   56,   84,   85,
  111,   69,   96,  286,   67,  273,  289,   70,   74,  292,
  104,   74,  264,  256,   65,   74,  256,  112,  113,  114,
  256,  273,  258,   86,  263,  268,   89,  263,   90,   91,
  258,  257,  258,  273,  256,  103,  258,  265,  278,  278,
  264,  265,  278,  279,  112,  113,  114,  286,  111,  279,
  289,  279,  111,  292,  280,  149,  150,  279,  121,  256,
  154,  257,  258,  259,  260,  116,  263,  263,  256,  164,
  278,  256,  257,  258,  259,  260,  256,  280,  263,  275,
  268,  263,  278,  279,  257,  258,  259,  260,  268,  183,
  263,  185,  203,  278,  279,  256,  164,  293,  258,  278,
  259,  260,  263,  263,  215,  278,  279,  170,  293,  266,
  204,  170,  206,  274,  275,  278,  256,  278,  258,  279,
  171,  172,  265,  263,  279,  286,  264,  270,  289,  290,
  196,  292,  195,  196,  264,  278,  195,  196,  278,  279,
  203,  256,  256,  195,  203,  273,  212,  264,  263,  212,
  264,  214,  215,  212,  268,  214,  215,  256,  273,  273,
  275,  229,  263,  278,  257,  258,  259,  260,  231,  268,
  263,  286,  256,  256,  289,  256,  279,  292,  258,  263,
  263,  256,  263,  263,  265,  278,  279,  268,  264,  273,
  279,  275,  275,  268,  278,  278,  278,  278,  278,  279,
  293,  275,  286,  286,  278,  289,  289,  264,  292,  292,
  256,  257,  258,  259,  260,  264,  256,  264,  264,  265,
  294,  256,  268,  269,  270,  271,  264,  273,  268,  263,
  273,  263,  278,  268,  280,  281,  282,  283,  284,  285,
  274,  275,  274,  275,  278,  264,  278,  258,  263,  288,
  263,  265,  286,  264,  286,  289,  270,  289,  292,  274,
  292,  274,  275,  278,  278,  278,  264,  263,  279,  263,
  288,  286,  264,  286,  289,  256,  289,  292,  274,  292,
  274,  288,  278,  263,  278,  256,  266,  268,  264,  265,
  286,  256,  286,  289,  256,  289,  292,  268,  292,  256,
  257,  258,  275,  268,  288,  278,  268,  264,  257,  258,
  288,  268,  269,  274,  271,  264,  273,  287,  288,  263,
  256,  257,  258,  280,  281,  282,  283,  284,  264,  257,
  258,  264,  268,  269,  268,  271,  264,  273,  264,  265,
    0,  256,  257,  258,  280,  281,  282,  283,  284,  264,
  257,  258,    0,  268,  269,  280,  271,  280,  273,  280,
  287,  288,  256,  257,  258,  280,  281,  282,  283,  284,
  264,  257,  258,  172,  268,  269,  280,  271,  214,  273,
  171,  287,  288,  269,   50,  271,  280,  281,  282,  283,
  284,  257,  258,   88,  280,  281,  282,  283,  284,  287,
  288,  264,  265,  269,  256,  271,  258,  259,  260,  287,
  288,  263,   -1,  278,  279,  281,  282,  283,  284,  264,
  265,  203,  257,  258,  259,  260,  278,  279,  263,  264,
  257,  258,  259,  260,  264,  265,  263,   -1,   -1,   -1,
   -1,   -1,  277,  278,  279,   -1,   -1,  257,  258,  259,
  260,  278,  279,  263,  258,  259,  260,   -1,  256,  263,
   -1,   -1,   -1,   -1,   -1,   -1,  264,  265,  278,  279,
  268,   -1,  270,   -1,  278,  279,   -1,   -1,   -1,   -1,
  278,
};
}
final static short YYFINAL=4;
final static short YYMAXTOKEN=294;
final static String yyname[] = {
"end-of-file",null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,"MAS","GUION","ASTERISCO","BARRA","UMINUS","PESOS",
"PARENTESIS_1","PARENTESIS_2","COMA","PUNTO","DOS_PUNTOS","PUNTO_COMA","MENOR",
"IGUAL","MAYOR","GUION_BAJO","LLAVE_1","LLAVE_2","UINT","FLOAT","CADENA",
"IDENTIFICADOR","CONSTANTE","PUNTERO","MAYOR_IGUAL","MENOR_IGUAL","IGUAL_IGUAL",
"DISTINTO","ASIGNACION","IF","ELSE","ENDIF","PRINT","RETURN","WHILE","DO",
"TRUNC","CV",
};
final static String yyrule[] = {
"$accept : programa",
"programa : IDENTIFICADOR LLAVE_1 sentencias LLAVE_2",
"programa : LLAVE_1 sentencias LLAVE_2",
"programa : IDENTIFICADOR sentencias LLAVE_2",
"programa : IDENTIFICADOR LLAVE_1 sentencias",
"programa : IDENTIFICADOR sentencias",
"programa : error",
"sentencias : sentencias sentencia",
"sentencias : sentencia",
"sentencias : error PUNTO_COMA",
"sentencia : sentencia_declarativa PUNTO_COMA",
"sentencia : sentencia_ejecutable PUNTO_COMA",
"sentencia : sentencia_error",
"sentencia_error : sentencia_declarativa error",
"sentencia_error : sentencia_ejecutable error",
"sentencia_declarativa : declaracion_variables",
"sentencia_declarativa : declaracion_funcion",
"declaracion_variables : tipo lista_variables_dec",
"lista_variables_dec : lista_variables_dec COMA variable",
"lista_variables_dec : variable",
"lista_variables_dec : lista_variables_dec variable",
"tipo : UINT",
"lista_variables : lista_variables COMA variable",
"lista_variables : variable",
"lista_variables : lista_variables variable",
"$$1 :",
"declaracion_funcion : tipo IDENTIFICADOR $$1 PARENTESIS_1 parametros_formales PARENTESIS_2 cuerpo_funcion",
"declaracion_funcion : tipo PARENTESIS_1 parametros_formales PARENTESIS_2 cuerpo_funcion",
"parametros_formales : parametro_formal",
"parametros_formales : parametros_formales COMA parametro_formal",
"parametro_formal : tipo IDENTIFICADOR",
"parametro_formal : CV tipo IDENTIFICADOR",
"parametro_formal : tipo error",
"parametro_formal : CV tipo",
"parametro_formal : IDENTIFICADOR",
"parametro_formal : CV IDENTIFICADOR",
"cuerpo_funcion : LLAVE_1 sentencias retorno LLAVE_2",
"cuerpo_funcion : LLAVE_1 sentencias LLAVE_2",
"cuerpo_funcion : sentencias LLAVE_2",
"cuerpo_funcion : LLAVE_1 sentencias error",
"sentencia_ejecutable : asignacion",
"sentencia_ejecutable : invocacion_funcion",
"sentencia_ejecutable : condicion_if",
"sentencia_ejecutable : print",
"sentencia_ejecutable : do_while",
"sentencia_ejecutable : lambda_expr",
"retorno : RETURN PARENTESIS_1 expresion PARENTESIS_2 PUNTO_COMA",
"retorno : RETURN error",
"asignacion : variable ASIGNACION expresion",
"asignacion : lista_variables IGUAL lista_constantes",
"lista_constantes : constante",
"lista_constantes : lista_constantes COMA constante",
"lista_constantes : lista_constantes constante",
"lista_constantes : lista_constantes COMA error",
"lista_constantes : error",
"constante : CONSTANTE",
"constante : GUION CONSTANTE",
"invocacion_funcion : IDENTIFICADOR PARENTESIS_1 parametros_reales PARENTESIS_2",
"invocacion_funcion : PARENTESIS_1 parametros_reales PARENTESIS_2",
"parametros_reales : parametro_real",
"parametros_reales : parametros_reales COMA parametro_real",
"parametro_real : expresion PUNTERO variable",
"parametro_real : trunc PUNTERO variable",
"parametro_real : expresion PUNTERO",
"trunc : TRUNC PARENTESIS_1 CONSTANTE PARENTESIS_2",
"trunc : TRUNC PARENTESIS_1 GUION CONSTANTE PARENTESIS_2",
"trunc : trunc_error",
"trunc_error : TRUNC PARENTESIS_1 PARENTESIS_2",
"trunc_error : TRUNC PARENTESIS_1 CONSTANTE",
"trunc_error : TRUNC PARENTESIS_1 GUION CONSTANTE",
"trunc_error : TRUNC GUION CONSTANTE PARENTESIS_2",
"trunc_error : TRUNC CONSTANTE PARENTESIS_2",
"trunc_error : TRUNC GUION CONSTANTE",
"trunc_error : TRUNC CONSTANTE",
"condicion_if : IF PARENTESIS_1 condicion PARENTESIS_2 bloque_sentencias ELSE bloque_sentencias ENDIF",
"condicion_if : IF PARENTESIS_1 condicion PARENTESIS_2 bloque_sentencias ENDIF",
"condicion_if : condicion_if_error",
"condicion_if_error : IF condicion PARENTESIS_2 bloque_sentencias ELSE bloque_sentencias ENDIF",
"condicion_if_error : IF condicion PARENTESIS_2 bloque_sentencias ENDIF",
"condicion_if_error : IF PARENTESIS_1 condicion bloque_sentencias ELSE bloque_sentencias ENDIF",
"condicion_if_error : IF PARENTESIS_1 condicion bloque_sentencias ENDIF",
"condicion_if_error : IF condicion bloque_sentencias ELSE bloque_sentencias ENDIF",
"condicion_if_error : IF condicion bloque_sentencias ENDIF",
"condicion_if_error : IF PARENTESIS_1 condicion PARENTESIS_2 bloque_sentencias ELSE bloque_sentencias",
"condicion_if_error : IF PARENTESIS_1 condicion PARENTESIS_2 bloque_sentencias",
"condicion_if_error : IF PARENTESIS_1 error PARENTESIS_2 bloque_sentencias ELSE bloque_sentencias ENDIF",
"condicion_if_error : IF PARENTESIS_1 error PARENTESIS_2 bloque_sentencias ENDIF",
"bloque_sentencias : LLAVE_1 sentencias_ejecutable LLAVE_2",
"bloque_sentencias : LLAVE_1 LLAVE_2",
"sentencias_ejecutable : sentencias_ejecutable sentencia_ejecutable PUNTO_COMA",
"sentencias_ejecutable : sentencia_ejecutable PUNTO_COMA",
"sentencias_ejecutable : sentencias_ejecutable sentencia_ejecutable error",
"sentencias_ejecutable : sentencia_ejecutable error",
"condicion : expresion operador_relacional expresion",
"operador_relacional : MAYOR",
"operador_relacional : MENOR",
"operador_relacional : IGUAL_IGUAL",
"operador_relacional : DISTINTO",
"operador_relacional : MENOR_IGUAL",
"operador_relacional : MAYOR_IGUAL",
"print : PRINT PARENTESIS_1 CADENA PARENTESIS_2",
"print : PRINT PARENTESIS_1 expresion PARENTESIS_2",
"print : PRINT PARENTESIS_1 PARENTESIS_2",
"do_while : DO bloque_sentencias WHILE PARENTESIS_1 condicion PARENTESIS_2",
"do_while : do_while_error",
"do_while_error : DO bloque_sentencias WHILE condicion PARENTESIS_2",
"do_while_error : DO bloque_sentencias WHILE PARENTESIS_1 condicion",
"do_while_error : DO bloque_sentencias WHILE condicion",
"do_while_error : DO WHILE PARENTESIS_1 condicion PARENTESIS_2",
"do_while_error : DO bloque_sentencias PARENTESIS_1 condicion PARENTESIS_2",
"$$2 :",
"lambda_expr : PARENTESIS_1 tipo IDENTIFICADOR $$2 PARENTESIS_2 LLAVE_1 sentencias_ejecutable LLAVE_2 PARENTESIS_1 id_const PARENTESIS_2",
"id_const : variable",
"id_const : CONSTANTE",
"expresion : termino",
"expresion : expresion MAS termino",
"expresion : expresion GUION termino",
"expresion : MAS termino",
"expresion : expresion MAS error",
"expresion : expresion GUION error",
"termino : factor",
"termino : termino ASTERISCO factor",
"termino : termino BARRA factor",
"termino : ASTERISCO factor",
"termino : BARRA factor",
"termino : termino ASTERISCO error",
"termino : termino BARRA error",
"factor : variable",
"factor : CONSTANTE",
"factor : invocacion_funcion",
"factor : GUION CONSTANTE",
"variable : IDENTIFICADOR",
"variable : IDENTIFICADOR PUNTO IDENTIFICADOR",
};

//#line 301 "gramatica.y"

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

//#line 795 "Parser.java"
//###############################################################
// method: yylexdebug : check lexer state
//###############################################################
void yylexdebug(int state,int ch)
{
String s=null;
  if (ch < 0) ch=0;
  if (ch <= YYMAXTOKEN) //check index bounds
     s = yyname[ch];    //now get it
  if (s==null)
    s = "illegal-symbol";
  debug("state "+state+", reading "+ch+" ("+s+")");
}





//The following are now global, to aid in error reporting
int yyn;       //next next thing to do
int yym;       //
int yystate;   //current parsing state from state table
String yys;    //current token string


//###############################################################
// method: yyparse : parse input and execute indicated items
//###############################################################
int yyparse()
{
boolean doaction;
  init_stacks();
  yynerrs = 0;
  yyerrflag = 0;
  yychar = -1;          //impossible char forces a read
  yystate=0;            //initial state
  state_push(yystate);  //save it
  val_push(yylval);     //save empty value
  while (true) //until parsing is done, either correctly, or w/error
    {
    doaction=true;
    if (yydebug) debug("loop"); 
    //#### NEXT ACTION (from reduction table)
    for (yyn=yydefred[yystate];yyn==0;yyn=yydefred[yystate])
      {
      if (yydebug) debug("yyn:"+yyn+"  state:"+yystate+"  yychar:"+yychar);
      if (yychar < 0)      //we want a char?
        {
        yychar = yylex();  //get next token
        if (yydebug) debug(" next yychar:"+yychar);
        //#### ERROR CHECK ####
        if (yychar < 0)    //it it didn't work/error
          {
          yychar = 0;      //change it to default string (no -1!)
          if (yydebug)
            yylexdebug(yystate,yychar);
          }
        }//yychar<0
      yyn = yysindex[yystate];  //get amount to shift by (shift index)
      if ((yyn != 0) && (yyn += yychar) >= 0 &&
          yyn <= YYTABLESIZE && yycheck[yyn] == yychar)
        {
        if (yydebug)
          debug("state "+yystate+", shifting to state "+yytable[yyn]);
        //#### NEXT STATE ####
        yystate = yytable[yyn];//we are in a new state
        state_push(yystate);   //save it
        val_push(yylval);      //push our lval as the input for next rule
        yychar = -1;           //since we have 'eaten' a token, say we need another
        if (yyerrflag > 0)     //have we recovered an error?
           --yyerrflag;        //give ourselves credit
        doaction=false;        //but don't process yet
        break;   //quit the yyn=0 loop
        }

    yyn = yyrindex[yystate];  //reduce
    if ((yyn !=0 ) && (yyn += yychar) >= 0 &&
            yyn <= YYTABLESIZE && yycheck[yyn] == yychar)
      {   //we reduced!
      if (yydebug) debug("reduce");
      yyn = yytable[yyn];
      doaction=true; //get ready to execute
      break;         //drop down to actions
      }
    else //ERROR RECOVERY
      {
      if (yyerrflag==0)
        {
        yyerror("syntax error");
        yynerrs++;
        }
      if (yyerrflag < 3) //low error count?
        {
        yyerrflag = 3;
        while (true)   //do until break
          {
          if (stateptr<0)   //check for under & overflow here
            {
            yyerror("stack underflow. aborting...");  //note lower case 's'
            return 1;
            }
          yyn = yysindex[state_peek(0)];
          if ((yyn != 0) && (yyn += YYERRCODE) >= 0 &&
                    yyn <= YYTABLESIZE && yycheck[yyn] == YYERRCODE)
            {
            if (yydebug)
              debug("state "+state_peek(0)+", error recovery shifting to state "+yytable[yyn]+" ");
            yystate = yytable[yyn];
            state_push(yystate);
            val_push(yylval);
            doaction=false;
            break;
            }
          else
            {
            if (yydebug)
              debug("error recovery discarding state "+state_peek(0)+" ");
            if (stateptr<0)   //check for under & overflow here
              {
              yyerror("Stack underflow. aborting...");  //capital 'S'
              return 1;
              }
            state_pop();
            val_pop();
            }
          }
        }
      else            //discard this token
        {
        if (yychar == 0)
          return 1; //yyabort
        if (yydebug)
          {
          yys = null;
          if (yychar <= YYMAXTOKEN) yys = yyname[yychar];
          if (yys == null) yys = "illegal-symbol";
          debug("state "+yystate+", error recovery discards token "+yychar+" ("+yys+")");
          }
        yychar = -1;  //read another
        }
      }//end error recovery
    }//yyn=0 loop
    if (!doaction)   //any reason not to proceed?
      continue;      //skip action
    yym = yylen[yyn];          //get count of terminals on rhs
    if (yydebug)
      debug("state "+yystate+", reducing "+yym+" by rule "+yyn+" ("+yyrule[yyn]+")");
    if (yym>0)                 //if count of rhs not 'nil'
      yyval = val_peek(yym-1); //get current semantic value
    yyval = dup_yyval(yyval); //duplicate yyval if ParserVal is used as semantic value
    switch(yyn)
      {
//########## USER-SUPPLIED ACTIONS ##########
case 1:
//#line 24 "gramatica.y"
{ addEstructura("Programa", al.getLinea()); AS.setRaiz(AS.crearNodo(val_peek(3).sval, null, (Nodo)val_peek(1).obj)); Arboles.add(0,new ArbolSintactico(AS.getRaiz()));}
break;
case 2:
//#line 25 "gramatica.y"
{addErrorSintactico("Falta nombre del programa" , al.getLinea()); }
break;
case 3:
//#line 26 "gramatica.y"
{addErrorSintactico("Falta llave de inicio" , al.getLinea()); }
break;
case 4:
//#line 27 "gramatica.y"
{addErrorSintactico("Falta llave de cierre" , al.getLinea()); }
break;
case 5:
//#line 28 "gramatica.y"
{addErrorSintactico("Falta llave de inicio y cierre" , al.getLinea()); }
break;
case 6:
//#line 29 "gramatica.y"
{addErrorSintactico("Error en la declaracion del programa" , al.getLinea()); }
break;
case 7:
//#line 33 "gramatica.y"
{ yyval.obj = AS.crearNodo("Sentencias", (Nodo)val_peek(1).obj, (Nodo)val_peek(0).obj); }
break;
case 8:
//#line 34 "gramatica.y"
{yyval.obj = (Nodo)val_peek(0).obj;}
break;
case 10:
//#line 39 "gramatica.y"
{ yyval.obj = (Nodo)val_peek(1).obj; }
break;
case 11:
//#line 40 "gramatica.y"
{ yyval.obj = (Nodo)val_peek(1).obj; }
break;
case 13:
//#line 46 "gramatica.y"
{ addErrorSintactico("Falta punto y coma", al.getLinea()); }
break;
case 14:
//#line 47 "gramatica.y"
{ addErrorSintactico("Falta punto y coma", al.getLinea()); }
break;
case 15:
//#line 51 "gramatica.y"
{ addEstructura("Sentencia declarativa", al.getLinea()); yyval.obj = (Nodo)val_peek(0).obj;}
break;
case 16:
//#line 52 "gramatica.y"
{ addEstructura("Declaracion de funcion", al.getLinea()); yyval.obj = (Nodo)val_peek(0).obj;}
break;
case 17:
//#line 56 "gramatica.y"
{ yyval.obj = (Nodo)val_peek(0).obj; }
break;
case 18:
//#line 60 "gramatica.y"
{yyval = val_peek(2); yyval.sval += "," + val_peek(0).sval; yyval.obj = AS.crearNodo("ListaVarDec", (Nodo)val_peek(0).obj, (Nodo)val_peek(2).obj);  if (!TS.existeSimbolo(val_peek(0).sval+ambito)) {TS.actualizarSimbolo(val_peek(0).sval, ambito, "nombre variable", "");} else {addErrorSemantico("La variable " + val_peek(0).sval + " ya fue declarada");};}
break;
case 19:
//#line 61 "gramatica.y"
{ yyval = val_peek(0); yyval.obj = (Nodo)AS.crearHoja(val_peek(0).sval + ambito); if (!TS.existeSimbolo(val_peek(0).sval+ambito)) {TS.actualizarSimbolo(val_peek(0).sval, ambito, "nombre variable", "");} else {addErrorSemantico("La variable " + val_peek(0).sval + " ya fue declarada");};}
break;
case 20:
//#line 62 "gramatica.y"
{ addErrorSintactico("Falta la coma", al.getLinea()); }
break;
case 21:
//#line 66 "gramatica.y"
{yyval.sval = "uint";}
break;
case 22:
//#line 70 "gramatica.y"
{yyval = val_peek(2); yyval.sval += "," + val_peek(0).sval; yyval.obj = AS.crearNodo("ListaVar", (Nodo)val_peek(0).obj, (Nodo)val_peek(2).obj);}
break;
case 23:
//#line 71 "gramatica.y"
{ yyval = val_peek(0); yyval.obj = (Nodo)AS.crearHoja(val_peek(0).sval + ambito); }
break;
case 24:
//#line 72 "gramatica.y"
{ addErrorSintactico("Falta la coma", al.getLinea()); }
break;
case 25:
//#line 76 "gramatica.y"
{ ambitoStack.push(ambito); ambito = ambito + ":" + val_peek(0).sval; if(TS.existeSimbolo(val_peek(0).sval + ambito)) {
                                                                                            addErrorSemantico("No se pueden declarar varias funciones con el mismo nombre en el mismo ambito");
                                                                                    } else {
                                                                                        TS.actualizarSimbolo(val_peek(0).sval, ambitoStack.peek(), "nombre funcion", "");
                                                                                    }; TS.marcarFuncionEnConstruccion(val_peek(0).sval + ambitoStack.peek());}
break;
case 26:
//#line 80 "gramatica.y"
{ yyval.obj = AS.crearHoja(val_peek(5).sval + ambitoStack.peek());
                                                                                                                                                                 Arboles.add(0, new ArbolSintactico(AS.crearNodo(val_peek(5).sval + ambitoStack.peek(), (Nodo)val_peek(2).obj, (Nodo)val_peek(0).obj)));
                                                                                                                                                                 TS.setCantidadParams(val_peek(5).sval + ambitoStack.peek(), val_peek(2).sval);
                                                                                                                                                                 TS.desmarcarFuncion(val_peek(5).sval + ambitoStack.peek());
                                                                                                                                                                 ambito = ambitoStack.pop();
                                                                                                                                                             }
break;
case 27:
//#line 86 "gramatica.y"
{ addErrorSintactico("Falta nombre de la funcion", al.getLinea()); }
break;
case 28:
//#line 90 "gramatica.y"
{ yyval = val_peek(0); yyval.obj = AS.crearNodo("ParamForm", (Nodo)val_peek(0).obj, null); }
break;
case 29:
//#line 91 "gramatica.y"
{ yyval = val_peek(2); yyval.sval = val_peek(2).sval + "," + val_peek(0).sval; yyval.obj = AS.crearNodo("ParamsForms", (Nodo)val_peek(0).obj, (Nodo)val_peek(2).obj); }
break;
case 30:
//#line 95 "gramatica.y"
{ yyval = val_peek(0); yyval.obj = AS.crearHoja(val_peek(0).sval + ambito); TS.setTipo(val_peek(0).sval, val_peek(1).sval); TS.actualizarSimbolo(val_peek(0).sval, ambito, "nombre parametro", "CVR");}
break;
case 31:
//#line 96 "gramatica.y"
{ yyval = val_peek(0); yyval.obj = AS.crearHoja(val_peek(0).sval + ambito); TS.setTipo(val_peek(0).sval, val_peek(1).sval); TS.actualizarSimbolo(val_peek(0).sval, ambito, "nombre parametro", "CV"); }
break;
case 32:
//#line 97 "gramatica.y"
{ addErrorSintactico("Falta nombre del parametro formal", al.getLinea()); }
break;
case 33:
//#line 98 "gramatica.y"
{ addErrorSintactico("Falta nombre del parametro formal", al.getLinea()); }
break;
case 34:
//#line 99 "gramatica.y"
{ addErrorSintactico("Falta tipo del parametro formal", al.getLinea()); }
break;
case 35:
//#line 100 "gramatica.y"
{ addErrorSintactico("Falta tipo del parametro formal", al.getLinea()); }
break;
case 36:
//#line 104 "gramatica.y"
{ yyval.obj = AS.crearNodo("cuerpo funcion", (Nodo)val_peek(2).obj, (Nodo)val_peek(1).obj); }
break;
case 37:
//#line 105 "gramatica.y"
{ addErrorSintactico("Falta return" , al.getLinea()); }
break;
case 38:
//#line 106 "gramatica.y"
{ addErrorSintactico("Falta llave de inicio en funcion" , al.getLinea()); }
break;
case 39:
//#line 107 "gramatica.y"
{ addErrorSintactico("Falta llave de cierre en funcion" , al.getLinea()); }
break;
case 46:
//#line 120 "gramatica.y"
{ addEstructura("Retorno", al.getLinea()); yyval.obj = AS.crearNodo("Return", (Nodo)val_peek(2).obj, null); }
break;
case 47:
//#line 121 "gramatica.y"
{ addErrorSintactico("Falta valor de retorno", al.getLinea()); }
break;
case 48:
//#line 125 "gramatica.y"
{ addEstructura("Asignacion", al.getLinea()); yyval.obj = AS.crearNodo(getNombre(ASIGNACION), (Nodo)val_peek(2).obj, (Nodo)val_peek(0).obj); String nom = TS.existeSimboloEnAmbitos(val_peek(2).sval, ambito); if(nom == null)  { addErrorSemantico("Variable no declarada");} else { TS.restarCantidadSimbolo(val_peek(2).sval); ((Nodo)val_peek(2).obj).setLexema(nom);};}
break;
case 49:
//#line 126 "gramatica.y"
{controlarAsignacionMultiple(val_peek(2).sval, val_peek(0).sval, ambito, (Nodo)val_peek(2).obj); addEstructura("Asignacion multiple", al.getLinea()); yyval.obj = AS.crearNodo(getNombre(IGUAL), (Nodo)val_peek(2).obj, (Nodo)val_peek(0).obj); }
break;
case 50:
//#line 130 "gramatica.y"
{yyval = val_peek(0); yyval.obj = val_peek(0).obj; }
break;
case 51:
//#line 131 "gramatica.y"
{ yyval = val_peek(2); yyval.obj = AS.crearNodo("ListaConst", (Nodo)val_peek(0).obj, (Nodo)val_peek(2).obj); yyval.sval += "," + val_peek(0).sval; }
break;
case 52:
//#line 132 "gramatica.y"
{ addErrorSintactico("Falta coma en lista de constantes", al.getLinea());}
break;
case 53:
//#line 133 "gramatica.y"
{ addErrorSintactico("Solo se pueden asignar constantes en las asignaciones multiples", al.getLinea());}
break;
case 54:
//#line 134 "gramatica.y"
{ addErrorSintactico("Solo se pueden asignar constantes en las asignaciones multiples", al.getLinea());}
break;
case 55:
//#line 138 "gramatica.y"
{ yyval = val_peek(0); yyval.obj = AS.crearHoja(val_peek(0).sval); if (!chequearTipoUint(val_peek(0).sval)) { addErrorSemantico("No se puede operar con flotantes");};}
break;
case 56:
//#line 139 "gramatica.y"
{if (chequearTipoUint(val_peek(0).sval)) { cambiarTabla(val_peek(0).sval);}; yyval = val_peek(0); yyval.sval = "-" + val_peek(0).sval; addErrorSemantico("Tipo incompatible");}
break;
case 57:
//#line 143 "gramatica.y"
{ addEstructura("Invocacion a funcion", al.getLinea());  String simbolo = val_peek(3).sval.split(":")[0]; String s = TS.existeSimboloEnAmbitos(simbolo, ambito);
                                                                                                                         if(s == null) {
                                                                                                                         addErrorSemantico("La funcion "  + simbolo + " no está declarada en el ambíto ");
                                                                                                                         } else {
                                                                                                                         TS.restarCantidadSimbolo(simbolo);
                                                                                                                         val_peek(3).sval = s;
                                                                                                                         }; if (!ambito.endsWith(":" + simbolo) ) {AS.corregirAmbitoEnArbol(simbolo, (Nodo)val_peek(1).obj);};
                                                                                                                         yyval.obj = AS.crearNodo("InvocFunc", (Nodo)AS.crearHoja(s), (Nodo)val_peek(1).obj);  if (!TS.funcionEnConstruccion(val_peek(3).sval)) { ckParam(val_peek(3).sval, val_peek(1).sval);};}
break;
case 58:
//#line 151 "gramatica.y"
{ addErrorSintactico("Falta nombre de la funcion", al.getLinea());}
break;
case 59:
//#line 155 "gramatica.y"
{ yyval = val_peek(0); yyval.obj = AS.crearNodo("Param", (Nodo)val_peek(0).obj, null); }
break;
case 60:
//#line 156 "gramatica.y"
{ yyval = val_peek(2); yyval.sval = val_peek(2).sval + "," + val_peek(0).sval; yyval.obj = AS.crearNodo("Params", (Nodo)val_peek(0).obj, (Nodo)val_peek(2).obj); }
break;
case 61:
//#line 160 "gramatica.y"
{ yyval.sval = val_peek(2).sval + "->" + val_peek(0).sval;  yyval.obj = AS.crearNodo(getNombre(PUNTERO), (Nodo)val_peek(2).obj, (Nodo)val_peek(0).obj); }
break;
case 62:
//#line 161 "gramatica.y"
{ yyval.sval = val_peek(2).sval + "->" + val_peek(0).sval; yyval.obj = AS.crearNodo(getNombre(PUNTERO), (Nodo)val_peek(2).obj, (Nodo)val_peek(0).obj); }
break;
case 63:
//#line 162 "gramatica.y"
{ addErrorSintactico("Falta el parametro formal", al.getLinea()); }
break;
case 64:
//#line 166 "gramatica.y"
{yyval = val_peek(1); chequearTipoFloat(val_peek(1).sval); yyval.obj = AS.crearNodo("trunc", AS.crearHoja(val_peek(1).sval), null);}
break;
case 65:
//#line 167 "gramatica.y"
{chequearTipoFloat(val_peek(1).sval); addErrorSemantico("No se puede convertir negativos"); }
break;
case 67:
//#line 172 "gramatica.y"
{addErrorSintactico("Falta la constante en trunc", al.getLinea());}
break;
case 68:
//#line 173 "gramatica.y"
{chequearTipoFloat(val_peek(0).sval); addErrorSintactico("Falta parentesis de cierre", al.getLinea()); }
break;
case 69:
//#line 174 "gramatica.y"
{chequearTipoFloat(val_peek(0).sval); addErrorSintactico("Falta parentesis de apertura", al.getLinea());}
break;
case 70:
//#line 175 "gramatica.y"
{chequearTipoFloat(val_peek(1).sval); addErrorSintactico("Falta parentesis de apertura", al.getLinea());}
break;
case 71:
//#line 176 "gramatica.y"
{chequearTipoFloat(val_peek(1).sval); addErrorSintactico("Falta parentesis de apertura", al.getLinea());}
break;
case 72:
//#line 177 "gramatica.y"
{chequearTipoFloat(val_peek(0).sval); addErrorSintactico("Faltan ambos parentesis", al.getLinea());}
break;
case 73:
//#line 178 "gramatica.y"
{chequearTipoFloat(val_peek(0).sval); addErrorSintactico("Faltan ambos parentesis", al.getLinea());}
break;
case 74:
//#line 182 "gramatica.y"
{ addEstructura("Sentencia if", al.getLinea()); yyval.obj = AS.crearNodo(getNombre(IF), (Nodo)val_peek(5).obj, AS.crearNodo("cuerpo", AS.crearNodo("then", (Nodo)val_peek(3).obj, null), AS.crearNodo("else", (Nodo)val_peek(1).obj, null))) ;}
break;
case 75:
//#line 183 "gramatica.y"
{ addEstructura("Sentencia if", al.getLinea()); yyval.obj = AS.crearNodo(getNombre(IF), (Nodo)val_peek(3).obj, AS.crearNodo("cuerpo", AS.crearNodo("then", (Nodo)val_peek(1).obj, null), null)); }
break;
case 77:
//#line 188 "gramatica.y"
{ addErrorSintactico("Falta parentesis de inicio", al.getLinea()); }
break;
case 78:
//#line 189 "gramatica.y"
{ addErrorSintactico("Falta parentesis de inicio", al.getLinea()); }
break;
case 79:
//#line 190 "gramatica.y"
{ addErrorSintactico("Falta parentesis de cierre", al.getLinea()); }
break;
case 80:
//#line 191 "gramatica.y"
{ addErrorSintactico("Falta parentesis de cierre", al.getLinea()); }
break;
case 81:
//#line 192 "gramatica.y"
{ addErrorSintactico("Falta parentesis de inicio y cierre", al.getLinea()); }
break;
case 82:
//#line 193 "gramatica.y"
{ addErrorSintactico("Falta parentesis de inicio y cierre", al.getLinea()); }
break;
case 83:
//#line 194 "gramatica.y"
{ addErrorSintactico("Falta endif", al.getLinea()); }
break;
case 84:
//#line 195 "gramatica.y"
{ addErrorSintactico("Falta endif", al.getLinea()); }
break;
case 85:
//#line 196 "gramatica.y"
{ addErrorSintactico("Mal declarada la condicion", al.getLinea()); }
break;
case 86:
//#line 197 "gramatica.y"
{ addErrorSintactico("Mal declarada la condicion", al.getLinea()); }
break;
case 87:
//#line 201 "gramatica.y"
{ yyval.obj = val_peek(1).obj;}
break;
case 88:
//#line 202 "gramatica.y"
{ addErrorSintactico("Falta contenido en el bloque", al.getLinea()); }
break;
case 89:
//#line 206 "gramatica.y"
{ yyval.obj = AS.crearNodo("SentEjecutables", (Nodo)val_peek(2).obj, (Nodo)val_peek(1).obj);}
break;
case 90:
//#line 207 "gramatica.y"
{ yyval.obj = (Nodo)val_peek(1).obj; }
break;
case 91:
//#line 208 "gramatica.y"
{ addErrorSintactico("Falta punto y coma", al.getLinea()); }
break;
case 92:
//#line 209 "gramatica.y"
{ addErrorSintactico("Falta punto y coma", al.getLinea()); }
break;
case 93:
//#line 213 "gramatica.y"
{ yyval.obj = AS.crearNodo("Cond", AS.crearNodo(val_peek(1).sval, (Nodo)val_peek(2).obj, (Nodo)val_peek(0).obj), null);}
break;
case 94:
//#line 217 "gramatica.y"
{yyval.sval = getNombre(MAYOR);}
break;
case 95:
//#line 218 "gramatica.y"
{yyval.sval = getNombre(MENOR);}
break;
case 96:
//#line 219 "gramatica.y"
{yyval.sval = getNombre(IGUAL_IGUAL);}
break;
case 97:
//#line 220 "gramatica.y"
{yyval.sval = getNombre(DISTINTO);}
break;
case 98:
//#line 221 "gramatica.y"
{yyval.sval = getNombre(MENOR_IGUAL);}
break;
case 99:
//#line 222 "gramatica.y"
{yyval.sval = getNombre(MAYOR_IGUAL);}
break;
case 100:
//#line 226 "gramatica.y"
{ addEstructura("Sentencia print", al.getLinea()); yyval.obj = AS.crearNodo("print", (Nodo)AS.crearHoja(val_peek(1).sval), null); TS.setUso(val_peek(1).sval, "cadena"); }
break;
case 101:
//#line 227 "gramatica.y"
{ addEstructura("Sentencia print", al.getLinea()); yyval.obj = AS.crearNodo("print", (Nodo)val_peek(1).obj, null); }
break;
case 102:
//#line 228 "gramatica.y"
{ addErrorSintactico("Falta argumento en el Print", al.getLinea()); }
break;
case 103:
//#line 232 "gramatica.y"
{ addEstructura("Sentencia while", al.getLinea()); yyval.obj = AS.crearNodo("while", AS.crearNodo("cuerpo", (Nodo)val_peek(4).obj, null), AS.crearNodo("Condicion", (Nodo)val_peek(1).obj, null)); }
break;
case 105:
//#line 237 "gramatica.y"
{ addErrorSintactico("Falta parentesis de inicio", al.getLinea()); }
break;
case 106:
//#line 238 "gramatica.y"
{ addErrorSintactico("Falta parentesis de cierre", al.getLinea()); }
break;
case 107:
//#line 239 "gramatica.y"
{ addErrorSintactico("Falta parentesis de inicio y cierre", al.getLinea()); }
break;
case 108:
//#line 240 "gramatica.y"
{ addErrorSintactico("Falta cuerpo del do", al.getLinea()); }
break;
case 109:
//#line 241 "gramatica.y"
{ addErrorSintactico("Falta el while", al.getLinea()); }
break;
case 110:
//#line 245 "gramatica.y"
{ contL++; ambitoStack.push(ambito); ambito = ":LAMBDA"+contL; TS.actualizarSimbolo(val_peek(0).sval, ":LAMBDA"+contL, "argumento lambda","");}
break;
case 111:
//#line 245 "gramatica.y"
{ addEstructura("Sentencia lambda", al.getLinea()); yyval.obj = AS.crearNodo("Lambda", AS.crearNodo(getNombre(ASIGNACION), AS.crearHoja(val_peek(8).sval + ":LAMBDA" + contL), (Nodo)val_peek(1).obj), (Nodo)val_peek(4).obj);
                                                                                                                                                                                                                                                                    TS.setTipo(val_peek(8).sval, val_peek(9).sval); ambito = ambitoStack.pop();}
break;
case 112:
//#line 250 "gramatica.y"
{ yyval = val_peek(0); }
break;
case 113:
//#line 251 "gramatica.y"
{ yyval.obj = AS.crearHoja(val_peek(0).sval); }
break;
case 115:
//#line 256 "gramatica.y"
{ yyval.obj = AS.crearNodo(getNombre(MAS), (Nodo)val_peek(2).obj, (Nodo)val_peek(0).obj); }
break;
case 116:
//#line 257 "gramatica.y"
{ yyval.obj = AS.crearNodo(getNombre(GUION), (Nodo)val_peek(2).obj, (Nodo)val_peek(0).obj); }
break;
case 117:
//#line 258 "gramatica.y"
{ addErrorSintactico("Falta operando del lado derecho", al.getLinea()); }
break;
case 118:
//#line 259 "gramatica.y"
{ addErrorSintactico("Falta operando del lado izquierdo", al.getLinea()); }
break;
case 119:
//#line 260 "gramatica.y"
{ addErrorSintactico("Falta operando del lado izquierdo", al.getLinea()); }
break;
case 121:
//#line 265 "gramatica.y"
{ yyval.obj = AS.crearNodo(getNombre(ASTERISCO), (Nodo)val_peek(2).obj, (Nodo)val_peek(0).obj); }
break;
case 122:
//#line 266 "gramatica.y"
{ yyval.obj = AS.crearNodo(getNombre(BARRA), (Nodo)val_peek(2).obj, (Nodo)val_peek(0).obj); }
break;
case 123:
//#line 267 "gramatica.y"
{ addErrorSintactico("Falta operando del lado derecho", al.getLinea()); }
break;
case 124:
//#line 268 "gramatica.y"
{ addErrorSintactico("Falta operando del lado derecho", al.getLinea()); }
break;
case 125:
//#line 269 "gramatica.y"
{ addErrorSintactico("Falta operando del lado izquierdo", al.getLinea()); }
break;
case 126:
//#line 270 "gramatica.y"
{ addErrorSintactico("Falta operando del lado izquierdo", al.getLinea()); }
break;
case 127:
//#line 274 "gramatica.y"
{ String nom = TS.existeSimboloEnAmbitos(val_peek(0).sval, ambito); if(nom == null) { addErrorSemantico("La variable " + val_peek(0).sval + " no se encuentra declarada en el ambito "); } else { TS.restarCantidadSimbolo(val_peek(0).sval); ((Nodo)val_peek(0).obj).setLexema(nom);}; }
break;
case 128:
//#line 275 "gramatica.y"
{ yyval.obj = AS.crearHoja(val_peek(0).sval); if(!chequearTipoUint(val_peek(0).sval)) { addErrorSemantico("No se pueden realizar operaciones con flotantes");}; }
break;
case 130:
//#line 277 "gramatica.y"
{if (chequearTipoUint(val_peek(0).sval)) { addErrorSintactico("No se puede tener enteros negativos", al.getLinea());} else { cambiarTabla(val_peek(0).sval);}; yyval.obj = AS.crearHoja(getNombre(GUION) + val_peek(0).sval + ambito);}
break;
case 131:
//#line 281 "gramatica.y"
{ yyval = val_peek(0); yyval.obj = AS.crearHoja(val_peek(0).sval + ambito); }
break;
case 132:
//#line 282 "gramatica.y"
{yyval = val_peek(0); String funcKey = TS.existeSimboloEnAmbitos(val_peek(2).sval, ambitoStack.peek());
                                                   if (funcKey == null) {
                                                       addErrorSemantico("No existe el ámbito '" + val_peek(2).sval + "'");
                                                   } else {
                                                   String claveVar = "";
                                                   if (funcKey.equals(":MAIN")) {
                                                        claveVar = val_peek(0).sval + funcKey;
                                                   } else {
                                                       String ambitoFunc = funcKey.substring(funcKey.indexOf(":"));
                                                       claveVar = val_peek(0).sval + ambitoFunc + ":" + val_peek(2).sval;
                                                   }
                                                   yyval.obj = AS.crearHoja(claveVar);
                                                   yyval.sval = val_peek(0).sval;
                                                   if (!TS.existeSimbolo(claveVar)) {
                                                        addErrorSemantico("La variable '" + val_peek(0).sval + "' no existe en el ámbito '" + val_peek(2).sval + "'");
                                                   }}}
break;
//#line 1448 "Parser.java"
//########## END OF USER-SUPPLIED ACTIONS ##########
    }//switch
    //#### Now let's reduce... ####
    if (yydebug) debug("reduce");
    state_drop(yym);             //we just reduced yylen states
    yystate = state_peek(0);     //get new state
    val_drop(yym);               //corresponding value drop
    yym = yylhs[yyn];            //select next TERMINAL(on lhs)
    if (yystate == 0 && yym == 0)//done? 'rest' state and at first TERMINAL
      {
      if (yydebug) debug("After reduction, shifting from state 0 to state "+YYFINAL+"");
      yystate = YYFINAL;         //explicitly say we're done
      state_push(YYFINAL);       //and save it
      val_push(yyval);           //also save the semantic value of parsing
      if (yychar < 0)            //we want another character?
        {
        yychar = yylex();        //get next character
        if (yychar<0) yychar=0;  //clean, if necessary
        if (yydebug)
          yylexdebug(yystate,yychar);
        }
      if (yychar == 0)          //Good exit (if lex returns 0 ;-)
         break;                 //quit the loop--all DONE
      }//if yystate
    else                        //else not done yet
      {                         //get next state and push, for next yydefred[]
      yyn = yygindex[yym];      //find out where to go
      if ((yyn != 0) && (yyn += yystate) >= 0 &&
            yyn <= YYTABLESIZE && yycheck[yyn] == yystate)
        yystate = yytable[yyn]; //get new state
      else
        yystate = yydgoto[yym]; //else go to new defred
      if (yydebug) debug("after reduction, shifting from state "+state_peek(0)+" to state "+yystate+"");
      state_push(yystate);     //going again, so push state & val...
      val_push(yyval);         //for next action
      }
    }//main loop
  return 0;//yyaccept!!
}
//## end of method parse() ######################################



//## run() --- for Thread #######################################
/**
 * A default run method, used for operating this parser
 * object in the background.  It is intended for extending Thread
 * or implementing Runnable.  Turn off with -Jnorun .
 */
public void run()
{
  yyparse();
}
//## end of method run() ########################################



//## Constructors ###############################################
/**
 * Default constructor.  Turn off with -Jnoconstruct .

 */
public Parser()
{
  //nothing to do
}


/**
 * Create a parser, setting the debug to true or false.
 * @param debugMe true for debugging, false for no debug.
 */
public Parser(boolean debugMe)
{
  yydebug=debugMe;
}
//###############################################################



}
//################### END OF CLASS ##############################
