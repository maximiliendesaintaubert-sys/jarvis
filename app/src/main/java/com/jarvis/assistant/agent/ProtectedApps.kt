package com.jarvis.assistant.agent

/**
 * Apps Jarvis may open but never read or touch: banks, payment, password managers, identity. Their screens are not sent to
 * any model and no tap reaches them. Recognised by package name, so an app missing from this list is NOT protected.
 */
object ProtectedApps {
    const val MESSAGE = "Protected app (bank, payment or passwords): Jarvis does not read or touch it."

    private val PARTS = listOf(
        "bank", "banque", "creditagricole", "credit_agricole", "creditmutuel", "bnpparibas", "societegenerale", "caisseepargne", "caisse_epargne",
        "cic_prod", "cm_prod", "boursorama", "boursobank", "fortuneo", "hellobank", "monabanq", "lcl.android", "com.ing.", "revolut",
        "number26", "nickel", "qonto", "lydia", "sumeria", "paypal", "wise.android", "transferwise", "paylib", ".wero",
        "wallet", "walletnfcrel", "samsung.android.spay", "binance", "coinbase", "kraken", "traderepublic", "degiro", "etoro",
        "bitwarden", "lastpass", "onepassword", "agilebits", "dashlane", "keepass", "nordpass", "protonpass", "proton.android.pass",
        "authenticator", "authy", "franceconnect", "franceidentite", "france.identite", "cnam", "ameli", "dgfip", "impots",
    )

    fun isProtected(packageName: String?): Boolean {
        val p = packageName?.lowercase() ?: return false
        return PARTS.any { it in p }
    }
}
