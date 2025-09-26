module com.example.exam {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.apache.poi.ooxml;
    requires jbcrypt;
    requires java.desktop;


    opens exam.year.one to javafx.fxml;
    exports exam.year.one;
}