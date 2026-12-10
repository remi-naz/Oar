package dev.ridill.oar.core.ui.resources

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import dev.ridill.oar.R
import dev.ridill.oar.moneyPiles.domain.model.ContributionSource
import dev.ridill.oar.moneyPiles.domain.model.PileContributionMode
import dev.ridill.oar.moneyPiles.domain.model.PileIcon
import dev.ridill.oar.moneyPiles.domain.model.PileReminderBehavior
import dev.ridill.oar.moneyPiles.domain.model.PileReminderCadence

@get:DrawableRes
val PileIcon.iconRes: Int
    get() = when (this) {
        PileIcon.General -> R.drawable.ic_pile_icon_general
        PileIcon.BabyFamily -> R.drawable.ic_pile_icon_baby_family
        PileIcon.BusinessStartup -> R.drawable.ic_pile_icon_business_startup
        PileIcon.DebtPayoff -> R.drawable.ic_pile_icon_debt_payoff
        PileIcon.DownPayment -> R.drawable.ic_pile_icon_down_payment
        PileIcon.Education -> R.drawable.ic_pile_icon_education
        PileIcon.Electronics -> R.drawable.ic_pile_icon_electronics
        PileIcon.EmergencyFund -> R.drawable.ic_pile_icon_emergency_fund
        PileIcon.FinancialIndependence -> R.drawable.ic_pile_icon_financial_independence
        PileIcon.Gift -> R.drawable.ic_pile_icon_gift
        PileIcon.Health -> R.drawable.ic_pile_icon_health
        PileIcon.Home -> R.drawable.ic_pile_icon_home
        PileIcon.HomeRenovation -> R.drawable.ic_pile_icon_home_renovation
        PileIcon.Investment -> R.drawable.ic_pile_icon_investment
        PileIcon.LandProperty -> R.drawable.ic_pile_icon_land_property
        PileIcon.LegacyInheritance -> R.drawable.ic_pile_icon_legacy_inheritance
        PileIcon.Purchase -> R.drawable.ic_pile_icon_purchase
        PileIcon.Retirement -> R.drawable.ic_pile_icon_retirement
        PileIcon.Savings -> R.drawable.ic_pile_icon_savings
        PileIcon.Travel -> R.drawable.ic_pile_icon_travel
        PileIcon.Vehicle -> R.drawable.ic_pile_icon_vehicle
        PileIcon.Wedding -> R.drawable.ic_pile_icon_wedding
    }

@get:StringRes
val PileIcon.labelRes: Int
    get() = when (this) {
        PileIcon.General -> R.string.pile_icon_label_general
        PileIcon.BabyFamily -> R.string.pile_icon_label_baby_family
        PileIcon.BusinessStartup -> R.string.pile_icon_label_business_startup
        PileIcon.DebtPayoff -> R.string.pile_icon_label_debt_payoff
        PileIcon.DownPayment -> R.string.pile_icon_label_down_payment
        PileIcon.Education -> R.string.pile_icon_label_education
        PileIcon.Electronics -> R.string.pile_icon_label_electronics
        PileIcon.EmergencyFund -> R.string.pile_icon_label_emergency_fund
        PileIcon.FinancialIndependence -> R.string.pile_icon_label_financial_independence
        PileIcon.Gift -> R.string.pile_icon_label_gift
        PileIcon.Health -> R.string.pile_icon_label_health
        PileIcon.Home -> R.string.pile_icon_label_home
        PileIcon.HomeRenovation -> R.string.pile_icon_label_home_renovation
        PileIcon.Investment -> R.string.pile_icon_label_investment
        PileIcon.LandProperty -> R.string.pile_icon_label_land_property
        PileIcon.LegacyInheritance -> R.string.pile_icon_label_legacy_inheritance
        PileIcon.Purchase -> R.string.pile_icon_label_purchase
        PileIcon.Retirement -> R.string.pile_icon_label_retirement
        PileIcon.Savings -> R.string.pile_icon_label_savings
        PileIcon.Travel -> R.string.pile_icon_label_travel
        PileIcon.Vehicle -> R.string.pile_icon_label_vehicle
        PileIcon.Wedding -> R.string.pile_icon_label_wedding
    }

@get:StringRes
val PileReminderCadence.labelRes: Int
    get() = when (this) {
        PileReminderCadence.NO_REMIND -> R.string.pile_reminder_cadence_no_remind
        PileReminderCadence.WEEKLY -> R.string.pile_reminder_cadence_weekly
        PileReminderCadence.MONTHLY -> R.string.pile_reminder_cadence_monthly
        PileReminderCadence.BI_MONTHLY -> R.string.pile_reminder_cadence_bi_monthly
        PileReminderCadence.YEARLY -> R.string.pile_reminder_cadence_yearly
    }

@get:StringRes
val PileReminderBehavior.labelRes: Int
    get() = when (this) {
        PileReminderBehavior.AUTO_ADD -> R.string.pile_reminder_behavior_auto_add
        PileReminderBehavior.REMIND -> R.string.pile_reminder_behavior_remind
    }

@get:StringRes
val PileContributionMode.labelRes: Int
    get() = when (this) {
        PileContributionMode.FROM_BALANCE -> R.string.pile_contribution_mode_from_balance
        PileContributionMode.TRACK_ONLY -> R.string.pile_contribution_mode_track_only
    }

@get:StringRes
val PileContributionMode.helpTextRes: Int
    get() = when (this) {
        PileContributionMode.FROM_BALANCE -> R.string.pile_contribution_mode_from_balance_help
        PileContributionMode.TRACK_ONLY -> R.string.pile_contribution_mode_track_only_help
    }

@get:StringRes
val ContributionSource.labelRes: Int
    get() = when (this) {
        ContributionSource.STARTER -> R.string.pile_history_entry_type_starter
        ContributionSource.AUTO -> R.string.pile_history_entry_type_auto_contribution
        ContributionSource.MANUAL -> R.string.pile_history_entry_type_manual
        ContributionSource.SWEEP_OUT -> R.string.pile_history_entry_type_sweep_out
    }
