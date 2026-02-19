package com.example.pdfSigning.signing;

import java.awt.geom.AffineTransform;
import java.io.IOException;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotationWidget;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAppearanceDictionary;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAppearanceStream;
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm;
import org.apache.pdfbox.pdmodel.interactive.form.PDSignatureField;
import org.springframework.stereotype.Service;

import com.example.pdfSigning.dto.SignerRequestDto;

@Service
public class SignatureFieldService {

    public PDSignatureField createSignatureField(
            PDDocument document) {

        PDAcroForm acroForm =
                document.getDocumentCatalog().getAcroForm();

        if (acroForm == null) {
            acroForm = new PDAcroForm(document);
            document.getDocumentCatalog()
                    .setAcroForm(acroForm);
        }
        System.out.println(acroForm.getFields().size());

        PDSignatureField field =
                new PDSignatureField(acroForm);

        field.setPartialName("Signature_"
                + (document.getSignatureDictionaries().size() + 1));
        System.out.println(acroForm.getFields().size());


        acroForm.getFields().add(field);

        return field;
    }

    public void attachVisibleWidget(PDDocument document,
            PDSignatureField field,
            SignerRequestDto request,
            String signerName,
            int pageIndex)
throws Exception {

PDPage page = document.getPage(pageIndex);

float pageHeight = page.getMediaBox().getHeight();

float x = request.getX();
float y = pageHeight - request.getY() - request.getHeight();

PDRectangle rect = new PDRectangle(
x,
y,
request.getWidth(),
request.getHeight()
);

PDAnnotationWidget widget = new PDAnnotationWidget();

widget.setRectangle(rect);
widget.setPage(page);
widget.setParent(field);

field.getWidgets().add(widget);
page.getAnnotations().add(widget);

//  CREATE APPEARANCE STREAM (THIS WAS MISSING)

PDAppearanceStream appearanceStream =
new PDAppearanceStream(document);

PDResources resources = new PDResources();
appearanceStream.setResources(resources);

appearanceStream.setBBox(
new PDRectangle(
request.getWidth(),
request.getHeight()
)
);
appearanceStream.setMatrix(new AffineTransform());

try (PDPageContentStream cs =
new PDPageContentStream(document, appearanceStream)) {

cs.beginText();
cs.setFont(
new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD),
10
);

cs.newLineAtOffset(10, request.getHeight() - 15);
cs.showText("Digitally Signed By:");
cs.newLineAtOffset(0, -12);
cs.showText(signerName);
cs.newLineAtOffset(0, -12);
cs.showText("Date: " + java.time.LocalDateTime.now());

cs.endText();
}

PDAppearanceDictionary appearance =
new PDAppearanceDictionary();

appearance.setNormalAppearance(appearanceStream);

widget.setAppearance(appearance);

widget.getCOSObject().setNeedToBeUpdated(true);
field.getCOSObject().setNeedToBeUpdated(true);
}
}
