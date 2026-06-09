package lk.ijse.realtimeauctionsystem;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import javax.swing.*;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import static lk.ijse.realtimeauctionsystem.BidItemDetails.highestBid;
import static lk.ijse.realtimeauctionsystem.BidItemDetails.itemName;
import static lk.ijse.realtimeauctionsystem.BidItemDetails.highBidClientName;

public class Client1Controller {
    @FXML
    private Button btnSend;

    @FXML
    private Button btnDisconnect;

    @FXML
    private Label lblHighestBid;

    @FXML
    private Label lblName;

    @FXML
    private TextArea txtArea;

    @FXML
    private TextField txtField;

    DataInputStream dis;
    DataOutputStream dos;
    Socket remoteSocket = null;
    String message = "";
    File fileToSend = null;
    String clientName = "Hasitha";


    public void initialize() {
        lblHighestBid.setText("Current Highest Bid "+highestBid);
        lblName.setText(clientName);

        new Thread(() -> {
            try {
                remoteSocket = new Socket("127.0.0.1", 6000);
                Platform.runLater(() -> {
                    txtArea.appendText("Connected to server...\n");
                });


                sentNameToServer();



                dis = new DataInputStream(remoteSocket.getInputStream());

                while (true) {


                    message = dis.readUTF();
                    lblHighestBid.setText("Current Highest Bid "+highestBid);


                    final String receivedMsg = message;
                    Platform.runLater(() -> {
                        txtArea.appendText(receivedMsg + "\n");
                    });

                    if (message.startsWith("REJECTED:")) {
                        Platform.runLater(()->{
                            txtArea.appendText(message);
                        });
                    }
                }

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }).start();
    }

    private void sentNameToServer(){
        try{
            dos = new DataOutputStream(remoteSocket.getOutputStream());
            dos.writeUTF("JOIN:"+clientName);
            dos.flush();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    private void handleSendMassage(ActionEvent event) {
        try {
            dos = new DataOutputStream(remoteSocket.getOutputStream());
            String text = txtField.getText();
            try{
                double bid = Double.parseDouble(text.trim());
            } catch (NumberFormatException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR,"Inavalid bid");
                alert.setTitle("Error");
                alert.show();
                return;
            }

            // write message to server if not empty
            if (text != null && !text.trim().isEmpty()) {

                Platform.runLater(()->{
                    txtArea.appendText("YOUR BID: "+text+"\n");
                });
                dos.writeUTF("BID:"+text);
                dos.flush();
            }


        } catch (Exception e) {
            e.printStackTrace();
        }

        txtField.setText("");
    }
}
