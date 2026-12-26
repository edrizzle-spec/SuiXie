// SuiXie engine integration, modified 2026-12-26. SPDX-License-Identifier: AGPL-3.0-only
package io.github.ccch1mneyyy.dsh_app.runtime

import android.content.Context
import io.github.ccch1mneyyy.dsh_app.phone.*
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import org.json.JSONObject

/** Optional application binding. The engine contains neither the note store nor its implementation.
 * The embedding application must verify the session/workspace grant and confirm writes itself.
 * These are application-local callbacks, not client-configurable endpoints. */
internal interface NotebookEndpoint {
    fun publish()
    fun retire()
    fun execute(session: String, run: String, call: String, name: String, args: JSONObject): JSONObject
    fun end(session: String, run: String)
}

internal fun interface NotebookProvider {
    fun createNotebookEndpoint(root: File): NotebookEndpoint
}

/** A separate, app-local MCP server. The upstream Host still owns model calls, policy and turns. */
internal object NotebookHost {
    private const val DIR = "/opt/dsh-app/suixie"
    private const val PATCH = "$DIR/notes.patch.yml"
    private const val CFG = "$DIR/connection.json"
    private var generation = -1
    private var bridge: PhoneBridge? = null
    private var service: NotebookEndpoint? = null
    private var config: File? = null
    fun launch(arg: String) = PhoneGuest.launchArg(arg)?.replace(PhoneGuest.PATCH, PATCH) ?: arg

    private fun write(base: File, name: String, data: String) {
        val tmp = File.createTempFile(".sx-", ".tmp", base)
        try {
            tmp.setReadable(false, false); tmp.setWritable(false, false)
            check(tmp.setReadable(true, true) && tmp.setWritable(true, true))
            tmp.writeText(data)
            Files.move(tmp.toPath(), File(base,name).toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
        } finally { tmp.delete() }
    }

    @Synchronized fun prepare(app: Context, root: File, gen: Int, safe: Boolean, log: (String) -> Unit): Boolean {
        stop(generation)
        if (safe) return false
        val provider = app.applicationContext as? NotebookProvider ?: return false
        generation = gen
        runCatching { NotebookSkillUpgrade.run(root) }.onFailure { log("[suixie] retained previous skill files") }
        return try {
            check("dshGoPhoneCaller: true" in PhoneGuest.patchYaml(root))
            val folder = PhoneGuest.guestFile(root, DIR)
            check(folder.canonicalFile == File(root.canonicalFile,DIR.substring(1)))
            check(folder.isDirectory || folder.mkdirs())
            val notes = provider.createNotebookEndpoint(root)
            service = notes
            val server = McpServer(NotebookCatalog.tools, { name, args, caller ->
                if (caller == null || caller.runLifecycle != 1) ToolOutput("当前会话身份无效", true)
                else try {
                    val r = notes.execute(caller.sessionId, caller.runId, caller.callId, name, JSONObject(args))
                    val image = r.remove("_image") as? ByteArray
                    ToolOutput(r.toString(), r.has("error"), image, if (image==null) null else "image/png")
                } catch (_: Exception) { ToolOutput("笔记服务无法完成请求，请检查任务状态", true) }
            })
            val socket = PhoneBridge(server, log, admitEnd = { end ->
                notes.end(end.sessionId,end.runId)
                PhoneBridge.EndWork(end.ack()) {}
            })
            bridge = socket
            val endpoint = socket.start(withTcp = false)
            check(endpoint.abstractName != null && endpoint.tcpPort == null)
            config = File(folder,"connection.json")
            write(folder,"relay.cjs",PhoneGuest.RELAY_JS)
            write(folder,"connection.json",PhoneGuest.config(endpoint))
            val patch = PhoneGuest.PATCH_YAML.replace("dsh-app-phone", "suixie-notes")
                .replace("serverName: phone", "serverName: suixie").replace(PhoneGuest.CONFIG,CFG)
                .replace(PhoneGuest.RELAY, "$DIR/relay.cjs") + "        dshGoPhoneCaller: true\n"
            write(folder,"notes.patch.yml",patch)
            true
        } catch (_: Exception) {
            stop(gen); log("[suixie] notebook tools unavailable; ordinary chat remains available"); false
        }
    }
    @Synchronized fun ready(gen: Int) { if (gen == generation) service?.publish() }
    @Synchronized fun retire(gen: Int) { if (gen == generation) service?.retire() }
    @Synchronized fun stop(gen: Int) {
        if (gen != generation) return
        retire(gen); service = null
        bridge?.stop(); bridge = null
        config?.delete(); config = null
    }
}
