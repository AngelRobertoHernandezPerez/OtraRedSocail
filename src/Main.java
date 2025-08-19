import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class Main {

    static List<Fila> registros = new ArrayList<>();
    static Map<String, Integer> indiceMes = new HashMap<>();
    static String[] meses = {
            "ENERO","FEBRERO","MARZO","ABRIL","MAYO","JUNIO",
            "JULIO","AGOSTO","SEPTIEMBRE","OCTUBRE","NOVIEMBRE","DICIEMBRE"
    };

    public static void main(String[] args) {
        inicializarMeses();
        cargarCSV("datos_redes_sociales.csv");

        calcularTwitterSeguidores();

        Scanner sc = new Scanner(System.in);
        System.out.print("Ingrese mes inicial para comparar YouTube: ");
        String mesInicio = sc.nextLine().toUpperCase();
        System.out.print("Ingrese mes final para comparar YouTube: ");
        String mesFin = sc.nextLine().toUpperCase();

        calcularYouTubeVisualizaciones(mesInicio, mesFin);
        calcularPromedioCrecimiento();
        calcularPromedioMeGusta();
    }
    static void inicializarMeses() {
        for (int i = 0; i < meses.length; i++) {
            indiceMes.put(meses[i], i);
        }
    }

    static void cargarCSV(String archivo) {
        try (BufferedReader lector = new BufferedReader(new FileReader(archivo))) {
            lector.readLine();
            String linea;
            while ((linea = lector.readLine()) != null) {
                registros.add(parseFila(linea));
            }
        } catch (IOException e) {
            System.out.println("Error al leer el archivo: " + archivo);
        }
    }

    static Fila parseFila(String linea) {
        String[] columnas = linea.split(",");
        Fila fila = new Fila(columnas[0], columnas[1]);

        for (int i = 0; i < 12; i++) {
            try {
                fila.meses[i] = Integer.parseInt(columnas[i + 3].replaceAll("[^0-9]", ""));
            } catch (NumberFormatException e) {
                fila.meses[i] = 0;
            }
        }
        return fila;
    }

    static void calcularTwitterSeguidores() {
        for (Fila f : registros) {
            if (f.red.equalsIgnoreCase("TWITTER") && f.concepto.startsWith("SEGUIDORES")) {
                int diferencia = f.meses[indiceMes.get("JUNIO")] - f.meses[indiceMes.get("ENERO")];
                System.out.println("Diferencia de seguidores en Twitter de Enero y Junio): " + diferencia);
            }
        }
    }

    static void calcularYouTubeVisualizaciones(String mesInicio, String mesFin) {
        int idxInicio = indiceMes.getOrDefault(mesInicio.toUpperCase(), -1);
        int idxFin = indiceMes.getOrDefault(mesFin.toUpperCase(), -1);

        if (idxInicio == -1 || idxFin == -1) {
            System.out.println("Error: Mes no válido");
            return;
        }

        for (Fila f : registros) {
            if (f.red.equalsIgnoreCase("YOUTUBE") && f.concepto.equalsIgnoreCase("VISUALIZACIONES")) {
                int diff = f.meses[idxFin] - f.meses[idxInicio];
                System.out.println("Diferencia de visualizaciones en YouTube (" + mesInicio + "-" + mesFin + "): " + diff);
            }
        }
    }

    static void calcularPromedioCrecimiento() {
        for (Fila f : registros) {
            boolean twitter = f.red.equalsIgnoreCase("TWITTER") && f.concepto.contains("CRECIMIENTO DE FOLLOWERS");
            boolean facebook = f.red.equalsIgnoreCase("FACEBOOK") && f.concepto.contains("CRECIMIENTO (seguidores)");

            if (twitter || facebook) {
                double promedio = promedioParcial(f.meses, 6);
                System.out.println("Promedio de crecimiento (" + f.red + "): " + promedio);
            }
        }
    }

    static void calcularPromedioMeGusta() {
        for (Fila f : registros) {
            if (f.concepto.toUpperCase().contains("ME GUSTA")) {
                double promedio = promedioParcial(f.meses, 6);
                System.out.println("Promedio de 'Me gusta' (" + f.red + "): " + promedio);
            }
        }
    }
    static double promedioParcial(int[] valores, int limite) {
        int suma = 0;
        for (int i = 0; i < limite; i++) suma += valores[i];
        return suma / (double) limite;
    }
}
class Fila {
    String red;
    String concepto;
    int[] meses;

    Fila(String red, String concepto) {
        this.red = red;
        this.concepto = concepto;
        this.meses = new int[12];
    }
}
