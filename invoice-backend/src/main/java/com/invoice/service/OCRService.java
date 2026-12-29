
package com.invoice.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.invoice.exception.ApiException;

@Service
public class OCRService {

    @Value("${app.tesseract-command:tesseract}")
    private String tesseract;

    public String read(Path path, String contentType) {

        try {

            if (!Files.exists(path)) {
                throw new IOException("Invoice file does not exist.");
            }

            if ("application/pdf".equalsIgnoreCase(contentType)) {

                try (PDDocument document =
                             Loader.loadPDF(path.toFile())) {

                    PDFTextStripper stripper = new PDFTextStripper();

                    String text = stripper.getText(document);

                    if (text != null
                            && text.replaceAll("\\s", "").length() > 20) {
                        return text;
                    }

                    StringBuilder allText = new StringBuilder();

                    PDFRenderer renderer = new PDFRenderer(document);

                    for (int page = 0;
                         page < document.getNumberOfPages();
                         page++) {

                        Path image = Files.createTempFile(
                                "invoice-page-", ".png"
                        );

                        try {

                            javax.imageio.ImageIO.write(
                                    renderer.renderImageWithDPI(page, 250),
                                    "png",
                                    image.toFile()
                            );

                            String pageText = runTesseract(image);

                            allText.append(pageText).append("\n");

                        } finally {
                            Files.deleteIfExists(image);
                        }
                    }

                    if (allText.toString().isBlank()) {
                        throw new IOException(
                                "No readable text found in scanned PDF."
                        );
                    }

                    return allText.toString();
                }
            }

            return runTesseract(path);

        } catch (ApiException e) {

            throw e;

        } catch (Exception e) {

            throw new ApiException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Could not read invoice document: " + e.getMessage()
            );
        }
    }

    private String runTesseract(Path image) throws Exception {

        Path tempDirectory = Files.createTempDirectory("invoice-ocr-");

        try {

            Path outputBase = tempDirectory.resolve("result");

            Process process = new ProcessBuilder(
                    tesseract,
                    image.toAbsolutePath().toString(),
                    outputBase.toAbsolutePath().toString()
            )
                    .redirectErrorStream(true)
                    .start();

            ByteArrayOutputStream output = new ByteArrayOutputStream();

            Thread reader = new Thread(() -> {
                try (InputStream input = process.getInputStream()) {
                    input.transferTo(output);
                } catch (IOException ignored) {
                }
            });

            reader.start();

            if (!process.waitFor(90, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new IOException("OCR timed out.");
            }

            reader.join();

            if (process.exitValue() != 0) {
                throw new IOException(
                        "Tesseract failed: " + output.toString()
                );
            }

            Path textFile = Path.of(outputBase + ".txt");

            if (!Files.exists(textFile)) {
                throw new IOException(
                        "Tesseract did not generate an output text file."
                );
            }

            return Files.readString(textFile);

        } finally {

            try (var files = Files.list(tempDirectory)) {
                files.forEach(file -> {
                    try {
                        Files.deleteIfExists(file);
                    } catch (IOException ignored) {
                    }
                });
            }

            Files.deleteIfExists(tempDirectory);
        }
    }
}
