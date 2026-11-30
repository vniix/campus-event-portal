package com.uqu.eventportal.service;

import org.springframework.stereotype.Service;

/** Owner: Layal — creates the QR image (PNG) from the booking hash using ZXing. */
@Service
public class QrCodeService {

    /**
     * TODO (Layal):
     * BitMatrix matrix = new QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size);
     * ByteArrayOutputStream out = new ByteArrayOutputStream();
     * MatrixToImageWriter.writeToStream(matrix, "PNG", out);
     * return out.toByteArray();
     */
    public byte[] generatePng(String text, int size) {
        throw new UnsupportedOperationException("TODO");
    }
}
