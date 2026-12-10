/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.utils;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;

public class DocumentUtils {


    public static ResponseEntity convertTiffToPdf(String tiffFilePath) {
        // Placeholder for actual TIFF to PDF conversion logic

        try {
            // Input TIFF file
            File tiffFile = new File(tiffFilePath);

            // Load TIFF image
            BufferedImage image = ImageIO.read(tiffFile);

            // Create PDF document
            PDDocument document = new PDDocument();

            // Create a page sized to the image
            PDPage page = new PDPage(new PDRectangle(image.getWidth(), image.getHeight()));
            document.addPage(page);

            // Add image to the page
            var pdImage = LosslessFactory.createFromImage(document, image);
            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                contentStream.drawImage(pdImage, 0, 0, image.getWidth(), image.getHeight());
            }

            // Save PDF into byte array (instead of file)
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            document.save(baos);
            document.close();

            byte[] pdfBytes = baos.toByteArray();

            // Return as ResponseEntity
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment",
                    tiffFile.getName().replaceFirst("[.][^.]+$", "") + ".pdf");

            return ResponseEntity
                    .ok()
                    .headers(headers)
                    .body(pdfBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

        // This method should implement the logic to convert a TIFF file to a PDF file
        // and return the path to the generated PDF file.
    }

//    public static void convertDocToPdfUsingLibreOffice(String inputFilePath, String outputDir) throws IOException {
//        ProcessBuilder processBuilder = new ProcessBuilder(
//                "C:\\Program Files\\LibreOffice\\program\\soffice.exe",
//                "--headless",
//                "--convert-to", "pdf",
//                inputFilePath,
//                "--outdir", outputDir
//        );
//
//        Process process = processBuilder.start();
//
//        try {
//            int exitCode = process.waitFor();
//            if (exitCode != 0) {
//                System.out.println("Error during conversion, exit code: " + exitCode);
//
//                throw new RuntimeException("LibreOffice conversion failed");
//            }
//            System.out.println("Conversion completed successfully.");
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//    }


    public static void convertDocToPdfUsingLibreOffice(String inputFilePath, String outputDir) throws IOException {
        ProcessBuilder processBuilder = new ProcessBuilder(
                "C:\\Program Files\\LibreOffice\\program\\soffice.exe",
                "--headless",
                "--convert-to", "pdf",
                inputFilePath,
                "--outdir", outputDir
        );

        processBuilder.redirectErrorStream(true);  // Merge stdout and stderr

        Process process = processBuilder.start();

        // Read and log process output (important for debugging)
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            //System.out.println("LibreOffice Output:");
            while ((line = reader.readLine()) != null) {
                //System.out.println(line);
            }
        }
        try {
            int exitCode = process.waitFor();  // Wait for conversion to complete

            if (exitCode != 0) {
                throw new RuntimeException("LibreOffice conversion failed with exit code: " + exitCode);
            }

            //System.out.println("Conversion completed successfully. Output directory: " + outputDir);

            // Optional: Log files in output directory after conversion
            File[] files = new File(outputDir).listFiles();
            if (files != null) {
                for (File f : files) {
                    //System.out.println("Generated file: " + f.getAbsolutePath());
                }
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();  // Restore interrupt status
            throw new RuntimeException("LibreOffice conversion interrupted", e);
        }
    }

}
