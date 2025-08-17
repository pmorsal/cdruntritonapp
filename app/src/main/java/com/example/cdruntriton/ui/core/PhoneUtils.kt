package com.example.cdruntriton.ui.core

import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil.PhoneNumberFormat

fun formatPhoneToE164(raw: String?, defaultRegion: String = "ES"): String? {
    if (raw.isNullOrBlank()) return null
    val util = PhoneNumberUtil.getInstance()
    return try {
        val p = util.parseAndKeepRawInput(raw, defaultRegion)
        if (util.isValidNumber(p)) util.format(p, PhoneNumberFormat.E164) else null
    } catch (_: NumberParseException) {
        null
    }
}