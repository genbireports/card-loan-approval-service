package com.approval.model;

public class BureauHistory {
    private Integer delinquenciesInLast24Months;
    private Integer bankruptcyFiledYearsAgo; // null if never
    private Integer recentDefaultsMonthsAgo; // null if none
    private Integer averageAccountAgeMonths;
    private Integer totalCreditInquiriesLast12Months;
    private Integer openAccounts;

    public Integer getDelinquenciesInLast24Months() { return delinquenciesInLast24Months; }
    public void setDelinquenciesInLast24Months(Integer v) { this.delinquenciesInLast24Months = v; }
    public Integer getBankruptcyFiledYearsAgo() { return bankruptcyFiledYearsAgo; }
    public void setBankruptcyFiledYearsAgo(Integer v) { this.bankruptcyFiledYearsAgo = v; }
    public Integer getRecentDefaultsMonthsAgo() { return recentDefaultsMonthsAgo; }
    public void setRecentDefaultsMonthsAgo(Integer v) { this.recentDefaultsMonthsAgo = v; }
    public Integer getAverageAccountAgeMonths() { return averageAccountAgeMonths; }
    public void setAverageAccountAgeMonths(Integer v) { this.averageAccountAgeMonths = v; }
    public Integer getTotalCreditInquiriesLast12Months() { return totalCreditInquiriesLast12Months; }
    public void setTotalCreditInquiriesLast12Months(Integer v) { this.totalCreditInquiriesLast12Months = v; }
    public Integer getOpenAccounts() { return openAccounts; }
    public void setOpenAccounts(Integer v) { this.openAccounts = v; }
}
