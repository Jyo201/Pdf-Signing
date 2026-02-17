package com.example.pdfSigning.Util;


import java.io.IOException;
import java.io.InputStream;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.Arrays;

import org.apache.pdfbox.pdmodel.interactive.digitalsignature.SignatureInterface;
import org.bouncycastle.cert.jcajce.JcaCertStore;
import org.bouncycastle.cms.CMSSignedData;
import org.bouncycastle.cms.CMSSignedDataGenerator;
import org.bouncycastle.cms.CMSTypedData;
import org.bouncycastle.cms.jcajce.JcaSignerInfoGeneratorBuilder;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.bouncycastle.operator.jcajce.JcaDigestCalculatorProviderBuilder;


//provides signing implementation
public class PdfBoxSignerUtil implements SignatureInterface {

    private PrivateKey privateKey;
    private Certificate[] certificateChain;

    public PdfBoxSignerUtil(PrivateKey privateKey, Certificate[] certificateChain) {
        this.privateKey = privateKey;
        this.certificateChain = certificateChain;
    }

    
    //signing using private key
    @Override
    public byte[] sign(InputStream content) throws IOException {

    	//create CMS generator-standard used to digitally sign,encrypt or authenticate
        try {
            CMSSignedDataGenerator gen = new CMSSignedDataGenerator();

            //create content signer
            ContentSigner sha256Signer =
                    new JcaContentSignerBuilder("SHA256withRSA")
                            .build(privateKey);

            //add signer info
            gen.addSignerInfoGenerator(
                    new JcaSignerInfoGeneratorBuilder(
                            new JcaDigestCalculatorProviderBuilder().build())
                            .build(sha256Signer, (X509Certificate) certificateChain[0])
            );

            gen.addCertificates(
                    new JcaCertStore(Arrays.asList(certificateChain))
            );

           
            byte[] contentBytes = content.readAllBytes();
            CMSTypedData msg =
                    new org.bouncycastle.cms.CMSProcessableByteArray(contentBytes);

            CMSSignedData signedData = gen.generate(msg, false);

            return signedData.getEncoded();

        } catch (Exception e) {
            throw new IOException(e);
        }
    }

}
