package lk.ijse.realtimeauctionsystem;



import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CopyOnWriteArrayList;

import static lk.ijse.realtimeauctionsystem.BidItemDetails.highestBid;
import static lk.ijse.realtimeauctionsystem.BidItemDetails.itemName;
import static lk.ijse.realtimeauctionsystem.BidItemDetails.highBidClientName;


public class ServerController {


    public static ServerSocket serverSocket = null;
    public static final List<Socket> clients = new CopyOnWriteArrayList<>();
//    public static String highBidClientName = "";
//    public static double highestBid = 5000;
//    public static String itemName = "Vintage Watch";



    public static void serverStart() {
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(6000);
//                Platform.runLater(() -> txtArea.appendText("Server started...\n"));
                System.out.println("[Auction Server Started --- Port 6000]");
                System.out.println("[Item: ]"+itemName+" | Starting Price: LKR "+highestBid);






                System.out.println("debug");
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
                            handleSendMassage();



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
                    System.out.println("debug");
                } catch (IOException e) {
                    e.printStackTrace();
                }

                return;
            }
            if (socket == sender) {
                continue; // Don't echo back to the sender
            }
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


    public static void handleSendMassage() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Do you want to end Auction? Enter - END");


            System.out.println("Enter: ");
            String text = scanner.nextLine();

            if(text.equals("END")){
                System.out.println("[Auction Closed] Winner: "+highBidClientName+" -- LKR "+highestBid);

                highBidClientName = "";
                highestBid = 0;
                itemName ="";
                try{
//                    serverSocket.close();
                    System.out.println("[Auction END...]");

                } catch (Exception e) {
//                    throw new RuntimeException(e);
                }

            }else{
                broadcast("[Auction Continue...]",new Socket(),true);

            }


    }

}
