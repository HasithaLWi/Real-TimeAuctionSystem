package lk.ijse.realtimeauctionsystem;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ServerApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {

        ServerController.serverStart();

        FXMLLoader fxmlLoader = new FXMLLoader(ServerApplication.class.getResource("client1-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);
        stage.setTitle("Hasitha");
        stage.setScene(scene);
        stage.show();



    }
}
