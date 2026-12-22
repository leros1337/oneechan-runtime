package oneechan.host.platform

import android.net.Uri
import android.webkit.WebView
import org.chromium.support_lib_boundary.ExecuteJavaScriptCallbackBoundaryInterface
import org.chromium.support_lib_boundary.WebMessageListenerBoundaryInterface
import org.chromium.support_lib_boundary.util.BoundaryInterfaceReflectionUtil
import java.lang.reflect.InvocationHandler
import java.net.IDN
import java.util.concurrent.Callable
import java.util.concurrent.CopyOnWriteArrayList

/**
 * The WebView support library glue (what androidx.webkit and extensions with their own copy of its
 * boundary interfaces talk to) for the app's WebViews: scripts at document start and end, isolated
 * worlds, web message listeners and origin-matched request headers.
 *
 * The other side sees each object as an [InvocationHandler] under its own copy of the
 * `org.chromium.support_lib_boundary` interfaces, so methods are matched by name and argument
 * count; anything else throws [UnsupportedOperationException].
 */
object WebViewSupportLibrary {
    private const val USER_AGENT_METADATA = "USER_AGENT_METADATA"
    private const val WEB_MESSAGE_LISTENER = "WEB_MESSAGE_LISTENER"
    private const val WEB_MESSAGE_ARRAY_BUFFER = "WEB_MESSAGE_ARRAY_BUFFER"

    /** Features by Chromium's names; the unsupported backend has none of the provider's. */
    @JvmStatic
    fun supportedFeatures(): Array<String> =
        if (WebViewBackends.name != "app") {
            arrayOf(USER_AGENT_METADATA)
        } else {
            arrayOf(
                USER_AGENT_METADATA,
                "DOCUMENT_START_SCRIPT:1",
                WEB_MESSAGE_LISTENER,
                WEB_MESSAGE_ARRAY_BUFFER,
                "JS_INJECTION_IN_FRAME_AND_WORLD",
                "MULTI_PROFILE",
                "CUSTOM_REQUEST_HEADERS",
            )
        }

    /** WebViewProviderBoundaryInterface of [view]. */
    @JvmStatic
    fun provider(view: WebView): InvocationHandler {
        val target = AppWebViews.of(view) ?: throw UnsupportedOperationException("The WebView was destroyed or has no app behind it")
        return boundary("WebViewProvider") { method, args ->
            when (method) {
                "addDocumentStartJavaScript" -> script(target, args[0] as String, args.rules(1), atDocumentEnd = false, world = "")
                "addJavaScriptOnEvent" -> {
                    val event = args[2] as Int
                    require(event == DOCUMENT_START || event == DOCUMENT_END) { "Unknown event: $event" }
                    script(target, args[0] as String, args.rules(1), event == DOCUMENT_END, args[3] as String)
                }
                "getJavaScriptWorld" -> target.registerWorld(args[0] as String)
                "addWebMessageListener" ->
                    target.addMessageListener(
                        MessageListenerSpec(args[0] as String, args.rules(1), args.getOrNull(3) as String? ?: ""),
                        listener(view, target, args[2] as InvocationHandler),
                    )
                "removeWebMessageListener" -> target.removeMessageListener(args[0] as String, args.getOrNull(1) as String? ?: "")
                "getWebViewClient" -> target.getWebViewClient()
                "getWebChromeClient" -> target.getWebChromeClient()
                "getProfile" -> profile
                else -> unsupported(method)
            }
        }
    }

    private const val DOCUMENT_START = 0
    private const val DOCUMENT_END = 1

    /** Adds a script; the returned ScriptHandlerBoundaryInterface removes it. */
    private fun script(
        target: AppWebView,
        source: String,
        rules: List<String>,
        atDocumentEnd: Boolean,
        world: String,
    ): InvocationHandler {
        val remove = target.addUserScript(UserScriptSpec(source, rules, atDocumentEnd, world))
        return boundary("ScriptHandler") { method, _ -> if (method == "remove") remove() else unsupported(method) }
    }

    // ---- Messages ----------------------------------------------------------------------------

    private fun listener(
        view: WebView,
        target: AppWebView,
        handler: InvocationHandler,
    ): (WebViewEvent.Message) -> Unit {
        val listener = BoundaryInterfaceReflectionUtil.castToSuppLibClass(WebMessageListenerBoundaryInterface::class.java, handler)!!
        val features = listener.supportedFeatures.orEmpty()
        return { message ->
            if (message.text != null || WEB_MESSAGE_ARRAY_BUFFER in features) {
                listener.onPostMessage(view, webMessage(message), Uri.parse(message.sourceOrigin), message.isMainFrame, replyProxy(target, message.frame))
            }
        }
    }

    /** WebMessageBoundaryInterface with its WebMessagePayloadBoundaryInterface. */
    private fun webMessage(message: WebViewEvent.Message): InvocationHandler {
        val payload =
            boundary("WebMessagePayload") { method, _ ->
                when (method) {
                    "getType" -> if (message.text != null) 0 else 1
                    "getAsString" -> checkNotNull(message.text) { "The message is not a string" }
                    "getAsArrayBuffer" -> checkNotNull(message.data) { "The message is not an ArrayBuffer" }
                    "getSupportedFeatures" -> supportedFeatures()
                    else -> unsupported(method)
                }
            }
        return boundary("WebMessage") { method, _ ->
            when (method) {
                "getData" -> message.text
                "getMessagePayload" -> payload
                // Pages cannot send ports to a listener here.
                "getPorts" -> emptyArray<InvocationHandler>()
                "getSupportedFeatures" -> supportedFeatures()
                else -> unsupported(method)
            }
        }
    }

    /** JsReplyProxyBoundaryInterface: the document that sent a message. */
    private fun replyProxy(
        target: AppWebView,
        frame: String,
    ): InvocationHandler {
        var peer: Any? = null
        return boundary("JsReplyProxy") { method, args ->
            when (method) {
                "postMessage" -> target.postMessage(frame, args[0] as String)
                "executeJavaScript" -> {
                    val callback =
                        BoundaryInterfaceReflectionUtil.castToSuppLibClass(
                            ExecuteJavaScriptCallbackBoundaryInterface::class.java,
                            args[1] as InvocationHandler?,
                        )
                    target.evaluateInFrame(frame, args[0] as String) { result ->
                        if (result != null) callback?.onSuccess(result) else callback?.onFailure(0, "The script failed or its page is gone")
                    }
                }
                "getOrCreatePeer" -> peer ?: (args[0] as Callable<*>).call().also { peer = it }
                else -> unsupported(method)
            }
        }
    }

    // ---- Profile -----------------------------------------------------------------------------

    private data class Header(
        val name: String,
        val value: String,
        val originRules: Set<String>,
    )

    // One profile for every WebView, as on Android by default: its headers stay until the process ends.
    private val headers = CopyOnWriteArrayList<Header>()

    internal val requestHeaders: List<RequestHeaderSpec>
        // An empty value blanks a header Android's WebView adds itself (X-Requested-With); WebKit adds none.
        get() = headers.filter { it.value.isNotEmpty() }.map { RequestHeaderSpec(it.name, it.value, it.originRules.toList()) }

    private val profile =
        boundary("Profile") { method, args ->
            when (method) {
                "getName" -> "Default"
                "getCookieManager" -> android.webkit.CookieManager.getInstance()
                "addOriginMatchedHeader", "setOriginMatchedHeader" -> {
                    val name = args[0] as String
                    val value = args[1] as String
                    require(HEADER_NAME.matches(name)) { "Invalid header name: $name" }
                    require(value.none { it == '\r' || it == '\n' || it == '\u0000' }) { "Invalid value for header $name" }
                    val rules = (args[2] as Collection<*>).map { OriginRules.normalize(it as String?) }.toSet()
                    synchronized(headers) {
                        if (method == "setOriginMatchedHeader") clearHeaders(name, null)
                        val index = headers.indexOfFirst { it.name.equals(name, ignoreCase = true) && it.value == value }
                        if (index < 0) headers += Header(name, value, rules) else headers[index] = headers[index].let { it.copy(originRules = it.originRules + rules) }
                    }
                }
                "hasOriginMatchedHeader" -> headers.any { it.name.equals(args[0] as String, ignoreCase = true) }
                "clearOriginMatchedHeader" -> clearHeaders(args[0] as String, args.getOrNull(1) as String?)
                "clearAllOriginMatchedHeaders" -> headers.clear()
                else -> unsupported(method)
            }
        }

    /** Removes [name] with [value], or with any value when null. */
    private fun clearHeaders(
        name: String,
        value: String?,
    ) {
        headers.removeIf { it.name.equals(name, ignoreCase = true) && (value == null || it.value == value) }
    }

    private val HEADER_NAME = Regex("[!#$%&'*+.^_`|~0-9A-Za-z-]+")

    // ---- Helpers -----------------------------------------------------------------------------

    private fun Array<out Any?>.rules(index: Int): List<String> = (this[index] as Array<*>).map { OriginRules.normalize(it as String?) }

    private fun unsupported(method: String): Nothing = throw UnsupportedOperationException("$method is not supported by this WebView")

    private fun boundary(
        name: String,
        call: (method: String, args: Array<out Any?>) -> Any?,
    ): InvocationHandler {
        val identity = Any()
        return InvocationHandler { self, method, args ->
            when {
                method.name == "equals" && method.parameterCount == 1 -> self === args?.get(0)
                method.name == "hashCode" && method.parameterCount == 0 -> identity.hashCode()
                method.name == "toString" && method.parameterCount == 0 -> name
                else -> call(method.name, args ?: emptyArray()).takeUnless { method.returnType == Void.TYPE }
            }
        }
    }
}

/**
 * Chromium's allowed origin rules: `*`, or `scheme://host[:port]` where the host may start with `*.`
 * (subdomains only). Schemes other than http and https have no host.
 */
internal object OriginRules {
    private val RULE = Regex("([a-z][a-z0-9+.-]*)://(?:(\\[[0-9a-f:.]+]|(?:\\*\\.)?[^/:?#@*\\[\\]\\s]+)(?::([0-9]{1,5}))?)?", RegexOption.IGNORE_CASE)

    /** [rule] as the app compares it: lower case, an ASCII host, no default port. */
    fun normalize(rule: String?): String {
        if (rule == "*") return "*"
        fun invalid(): Nothing = throw IllegalArgumentException("allowedOriginRules $rule is invalid")
        val match = RULE.matchEntire(rule ?: "") ?: invalid()
        val scheme = match.groupValues[1].lowercase()
        val host = match.groupValues[2].lowercase()
        val port = match.groupValues[3]
        val default =
            when (scheme) {
                "http" -> 80
                "https" -> 443
                else -> return if (host.isEmpty()) "$scheme://" else invalid()
            }
        if (host.isEmpty()) invalid()
        val wildcard = if (host.startsWith("*.")) "*." else ""
        val ascii =
            try {
                if (host.startsWith("[")) host else IDN.toASCII(host.removePrefix("*."))
            } catch (_: IllegalArgumentException) {
                invalid()
            }
        val number = port.takeIf { it.isNotEmpty() }?.let { it.toInt().takeIf { value -> value in 1..65535 } ?: invalid() }
        return "$scheme://$wildcard$ascii" + if (number == null || number == default) "" else ":$number"
    }
}
