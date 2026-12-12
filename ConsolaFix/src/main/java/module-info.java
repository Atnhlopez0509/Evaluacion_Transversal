module cl.duoc.consolafix {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    requires org.kordamp.bootstrapfx.core;

    opens cl.duoc.consolafix to javafx.fxml;
    opens cl.duoc.consolafix.controller to javafx.fxml;
    exports cl.duoc.consolafix;
}
