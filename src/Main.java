

import javax.swing.JOptionPane;

public class Main {

    static ArbolBMas arbol;

    public static void main(String[] args) {

        //pedir el orden al iniciar
        String input = JOptionPane.showInputDialog(null,
                "Bienvenido al Arbol B+\n\nIngrese el orden del arbol (minimo 3, recomendado 4 o 5):",
                "Arbol B+ - Configuracion",
                JOptionPane.QUESTION_MESSAGE);

        if (input == null) {
            JOptionPane.showMessageDialog(null, "Programa cerrado");
            return;
        }

        int orden;
        try {
            orden = Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Valor no valido, se usara orden 4 por defecto");
            orden = 4;
        }

        if (orden < 3) {
            JOptionPane.showMessageDialog(null, "El orden minimo es 3, se usara orden 3");
            orden = 3;
        }

        arbol = new ArbolBMas(orden);
        JOptionPane.showMessageDialog(null, "Arbol B+ de orden " + orden + " creado correctamente");

        //menu principal en bucle
        boolean salir = false;
        while (!salir) {
            String[] opciones = {
                    "Insertar elemento",
                    "Buscar elemento",
                    "Eliminar elemento",
                    "Recorrer rango",
                    "Mostrar todos",
                    "Salir"
            };

            int opcion = JOptionPane.showOptionDialog(null,
                    "Seleccione una opcion:",
                    "Arbol B+ - Menu Principal",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    opciones,
                    opciones[0]);

            switch (opcion) {
                case 0: opcionInsertar(); break;
                case 1: opcionBuscar(); break;
                case 2: opcionEliminar(); break;
                case 3: opcionRecorrerRango(); break;
                case 4: opcionMostrarTodo(); break;
                case 5:
                case JOptionPane.CLOSED_OPTION:
                    salir = true;
                    JOptionPane.showMessageDialog(null, "Hasta luego");
                    break;
            }
        }
    }

    private static void opcionInsertar() {
        String inputClave = JOptionPane.showInputDialog(null,
                "Ingrese la clave (numero entero):",
                "Insertar elemento",
                JOptionPane.QUESTION_MESSAGE);

        if (inputClave == null) return;

        int clave;
        try {
            clave = Integer.parseInt(inputClave.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "La clave debe ser un numero entero");
            return;
        }

        String valor = JOptionPane.showInputDialog(null,
                "Ingrese el valor (texto):",
                "Insertar elemento",
                JOptionPane.QUESTION_MESSAGE);

        if (valor == null) return;

        //verificar si la clave ya existe
        if (arbol.buscar(clave) != null) {
            int confirmacion = JOptionPane.showConfirmDialog(null,
                    "La clave " + clave + " ya existe en el arbol\n¿Desea reemplazarla?",
                    "Clave duplicada",
                    JOptionPane.YES_NO_OPTION);

            if (confirmacion != JOptionPane.YES_OPTION) return;
            arbol.eliminar(clave);
        }

        arbol.insertar(clave, valor);
        JOptionPane.showMessageDialog(null, "Elemento insertado correctamente\nClave: " + clave + "  |  Valor: " + valor);
    }

    private static void opcionBuscar() {
        String inputClave = JOptionPane.showInputDialog(null,
                "Ingrese la clave a buscar:",
                "Buscar elemento",
                JOptionPane.QUESTION_MESSAGE);

        if (inputClave == null) return;

        int clave;
        try {
            clave = Integer.parseInt(inputClave.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "La clave debe ser un numero entero");
            return;
        }

        String resultado = arbol.buscar(clave);

        if (resultado != null) {
            JOptionPane.showMessageDialog(null,
                    "Elemento encontrado\nClave: " + clave + "  |  Valor: " + resultado);
        } else {
            JOptionPane.showMessageDialog(null,
                    "La clave " + clave + " no existe en el arbol");
        }
    }

    private static void opcionEliminar() {
        String inputClave = JOptionPane.showInputDialog(null,
                "Ingrese la clave a eliminar:",
                "Eliminar elemento",
                JOptionPane.QUESTION_MESSAGE);

        if (inputClave == null) return;

        int clave;
        try {
            clave = Integer.parseInt(inputClave.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "La clave debe ser un numero entero");
            return;
        }

        String existente = arbol.buscar(clave);
        if (existente == null) {
            JOptionPane.showMessageDialog(null, "La clave " + clave + " no existe en el arbol");
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(null,
                "¿Confirma eliminar la clave " + clave + "?\nValor: " + existente,
                "Confirmar eliminacion",
                JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {
            arbol.eliminar(clave);
            JOptionPane.showMessageDialog(null, "Elemento con clave " + clave + " eliminado correctamente");
        }
    }

    private static void opcionRecorrerRango() {
        String inputClave = JOptionPane.showInputDialog(null,
                "Ingrese la clave de inicio:",
                "Recorrer rango",
                JOptionPane.QUESTION_MESSAGE);

        if (inputClave == null) return;

        int clave;
        try {
            clave = Integer.parseInt(inputClave.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "La clave debe ser un numero entero");
            return;
        }

        String inputN = JOptionPane.showInputDialog(null,
                "¿Cuantos elementos desea ver a partir de esa clave?",
                "Recorrer rango",
                JOptionPane.QUESTION_MESSAGE);

        if (inputN == null) return;

        int n;
        try {
            n = Integer.parseInt(inputN.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Debe ingresar un numero entero");
            return;
        }

        if (n <= 0) {
            JOptionPane.showMessageDialog(null, "El numero de elementos debe ser mayor a 0");
            return;
        }

        arbol.recorrerRango(clave, n);
    }

    private static void opcionMostrarTodo() {
        String contenido = arbol.obtenerTodo();
        JOptionPane.showMessageDialog(null, contenido, "Todos los elementos", JOptionPane.INFORMATION_MESSAGE);
    }
}