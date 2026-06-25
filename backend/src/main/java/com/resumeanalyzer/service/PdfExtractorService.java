package com.resumeanalyzer.service;
import com.resumeanalyzer.exception.BadRequestException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Service
public class PdfExtractorService {

    private static final Logger logger = LoggerFactory.getLogger(PdfExtractorService.class);

    public String extractText(MultipartFile file) {
        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw new BadRequestException("Invalid file: no filename");
        }

        String lower = filename.toLowerCase();
        if (lower.endsWith(".pdf")) {
            return extractFromPdf(file);
        } else if (lower.endsWith(".docx")) {
            return extractFromDocx(file);
        } else {
            throw new BadRequestException("Only PDF and DOCX files are supported");
        }
    }

    private String extractFromPdf(MultipartFile file) {
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            if (text == null || text.trim().isEmpty()) {
                throw new BadRequestException("Could not extract text from PDF. The file may be image-based.");
            }
            logger.info("Extracted {} characters from PDF", text.length());
            return text.trim();
        } catch (IOException e) {
            logger.error("Error extracting PDF text: {}", e.getMessage());
            throw new BadRequestException("Failed to read PDF file: " + e.getMessage());
        }
    }

    private String extractFromDocx(MultipartFile file) {
        try (InputStream is = file.getInputStream();
             XWPFDocument document = new XWPFDocument(is)) {
            StringBuilder sb = new StringBuilder();
            List<XWPFParagraph> paragraphs = document.getParagraphs();
            for (XWPFParagraph paragraph : paragraphs) {
                sb.append(paragraph.getText()).append("\n");
            }
            String text = sb.toString().trim();
            if (text.isEmpty()) {
                throw new BadRequestException("Could not extract text from DOCX file.");
            }
            logger.info("Extracted {} characters from DOCX", text.length());
            return text;
        } catch (IOException e) {
            logger.error("Error extracting DOCX text: {}", e.getMessage());
            throw new BadRequestException("Failed to read DOCX file: " + e.getMessage());
        }
    }
}
