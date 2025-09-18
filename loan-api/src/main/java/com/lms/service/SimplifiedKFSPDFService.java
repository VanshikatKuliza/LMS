package com.lms.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import com.lms.dto.AmortizationEntryResponse;
import com.lms.entity.LoanEntityV2;
import com.lms.entity.RatePhaseEntityV2;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Iterator;
import java.util.List;

@Service
public class SimplifiedKFSPDFService {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    
    public byte[] generateKFSPDF(LoanEntityV2 loan, List<AmortizationEntryResponse> schedule) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PDDocument document = new PDDocument();
        
        try {
            // Page 1: Key Facts Statement
            generateKFSPage(document, loan);
            
            // Page 2: Loan Repayment Schedule
            generateSchedulePage(document, loan, schedule);
            
            document.save(baos);
        } finally {
            document.close();
        }
        
        return baos.toByteArray();
    }
    
    private void generateKFSPage(PDDocument document, LoanEntityV2 loan) throws IOException {
        PDPage page = new PDPage(PDRectangle.A4);
        document.addPage(page);
        
        try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
            float margin = 50;
            float yPosition = page.getMediaBox().getHeight() - margin;
            
            // Header
            addTextLine(contentStream, "Key Facts Statement", margin, yPosition, PDType1Font.HELVETICA_BOLD, 18);
            yPosition -= 30;
            addTextLine(contentStream, "Annex A", page.getMediaBox().getWidth() - margin - 50, yPosition, PDType1Font.HELVETICA, 10);
            yPosition -= 40;
            
            // Loan Information Table
            addTextLine(contentStream, "LOAN INFORMATION", margin, yPosition, PDType1Font.HELVETICA_BOLD, 14);
            yPosition -= 30;
            
            addTextLine(contentStream, "Loan ID: " + loan.getLoanId(), margin, yPosition, PDType1Font.HELVETICA_BOLD, 12);
            yPosition -= 20;
            
            addTextLine(contentStream, "Customer ID: " + (loan.getCustomer() != null ? loan.getCustomer().getCustomerId() : "N/A"), margin, yPosition, PDType1Font.HELVETICA, 10);
            yPosition -= 15;
            
            addTextLine(contentStream, "Sanctioned Amount: Rs. " + formatAmount(loan.getSanctionAmount()), margin, yPosition, PDType1Font.HELVETICA, 10);
            yPosition -= 15;
            
            addTextLine(contentStream, "Loan Term: " + loan.getTenureMonths() + " months", margin, yPosition, PDType1Font.HELVETICA, 10);
            yPosition -= 15;
            
            addTextLine(contentStream, "Loan Type: " + loan.getLoanType(), margin, yPosition, PDType1Font.HELVETICA, 10);
            yPosition -= 15;
            
            addTextLine(contentStream, "Sanctioned Date: " + (loan.getSanctionedDate() != null ? loan.getSanctionedDate().format(DATE_FORMATTER) : "N/A"), margin, yPosition, PDType1Font.HELVETICA, 10);
            yPosition -= 30;
            
            // Interest Rate Information
            addTextLine(contentStream, "INTEREST RATE INFORMATION", margin, yPosition, PDType1Font.HELVETICA_BOLD, 14);
            yPosition -= 30;
            
            if (!loan.getRatePhases().isEmpty()) {
                Iterator<RatePhaseEntityV2> ratePhases = loan.getRatePhases().iterator();
                RatePhaseEntityV2 currentPhase = ratePhases.next();
                BigDecimal rate = currentPhase.getFinalRate();
                addTextLine(contentStream, "Interest Rate: " + rate + "% per annum (Floating)", margin, yPosition, PDType1Font.HELVETICA, 10);
                yPosition -= 15;
                
                addTextLine(contentStream, "Benchmark: " + currentPhase.getBenchmark(), margin, yPosition, PDType1Font.HELVETICA, 10);
                yPosition -= 15;
                
                addTextLine(contentStream, "Benchmark Rate: " + currentPhase.getBenchmarkRate() + "%", margin, yPosition, PDType1Font.HELVETICA, 10);
                yPosition -= 15;
                
                addTextLine(contentStream, "Spread: " + currentPhase.getSpread() + "%", margin, yPosition, PDType1Font.HELVETICA, 10);
                yPosition -= 30;
            }
            
            // Fees and Charges
            addTextLine(contentStream, "FEES AND CHARGES", margin, yPosition, PDType1Font.HELVETICA_BOLD, 14);
            yPosition -= 30;
            
            addTextLine(contentStream, "Processing Fees: As per bank's schedule of charges", margin, yPosition, PDType1Font.HELVETICA, 10);
            yPosition -= 15;
            
            addTextLine(contentStream, "Prepayment Charges: 2% of outstanding principal (if applicable)", margin, yPosition, PDType1Font.HELVETICA, 10);
            yPosition -= 15;
            
            addTextLine(contentStream, "Penal Charges: 18% per annum on overdue amounts", margin, yPosition, PDType1Font.HELVETICA, 10);
            yPosition -= 30;
            
            // Important Notes
            addTextLine(contentStream, "IMPORTANT NOTES", margin, yPosition, PDType1Font.HELVETICA_BOLD, 14);
            yPosition -= 30;
            
            addTextLine(contentStream, "1. This Key Fact Sheet is valid for 3 working days from the date of generation.", margin, yPosition, PDType1Font.HELVETICA, 9);
            yPosition -= 15;
            
            addTextLine(contentStream, "2. Interest rates are subject to change as per RBI guidelines and bank's policy.", margin, yPosition, PDType1Font.HELVETICA, 9);
            yPosition -= 15;
            
            addTextLine(contentStream, "3. All charges are exclusive of applicable taxes.", margin, yPosition, PDType1Font.HELVETICA, 9);
            yPosition -= 15;
            
            addTextLine(contentStream, "4. For detailed terms and conditions, please refer to the loan agreement.", margin, yPosition, PDType1Font.HELVETICA, 9);
        }
    }
    
    private void generateSchedulePage(PDDocument document, LoanEntityV2 loan, List<AmortizationEntryResponse> schedule) throws IOException {
        float margin = 50;
        float rowHeight = 15f; // Reduced row height to fit more entries
        float colWidth = (PDRectangle.A4.getWidth() - 2 * margin) / 6;
        int entriesPerPage = 35; // More entries per page with smaller font
        
        BigDecimal totalPrincipal = BigDecimal.ZERO;
        BigDecimal totalInterest = BigDecimal.ZERO;
        
        // Calculate totals for all entries
        for (AmortizationEntryResponse entry : schedule) {
            totalPrincipal = totalPrincipal.add(BigDecimal.valueOf(entry.getPrincipalPayment() != null ? entry.getPrincipalPayment() : 0.0));
            totalInterest = totalInterest.add(BigDecimal.valueOf(entry.getInterest() != null ? entry.getInterest() : 0.0));
        }
        
        int totalPages = (int) Math.ceil((double) schedule.size() / entriesPerPage);
        
        for (int pageNum = 0; pageNum < totalPages; pageNum++) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            
            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                float yPosition = page.getMediaBox().getHeight() - margin;
                
                // Header
                addTextLine(contentStream, "LOAN REPAYMENT SCHEDULE", margin, yPosition, PDType1Font.HELVETICA_BOLD, 16);
                yPosition -= 25;
                
                addTextLine(contentStream, "Loan ID: " + loan.getLoanId(), margin, yPosition, PDType1Font.HELVETICA_BOLD, 12);
                yPosition -= 15;
                
                addTextLine(contentStream, "Principal Amount: Rs. " + formatAmount(loan.getSanctionAmount()), margin, yPosition, PDType1Font.HELVETICA, 10);
                yPosition -= 12;
                
                addTextLine(contentStream, "Tenure: " + loan.getTenureMonths() + " months", margin, yPosition, PDType1Font.HELVETICA, 10);
                yPosition -= 12;
                
                addTextLine(contentStream, "Page " + (pageNum + 1) + " of " + totalPages, page.getMediaBox().getWidth() - margin - 80, yPosition, PDType1Font.HELVETICA, 9);
                yPosition -= 20;
                
                // Table Headers
                float tableTop = yPosition;
                addTextLine(contentStream, "S.No.", margin, tableTop, PDType1Font.HELVETICA_BOLD, 9);
                addTextLine(contentStream, "Payment Date", margin + colWidth, tableTop, PDType1Font.HELVETICA_BOLD, 9);
                addTextLine(contentStream, "EMI Amount", margin + 2 * colWidth, tableTop, PDType1Font.HELVETICA_BOLD, 9);
                addTextLine(contentStream, "Principal", margin + 3 * colWidth, tableTop, PDType1Font.HELVETICA_BOLD, 9);
                addTextLine(contentStream, "Interest", margin + 4 * colWidth, tableTop, PDType1Font.HELVETICA_BOLD, 9);
                addTextLine(contentStream, "Outstanding", margin + 5 * colWidth, tableTop, PDType1Font.HELVETICA_BOLD, 9);
                
                yPosition = tableTop - rowHeight;
                
                // Draw table rows for current page
                int startIndex = pageNum * entriesPerPage;
                int endIndex = Math.min(startIndex + entriesPerPage, schedule.size());
                
                for (int i = startIndex; i < endIndex; i++) {
                    AmortizationEntryResponse entry = schedule.get(i);
                    
                    addTextLine(contentStream, String.valueOf(i + 1), margin, yPosition, PDType1Font.HELVETICA, 8);
                    addTextLine(contentStream, entry.getMonth() != null ? entry.getMonth() : "N/A", 
                               margin + colWidth, yPosition, PDType1Font.HELVETICA, 8);
                    addTextLine(contentStream, formatAmount(entry.getEmiPayment() != null ? entry.getEmiPayment() : 0.0), 
                               margin + 2 * colWidth, yPosition, PDType1Font.HELVETICA, 8);
                    addTextLine(contentStream, formatAmount(entry.getPrincipalPayment() != null ? entry.getPrincipalPayment() : 0.0), 
                               margin + 3 * colWidth, yPosition, PDType1Font.HELVETICA, 8);
                    addTextLine(contentStream, formatAmount(entry.getInterest() != null ? entry.getInterest() : 0.0), 
                               margin + 4 * colWidth, yPosition, PDType1Font.HELVETICA, 8);
                    addTextLine(contentStream, formatAmount(entry.getClosingBalance() != null ? entry.getClosingBalance() : 0.0), 
                               margin + 5 * colWidth, yPosition, PDType1Font.HELVETICA, 8);
                    
                    yPosition -= rowHeight;
                }
                
                // Add summary on the last page
                if (pageNum == totalPages - 1 && yPosition > margin + 60) {
                    yPosition -= 20;
                    
                    addTextLine(contentStream, "SUMMARY", margin, yPosition, PDType1Font.HELVETICA_BOLD, 12);
                    yPosition -= 20;
                    addTextLine(contentStream, "Total EMI Amount: Rs. " + formatAmount(schedule.stream()
                            .map(entry -> BigDecimal.valueOf(entry.getEmiPayment() != null ? entry.getEmiPayment() : 0.0))
                            .reduce(BigDecimal.ZERO, BigDecimal::add)), margin, yPosition, PDType1Font.HELVETICA, 10);
                    yPosition -= 15;
                    addTextLine(contentStream, "Total Interest: Rs. " + formatAmount(totalInterest), margin, yPosition, PDType1Font.HELVETICA, 10);
                }
            }
        }
    }
    
    private void addTextLine(PDPageContentStream contentStream, String text, float x, float y, 
                            PDType1Font font, float fontSize) throws IOException {
        contentStream.beginText();
        contentStream.setFont(font, fontSize);
        contentStream.newLineAtOffset(x, y);
        contentStream.showText(text != null ? text : "");
        contentStream.endText();
    }
    
    private String formatAmount(Double amount) {
        if (amount == null) return "0.00";
        return String.format("%.2f", amount);
    }
    
    private String formatAmount(BigDecimal amount) {
        if (amount == null) return "0.00";
        return String.format("%.2f", amount);
    }
}
