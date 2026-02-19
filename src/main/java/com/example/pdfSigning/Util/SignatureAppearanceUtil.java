//template creation

package com.example.pdfSigning.Util;

import java.io.IOException;
import java.io.InputStream;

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


//creating a separate visual signature template pdf
public class SignatureAppearanceUtil {

	public static InputStream createVisualSignatureTemplate(
	        PDDocument srcDoc,
	        int pageIndex,
	        PDRectangle rect,
	        String signerName,
	        int existingCount
	) throws IOException {

		//create new temp doc
	    PDDocument doc = new PDDocument();
	    PDPage page = new PDPage(srcDoc.getPage(pageIndex).getMediaBox());
	    doc.addPage(page);

	    //create acro form
	    PDAcroForm acroForm = doc.getDocumentCatalog().getAcroForm();

	    if (acroForm == null) {
	        acroForm = new PDAcroForm(doc);
	        doc.getDocumentCatalog().setAcroForm(acroForm);
	    }

	    acroForm.setSignaturesExist(true);
	    acroForm.setAppendOnly(true);

	    PDSignatureField signatureField = new PDSignatureField(acroForm);
	    signatureField.setPartialName("Signature_"+(existingCount+1));

	    
	    //get widget - visible representation of a field
	    PDAnnotationWidget widget = signatureField.getWidgets().get(0);
	    //set position
	    widget.setRectangle(rect);
	    widget.setPage(page);

	    //add to page
	    page.getAnnotations().add(widget);
	    acroForm.getFields().add(signatureField);

	    //create appearance dictionary
	    PDAppearanceDictionary appearance = new PDAppearanceDictionary();
	    PDAppearanceStream appearanceStream = new PDAppearanceStream(doc);

	    //configure appearance stream
	    appearanceStream.setResources(new PDResources());
	    appearanceStream.setBBox(new PDRectangle(rect.getWidth(), rect.getHeight()));
	    appearanceStream.setMatrix(new java.awt.geom.AffineTransform());

	    //draw text-seal content
	    try (PDPageContentStream cs =
	                 new PDPageContentStream(doc, appearanceStream)) {

	        cs.beginText();
	        cs.setFont(
	                new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD),
	                12
	        );
	        cs.newLineAtOffset(10, rect.getHeight() - 20);
	        cs.showText("Digitally Signed by:");
	        cs.newLineAtOffset(0, -15);
	        cs.showText(signerName);
	        cs.endText();
	    }

	    appearance.setNormalAppearance(appearanceStream);
	    widget.setAppearance(appearance);

	    java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
	    doc.save(baos);
	    doc.close();

	    return new java.io.ByteArrayInputStream(baos.toByteArray());
	}

}
