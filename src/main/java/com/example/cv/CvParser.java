package com.example.cv;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.text.PDFTextStripper;

import com.example.text.TextNormalizer;

/**
 * Extracts selectable text from a PDF CV. OCR is intentionally out of scope.
 */
public class CvParser {

    private static final int MIN_USABLE_TEXT_LENGTH = 20;

    public String extractText(File pdfFile) throws CvParseException {
        validate(pdfFile);

        try (PDDocument document = Loader.loadPDF(pdfFile)) {
            String text = new PDFTextStripper().getText(document);
            String normalized = TextNormalizer.normalize(text);
            if (normalized.length() < MIN_USABLE_TEXT_LENGTH) {
                throw new CvParseException("Ce PDF semble être une image scannée; veuillez importer "
                        + "un CV avec du texte sélectionnable.");
            }
            return text;
        } catch (InvalidPasswordException e) {
            throw new CvParseException("Ce PDF est protégé par un mot de passe. "
                    + "Veuillez importer une version non protégée de votre CV.", e);
        } catch (IOException e) {
            String message = e.getMessage() == null ? "" : e.getMessage().toLowerCase(Locale.ROOT);
            if (message.contains("password") || message.contains("encrypted")) {
                throw new CvParseException("Ce PDF est protégé par un mot de passe. "
                        + "Veuillez importer une version non protégée de votre CV.", e);
            }
            throw new CvParseException("Impossible de lire ce PDF. "
                    + "Vérifiez qu'il s'agit d'un CV PDF valide et non endommagé.", e);
        }
    }

    private static void validate(File pdfFile) throws CvParseException {
        if (pdfFile == null) {
            throw new CvParseException("Aucun fichier n'a été sélectionné.");
        }
        if (!pdfFile.isFile() || !pdfFile.canRead()) {
            throw new CvParseException("Le fichier sélectionné est introuvable ou illisible.");
        }
        if (pdfFile.length() == 0) {
            throw new CvParseException("Le fichier sélectionné est vide.");
        }
        if (!pdfFile.getName().toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new CvParseException("Le fichier sélectionné n'est pas un PDF. "
                    + "Veuillez choisir un fichier .pdf.");
        }
        try (InputStream in = Files.newInputStream(pdfFile.toPath())) {
            byte[] header = in.readNBytes(5);
            if (!"%PDF-".equals(new String(header, StandardCharsets.ISO_8859_1))) {
                throw new CvParseException("Le fichier sélectionné n'est pas un PDF valide.");
            }
        } catch (IOException e) {
            throw new CvParseException("Impossible de lire le fichier sélectionné.", e);
        }
    }
}
