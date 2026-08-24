module Chat_kor {
	

	requires javafx.controls;
    requires javafx.fxml;

    requires java.sql;

    opens application to javafx.fxml;

    exports application;
}