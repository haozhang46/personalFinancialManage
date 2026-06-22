package com.pfm.backend.imports;

import static org.assertj.core.api.Assertions.assertThat;

import com.pfm.backend.imports.domain.ImportLedgerRow;
import com.pfm.backend.imports.service.WeChatCsvParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class WeChatCsvParserTest {

    @Test
    void parseWeChatBillRowsIntoNormalizedLedgerRows() throws Exception {
        String csv = Files.readString(Path.of("src/test/resources/wechat/wechat-bill-sample.csv"));
        WeChatCsvParser parser = new WeChatCsvParser();

        List<ImportLedgerRow> rows = parser.parse(csv);

        assertThat(rows).hasSize(3);
        assertThat(rows.get(0).date().toString()).isEqualTo("2026-04-25");
        assertThat(rows.get(0).entryType()).isEqualTo("EXPENSE");
        assertThat(rows.get(0).amount()).isEqualByComparingTo("18.00");
        assertThat(rows.get(0).category()).isEqualTo("餐饮");
        assertThat(rows.get(0).merchantName()).isEqualTo("便利店");
        assertThat(rows.get(0).paymentChannel()).isEqualTo("零钱");
        assertThat(rows.get(0).sourceReference()).isEqualTo("2026-04-25 08:00:00|便利店|18.00");

        assertThat(rows.get(2).entryType()).isEqualTo("INCOME");
        assertThat(rows.get(2).amount()).isEqualByComparingTo("100.00");
        assertThat(rows.get(2).category()).isEqualTo("转账");
    }
}
