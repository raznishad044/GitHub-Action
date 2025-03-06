package com.mct.dms.services;

import java.io.IOException;

import org.springframework.stereotype.Service;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;
import com.itextpdf.kernel.pdf.extgstate.PdfExtGState;
import com.itextpdf.layout.Canvas;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.VerticalAlignment;
@Service
public class WatermarkService {

    public void addWatermark(String src, String dest, String watermarkText) throws IOException {
        try {

            PdfReader pdfReader = new PdfReader(src);
        PdfWriter pdfWriter = new PdfWriter(dest);
        PdfDocument pdfDocument = new PdfDocument(pdfReader, pdfWriter);

        // Load Helvetica-Bold font
        PdfFont font = PdfFontFactory.createFont("Helvetica-Bold");

        // Set opacity (transparency) for the watermark
        PdfExtGState gs1 = new PdfExtGState().setFillOpacity(0.3f);  // Set opacity to 30%

        // Loop through all pages and add watermark
        for (int i = 1; i <= pdfDocument.getNumberOfPages(); i++) {
            // Create PdfCanvas for each page
            PdfCanvas pdfCanvas = new PdfCanvas(pdfDocument.getPage(i));

            // Set the graphic state for transparency (opacity)
            pdfCanvas.setExtGState(gs1);

            // Create a Canvas for higher-level drawing (like text alignment)
            // The PdfPage and Rectangle are now passed correctly
            Canvas canvas = new Canvas(pdfCanvas, pdfDocument.getPage(i).getPageSize());

            // Set font color and size for the watermark
            canvas.setFontColor(ColorConstants.LIGHT_GRAY)
                    .setFont(font)
                    .setFontSize(60);  // Set the font size separately

            // Set the rotation angle for the watermark
            int rotationAngle =0;

            // Position where the watermark text will be placed (can be adjusted)
            float x = 298;
            float y = 421;

            // Add watermark text with alignment and rotation
            canvas.showTextAligned(watermarkText, x, y, TextAlignment.CENTER, VerticalAlignment.MIDDLE, rotationAngle);
        }
        pdfDocument.close();
        } catch (IOException e) {
            System.err.println("Error processing PDF: " + e.getMessage());
            e.printStackTrace();
        }

}
}
