package com.github.pploszczyca.expensetrackerv2.common_ui.testing

object TestTags {
    // Common
    const val TOP_BAR_BACK_BUTTON = "top_bar_back_button"
    const val DIALOG_CONFIRM_BUTTON = "dialog_confirm_button"
    const val DIALOG_DISMISS_BUTTON = "dialog_dismiss_button"

    // Main
    const val MAIN_ADD_EXPENSE_FAB = "main_add_expense_fab"
    const val MAIN_WALLET_AMOUNT = "main_wallet_amount"
    const val MAIN_SEARCH_BUTTON = "main_search_button"
    const val MAIN_STATISTICS_BUTTON = "main_statistics_button"
    const val MAIN_SETTINGS_BUTTON = "main_settings_button"
    const val MAIN_SEARCH_INPUT = "main_search_input"
    const val MAIN_SEARCH_CLOSE_BUTTON = "main_search_close_button"
    const val MAIN_EMPTY_STATE = "main_empty_state"
    const val MAIN_EXPENSE_LIST = "main_expense_list"

    fun expenseCard(title: String): String = "expense_card_$title"

    // Expense Form
    const val FORM_TYPE_TOGGLE = "form_type_toggle"
    const val FORM_DETAILS_TOGGLE = "form_details_toggle"
    const val FORM_PRICE_INPUT = "form_price_input"
    const val FORM_TITLE_INPUT = "form_title_input"
    const val FORM_PLACE_INPUT = "form_place_input"
    const val FORM_DESCRIPTION_INPUT = "form_description_input"
    const val FORM_DATE_TODAY = "form_date_today"
    const val FORM_DATE_YESTERDAY = "form_date_yesterday"
    const val FORM_SUBMIT_BUTTON = "form_submit_button"
    const val FORM_SAVE_AND_ADD_ANOTHER_BUTTON = "form_save_and_add_another_button"
    const val FORM_DELETE_BUTTON = "form_delete_button"
    const val FORM_PRESETS_ROW = "form_presets_row"

    fun formCategoryChip(name: String): String = "form_category_chip_$name"
    fun formPresetChip(title: String): String = "form_preset_chip_$title"
    fun autoCompleteSuggestion(text: String): String = "autocomplete_suggestion_$text"

    // Category Settings
    const val CATEGORY_ADD_FAB = "category_add_fab"
    const val CATEGORY_NAME_INPUT = "category_name_input"
    const val CATEGORY_EMPTY_STATE = "category_empty_state"

    fun categoryEditButton(name: String): String = "category_edit_$name"
    fun categoryDeleteButton(name: String): String = "category_delete_$name"

    // Statistics
    const val STATS_TOTAL_CARD = "stats_total_card"
    const val STATS_OUTGO_CARD = "stats_outgo_card"
    const val STATS_INCOME_CARD = "stats_income_card"
    const val STATS_PRESET_CUSTOM = "stats_preset_custom"

    // Settings
    const val SETTINGS_CATEGORIES_ITEM = "settings_categories_item"

    fun settingsThemeMode(mode: String): String = "settings_theme_mode_$mode"
    fun settingsPalette(palette: String): String = "settings_palette_$palette"
}
