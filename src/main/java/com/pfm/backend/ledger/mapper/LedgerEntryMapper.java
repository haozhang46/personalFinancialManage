package com.pfm.backend.ledger.mapper;

import com.pfm.backend.analytics.domain.CategoryTotal;
import com.pfm.backend.analytics.domain.DailyBreakdownRow;
import com.pfm.backend.ledger.domain.LedgerEntry;
import org.apache.ibatis.annotations.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface LedgerEntryMapper {

    @Insert("""
            INSERT INTO ledger_entry (user_id, entry_date, entry_type, amount, category, merchant_name,
                payment_channel, source_type, source_reference, note)
            VALUES (#{userId}, #{entryDate}, #{entryType}, #{amount}, #{category}, #{merchantName},
                #{paymentChannel}, #{sourceType}, #{sourceReference}, #{note})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(LedgerEntry entry);

    @Insert("""
            INSERT IGNORE INTO ledger_entry (user_id, entry_date, entry_type, amount, category, merchant_name,
                payment_channel, source_type, source_reference, note)
            VALUES (#{userId}, #{entryDate}, #{entryType}, #{amount}, #{category}, #{merchantName},
                #{paymentChannel}, #{sourceType}, #{sourceReference}, #{note})
            """)
    int insertIgnoreDuplicate(LedgerEntry entry);

    @Results(id = "ledgerEntryResult", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "entryDate", column = "entry_date"),
            @Result(property = "entryType", column = "entry_type"),
            @Result(property = "amount", column = "amount"),
            @Result(property = "category", column = "category"),
            @Result(property = "merchantName", column = "merchant_name"),
            @Result(property = "paymentChannel", column = "payment_channel"),
            @Result(property = "sourceType", column = "source_type"),
            @Result(property = "sourceReference", column = "source_reference"),
            @Result(property = "note", column = "note"),
            @Result(property = "createdAt", column = "created_at")
    })
    @Select("SELECT * FROM ledger_entry WHERE id = #{id} AND user_id = #{userId}")
    LedgerEntry findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Update("""
            UPDATE ledger_entry SET entry_date = #{entryDate}, entry_type = #{entryType}, amount = #{amount},
                category = #{category}, merchant_name = #{merchantName}, payment_channel = #{paymentChannel},
                note = #{note}
            WHERE id = #{id} AND user_id = #{userId}
            """)
    int update(LedgerEntry entry);

    @Delete("DELETE FROM ledger_entry WHERE id = #{id} AND user_id = #{userId}")
    int delete(@Param("id") Long id, @Param("userId") Long userId);

    @ResultMap("ledgerEntryResult")
    @Select("""
            <script>
            SELECT * FROM ledger_entry WHERE user_id = #{userId}
            <if test='startDate != null'> AND entry_date &gt;= #{startDate}</if>
            <if test='endDate != null'> AND entry_date &lt;= #{endDate}</if>
            <if test='category != null'> AND category = #{category}</if>
            <if test='entryType != null'> AND entry_type = #{entryType}</if>
            ORDER BY entry_date DESC, id DESC
            LIMIT #{limit} OFFSET #{offset}
            </script>
            """)
    List<LedgerEntry> findByFilter(@Param("userId") Long userId,
                                   @Param("startDate") LocalDate startDate,
                                   @Param("endDate") LocalDate endDate,
                                   @Param("category") String category,
                                   @Param("entryType") String entryType,
                                   @Param("limit") int limit,
                                   @Param("offset") int offset);

    @Select("""
            <script>
            SELECT COUNT(*) FROM ledger_entry WHERE user_id = #{userId}
            <if test='startDate != null'> AND entry_date &gt;= #{startDate}</if>
            <if test='endDate != null'> AND entry_date &lt;= #{endDate}</if>
            <if test='category != null'> AND category = #{category}</if>
            <if test='entryType != null'> AND entry_type = #{entryType}</if>
            </script>
            """)
    long countByFilter(@Param("userId") Long userId,
                       @Param("startDate") LocalDate startDate,
                       @Param("endDate") LocalDate endDate,
                       @Param("category") String category,
                       @Param("entryType") String entryType);

    @Select("""
            SELECT COALESCE(SUM(amount), 0) FROM ledger_entry
            WHERE user_id = #{userId} AND entry_date = #{date} AND entry_type = #{entryType}
            """)
    BigDecimal sumByUserIdAndDateAndType(@Param("userId") Long userId,
                                         @Param("date") LocalDate date,
                                         @Param("entryType") String entryType);

    @Select("""
            SELECT COALESCE(SUM(amount), 0) FROM ledger_entry
            WHERE user_id = #{userId} AND entry_date >= #{startDate} AND entry_date <= #{endDate}
              AND entry_type = #{entryType}
            """)
    BigDecimal sumByUserIdAndDateRangeAndType(@Param("userId") Long userId,
                                              @Param("startDate") LocalDate startDate,
                                              @Param("endDate") LocalDate endDate,
                                              @Param("entryType") String entryType);

    @Select("""
            SELECT category, COALESCE(SUM(amount), 0) AS amount
            FROM ledger_entry
            WHERE user_id = #{userId} AND entry_date = #{date} AND entry_type = 'EXPENSE'
            GROUP BY category
            ORDER BY amount DESC, category ASC
            """)
    List<CategoryTotal> sumExpenseByCategoryForDate(@Param("userId") Long userId,
                                                    @Param("date") LocalDate date);

    @Select("""
            SELECT category, COALESCE(SUM(amount), 0) AS amount
            FROM ledger_entry
            WHERE user_id = #{userId} AND entry_date >= #{startDate} AND entry_date <= #{endDate}
              AND entry_type = 'EXPENSE'
            GROUP BY category
            ORDER BY amount DESC, category ASC
            """)
    List<CategoryTotal> sumExpenseByCategoryForDateRange(@Param("userId") Long userId,
                                                         @Param("startDate") LocalDate startDate,
                                                         @Param("endDate") LocalDate endDate);

    @Select("""
            SELECT entry_date AS entryDate,
                   COALESCE(SUM(CASE WHEN entry_type = 'INCOME' THEN amount ELSE 0 END), 0) AS income,
                   COALESCE(SUM(CASE WHEN entry_type = 'EXPENSE' THEN amount ELSE 0 END), 0) AS expense
            FROM ledger_entry
            WHERE user_id = #{userId} AND entry_date >= #{startDate} AND entry_date <= #{endDate}
            GROUP BY entry_date
            ORDER BY entry_date ASC
            """)
    List<DailyBreakdownRow> dailyBreakdownByDateRange(@Param("userId") Long userId,
                                                      @Param("startDate") LocalDate startDate,
                                                      @Param("endDate") LocalDate endDate);
}
