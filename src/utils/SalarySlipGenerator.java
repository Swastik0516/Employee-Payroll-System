package utils;

import model.PayrollRecord;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Handles generating and exporting individual salary slips as formatted .txt files.
 * Demonstrates:
 * - Module 8: Character Streams (FileWriter, BufferedWriter)
 * - Module 8: Try-with-resources for automatic file resource closure
 * - Module 2: File path manipulation and String formatting
 */
public final class SalarySlipGenerator {

    private static final String DEFAULT_SLIP_DIRECTORY = "salary_slips";

    private SalarySlipGenerator() {}

    /**
     * Generates a text salary slip file for the specified payroll record.
     *
     * @param record the payroll record to render
     * @return File object pointing to the newly generated text file
     * @throws IOException if file creation or writing fails
     */
    public static File generateSalarySlipFile(PayrollRecord record) throws IOException {
        return generateSalarySlipFile(record, DEFAULT_SLIP_DIRECTORY);
    }

    /**
     * Overloaded method allowing custom target directory.
     */
    public static File generateSalarySlipFile(PayrollRecord record, String outputDirName) throws IOException {
        if (record == null) {
            throw new IllegalArgumentException("Cannot generate salary slip for null record.");
        }

        // Ensure target directory exists
        File targetDir = new File(outputDirName);
        if (!targetDir.exists()) {
            boolean created = targetDir.mkdirs();
            if (!created && !targetDir.exists()) {
                throw new IOException("Failed to create salary slips directory: " + targetDir.getAbsolutePath());
            }
        }

        // File name: SalarySlip_EMP101_11_2026.txt
        String fileName = String.format("SalarySlip_%s_%02d_%04d.txt",
                record.getEmployeeId(), record.getMonth(), record.getYear());
        File slipFile = new File(targetDir, fileName);

        // Character Stream: BufferedWriter + FileWriter with try-with-resources
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(slipFile))) {
            writer.write(record.toFormattedSalarySlip());
            writer.flush();
        }

        return slipFile;
    }
}
