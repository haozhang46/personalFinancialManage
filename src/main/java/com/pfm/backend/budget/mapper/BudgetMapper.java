package com.pfm.backend.budget.mapper;

import com.pfm.backend.budget.domain.Budget;
import org.apache.ibatis.annotations.*;
import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface BudgetMapper {
    @Insert("INSERT INTO budget (user_id, year_month, category, amount) VALUES (#{userId}, #{yearMonth}, #{category}, #{amount})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Budget budget);

    @Select("SELECT * FROM budget WHERE user_id = #{userId} AND year_month = #{yearMonth}")
    List<Budget> findByUserIdAndYearMonth(@Param("userId") Long userId, @Param("yearMonth") String yearMonth);

    @Select("SELECT COALESCE(SUM(amount), 0) FROM ledger_entry WHERE user_id = #{userId} AND entry_type = 'EXPENSE' AND DATE_FORMAT(entry_date, '%Y-%m') = #{yearMonth}")
    BigDecimal sumExpenseByYearMonth(@Param("userId") Long userId, @Param("yearMonth") String yearMonth);

    @Select("SELECT COALESCE(SUM(amount), 0) FROM ledger_entry WHERE user_id = #{userId} AND entry_type = 'EXPENSE' AND DATE_FORMAT(entry_date, '%Y-%m') = #{yearMonth} AND category = #{category}")
    BigDecimal sumExpenseByYearMonthAndCategory(@Param("userId") Long userId, @Param("yearMonth") String yearMonth, @Param("category") String category);
}
