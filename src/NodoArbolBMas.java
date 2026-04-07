

import java.util.ArrayList;
import java.util.List;

public class NodoArbolBMas {

    List<Integer> listaClaves;
    boolean esHoja;
    List<NodoArbolBMas> listaHijos;
    NodoArbolBMas siguiente;
    List<String> listaValores;

    public NodoArbolBMas(boolean esHoja) {
        this.esHoja = esHoja;
        this.listaClaves = new ArrayList<>();
        this.listaHijos = new ArrayList<>();
        this.listaValores = new ArrayList<>();
        this.siguiente = null;
    }
}