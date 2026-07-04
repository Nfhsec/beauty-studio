package com.beautyglow.util;

import javax.swing.*;
import java.awt.*;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;

/**
 * Shared printing utility for receipts (Nota) and reports (Laporan).
 * Uses Java's PrinterJob API for system printer integration.
 */
public class PrintUtil {

    /**
     * Prints a text document using the system default printer.
     * @param content the text content to print
     * @param title the print job title
     * @return true if printing succeeded or was cancelled by user
     */
    public static boolean printText(String content, String title) {
        PrinterJob printerJob = PrinterJob.getPrinterJob();

        if (printerJob.printDialog()) {
            printerJob.setJobName(title);

            // Create a simple Printable implementation
            Printable printable = new Printable() {
                private String text = content;

                @Override
                public int print(Graphics graphics, PageFormat pf, int pageIndex) throws PrinterException {
                    if (pageIndex > 0) {
                        return NO_SUCH_PAGE;
                    }

                    Graphics2D g2d = (Graphics2D) graphics;
                    g2d.translate(pf.getImageableX(), pf.getImageableY());

                    // Use monospace font for receipt-like output
                    Font font = new Font("Monospaced", Font.PLAIN, 10);
                    g2d.setFont(font);

                    // Split text into lines and draw each
                    String[] lines = text.split("\n");
                    int y = 20;
                    int lineHeight = 14;

                    for (String line : lines) {
                        g2d.drawString(line, 0, y);
                        y += lineHeight;
                        // Start new page if needed
                        if (y > pf.getImageableHeight() - 20) {
                            return NO_SUCH_PAGE;
                        }
                    }

                    return PAGE_EXISTS;
                }
            };

            printerJob.setPrintable(printable);

            try {
                printerJob.print();
                return true;
            } catch (PrinterException e) {
                JOptionPane.showMessageDialog(null,
                        "Gagal mencetak: " + e.getMessage(),
                        "Error Cetak", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }
        return false; // User cancelled
    }

    /**
     * Prints a Swing component using its print() method.
     * @param component the component to print
     * @param title the print job title
     * @return true if printing succeeded or was cancelled by user
     */
    public static boolean printComponent(JComponent component, String title) {
        PrinterJob printerJob = PrinterJob.getPrinterJob();
        printerJob.setJobName(title);

        if (printerJob.printDialog()) {
            try {
                printerJob.print();
                return true;
            } catch (PrinterException e) {
                JOptionPane.showMessageDialog(null,
                        "Gagal mencetak: " + e.getMessage(),
                        "Error Cetak", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }
        return false;
    }

    /**
     * Shows a print preview dialog with the given content.
     * @param parent the parent component
     * @param content the content to preview
     * @param title the dialog title
     */
    public static void showPreview(Component parent, String content, String title) {
        Window window = parent instanceof Window ? (Window) parent : null;
        JDialog dialog = new JDialog(window, title, Dialog.ModalityType.MODELESS);
        dialog.setSize(450, 600);
        dialog.setLocationRelativeTo(parent);

        JTextArea textArea = new JTextArea(content);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        textArea.setEditable(false);
        textArea.setMargin(new Insets(10, 10, 10, 10));
        JScrollPane scrollPane = new JScrollPane(textArea);

        JButton printButton = new JButton("Cetak");
        printButton.addActionListener(e -> {
            printText(content, title);
        });

        JButton closeButton = new JButton("Tutup");
        closeButton.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(printButton);
        buttonPanel.add(closeButton);

        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}
