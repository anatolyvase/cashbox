package com.fichadorada.cashbox.feature.print.presentation

object PrinterPrefs {
    private const val PREFS = "cashbox_prefs"
    private const val KEY_MAC = "default_printer_mac"
    private const val KEY_NAME = "default_printer_name"

    fun getName(ctx: android.content.Context): String? =
        ctx.getSharedPreferences(PREFS, 0).getString(KEY_NAME, null)

    fun getMac(ctx: android.content.Context): String? =
        ctx.getSharedPreferences(PREFS, 0).getString(KEY_MAC, null)

    fun save(ctx: android.content.Context, name: String?, mac: String?) {
        ctx.getSharedPreferences(PREFS, 0).edit()
            .putString(KEY_NAME, name)
            .putString(KEY_MAC, mac)
            .apply()
    }

    fun clear(ctx: android.content.Context) {
        save(ctx, null, null)
    }
}