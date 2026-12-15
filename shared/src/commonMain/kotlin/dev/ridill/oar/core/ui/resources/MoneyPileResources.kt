package dev.ridill.oar.core.ui.resources

import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.ic_pile_icon_baby_family
import dev.ridill.oar.shared.resources.ic_pile_icon_business_startup
import dev.ridill.oar.shared.resources.ic_pile_icon_debt_payoff
import dev.ridill.oar.shared.resources.ic_pile_icon_down_payment
import dev.ridill.oar.shared.resources.ic_pile_icon_education
import dev.ridill.oar.shared.resources.ic_pile_icon_electronics
import dev.ridill.oar.shared.resources.ic_pile_icon_emergency_fund
import dev.ridill.oar.shared.resources.ic_pile_icon_financial_independence
import dev.ridill.oar.shared.resources.ic_pile_icon_general
import dev.ridill.oar.shared.resources.ic_pile_icon_gift
import dev.ridill.oar.shared.resources.ic_pile_icon_health
import dev.ridill.oar.shared.resources.ic_pile_icon_home
import dev.ridill.oar.shared.resources.ic_pile_icon_home_renovation
import dev.ridill.oar.shared.resources.ic_pile_icon_investment
import dev.ridill.oar.shared.resources.ic_pile_icon_land_property
import dev.ridill.oar.shared.resources.ic_pile_icon_legacy_inheritance
import dev.ridill.oar.shared.resources.ic_pile_icon_purchase
import dev.ridill.oar.shared.resources.ic_pile_icon_retirement
import dev.ridill.oar.shared.resources.ic_pile_icon_savings
import dev.ridill.oar.shared.resources.ic_pile_icon_travel
import dev.ridill.oar.shared.resources.ic_pile_icon_vehicle
import dev.ridill.oar.shared.resources.ic_pile_icon_wedding
import dev.ridill.oar.shared.resources.pile_contribution_mode_from_balance
import dev.ridill.oar.shared.resources.pile_contribution_mode_from_balance_help
import dev.ridill.oar.shared.resources.pile_contribution_mode_track_only
import dev.ridill.oar.shared.resources.pile_contribution_mode_track_only_help
import dev.ridill.oar.shared.resources.pile_history_entry_type_auto_contribution
import dev.ridill.oar.shared.resources.pile_history_entry_type_manual
import dev.ridill.oar.shared.resources.pile_history_entry_type_starter
import dev.ridill.oar.shared.resources.pile_history_entry_type_sweep_out
import dev.ridill.oar.shared.resources.pile_icon_label_baby_family
import dev.ridill.oar.shared.resources.pile_icon_label_business_startup
import dev.ridill.oar.shared.resources.pile_icon_label_debt_payoff
import dev.ridill.oar.shared.resources.pile_icon_label_down_payment
import dev.ridill.oar.shared.resources.pile_icon_label_education
import dev.ridill.oar.shared.resources.pile_icon_label_electronics
import dev.ridill.oar.shared.resources.pile_icon_label_emergency_fund
import dev.ridill.oar.shared.resources.pile_icon_label_financial_independence
import dev.ridill.oar.shared.resources.pile_icon_label_general
import dev.ridill.oar.shared.resources.pile_icon_label_gift
import dev.ridill.oar.shared.resources.pile_icon_label_health
import dev.ridill.oar.shared.resources.pile_icon_label_home
import dev.ridill.oar.shared.resources.pile_icon_label_home_renovation
import dev.ridill.oar.shared.resources.pile_icon_label_investment
import dev.ridill.oar.shared.resources.pile_icon_label_land_property
import dev.ridill.oar.shared.resources.pile_icon_label_legacy_inheritance
import dev.ridill.oar.shared.resources.pile_icon_label_purchase
import dev.ridill.oar.shared.resources.pile_icon_label_retirement
import dev.ridill.oar.shared.resources.pile_icon_label_savings
import dev.ridill.oar.shared.resources.pile_icon_label_travel
import dev.ridill.oar.shared.resources.pile_icon_label_vehicle
import dev.ridill.oar.shared.resources.pile_icon_label_wedding
import dev.ridill.oar.shared.resources.pile_reminder_behavior_auto_add
import dev.ridill.oar.shared.resources.pile_reminder_behavior_remind
import dev.ridill.oar.shared.resources.pile_reminder_cadence_bi_monthly
import dev.ridill.oar.shared.resources.pile_reminder_cadence_monthly
import dev.ridill.oar.shared.resources.pile_reminder_cadence_no_remind
import dev.ridill.oar.shared.resources.pile_reminder_cadence_weekly
import dev.ridill.oar.shared.resources.pile_reminder_cadence_yearly
import dev.ridill.oar.moneyPiles.domain.model.ContributionSource
import dev.ridill.oar.moneyPiles.domain.model.PileContributionMode
import dev.ridill.oar.moneyPiles.domain.model.PileIcon
import dev.ridill.oar.moneyPiles.domain.model.PileReminderBehavior
import dev.ridill.oar.moneyPiles.domain.model.PileReminderCadence
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

internal val PileIcon.iconRes: DrawableResource
    get() = when (this) {
        PileIcon.General -> Res.drawable.ic_pile_icon_general
        PileIcon.BabyFamily -> Res.drawable.ic_pile_icon_baby_family
        PileIcon.BusinessStartup -> Res.drawable.ic_pile_icon_business_startup
        PileIcon.DebtPayoff -> Res.drawable.ic_pile_icon_debt_payoff
        PileIcon.DownPayment -> Res.drawable.ic_pile_icon_down_payment
        PileIcon.Education -> Res.drawable.ic_pile_icon_education
        PileIcon.Electronics -> Res.drawable.ic_pile_icon_electronics
        PileIcon.EmergencyFund -> Res.drawable.ic_pile_icon_emergency_fund
        PileIcon.FinancialIndependence -> Res.drawable.ic_pile_icon_financial_independence
        PileIcon.Gift -> Res.drawable.ic_pile_icon_gift
        PileIcon.Health -> Res.drawable.ic_pile_icon_health
        PileIcon.Home -> Res.drawable.ic_pile_icon_home
        PileIcon.HomeRenovation -> Res.drawable.ic_pile_icon_home_renovation
        PileIcon.Investment -> Res.drawable.ic_pile_icon_investment
        PileIcon.LandProperty -> Res.drawable.ic_pile_icon_land_property
        PileIcon.LegacyInheritance -> Res.drawable.ic_pile_icon_legacy_inheritance
        PileIcon.Purchase -> Res.drawable.ic_pile_icon_purchase
        PileIcon.Retirement -> Res.drawable.ic_pile_icon_retirement
        PileIcon.Savings -> Res.drawable.ic_pile_icon_savings
        PileIcon.Travel -> Res.drawable.ic_pile_icon_travel
        PileIcon.Vehicle -> Res.drawable.ic_pile_icon_vehicle
        PileIcon.Wedding -> Res.drawable.ic_pile_icon_wedding
    }

val PileIcon.labelRes: StringResource
    get() = when (this) {
        PileIcon.General -> Res.string.pile_icon_label_general
        PileIcon.BabyFamily -> Res.string.pile_icon_label_baby_family
        PileIcon.BusinessStartup -> Res.string.pile_icon_label_business_startup
        PileIcon.DebtPayoff -> Res.string.pile_icon_label_debt_payoff
        PileIcon.DownPayment -> Res.string.pile_icon_label_down_payment
        PileIcon.Education -> Res.string.pile_icon_label_education
        PileIcon.Electronics -> Res.string.pile_icon_label_electronics
        PileIcon.EmergencyFund -> Res.string.pile_icon_label_emergency_fund
        PileIcon.FinancialIndependence -> Res.string.pile_icon_label_financial_independence
        PileIcon.Gift -> Res.string.pile_icon_label_gift
        PileIcon.Health -> Res.string.pile_icon_label_health
        PileIcon.Home -> Res.string.pile_icon_label_home
        PileIcon.HomeRenovation -> Res.string.pile_icon_label_home_renovation
        PileIcon.Investment -> Res.string.pile_icon_label_investment
        PileIcon.LandProperty -> Res.string.pile_icon_label_land_property
        PileIcon.LegacyInheritance -> Res.string.pile_icon_label_legacy_inheritance
        PileIcon.Purchase -> Res.string.pile_icon_label_purchase
        PileIcon.Retirement -> Res.string.pile_icon_label_retirement
        PileIcon.Savings -> Res.string.pile_icon_label_savings
        PileIcon.Travel -> Res.string.pile_icon_label_travel
        PileIcon.Vehicle -> Res.string.pile_icon_label_vehicle
        PileIcon.Wedding -> Res.string.pile_icon_label_wedding
    }

val PileReminderCadence.labelRes: StringResource
    get() = when (this) {
        PileReminderCadence.NO_REMIND -> Res.string.pile_reminder_cadence_no_remind
        PileReminderCadence.WEEKLY -> Res.string.pile_reminder_cadence_weekly
        PileReminderCadence.MONTHLY -> Res.string.pile_reminder_cadence_monthly
        PileReminderCadence.BI_MONTHLY -> Res.string.pile_reminder_cadence_bi_monthly
        PileReminderCadence.YEARLY -> Res.string.pile_reminder_cadence_yearly
    }

val PileReminderBehavior.labelRes: StringResource
    get() = when (this) {
        PileReminderBehavior.AUTO_ADD -> Res.string.pile_reminder_behavior_auto_add
        PileReminderBehavior.REMIND -> Res.string.pile_reminder_behavior_remind
    }

val PileContributionMode.labelRes: StringResource
    get() = when (this) {
        PileContributionMode.FROM_BALANCE -> Res.string.pile_contribution_mode_from_balance
        PileContributionMode.TRACK_ONLY -> Res.string.pile_contribution_mode_track_only
    }

internal val PileContributionMode.helpTextRes: StringResource
    get() = when (this) {
        PileContributionMode.FROM_BALANCE -> Res.string.pile_contribution_mode_from_balance_help
        PileContributionMode.TRACK_ONLY -> Res.string.pile_contribution_mode_track_only_help
    }

internal val ContributionSource.labelRes: StringResource
    get() = when (this) {
        ContributionSource.STARTER -> Res.string.pile_history_entry_type_starter
        ContributionSource.AUTO -> Res.string.pile_history_entry_type_auto_contribution
        ContributionSource.MANUAL -> Res.string.pile_history_entry_type_manual
        ContributionSource.SWEEP_OUT -> Res.string.pile_history_entry_type_sweep_out
    }
