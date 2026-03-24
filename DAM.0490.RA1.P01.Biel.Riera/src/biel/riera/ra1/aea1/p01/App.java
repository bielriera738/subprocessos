package biel.riera.ra1.aea1.p01;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Scanner;

/**
 * Aplicació que executa un subprocés del sistema per guardar contingut
 * de text en un arxiu especificat per l'usuari.
 */
public class App {

    public static void main(String[] args) {
        System.out.println("=== Guardar contingut en arxiu mitjançant subprocés ===\n");

        // Crear un Scanner per llegir des de consola
        Scanner scanner = new Scanner(System.in);

        try {
            // Demanar el contingut del text
            System.out.print("Entra el contingut que vols guardar en l'arxiu: ");
            String contingut = scanner.nextLine();

            // Demanar la ruta de l'arxiu
            System.out.print("Entra la ruta on guardar l'arxiu (ex: Descargas, C:\\temp, etc.): ");
            String rutaInput = scanner.nextLine().trim();

            // Demanar el nom de l'arxiu
            System.out.print("Entra el nom de l'arxiu (ex: fitxer.txt): ");
            String nomArxiu = scanner.nextLine().trim();

            // Resolver la ruta (convertir rutas relativas a absolutes)
            String rutaResolucio = resolverRuta(rutaInput);

            // Crear la ruta completa
            String rutaCompleta = rutaResolucio + "\\" + nomArxiu;

            System.out.println("\n=== Executant subprocés ===");
            System.out.println("Guardant en: " + rutaCompleta);

            // Crear el directorio si no existe
            String dirPart = rutaCompleta.substring(0, rutaCompleta.lastIndexOf("\\"));
            crearDirectori(dirPart);

            // Executar el comando de sistema per crear l'arxiu
            // Escapar correctament les cometes i barres invertides per a cmd.exe
            String contingutEscaped = contingut.replace("\"", "\\\"");
            ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", 
                    "echo " + contingutEscaped + " > \"" + rutaCompleta + "\"");

            // Iniciar el procés
            Process p = pb.start();

            // Llegir la sortida (si n'hi ha)
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(p.getInputStream()));

            String linia;
            while ((linia = reader.readLine()) != null) {
                System.out.println("[SUBPROCÉS] " + linia);
            }

            // Llegir errors si n'hi ha
            BufferedReader errorReader = new BufferedReader(
                    new InputStreamReader(p.getErrorStream()));

            while ((linia = errorReader.readLine()) != null) {
                System.err.println("[ERROR] " + linia);
            }

            // Esperar que acabi el procés
            int codiRetorn = p.waitFor();
            System.out.println("\nSubprocés finalitzat amb codi de retorn: " + codiRetorn);

            // Verificar si l'arxiu s'ha creat
            if (Files.exists(Paths.get(rutaCompleta))) {
                System.out.println("✓ Arxiu creat correctament en: " + rutaCompleta);
            } else {
                System.out.println("✗ Error al crear l'arxiu. Verifica la ruta i els permisos.");
            }

        } catch (Exception e) {
            System.err.println("Error al executar el subprocés: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }

    /**
     * Resol la ruta donada per l'usuari convertint rutas relativas a absolutes.
     */
    private static String resolverRuta(String ruta) {
        String userHome = System.getProperty("user.home");

        // Casos especials de rutas relativas comunes
        if (ruta.equalsIgnoreCase("Descargas") || ruta.equalsIgnoreCase("Downloads")) {
            return userHome + "\\Downloads";
        } else if (ruta.equalsIgnoreCase("Escritorio") || ruta.equalsIgnoreCase("Desktop")) {
            return userHome + "\\Desktop";
        } else if (ruta.equalsIgnoreCase("Documentos") || ruta.equalsIgnoreCase("Documents")) {
            return userHome + "\\Documents";
        } else if (ruta.startsWith("~")) {
            // Converter ~ a ruta casa de l'usuari
            return ruta.replace("~", userHome);
        } else if (ruta.startsWith(".")) {
            // Converter rutas relatives a la carpeta actual
            return System.getProperty("user.dir") + "\\" + ruta;
        } else {
            // Retornar como tal si es una ruta absoluta o valida
            return ruta;
        }
    }

    /**
     * Crea el directorio si no existe.
     */
    private static void crearDirectori(String rutaDir) {
        try {
            Files.createDirectories(Paths.get(rutaDir));
        } catch (Exception e) {
            System.err.println("Avís: No es pot crear el directori automàticament: " + e.getMessage());
        }
    }
}
