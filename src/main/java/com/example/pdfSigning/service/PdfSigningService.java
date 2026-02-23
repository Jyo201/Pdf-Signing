package com.example.pdfSigning.service;

import java.io.File;
import java.io.FileOutputStream;

import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.interactive.form.PDSignatureField;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.pdfSigning.dto.SignerRequestDto;
import com.example.pdfSigning.signing.CertificateService;
import com.example.pdfSigning.signing.CryptoSignatureService;
import com.example.pdfSigning.signing.SignatureFieldService;
import com.example.pdfSigning.signing.VisualStampService;

@Service
public class PdfSigningService {

    @Autowired
    private CertificateService certificateService;

//    @Autowired
//    private VisualStampService visualStampService;

    @Autowired
    private SignatureFieldService signatureFieldService;

    @Autowired
    private CryptoSignatureService cryptoSignatureService;

    public void signPdf(SignerRequestDto request) throws Exception {

        try (PDDocument document =
                     Loader.loadPDF(new File(request.getInputPath()));
             FileOutputStream fos =
                     new FileOutputStream(request.getOutputPath(),true)) {

            Certificate[] chain =
                    certificateService.loadCertificateChain();

            PrivateKey privateKey =
                    certificateService.loadPrivateKey();

            String signerName =
                    certificateService.extractSignerName(chain);

            // 1️ Stamp all required pages
//            List<Integer> pagesToSign;
//
//            if (document.getSignatureDictionaries().isEmpty()) {
//                pagesToSign = visualStampService.stampPages(
//                        document,
//                        request,
//                        signerName
//                );
//            } else {
//                // Do NOT modify content after first signature
//                pagesToSign = new ArrayList<>();
//                pagesToSign.add(0); // or your required page index
//            }

            
            List<Integer> pagesToSign = new ArrayList<>();

            if (request.isSignAllPages()) {

                for (int i = 0; i < document.getNumberOfPages(); i++) {
                    pagesToSign.add(i);
                }

            } else if (request.getCustomPages() != null
                    && !request.getCustomPages().isEmpty()) {

                for (Integer p : request.getCustomPages()) {
                    pagesToSign.add(p - 1);
                }

            } else {

                pagesToSign.add(0); // default first page
            }
            
            
            // 2️ Create signature field
            PDSignatureField field =
                    signatureFieldService.createSignatureField(document);

            // 3️ Attach interactive widget
        //    int interactivePage = pagesToSign.get(0);

            for (Integer pageIndex : pagesToSign) {

                signatureFieldService.attachVisibleWidget(
                        document,
                        field,
                        request,
                        signerName,
                        pageIndex
                );
            }

            // 4️ Perform crypto signing
            cryptoSignatureService.sign(
                    document,
                    field,
                    privateKey,
                    chain,
                    signerName,
                    request,
                    fos
            );
        }
    }
}
