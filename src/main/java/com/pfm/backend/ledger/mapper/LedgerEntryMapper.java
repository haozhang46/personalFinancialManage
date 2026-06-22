package com.pfm.backend.ledger.mapper;

import com.pfm.backend.ledger.domain.LedgerEntry;
import org.apache.ibatis.annotations.*;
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
}
