module org.clientfx {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires jdk.compiler;
    requires org.apache.logging.log4j;

    requires org.services;
    requires org.model;
    requires org.network;

    opens org.clientfx.gui to javafx.fxml;
    exports org.clientfx;
}