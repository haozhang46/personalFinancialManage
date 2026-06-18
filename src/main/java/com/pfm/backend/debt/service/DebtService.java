package com.pfm.backend.debt.service;

import com.pfm.backend.debt.domain.*;
import com.pfm.backend.debt.mapper.DebtMapper;
import com.pfm.backend.debt.web.dto.*;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;

@Service
public class DebtService {
    private final DebtMapper debtMapper;

    public DebtService(DebtMapper debtMapper) {
        this.debtMapper = debtMapper;
    }

    public DebtResponse create(Long userId, CreateDebtRequest req) {
        Debt d = new Debt();
        d.setUserId(userId);
        d.setType(req.type());
        d.setName(req.name());
        d.setPrincipal(new BigDecimal(req.principal()));
        d.setInterestRate(req.interestRate() != null ? new BigDecimal(req.interestRate()) : BigDecimal.ZERO);
        d.setInstallment(new BigDecimal(req.installment()));
        d.setStartDate(java.time.LocalDate.parse(req.startDate()));
        if (req.endDate() != null) d.setEndDate(java.time.LocalDate.parse(req.endDate()));
        d.setNote(req.note());
        d.setStatus("ACTIVE");
        debtMapper.insert(d);
        return toResponse(d);
    }

    public List<DebtResponse> list(Long userId) {
        return debtMapper.findByUserId(userId).stream().map(this::toResponse).toList();
    }

    public RepaymentResponse addRepayment(Long debtId, RepaymentRequest req) {
        DebtRepayment r = new DebtRepayment();
        r.setDebtId(debtId);
        r.setAmount(new BigDecimal(req.amount()));
        r.setPaymentDate(java.time.LocalDate.parse(req.paymentDate()));
        r.setNote(req.note());
        debtMapper.insertRepayment(r);
        return new RepaymentResponse(r.getId(), r.getAmount().toString(), r.getPaymentDate().toString(), r.getNote(), null);
    }

    private DebtResponse toResponse(Debt d) {
        BigDecimal totalRepaid = debtMapper.sumRepaymentsByDebtId(d.getId());
        BigDecimal remaining = d.getPrincipal().subtract(totalRepaid);
        return new DebtResponse(
                d.getId(), d.getType(), d.getName(), d.getPrincipal().toString(),
                d.getInterestRate().doubleValue(), d.getInstallment().toString(),
                d.getStartDate().toString(), d.getEndDate() != null ? d.getEndDate().toString() : null,
                d.getStatus(), d.getNote(), remaining.toString(), totalRepaid.toString()
        );
    }
}
