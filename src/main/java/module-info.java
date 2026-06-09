module lk.ijse.realtimeauctionsystem {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;
    requires java.desktop;


    opens lk.ijse.realtimeauctionsystem to javafx.fxml;
    exports lk.ijse.realtimeauctionsystem;
}