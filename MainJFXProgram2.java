import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import java.sql.*;

public class BatchUpdateDemo extends Application {

    private DBConnectionPanel dbPanel = new DBConnectionPanel();

    private Connection conn;

    @Override
    public void start(Stage primaryStage) {

        BorderPane pane = new BorderPane();
        pane.setCenter(dbPanel);

        Button btnConnect = new Button("Connect to Database");
        Button btnRun = new Button("Run Test");

        TextArea ta = new TextArea();
        ta.setEditable(false);

        ToolBar toolBar = new ToolBar(btnConnect, btnRun);
        pane.setTop(toolBar);
        pane.setBottom(ta);

        btnConnect.setOnAction(e -> {
            try {
                conn = dbPanel.getConnection();
                ta.appendText("Connected to database.\n");
            } catch (Exception ex) {
                ta.appendText("Connection failed: " + ex.getMessage() + "\n");
            }
        });

        btnRun.setOnAction(e -> {
            try {
                ta.appendText("\nRunning tests...\n");

                ta.appendText("No batch: " + insertWithoutBatch() + " ms\n");
                ta.appendText("With batch: " + insertWithBatch() + " ms\n");

            } catch (Exception ex) {
                ta.appendText("Error: " + ex.getMessage());
            }
        });

        Scene scene = new Scene(pane, 600, 400);
        primaryStage.setTitle("Batch Update Comparison");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private long insertWithoutBatch() throws Exception {
        String sql = "INSERT INTO Temp VALUES (?, ?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql);

        long start = System.currentTimeMillis();

        for (int i = 0; i < 1000; i++) {
            ps.setDouble(1, Math.random());
            ps.setDouble(2, Math.random());
            ps.setDouble(3, Math.random());
            ps.executeUpdate();
        }

        long end = System.currentTimeMillis();
        return end - start;
    }

    private long insertWithBatch() throws Exception {
        String sql = "INSERT INTO Temp VALUES (?, ?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql);

        long start = System.currentTimeMillis();

        for (int i = 0; i < 1000; i++) {
            ps.setDouble(1, Math.random());
            ps.setDouble(2, Math.random());
            ps.setDouble(3, Math.random());
            ps.addBatch();
        }

        ps.executeBatch();

        long end = System.currentTimeMillis();
        return end - start;
    }

    public static void main(String[] args) {
        launch(args);
    }
}