package com.example.pdfSigning.signing;

import java.io.FileInputStream;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class CertificateService {

    @Value("${signing.cert.path}")
    private String certificatePath;

    @Value("${signing.cert.password}")
    private String certificatePassword;

    //load private key
    public PrivateKey loadPrivateKey() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        keyStore.load(new FileInputStream(certificatePath),
                      certificatePassword.toCharArray());
        String alias = keyStore.aliases().nextElement();
        return (PrivateKey) keyStore.getKey(alias,
                                            certificatePassword.toCharArray());
    }

    //load public certificate
    public Certificate[] loadCertificateChain() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        keyStore.load(new FileInputStream(certificatePath),
                      certificatePassword.toCharArray());
        String alias = keyStore.aliases().nextElement();
        return keyStore.getCertificateChain(alias);
    }
    
    //to get signer name from public certficate
    public String extractSignerName(Certificate[] chain) {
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
        }}
}

