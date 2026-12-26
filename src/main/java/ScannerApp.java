import java.io.File;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.stage.*;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

public class ScannerApp extends Application {
    private final OcrService ocr = new OcrService();
    private final ImageView preview = new ImageView();
    private final TextArea output = new TextArea();
    private final Label status = new Label("Open an image or PDF");
    private final Button openBtn = new Button("Open");

    @Override
    public void start(Stage stage) {
        Button copyBtn = new Button("Copy");
        openBtn.setOnAction(e -> openFile(stage));
        copyBtn.setOnAction(e -> {
            ClipboardContent content = new ClipboardContent();
            content.putString(output.getText());
            Clipboard.getSystemClipboard().setContent(content);
            status.setText("Copied");
        });

        preview.setPreserveRatio(true);
        preview.setFitWidth(450);
        output.setWrapText(true);

        SplitPane split = new SplitPane(new ScrollPane(preview), output);
        BorderPane root = new BorderPane(split);
        root.setTop(new ToolBar(openBtn, copyBtn));
        root.setBottom(status);

        stage.setScene(new Scene(root, 1000, 650));
        stage.setTitle("Text Scanner");
        stage.show();
    }

    private void openFile(Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "Images and PDF", "*.png", "*.jpg", "*.jpeg", "*.bmp", "*.pdf"));
        File file = chooser.showOpenDialog(stage);
        if (file == null) return;

        boolean isPdf = file.getName().toLowerCase().endsWith(".pdf");
        preview.setImage(isPdf ? null : new Image(file.toURI().toString()));
        if (isPdf) showFirstPage(file);
        output.clear();

        Task<String> task = new Task<>() {
            @Override
            protected String call() throws Exception {
                return isPdf ? ocr.fromPdf(file) : ocr.fromImage(file);
            }
        };
        task.setOnSucceeded(e -> {
            output.setText(task.getValue());
            status.setText("Done");
            openBtn.setDisable(false);
        });
        task.setOnFailed(e -> {
            status.setText("Error: " + task.getException().getMessage());
            openBtn.setDisable(false);
        });

        openBtn.setDisable(true);
        status.setText("Scanning...");
        new Thread(task).start();
    }

    private void showFirstPage(File file) {
        try (PDDocument doc = Loader.loadPDF(file)) {
            var page = new PDFRenderer(doc).renderImageWithDPI(0, 100);
            preview.setImage(SwingFXUtils.toFXImage(page, null));
        } catch (Exception ex) {
            status.setText("Preview failed: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}