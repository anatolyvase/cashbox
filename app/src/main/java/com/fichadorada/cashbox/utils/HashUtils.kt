package com.fichadorada.cashbox.utils

import java.io.File
import java.security.MessageDigest

object HashUtils {
    fun md5Hex(s: String): String {
        val md = MessageDigest.getInstance("MD5")
        val bytes = md.digest(s.toByteArray(Charsets.UTF_8))
        val out = StringBuilder(bytes.size * 2)
        for (b in bytes) {
            val v = b.toInt() and 0xFF
            if (v < 0x10) out.append('0')
            out.append(v.toString(16))
        }
        return out.toString()
    }

    fun sha256Hex(file: File): String =
        file.inputStream().use { fis ->
            val md = MessageDigest.getInstance("SHA-256")
            val buf = ByteArray(8192)
            var r: Int
            while (fis.read(buf).also { r = it } != -1) md.update(buf, 0, r)
            md.digest().joinToString("") { "%02x".format(it) }
        }
}