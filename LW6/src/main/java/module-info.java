module org.mathengine.lw6 {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;

    opens org.mathengine.lw6 to javafx.fxml;
    exports org.mathengine.lw6;
}