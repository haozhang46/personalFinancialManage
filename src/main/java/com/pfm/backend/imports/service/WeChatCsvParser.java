package com.pfm.backend.imports.service;

import com.pfm.backend.imports.domain.ImportLedgerRow;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class WeChatCsvParser {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public List<ImportLedgerRow> parse(String csv) {
        List<String> lines = csv.lines().toList();
        int headerIndex = -1;
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).startsWith("交易时间,")) {
                headerIndex = i;
                break;
            }
        }
        if (headerIndex < 0) {
            throw new IllegalArgumentException("WeChat CSV header not found");
        }

        List<ImportLedgerRow> rows = new ArrayList<>();
        for (int i = headerIndex + 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split(",", -1);
            if (parts.length < 8) {
                continue;
            }
            String status = parts[7].trim();
            if (!status.isEmpty() && !"支付成功".equals(status) && !"已存入零钱".equals(status)) {
                continue;
            }
            String incomeExpense = parts[4].trim();
            String entryType = "收入".equals(incomeExpense) ? "INCOME" : "EXPENSE";
            String transactionTime = parts[0].trim();
            LocalDate date = LocalDateTime.parse(transactionTime, DATE_TIME).toLocalDate();
            String merchant = parts[2].trim();
            String product = parts[3].trim();
            String category = product.isEmpty() ? parts[1].trim() : product;
            BigDecimal amount = new BigDecimal(parts[5].trim());
            String paymentChannel = parts[6].trim();
            String sourceReference = transactionTime + "|" + merchant + "|" + amount.toPlainString();
            rows.add(new ImportLedgerRow(date, entryType, amount, category, merchant, paymentChannel, sourceReference));
        }
        return rows;
    }
}
