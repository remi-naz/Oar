package dev.ridill.oar.moneyPiles.domain.model

enum class PileIcon(val code: String) {
    General(code = "pile_general"),
    BabyFamily(code = "baby_family"),
    BusinessStartup(code = "business_startup"),
    DebtPayoff(code = "debt_payoff"),
    DownPayment(code = "down_payment"),
    Education(code = "education"),
    Electronics(code = "electronics"),
    EmergencyFund(code = "emergency_fund"),
    FinancialIndependence(code = "financial_independence"),
    Gift(code = "gift"),
    Health(code = "health"),
    Home(code = "home"),
    HomeRenovation(code = "home_renovation"),
    Investment(code = "investment"),
    LandProperty(code = "land_property"),
    LegacyInheritance(code = "legacy_inheritance"),
    Purchase(code = "purchase"),
    Retirement(code = "retirement"),
    Savings(code = "savings"),
    Travel(code = "travel"),
    Vehicle(code = "vehicle"),
    Wedding(code = "wedding");

    companion object {
        fun forCode(code: String): PileIcon = entries
            .find { it.code == code }
            ?: throw IllegalArgumentException("Invalid PileIcon code: $code")
    }
}