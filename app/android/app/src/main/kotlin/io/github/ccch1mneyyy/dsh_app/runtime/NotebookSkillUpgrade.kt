// SuiXie engine integration, modified 2026-12-26. SPDX-License-Identifier: AGPL-3.0-only
package io.github.ccch1mneyyy.dsh_app.runtime

import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest

/** Retire only exact alpha.4 app bundles. Do not follow links or remove user content. */
internal object NotebookSkillUpgrade {
    private val old = mapOf(
        "suixie-notes" to "7665613245665a861fe5915d8c1ede33d4fcb32b589ee3e0ed8728dd0e5f6538",
        "companion-adapt" to "ce9bc02654c3d916a44fec54c74a1447dea260d42f73865d613fd4b8cb9edea9",
        "pet-theme" to "9bd6a9980f3fab6df7f209bed3465fdc206c46cd09a44adf634f5cde9f6fa4a9",
        "dsh-go-guide" to "dc4515ced69d87c38424df9ee676c7c3f403b772fbaa6a8b1d0e148c75061d14",
        "dsh-go-plugin" to "7780cd699ee830cf75045babb361dd5e5e37f77f170e7e14242ad6087ab9162c",
        "dsh-go-ui" to "9e124f2547b25da3e936d522b94888ed2284d75c401a291efa812832be705f55",
        "dsh-go-support" to "91090359d6e2a8e4575dafba3db1aef9ce44101f2d437477b4914e6729b84dd1",
    )
    fun run(root: File) {
        val home = File(root.canonicalFile, "root/.dsh")
        val backup = File(home, "suixie-backup-v4")
        if (backup.canonicalFile != backup) return
        for ((name, hash) in old) {
            val src = File(home, "skills/$name")
            val target = File(backup, name)
            if (!src.isDirectory || src.canonicalFile != src || target.exists()) continue
            val files = src.walkTopDown().onEnter { !Files.isSymbolicLink(it.toPath()) }
                .filter { it.isFile }.take(65).sortedBy { it.relativeTo(src).invariantSeparatorsPath }.toList()
            if (files.size > 64 || files.any { it.canonicalFile != it || it.length() > 524288 }) continue
            val digest = MessageDigest.getInstance("SHA-256")
            for (f in files) {
                val path = f.relativeTo(src).invariantSeparatorsPath
                val text = f.readText().removePrefix("\uFEFF").replace("\r\n", "\n")
                digest.update("$path\u0000$text\u0000".toByteArray())
            }
            if (digest.digest().joinToString("") { "%02x".format(it) } != hash) continue
            if (!backup.isDirectory && !backup.mkdirs()) return
            Files.move(src.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE)
        }
    }
}
