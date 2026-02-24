# Compilador en Java

Este proyecto implementa un **analizador léxico, sintáctico, semántico y un generador de código** desarrollado en **Java**, utilizando herramientas basadas en **YACC y WebAssembly**.  
El compilador permite analizar programas fuente, identificar **tokens**, construir la **Tabla de Símbolos**, validar la **estructura gramatical**, generar un **Árbol Sintáctico** y finalmente producir **código WebAssembly** ejecutable.


## **Integrantes:**
* Lucia Gonçalves Dias
* Abril Andrea Iglesias Sajoux
* Emilia Redolatti

## Ejecución

### Compilar:
1. Desde la carpeta `AnalizadorSintactico`, generar la gramática ejecutando:

```bash
./build.sh
```
2. Desde la carpeta principal del proyecto (`compi/`), ejecutar:

```bash
 find . -name "*.java" > sources.txt
 javac -d out @sources.txt
```
### Ejecutar:
```bash
java -cp out Main <nombre_prog_entrada>
```
**<nombre_prog_entrada>** es el nombre del archivo de texto que contiene el programa a compilar.
El archivo debe estar en la carpeta compi/src/codes para que el compilador pueda leerlo.

### WebAssembly:
Para visualizar la ejecución del código generado:

1. Abrir otra terminal desde la carpeta principal del proyecto (compi/) y ejecutar:

```bash
python3 -m http.server 8000
```

2. Abrir en un navegador el siguiente enlace:
http://localhost:8000/index.html
