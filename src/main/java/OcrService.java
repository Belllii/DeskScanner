import java.awt.image.BufferedImage;
import java.io.File;
import net.sourceforge.tess4j.Tesseract;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;

public class OcrService {
    private final Tesseract tesseract = new Tesseract();

    public OcrService() {
        tesseract.setDatapath("tessdata");
        tesseract.setLanguage("eng+ben");
    }

    public String fromImage(File file) throws Exception {
        return tesseract.doOCR(file);
    }

    public String fromPdf(File file) throws Exception {
        StringBuilder text = new StringBuilder();
        try (PDDocument doc = Loader.loadPDF(file)) {
            PDFRenderer renderer = new PDFRenderer(doc);
            for (int i = 0; i < doc.getNumberOfPages(); i++) {
                BufferedImage page = renderer.renderImageWithDPI(i, 300);
                text.append(tesseract.doOCR(page)).append("\n");
            }
        }
        return text.toString();
    }
}