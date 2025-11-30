module org.jpateste {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;
    requires jakarta.persistence;


    opens org.jpateste to javafx.fxml;
    exports org.jpateste;
    exports org.model;
    opens org.model to javafx.fxml;
}