package TablaSimbolos;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.stream.Stream;

public class TablaSimbolos {

    private final HashMap<String, HashMap<String, String>> tablaSimbolos;
    private final HashSet<String> funcionesEnConstruccion;


    public TablaSimbolos() {
        this.tablaSimbolos = new HashMap<>();
        this.funcionesEnConstruccion = new HashSet<>();
    }

    public void addSimbolo(String simbolo, String tipo) {
        HashMap<String, String> atributo = new HashMap<>();
        atributo.put("tipo", tipo);
        atributo.put("cantidad", "1");
        this.tablaSimbolos.put(simbolo, atributo);
    }

    public void actualizarSimbolo(String simbolo, String ambito, String uso, String pasaje) {
        String key = simbolo + ambito;
        if (this.tablaSimbolos.containsKey(key)) {
            HashMap<String, String> atributo = new HashMap<>(this.tablaSimbolos.get(key));
            atributo.put("uso", uso);
            if (!pasaje.isEmpty()) atributo.put("pasaje", pasaje);
            this.tablaSimbolos.put(key, atributo);
            restarCantidadSimbolo(simbolo);
        } else if (this.tablaSimbolos.containsKey(simbolo)) {
            HashMap<String, String> atributo = new HashMap<>(this.tablaSimbolos.get(simbolo));
            atributo.put("uso", uso);
            if (!pasaje.isEmpty()) atributo.put("pasaje", pasaje);
            this.tablaSimbolos.put(key, atributo);
            restarCantidadSimbolo(simbolo);
        }
    }


    public boolean existeSimbolo(String simbolo) {
        return this.tablaSimbolos.containsKey(simbolo);
    }

    public String getTipoSimbolo(String simbolo) {
        HashMap<String, String> atributo = this.tablaSimbolos.get(simbolo);
        if (atributo != null) {
            return atributo.get("tipo");
        } else {
            return null;
        }
    }

    public void sumaCantidadSimbolo(String simbolo) {
        HashMap<String, String> atributo = this.tablaSimbolos.get(simbolo);
        if (atributo != null) {
            String cant = atributo.get("cantidad");
            int aux = Integer.parseInt(cant);
            aux++;
            cant = String.valueOf(aux);
            atributo.put("cantidad", cant);
            //System.out.println(cant);
        }
    }

    public void restarCantidadSimbolo(String simbolo) {
        HashMap<String, String> atributo = this.tablaSimbolos.get(simbolo);
        if (atributo != null) {
            String cant = atributo.get("cantidad");
            int aux = Integer.parseInt(cant);
            aux--;
            if (aux != 0) {
                cant = String.valueOf(aux);
                atributo.put("cantidad", cant);
            } else {
                //System.out.println("Se elimina de la TS " + simbolo);
                this.tablaSimbolos.remove(simbolo);
            }
        }
    }

    public void guardarImprimirTS() {
        try (BufferedWriter archivoTS = new BufferedWriter(new FileWriter("TS.txt"))) {
            archivoTS.write("------TABLA DE SÍMBOLOS------");
            archivoTS.newLine(); // Agrega un salto de línea

            if (tablaSimbolos.isEmpty()) {
                archivoTS.write("* La tabla está vacía");
                archivoTS.newLine();
            } else {
                for (HashMap.Entry<String, HashMap<String, String>> entrada : this.tablaSimbolos.entrySet()) {
                    String simbolo = entrada.getKey();
                    HashMap<String, String> atributos = entrada.getValue();

                    archivoTS.write("Símbolo: " + simbolo);
                    archivoTS.newLine();

                    // Iteramos sobre los atributos
                    for (HashMap.Entry<String, String> atributoEntry : atributos.entrySet()) {
                        archivoTS.write("\t-> " + atributoEntry.getKey() + ": " + atributoEntry.getValue());
                        archivoTS.newLine();
                    }

                    archivoTS.write("-----------------------------");
                    archivoTS.newLine();
                }
            }
            archivoTS.flush(); // Opcional: forza la escritura del buffer. Se llama automáticamente al cerrar.
            try (Stream<String> stream = Files.lines(Paths.get("TS.txt"))) {
                stream.forEach(System.out::println); // Imprime cada línea en la consola.
            } catch (IOException e) {
                System.err.println("Error al leer el archivo para imprimirlo: " + e.getMessage());
            }
            System.out.println("\n");

        } catch (IOException e) {
            System.err.println("Error al escribir en el archivo '" + "TS.txt" + "': " + e.getMessage());
        }
    }

    public boolean checkearAmbito(String func, String simbolo, String ambito) {
        String key = simbolo + ambito;
        if (this.tablaSimbolos.containsKey(key)) {
            restarCantidadSimbolo(simbolo);
            return true;
        }
        return false;
    }

    public void setTipo(String lexema, String tipo) {
        if (this.tablaSimbolos.containsKey(lexema)) {
            HashMap<String, String> atributos = this.tablaSimbolos.get(lexema);
            atributos.put("tipo", tipo);
            this.tablaSimbolos.put(lexema, atributos);
        }
    }

    public void setUso(String lexema, String uso) {
        if (this.tablaSimbolos.containsKey(lexema)) {
            HashMap<String, String> atributos = this.tablaSimbolos.get(lexema);
            atributos.put("uso", uso);
            this.tablaSimbolos.put(lexema, atributos);
        }
    }

    public void setCantidadParams(String lexema, String listaParams) {
        if (listaParams != null) {
            // Dividimos cada string en un array usando la coma como separador.
            String[] params = listaParams.split(",");
            if (this.tablaSimbolos.containsKey(lexema)) {
                HashMap<String, String> atributo = new HashMap<>(this.tablaSimbolos.get(lexema));
                atributo.put("cantidad parametros",  String.valueOf(params.length));
                this.tablaSimbolos.put(lexema, atributo);
            }
        }
    }
    public int getCantidadParametros(String lexema) {
        if (this.tablaSimbolos.containsKey(lexema) && this.tablaSimbolos.get(lexema).get("cantidad parametros") != null) {
            return Integer.parseInt(this.tablaSimbolos.get(lexema).get("cantidad parametros"));
        }
        return 0;
    }

    public boolean esCVR (String sim) {
        String val = this.tablaSimbolos.get(sim).get("pasaje");
        if (val == null) {
            return false;
        }
        return val.equals("CVR");
    }
    public ArrayList<String> getVariables() {
        ArrayList<String> var = new ArrayList<>();
        for  (HashMap.Entry<String, HashMap<String, String>> entrada : this.tablaSimbolos.entrySet()) {
            String key = entrada.getKey();
            if (entrada.getValue().get("uso") != null) {
                if(!entrada.getValue().get("uso").equals("nombre funcion") && !entrada.getValue().get("uso").equals("cadena")) {
                    var.add(key);
                }
            }
        }
        return var;
    }
    public String getUso(String lexema) {
        if (this.tablaSimbolos.containsKey(lexema)) {
            return this.tablaSimbolos.get(lexema).get("uso");
        }
        else return null;
    }
    public ArrayList<String> getCadenas() {
        ArrayList<String> var = new ArrayList<>();
        for  (HashMap.Entry<String, HashMap<String, String>> entrada : this.tablaSimbolos.entrySet()) {
            String key = entrada.getKey();
            if (entrada.getValue().get("uso") != null) {
                if(entrada.getValue().get("uso").equals("cadena")) {
                    var.add(key);
                }
            }
        }
        return var;
    }
    public String existeSimboloEnAmbitos(String lexema, String ambitoActual) {
        String ambito = ambitoActual;
        if (funcionesEnConstruccion.contains(lexema)) {
            // permitir llamada recursiva
            restarCantidadSimbolo(lexema);
            return null;
        }

        while (ambito != null) {
            String clave = lexema + ambito;

            if (this.tablaSimbolos.containsKey(clave)) {
                return clave;
            }

            // caso especial: llegamos a MAIN
            if (ambito.equals(":MAIN")) {
                clave = lexema + ambito;
                return ambito;           // NO existe ni en MAIN → error
            }

            // subir un nivel de ambito
            int pos = ambito.lastIndexOf(":");
            if (pos <= 0) ambito = ":MAIN";
            else ambito = ambito.substring(0, pos);
        }

        return null; // por seguridad
    }

    public void marcarFuncionEnConstruccion(String nombre) {
        funcionesEnConstruccion.add(nombre);
    }

    public void desmarcarFuncion(String nombre) {
        funcionesEnConstruccion.remove(nombre);
    }

    public boolean funcionEnConstruccion(String nombre) {
        return funcionesEnConstruccion.contains(nombre);
    }


}