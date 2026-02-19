package com.example.pdfSigning.signing;

import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;

import com.example.pdfSigning.dto.SignerRequestDto;

@Service
public class VisualStampService {

    public List<Integer> stampPages(PDDocument document,
                                    SignerRequestDto request,
                                    String signerName) throws Exception {

        List<Integer> pages = new ArrayList<>();

        if (request.isSignAllPages()) {

            for (int i = 0; i < document.getNumberOfPages(); i++) {
                pages.add(i);
            }

        } else if (request.getCustomPages() != null
                && !request.getCustomPages().isEmpty()) {

            for (Integer p : request.getCustomPages()) {
                pages.add(p - 1);
            }

        } else {
            pages.add(0); // default first page
        }

        // Stamp visually on each selected page
        for (Integer pageIndex : pages) {

            PDPage page = document.getPage(pageIndex);

            float pageHeight = page.getMediaBox().getHeight();

            float x = request.getX();
            float y = pageHeight
                    - request.getY()
                    - request.getHeight();

            try (PDPageContentStream cs =
                         new PDPageContentStream(
                                 document,
                                 page,
                                 PDPageContentStream.AppendMode.APPEND,
                                 true)) {

                cs.beginText();
                cs.setFont(
                        new PDType1Font(
                                Standard14Fonts.FontName.HELVETICA_BOLD),
                        10
                );

                cs.newLineAtOffset(x, y);

                cs.showText("Digitally Signed By:");
                cs.newLineAtOffset(0, -12);
                cs.showText(signerName);
                cs.newLineAtOffset(0, -12);
                cs.showText("Date: "
                        + java.time.LocalDateTime.now());

                cs.endText();
            }
        }

        return pages;
    }
}
