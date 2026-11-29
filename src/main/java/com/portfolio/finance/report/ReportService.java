package com.portfolio.finance.report;

import com.portfolio.finance.account.Account;
import com.portfolio.finance.account.AccountRepository;
import com.portfolio.finance.shared.dto.Reference;
import com.portfolio.finance.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.YearMonth;

/**
 * Builds reports. The database does the heavy lifting (sums), MonthlyReport does the math
 * on top of it (totals, balance, percentages), and this class only connects the two.
 */
@Service
@Transactional(readOnly = true)
public class ReportService {

    private final ReportRepository repository;
    private final AccountRepository accountRepository;
    private final Clock clock;

    public ReportService(ReportRepository repository, AccountRepository accountRepository, Clock clock) {
        this.repository = repository;
        this.accountRepository = accountRepository;
        this.clock = clock;
    }

    /**
     * @param month     the month to report on; null means the current month
     * @param accountId only transactions of this account; null means all accounts
     */
    public MonthlyReport monthly(YearMonth month, Long accountId) {
        YearMonth reportMonth = (month == null) ? YearMonth.now(clock) : month;
        Reference account = (accountId == null) ? null : findAccount(accountId);

        var totals = repository.sumByCategory(reportMonth.atDay(1), reportMonth.atEndOfMonth(), accountId);
        return MonthlyReport.calculate(reportMonth, account, totals);
    }

    /** An unknown account is a 404, not an empty report: the client probably sent a wrong id. */
    private Reference findAccount(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account", id));
        return new Reference(account.getId(), account.getName());
    }
}
