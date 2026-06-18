package com.pfm.backend.debt.mapper;

import com.pfm.backend.debt.domain.*;
import org.apache.ibatis.annotations.*;
import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface DebtMapper {
    @Insert("INSERT INTO debt (user_id, type, name, principal, interest_rate, installment, start_date, end_date, note) VALUES (#{userId}, #{type}, #{name}, #{principal}, #{interestRate}, #{installment}, #{startDate}, #{endDate}, #{note})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Debt debt);

    @Select("SELECT * FROM debt WHERE user_id = #{userId} ORDER BY status, created_at DESC")
    List<Debt> findByUserId(Long userId);

    @Select("SELECT * FROM debt WHERE id = #{id} AND user_id = #{userId}")
    Debt findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Update("UPDATE debt SET principal = #{principal}, interest_rate = #{interestRate}, installment = #{installment}, end_date = #{endDate}, status = #{status}, note = #{note}, updated_at = CURRENT_TIMESTAMP WHERE id = #{id}")
    int update(Debt debt);

    @Insert("INSERT INTO debt_repayment (debt_id, amount, payment_date, ledger_entry_id, note) VALUES (#{debtId}, #{amount}, #{paymentDate}, #{ledgerEntryId}, #{note})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertRepayment(DebtRepayment repayment);

    @Select("SELECT COALESCE(SUM(amount), 0) FROM debt_repayment WHERE debt_id = #{debtId}")
    BigDecimal sumRepaymentsByDebtId(Long debtId);

    @Select("SELECT * FROM debt_repayment WHERE debt_id = #{debtId} ORDER BY payment_date DESC")
    List<DebtRepayment> findRepaymentsByDebtId(Long debtId);
}
