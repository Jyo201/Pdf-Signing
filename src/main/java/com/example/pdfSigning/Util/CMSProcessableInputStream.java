package com.example.pdfSigning.Util;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import org.bouncycastle.asn1.ASN1ObjectIdentifier;
import org.bouncycastle.asn1.cms.CMSObjectIdentifiers;
import org.bouncycastle.cms.CMSException;
import org.bouncycastle.cms.CMSTypedData;


public class CMSProcessableInputStream implements CMSTypedData {

    private final InputStream inputStream;

    public CMSProcessableInputStream(InputStream is) {
        this.inputStream = is;
    }

    @Override
    public Object getContent() {
        return inputStream;
    }

    @Override
    public void write(OutputStream out) throws IOException, CMSException {
        inputStream.transferTo(out);
        inputStream.close();
    }

    @Override
    public ASN1ObjectIdentifier getContentType() {
        return CMSObjectIdentifiers.data;
    }
}
