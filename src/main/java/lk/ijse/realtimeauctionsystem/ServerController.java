package lk.ijse.realtimeauctionsystem;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CopyOnWriteArrayList;

public class ServerController {
//    @FXML
//    private Button btnSend;
//
//    @FXML
//    private Button btnDisconnect;
//
//    @FXML
//    private Label lblHighestBid;
//
//    @FXML
//    private Label lblName;
//
//    @FXML
//    private TextArea txtArea;
//
//    @FXML
//    private TextField txtField;

    public static ServerSocket serverSocket = null;
    public static final List<Socket> clients = new CopyOnWriteArrayList<>();
    public static String highBidClientName = "";
    public static double highestBid = 0;



    public static void serverStart() {
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(6000);
//                Platform.runLater(() -> txtArea.appendText("Server started...\n"));
                System.out.println("Server started...\n");

                new Thread(()->{
                    handleSendMassage(false);
                });

                while (true) {
                    Socket socket = serverSocket.accept();
                    clients.add(socket);

//                    Platform.runLater(() -> txtArea.appendText("New client connected\n"));
                    System.out.println("New client connected\n");

                    // handle each client in separate thread
                    new Thread(() -> handleClient(socket)).start();
                }

            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private static void handleClient(Socket socket) {
        try {
            DataInputStream in = new DataInputStream(socket.getInputStream());
            String clientName = "anonymous";



            while (true) {

                String message = in.readUTF();

                if(message.contains("JOIN:")){
                    clientName = message.substring(5);
                    System.out.println("Client Connected: "+clientName);

                } else if (message.contains("BID:")) {
                    double clientBid = Double.parseDouble(message.substring(4));
                    synchronized (socket){
                        if(clientBid <= highestBid){
                            broadcast("REJECTED:your bid is too low",socket,false);
                            System.out.println("BID REJECTED -- "+clientName+" LKR "+clientBid+" too low");
                        }else {
                            highestBid = clientBid;
                            highBidClientName = clientName;

                            broadcast("UPDATE:"+clientName+": "+clientBid,socket,true);
                            System.out.println("BID ACCEPTED -- "+clientName+" LKR "+clientBid+" new highest");

                        }
                    }
                }
                System.out.println(message + "\n");
            }

        } catch (IOException e) {
//            Platform.runLater(() -> txtArea.appendText("Client disconnected\n"));
            System.out.println("Client disconnected\n");

            e.printStackTrace();
        } finally {
            clients.remove(socket);
            try {
                socket.close();
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    private static void broadcast(String message, Socket sender,boolean isBidAllowed) {
        for (Socket socket : clients) {

            if (!isBidAllowed ){
                try {
                    DataOutputStream out = new DataOutputStream(sender.getOutputStream());
                    out.writeUTF(message);
                    out.flush();
                } catch (IOException e) {
                    e.printStackTrace();
                }

                return;
            }
//            if (socket == sender) {
//                continue; // Don't echo back to the sender
//            }
            synchronized (socket) {
                try {
                    DataOutputStream out = new DataOutputStream(socket.getOutputStream());
                    out.writeUTF(message);
                    out.flush();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

    }


    private static void handleSendMassage(boolean isStop) {
        Scanner scanner = new Scanner(System.in);

        while (!isStop){
            System.out.println("Enter: ");
            String text = scanner.nextLine();

            if(text.equals("END")){
                System.out.println();
            }

            if (text != null && !text.trim().isEmpty()) {

//            broadcast("Server: "+txtField.getText(), null); // null sender = server, send to all clients
//            txtArea.appendText("Server: " + txtField.getText() + "\n");
                System.out.println("Server: " + text + "\n");

            }
        }

    }

}
