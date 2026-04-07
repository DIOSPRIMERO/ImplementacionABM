


import java.util.ArrayList;
import java.util.List;

public class ArbolBMas {

    private NodoArbolBMas raiz;
    private int orden;

    public ArbolBMas(int orden) {
        if (orden < 3) orden = 3;
        this.orden = orden;
        this.raiz = new NodoArbolBMas(true);
    }

    //insertar clave y valor en el arbol
    public void insertar(int clave, String valor) {
        if (raiz.listaClaves.size() == orden - 1) {
            NodoArbolBMas nuevaRaiz = new NodoArbolBMas(false);
            nuevaRaiz.listaHijos.add(raiz);
            dividirHijo(nuevaRaiz, 0);
            raiz = nuevaRaiz;
        }
        insertarNoLleno(raiz, clave, valor);
    }

    private void insertarNoLleno(NodoArbolBMas nodo, int clave, String valor) {
        int i = nodo.listaClaves.size() - 1;

        if (nodo.esHoja) {
            nodo.listaClaves.add(0);
            nodo.listaValores.add(null);

            while (i >= 0 && clave < nodo.listaClaves.get(i)) {
                nodo.listaClaves.set(i + 1, nodo.listaClaves.get(i));
                nodo.listaValores.set(i + 1, nodo.listaValores.get(i));
                i--;
            }
            nodo.listaClaves.set(i + 1, clave);
            nodo.listaValores.set(i + 1, valor);

        } else {
            while (i >= 0 && clave < nodo.listaClaves.get(i)) i--;
            i++;

            if (nodo.listaHijos.get(i).listaClaves.size() == orden - 1) {
                dividirHijo(nodo, i);
                if (clave > nodo.listaClaves.get(i)) i++;
            }
            insertarNoLleno(nodo.listaHijos.get(i), clave, valor);
        }
    }

    //divide el hijo cuando llega al maximo de claves permitidas
    public void dividirHijo(NodoArbolBMas padre, int indice) {
        NodoArbolBMas hijoLleno = padre.listaHijos.get(indice);
        NodoArbolBMas hijoNuevo = new NodoArbolBMas(hijoLleno.esHoja);
        int mitad = (orden - 1) / 2;

        if (hijoLleno.esHoja) {
            for (int j = mitad; j < hijoLleno.listaClaves.size(); j++) {
                hijoNuevo.listaClaves.add(hijoLleno.listaClaves.get(j));
                hijoNuevo.listaValores.add(hijoLleno.listaValores.get(j));
            }
            hijoLleno.listaClaves.subList(mitad, hijoLleno.listaClaves.size()).clear();
            hijoLleno.listaValores.subList(mitad, hijoLleno.listaValores.size()).clear();

            hijoNuevo.siguiente = hijoLleno.siguiente;
            hijoLleno.siguiente = hijoNuevo;
            padre.listaClaves.add(indice, hijoNuevo.listaClaves.get(0));

        } else {
            int claveSube = hijoLleno.listaClaves.get(mitad);

            for (int j = mitad + 1; j < hijoLleno.listaClaves.size(); j++)
                hijoNuevo.listaClaves.add(hijoLleno.listaClaves.get(j));
            for (int j = mitad + 1; j < hijoLleno.listaHijos.size(); j++)
                hijoNuevo.listaHijos.add(hijoLleno.listaHijos.get(j));

            hijoLleno.listaClaves.subList(mitad, hijoLleno.listaClaves.size()).clear();
            hijoLleno.listaHijos.subList(mitad + 1, hijoLleno.listaHijos.size()).clear();
            padre.listaClaves.add(indice, claveSube);
        }

        padre.listaHijos.add(indice + 1, hijoNuevo);
    }

    //busca un elemento por clave y retorna su valor
    public String buscar(int clave) {
        return buscarEnNodo(raiz, clave);
    }

    private String buscarEnNodo(NodoArbolBMas nodo, int clave) {
        int i = 0;
        while (i < nodo.listaClaves.size() && clave > nodo.listaClaves.get(i)) i++;

        if (nodo.esHoja) {
            if (i < nodo.listaClaves.size() && nodo.listaClaves.get(i) == clave)
                return nodo.listaValores.get(i);
            return null;
        } else {
            if (i < nodo.listaClaves.size() && nodo.listaClaves.get(i) == clave) i++;
            return buscarEnNodo(nodo.listaHijos.get(i), clave);
        }
    }

    //elimina un elemento por clave y rebalancea si es necesario
    public void eliminar(int clave) {
        eliminarDeNodo(raiz, clave);
        if (!raiz.esHoja && raiz.listaClaves.isEmpty())
            raiz = raiz.listaHijos.get(0);
    }

    private void eliminarDeNodo(NodoArbolBMas nodo, int clave) {
        int minClaves = (int) Math.ceil((orden - 1) / 2.0);

        if (nodo.esHoja) {
            int idx = nodo.listaClaves.indexOf(clave);
            if (idx != -1) {
                nodo.listaClaves.remove(idx);
                nodo.listaValores.remove(idx);
            }
        } else {
            int i = 0;
            while (i < nodo.listaClaves.size() && clave >= nodo.listaClaves.get(i)) i++;

            NodoArbolBMas hijo = nodo.listaHijos.get(i);

            if (hijo.listaClaves.size() <= minClaves) {
                if (i > 0 && nodo.listaHijos.get(i - 1).listaClaves.size() > minClaves) {
                    prestarDeIzquierda(nodo, i);
                } else if (i < nodo.listaHijos.size() - 1
                        && nodo.listaHijos.get(i + 1).listaClaves.size() > minClaves) {
                    prestarDeDerecha(nodo, i);
                } else {
                    if (i > 0) { fusionar(nodo, i - 1); i--; }
                    else fusionar(nodo, i);
                }
                hijo = nodo.listaHijos.get(i);
            }

            eliminarDeNodo(hijo, clave);
            actualizarClaves(nodo);
        }
    }

    private void prestarDeIzquierda(NodoArbolBMas padre, int indice) {
        NodoArbolBMas hijo = padre.listaHijos.get(indice);
        NodoArbolBMas hermanoIzq = padre.listaHijos.get(indice - 1);

        if (hijo.esHoja) {
            int ultimaClave = hermanoIzq.listaClaves.remove(hermanoIzq.listaClaves.size() - 1);
            String ultimoValor = hermanoIzq.listaValores.remove(hermanoIzq.listaValores.size() - 1);
            hijo.listaClaves.add(0, ultimaClave);
            hijo.listaValores.add(0, ultimoValor);
            padre.listaClaves.set(indice - 1, hijo.listaClaves.get(0));
        } else {
            hijo.listaClaves.add(0, padre.listaClaves.get(indice - 1));
            hijo.listaHijos.add(0, hermanoIzq.listaHijos.remove(hermanoIzq.listaHijos.size() - 1));
            padre.listaClaves.set(indice - 1, hermanoIzq.listaClaves.remove(hermanoIzq.listaClaves.size() - 1));
        }
    }

    private void prestarDeDerecha(NodoArbolBMas padre, int indice) {
        NodoArbolBMas hijo = padre.listaHijos.get(indice);
        NodoArbolBMas hermanoDer = padre.listaHijos.get(indice + 1);

        if (hijo.esHoja) {
            int primeraClave = hermanoDer.listaClaves.remove(0);
            String primerValor = hermanoDer.listaValores.remove(0);
            hijo.listaClaves.add(primeraClave);
            hijo.listaValores.add(primerValor);
            padre.listaClaves.set(indice, hermanoDer.listaClaves.get(0));
        } else {
            hijo.listaClaves.add(padre.listaClaves.get(indice));
            hijo.listaHijos.add(hermanoDer.listaHijos.remove(0));
            padre.listaClaves.set(indice, hermanoDer.listaClaves.remove(0));
        }
    }

    private void fusionar(NodoArbolBMas padre, int indice) {
        NodoArbolBMas hijoIzq = padre.listaHijos.get(indice);
        NodoArbolBMas hijoDer = padre.listaHijos.get(indice + 1);

        if (hijoIzq.esHoja) {
            hijoIzq.listaClaves.addAll(hijoDer.listaClaves);
            hijoIzq.listaValores.addAll(hijoDer.listaValores);
            hijoIzq.siguiente = hijoDer.siguiente;
        } else {
            hijoIzq.listaClaves.add(padre.listaClaves.get(indice));
            hijoIzq.listaClaves.addAll(hijoDer.listaClaves);
            hijoIzq.listaHijos.addAll(hijoDer.listaHijos);
        }

        padre.listaClaves.remove(indice);
        padre.listaHijos.remove(indice + 1);
    }

    private void actualizarClaves(NodoArbolBMas nodo) {
        if (nodo.esHoja) return;
        for (int i = 0; i < nodo.listaHijos.size() - 1; i++) {
            NodoArbolBMas hoja = nodo.listaHijos.get(i + 1);
            while (!hoja.esHoja) hoja = hoja.listaHijos.get(0);
            if (!hoja.listaClaves.isEmpty() && i < nodo.listaClaves.size())
                nodo.listaClaves.set(i, hoja.listaClaves.get(0));
        }
    }

    //busca la clave de inicio y muestra los siguientes n elementos usando el enlace entre hojas
    public void recorrerRango(int clave, int n) {
        NodoArbolBMas hoja = encontrarHoja(raiz, clave);

        if (hoja == null) {
            mostrarMensaje("No se encontro la clave de inicio en el arbol");
            return;
        }

        int inicio = 0;
        while (inicio < hoja.listaClaves.size() && hoja.listaClaves.get(inicio) < clave) inicio++;

        if (inicio >= hoja.listaClaves.size()) {
            mostrarMensaje("No se encontro la clave " + clave + " en el arbol");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Recorrido de ").append(n).append(" elemento(s) desde la clave ").append(clave).append(":\n\n");

        int contador = 0;
        NodoArbolBMas actual = hoja;
        int pos = inicio;

        while (actual != null && contador < n) {
            if (pos < actual.listaClaves.size()) {
                sb.append("Clave: ").append(actual.listaClaves.get(pos))
                        .append("  |  Valor: ").append(actual.listaValores.get(pos)).append("\n");
                contador++;
                pos++;
            } else {
                actual = actual.siguiente;
                pos = 0;
            }
        }

        if (contador == 0) sb.append("No hay elementos para mostrar");

        mostrarMensaje(sb.toString());
    }

    private NodoArbolBMas encontrarHoja(NodoArbolBMas nodo, int clave) {
        if (nodo.esHoja) return nodo;
        int i = 0;
        while (i < nodo.listaClaves.size() && clave >= nodo.listaClaves.get(i)) i++;
        return encontrarHoja(nodo.listaHijos.get(i), clave);
    }

    //recorre todas las hojas en orden y retorna el contenido como string
    public String obtenerTodo() {
        NodoArbolBMas hoja = raiz;
        while (!hoja.esHoja) hoja = hoja.listaHijos.get(0);

        if (hoja.listaClaves.isEmpty()) return "El arbol esta vacio";

        StringBuilder sb = new StringBuilder();
        while (hoja != null) {
            for (int i = 0; i < hoja.listaClaves.size(); i++) {
                sb.append("Clave: ").append(hoja.listaClaves.get(i))
                        .append("  |  Valor: ").append(hoja.listaValores.get(i)).append("\n");
            }
            hoja = hoja.siguiente;
        }
        return sb.toString();
    }

    private void mostrarMensaje(String msg) {
        javax.swing.JOptionPane.showMessageDialog(null, msg);
    }
}