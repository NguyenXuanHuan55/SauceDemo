package utils;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import javax.imageio.ImageIO;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.openqa.selenium.support.ui.FluentWait;

import commons.GlobalConstants;

/** Reads the PDF files the browser downloads. */
public final class PdfUtils {

    private PdfUtils() {
    }

    /** Waits for a PDF that was not there before. The browser gives a file its .pdf name only when the download is over. */
    public static Path waitForNewPdf(Path folder, List<Path> before) {
        return new FluentWait<>(folder)
                .withTimeout(GlobalConstants.LONG_TIMEOUT)
                .withMessage("No new PDF in " + folder)
                .until(f -> pdfsIn(f).stream().filter(pdf -> !before.contains(pdf)).findFirst().orElse(null));
    }

    public static String textOf(Path pdf) {
        try (PDDocument document = Loader.loadPDF(pdf.toFile())) {
            return new PDFTextStripper().getText(document);
        } catch (IOException e) {
            throw new UncheckedIOException("Not a readable PDF: " + pdf, e);
        }
    }

    /** The first page as a PNG picture. */
    public static byte[] pictureOf(Path pdf) {
        try (PDDocument document = Loader.loadPDF(pdf.toFile()); ByteArrayOutputStream png = new ByteArrayOutputStream()) {
            BufferedImage page = new PDFRenderer(document).renderImageWithDPI(0, 100);
            ImageIO.write(page, "png", png);
            return png.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Not a readable PDF: " + pdf, e);
        }
    }

    public static List<Path> pdfsIn(Path folder) {
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(file -> file.toString().endsWith(".pdf") && file.toFile().length() > 0).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
