
package com.example.pdfSigning.signing;

import java.io.FileOutputStream;
import java.io.OutputStream;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.util.Calendar;

import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.PDSignature;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.SignatureOptions;
import org.apache.pdfbox.pdmodel.interactive.form.PDSignatureField;
import org.springframework.stereotype.Service;

import com.example.pdfSigning.Util.PdfBoxSignerUtil;
import com.example.pdfSigning.dto.SignerRequestDto;

@Service
public class CryptoSignatureService {

    public void sign(PDDocument document,
                     PDSignatureField field,
                     PrivateKey privateKey,
                     Certificate[] chain,
                     String signerName,
                     SignerRequestDto request,
                     FileOutputStream fos)
            throws Exception {

        PDSignature signature = new PDSignature();

        signature.setFilter(
                PDSignature.FILTER_ADOBE_PPKLITE);

        signature.setSubFilter(
                PDSignature.SUBFILTER_ADBE_PKCS7_DETACHED);

        signature.setName(signerName);
        signature.setReason(request.getReason());
        signature.setLocation(request.getLocation());
        signature.setSignDate(Calendar.getInstance());

        SignatureOptions options =new SignatureOptions();
        
        // Sign
        document.addSignature(
                signature,
                new PdfBoxSignerUtil(privateKey, chain),
                options
        );
        
     // CRITICAL — bind after addSignature
        //field.getCOSObject() .setItem(COSName.V, signature.getCOSObject());

       // field.setValue(signature);
        
        document.saveIncremental(fos);
    }
}
