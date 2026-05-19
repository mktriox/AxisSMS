package com.mktriox.axissms.transfer.util;

public final class BarcodeScannerUtil {

    private BarcodeScannerUtil() {
        // Utility class
    }

    /**
     * Valida si un código de barras tiene formato EAN-13 (13 dígitos)
     */
    public static boolean isValidEAN13(String barcode) {
        if (barcode == null || barcode.length() != 13) {
            return false;
        }
        if (!barcode.matches("\\d{13}")) {
            return false;
        }
        return validateEAN13Checksum(barcode);
    }

    /**
     * Valida si un código de barras tiene formato UPC-A (12 dígitos)
     */
    public static boolean isValidUPCA(String barcode) {
        if (barcode == null || barcode.length() != 12) {
            return false;
        }
        if (!barcode.matches("\\d{12}")) {
            return false;
        }
        return validateUPCAChecksum(barcode);
    }

    /**
     * Valida checksum EAN-13 usando algoritmo de Luhn
     */
    public static boolean validateEAN13Checksum(String barcode) {
        int sum = 0;
        for (int i = 0; i < 12; i++) {
            int digit = Character.getNumericValue(barcode.charAt(i));
            sum += (i % 2 == 0) ? digit : digit * 3;
        }
        int checksum = (10 - (sum % 10)) % 10;
        return checksum == Character.getNumericValue(barcode.charAt(12));
    }

    /**
     * Valida checksum UPC-A
     */
    public static boolean validateUPCAChecksum(String barcode) {
        int sum = 0;
        for (int i = 0; i < 11; i++) {
            int digit = Character.getNumericValue(barcode.charAt(i));
            sum += (i % 2 == 0) ? digit * 3 : digit;
        }
        int checksum = (10 - (sum % 10)) % 10;
        return checksum == Character.getNumericValue(barcode.charAt(11));
    }

    /**
     * Limpia el código de barras removiendo caracteres no numéricos
     */
    public static String sanitizeBarcode(String rawBarcode) {
        if (rawBarcode == null) {
            return null;
        }
        String cleaned = rawBarcode.replaceAll("[^A-Za-z0-9]", "");
        return cleaned.isEmpty() ? null : cleaned;
    }

    /**
     * Detecta el tipo de código de barras
     */
    public static BarcodeType detectBarcodeType(String barcode) {
        if (isValidEAN13(barcode)) {
            return BarcodeType.EAN_13;
        }
        if (isValidUPCA(barcode)) {
            return BarcodeType.UPC_A;
        }
        if (barcode != null && barcode.matches("^[A-Za-z0-9]{6,20}$")) {
            return BarcodeType.CODE_128;
        }
        return BarcodeType.UNKNOWN;
    }

    public enum BarcodeType {
        EAN_13,
        UPC_A,
        CODE_128,
        UNKNOWN
    }
}
