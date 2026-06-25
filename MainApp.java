import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        MainFrame frame = new MainFrame(primaryStage);
        frame.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
