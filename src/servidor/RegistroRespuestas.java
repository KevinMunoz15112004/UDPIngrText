package servidor;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RegistroRespuestas {

    private static final String ARCHIVO = "respuestas.txt";

    public static void guardar(String ip, String pregunta, String respuestaTexto, String resultado) {

        try (PrintWriter out = new PrintWriter(new FileWriter(ARCHIVO, true))) {

            String fecha = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            out.println(ip + " | " + fecha + " | " + pregunta + " | " + respuestaTexto + " | " + resultado);

        } catch (Exception e) {
            System.out.println("Error guardando respuesta");
        }
    }
}