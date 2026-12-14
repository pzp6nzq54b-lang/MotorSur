module com.example.motorsur {
    requires javafx.controls;
    requires javafx.fxml;

    // Permite utilizar JDBC
    requires java.sql;

    // Controlador JDBC de MySQL: NO se declara aquí. Maven/IntelliJ dejan el conector
    // en el classpath y DriverManager lo encuentra solo. (Ojo: "requires com.mysql.cj;"
    // NO compila, porque ese no es el nombre de módulo del conector).
    //requires com.mysql.cj;

    // Permisos para JavaFX
    opens com.example.motorsur to javafx.fxml;
    opens com.example.motorsur.controller to javafx.fxml;
    opens com.example.motorsur.model to javafx.base;
    exports com.example.motorsur;
}
