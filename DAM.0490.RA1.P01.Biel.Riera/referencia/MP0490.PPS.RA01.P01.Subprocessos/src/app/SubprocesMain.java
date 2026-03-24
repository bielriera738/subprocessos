package app;

import java.io.BufferedReader;
import java.io.InputStreamReader;

/**
 * Programa independent que executa un subprocés del sistema operatiu.
 * Aquest exemple fa un "ping" curt i mostra la seva sortida.
 */
public class SubprocesMain {

    public static void main(String[] args) {
        System.out.println("=== Execució d'un subprocés del sistema operatiu ===");

        try {
            // Definim el procés que volem executar
            //ProcessBuilder pb = new ProcessBuilder("ping", "-c", "1", "google.com");
        	//ProcessBuilder pb = new ProcessBuilder("ping", "google.com");
        	ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", "dir", "c:\\");

            // Iniciem el procés
            Process p = pb.start();

            // Llegim la sortida del procés
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(p.getInputStream()));

            String linia;
            while ((linia = reader.readLine()) != null) {
                System.out.println("[SUBPROCÉS] " + linia);
            }

            // Esperem que acabi i mostrem el codi de retorn
            p.waitFor();
            System.out.println("Subprocés finalitzat amb codi: " + p.exitValue());

        } catch (Exception e) {
            System.err.println("Error executant subprocés: " + e.getMessage());
        }
    }
}
