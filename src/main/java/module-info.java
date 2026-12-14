module cl.duoc.anteiku {
    requires javafx.controls;
    requires javafx.fxml;

    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens cl.duoc.anteiku to javafx.fxml;
    opens cl.duoc.anteiku.controller to javafx.fxml;
    exports cl.duoc.anteiku;
}