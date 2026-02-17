package com.example.pdfSigning.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.PDSignature;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.SignatureOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.pdfSigning.Util.PdfBoxSignerUtil;
import com.example.pdfSigning.Util.SignatureAppearanceUtil;
import com.example.pdfSigning.dto.SignerRequestDto;

@Service
public class PdfSigningService {
	
	@Value("${signing.cert.path}")
	private String certificatePath;

	@Value("${signing.cert.password}")
	private String certificatePassword;



	public void signPdf(SignerRequestDto request) throws Exception {
                  //input path
	    try (PDDocument document = Loader.loadPDF(new File(request.getInputPath()));
	         FileOutputStream fos = new FileOutputStream(request.getOutputPath())) {
	    	
	    	// Load certificate and private key
	        Certificate[] chain = loadCertificateChain();
	        PrivateKey privateKey = loadPrivateKey();

	        // Extract signer name from certificate
	        String signerName = extractSignerName(chain);
	        
	    	//  Count existing signatures INSIDE the block
	        int existingCount = document.getSignatureDictionaries().size();
	    	
	    	//create signature object
	        PDSignature signature = new PDSignature();
	        signature.setFilter(PDSignature.FILTER_ADOBE_PPKLITE);
	        signature.setSubFilter(PDSignature.SUBFILTER_ADBE_PKCS7_DETACHED);
	        signature.setName(signerName);
	        signature.setReason(request.getReason());
	        signature.setLocation(request.getLocation());
	        signature.setSignDate(Calendar.getInstance());

	        //defines position and size of signature box
	        PDRectangle rect = new PDRectangle(
	                request.getX(),
	                request.getY(),
	                request.getWidth(),
	                request.getHeight()
	        );
	        
	        SignatureOptions options = new SignatureOptions();
	        options.setVisualSignature(
	                SignatureAppearanceUtil.createVisualSignatureTemplate(
	                        document,
	                        request.getPageIndex(),
	                        rect,
	                        signerName,
	                        existingCount
	                )
	        );
	        options.setPage(request.getPageIndex());

	        document.addSignature(
	                signature,
	                new PdfBoxSignerUtil(privateKey, chain),
	                options
	        );

	        document.saveIncremental(fos);

	    }
	}

    //load private key
    private PrivateKey loadPrivateKey() throws Exception {

        KeyStore keyStore = KeyStore.getInstance("PKCS12");

        try (FileInputStream fis =
                 new FileInputStream(certificatePath)) {

            keyStore.load(fis, certificatePassword.toCharArray());
        }

        String alias = keyStore.aliases().nextElement();

        return (PrivateKey) keyStore.getKey(alias, certificatePassword.toCharArray());
    }
    
   //load certfication chain
    private Certificate[] loadCertificateChain() throws Exception {

        KeyStore keyStore = KeyStore.getInstance("PKCS12");

        try (FileInputStream fis =
                 new FileInputStream(certificatePath)) {

            keyStore.load(fis, certificatePassword.toCharArray());
        }

        String alias = keyStore.aliases().nextElement();

        return keyStore.getCertificateChain(alias);
    }
    
    //to get signer name from public certficate
    private String extractSignerName(Certificate[] chain) {
        try {
            X509Certificate cert = (X509Certificate) chain[0];

            String dn = cert.getSubjectX500Principal().getName();
            for (String part : dn.split(",")) {
                if (part.trim().startsWith("CN=")) {
                    return part.trim().substring(3);
                }
            }

            return dn; // fallback if CN not found
        } catch (Exception e) {
            return "Unknown Signer";
        }
    }


}

