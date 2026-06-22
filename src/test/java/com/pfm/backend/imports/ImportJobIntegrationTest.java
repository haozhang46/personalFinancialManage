package com.pfm.backend.imports;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.pfm.backend.imports.service.ImportJobService;
import com.pfm.backend.imports.service.ImportQueueWorker;
import com.pfm.backend.support.JwtTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class ImportJobIntegrationTest {

    private static final String WECHAT_CSV = ("交易时间,交易类型,交易对方,商品,收/支,金额(元),支付方式,当前状态\n"
            + "2026-04-25 08:00:00,支付,便利店,餐饮,支出,18.00,零钱,支付成功\n"
            + "2026-04-25 12:30:00,支付,餐厅,餐饮,支出,36.00,零钱,支付成功");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ImportQueueWorker importQueueWorker;

    @Autowired
    private ImportJobService importJobService;

    @Test
    @Sql(scripts = "/sql/clean-users.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void uploadWeChatCsvCreatesQueuedImportJob() throws Exception {
        var auth = JwtTestSupport.register(mockMvc, "import@test.com");
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "wechat.csv",
                "text/csv",
                WECHAT_CSV.getBytes());

        MvcResult result = mockMvc.perform(multipart("/api/imports/wechat")
                        .file(file)
                        .header("Authorization", JwtTestSupport.bearer(auth.token())))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("QUEUED"))
                .andExpect(jsonPath("$.originalFilename").value("wechat.csv"))
                .andExpect(jsonPath("$.totalRows").value(2))
                .andExpect(jsonPath("$.importedRows").value(0))
                .andExpect(jsonPath("$.failedRows").value(0))
                .andExpect(jsonPath("$.createdAt").exists())
                .andReturn();

        Number jobId = com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/imports/jobs/" + jobId)
                        .header("Authorization", JwtTestSupport.bearer(auth.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(jobId.intValue()))
                .andExpect(jsonPath("$.status").value("QUEUED"))
                .andExpect(jsonPath("$.totalRows").value(2));
    }

    @Test
    @Sql(scripts = "/sql/clean-users.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void processImportJobCreatesLedgerEntriesIdempotently() throws Exception {
        var auth = JwtTestSupport.register(mockMvc, "import-process@test.com");
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "wechat.csv",
                "text/csv",
                WECHAT_CSV.getBytes());

        MvcResult result = mockMvc.perform(multipart("/api/imports/wechat")
                        .file(file)
                        .header("Authorization", JwtTestSupport.bearer(auth.token())))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("QUEUED"))
                .andReturn();

        Number jobId = com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.id");

        assertThat(importQueueWorker.processNextJob()).isTrue();

        mockMvc.perform(get("/api/imports/jobs/" + jobId)
                        .header("Authorization", JwtTestSupport.bearer(auth.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"))
                .andExpect(jsonPath("$.totalRows").value(2))
                .andExpect(jsonPath("$.importedRows").value(2))
                .andExpect(jsonPath("$.failedRows").value(0))
                .andExpect(jsonPath("$.completedAt").exists());

        mockMvc.perform(get("/api/ledger/entries")
                        .header("Authorization", JwtTestSupport.bearer(auth.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.items[0].sourceType").value("WECHAT_CSV"))
                .andExpect(jsonPath("$.items[1].sourceType").value("WECHAT_CSV"));

        importJobService.process(jobId.longValue());

        mockMvc.perform(get("/api/ledger/entries")
                        .header("Authorization", JwtTestSupport.bearer(auth.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2));

        mockMvc.perform(get("/api/imports/jobs/" + jobId)
                        .header("Authorization", JwtTestSupport.bearer(auth.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"))
                .andExpect(jsonPath("$.importedRows").value(2));
    }

    @Test
    @Sql(scripts = "/sql/clean-users.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void getImportJobRequiresUserScope() throws Exception {
        var owner = JwtTestSupport.register(mockMvc, "import-owner@test.com");
        var other = JwtTestSupport.register(mockMvc, "import-other@test.com");

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "wechat.csv",
                "text/csv",
                "交易时间,交易类型,交易对方,商品,收/支,金额(元),支付方式,当前状态\n2026-04-25 08:00:00,支付,便利店,餐饮,支出,18.00,零钱,支付成功"
                        .getBytes());

        MvcResult result = mockMvc.perform(multipart("/api/imports/wechat")
                        .file(file)
                        .header("Authorization", JwtTestSupport.bearer(owner.token())))
                .andExpect(status().isAccepted())
                .andReturn();

        Number jobId = com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/imports/jobs/" + jobId)
                        .header("Authorization", JwtTestSupport.bearer(other.token())))
                .andExpect(status().isNotFound());
    }
}
