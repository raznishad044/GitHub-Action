package com.mct.dms.util.digitalsignatureUtils;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.PDSignature;
import org.bouncycastle.cert.X509CertificateHolder;
import org.bouncycastle.cert.jcajce.JcaCertStore;
import org.bouncycastle.cert.jcajce.JcaX509CertificateHolder;
import org.bouncycastle.cms.CMSException;
import org.bouncycastle.cms.CMSProcessableByteArray;
import org.bouncycastle.cms.CMSSignedData;
import org.bouncycastle.cms.CMSSignedDataGenerator;
import org.bouncycastle.cms.jcajce.JcaSignerInfoGeneratorBuilder;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.OperatorCreationException;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.bouncycastle.operator.jcajce.JcaDigestCalculatorProviderBuilder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.Collections;
import java.util.List;

public class PDFSignerUtils {

    public static byte[] signWithCMS(InputStream content, PrivateKey privateKey, Certificate certificate, CMSSignedDataGenerator generator)
            throws OperatorCreationException, CMSException, Exception {

        // Convert Java's Certificate to X509Certificate
        X509Certificate x509Certificate = (X509Certificate) certificate;

        // Convert X509Certificate to BouncyCastle's X509CertificateHolder
        X509CertificateHolder certHolder = new JcaX509CertificateHolder(x509Certificate);

        // Create signer
        JcaContentSignerBuilder signerBuilder = new JcaContentSignerBuilder("SHA256withRSA");
        signerBuilder.setProvider("BC");

        ContentSigner contentSigner = signerBuilder.build(privateKey);

        // Attach certificate
        generator.addSignerInfoGenerator(
                new JcaSignerInfoGeneratorBuilder(new JcaDigestCalculatorProviderBuilder().setProvider("BC").build())
                        .build(contentSigner, certHolder));

        generator.addCertificates(new JcaCertStore(Collections.singletonList(certHolder)));

        CMSProcessableByteArray inputData = new CMSProcessableByteArray(content.readAllBytes());
        CMSSignedData signedData = generator.generate(inputData, true);

        return signedData.getEncoded();
    }


    public static boolean verifySignature(PDDocument document, Certificate certificate) throws Exception {
        List<PDSignature> signatures = document.getSignatureDictionaries();

        if (signatures.isEmpty()) {
            return false; // No signatures found
        }

        for (PDSignature signature : signatures) {
            ByteArrayOutputStream signedContentStream = new ByteArrayOutputStream();
            document.save(signedContentStream); // Save the document content
            byte[] signedDocumentBytes = signedContentStream.toByteArray();

            byte[] signedHash = signature.getSignedContent(new ByteArrayInputStream(signedDocumentBytes));
            byte[] signatureBytes = signature.getContents(new ByteArrayInputStream(signedDocumentBytes));

            Signature sig = Signature.getInstance("SHA256withRSA");
            sig.initVerify(certificate.getPublicKey());
            sig.update(signedHash);

            if (!sig.verify(signatureBytes)) {
                return false; // Signature verification failed
            }
        }

        return true; // All signatures verified successfully
    }

}

