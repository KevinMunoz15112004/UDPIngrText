package cliente;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class ControladorCliente {

    @FXML private Label lblPregunta;
    @FXML private TextField txtRespuesta;
    @FXML private Label lblOpciones;
    @FXML private Label lblResultado;
    @FXML private Button btnResponder;

    private int numeroPregunta = 1;
    private int totalRespondidas = 0;
    private int puntaje = 0;
    private DatagramSocket socket;
    private InetAddress servidor;

    @FXML
    public void initialize() {
        new Thread(() -> {
            try {
                socket = new DatagramSocket();
                servidor = InetAddress.getByName("localhost");
                enviar("PREGUNTA");
                String data = recibir();
                Platform.runLater(() -> mostrarPregunta(data));
            } catch (Exception e) {
                Platform.runLater(() ->
                        lblResultado.setText("Error de conexión")
                );
            }
        }).start();
    }

    private void mostrarPregunta(String data) {
        String[] partes = data.split("\\|");
        lblPregunta.setText("PREGUNTA " + numeroPregunta + " | " + partes[0]);

        lblOpciones.setText(
                "A) " + partes[1] + "\n" +
                        "B) " + partes[2] + "\n" +
                        "C) " + partes[3] + "\n" +
                        "D) " + partes[4]
        );

        lblResultado.setText(""); // limpiar
    }

    @FXML
    private void responder() {
        new Thread(() -> {
            try {

                String input = txtRespuesta.getText().trim().toUpperCase();

                if (!(input.equals("A") || input.equals("B") || input.equals("C") || input.equals("D"))) {
                    Platform.runLater(() ->
                            lblResultado.setText("Ingrese solo A, B, C o D")
                    );
                    return;
                }

                enviar("RESPUESTA|" + input);

                String resultado = recibir();

                if (resultado.equals("CORRECTO")) {
                    puntaje++;
                }

                totalRespondidas++;

                Platform.runLater(() -> {
                    lblResultado.setText(resultado);
                    txtRespuesta.clear();
                });

                enviar("PREGUNTA");
                String nueva = recibir();

                if (nueva.equals("FIN")) {
                    Platform.runLater(() -> {
                        mostrarResultadoFinal();
                        btnResponder.setDisable(true);
                        txtRespuesta.setDisable(true);
                    });
                    return;
                }

                Platform.runLater(() -> {
                    numeroPregunta++;
                    mostrarPregunta(nueva);
                });

            } catch (Exception e) {
                Platform.runLater(() ->
                        lblResultado.setText("Error")
                );
            }
        }).start();
    }

    private void enviar(String msg) throws Exception {
        byte[] data = msg.getBytes();
        DatagramPacket packet = new DatagramPacket(data, data.length, servidor, 5000);
        socket.send(packet);
    }

    private String recibir() throws Exception {
        byte[] buffer = new byte[1024];
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
        socket.receive(packet);
        return new String(packet.getData(), 0, packet.getLength());
    }

    private void mostrarResultadoFinal() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Resultado final");
        alert.setHeaderText("Examen terminado");
        alert.setContentText("Tu puntaje es: " + puntaje + " / " + totalRespondidas);

        alert.showAndWait();

        lblPregunta.setText("Examen finalizado");
        lblResultado.setText("Puntaje: " + puntaje);
    }
}