package com.kirin.mt.core.youtube.pipe

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject

/**
 * P11-382: PipePipe `YoutubePageAttestationBootstrap.kt` 原版移植。
 * 解析 YouTube 首页 HTML 里的 `ytcfg.set(...)` 与 `window.ytAtN({...})`（BotGuard 初始挑战）。
 */
internal enum class YoutubePoTokenBinding {
  CONTENT,
  SESSION,
  NONE,
}

internal data class YoutubePageAttestationBootstrap(
  val visitorData: String,
  val dataSyncId: String?,
  val clientName: String,
  val clientVersion: String,
  val binding: YoutubePoTokenBinding,
  val eventId: String,
  val challenge: SabrAttChallengeData,
  val userSessionId: String?,
)

internal data class SabrAttChallengeData(
  val program: String,
  val globalName: String,
  val interpreterJavascript: String?,
  val interpreterUrl: String?,
)

private val pipeJson = Json {
  isLenient = true
  ignoreUnknownKeys = true
}

private fun JsonObject.str(name: String): String? =
  (this[name] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotEmpty() }

private fun JsonObject.obj(name: String): JsonObject? = this[name] as? JsonObject

internal fun parseYoutubePageAttestationBootstrap(pageHtml: String): YoutubePageAttestationBootstrap {
  val challengeCall = extractObjectCallArguments(pageHtml, INITIAL_ATTESTATION_CALLEE)
    .asSequence()
    .mapNotNull { call -> parseInitialAttestationChallenge(call.argument)?.let { call to it } }
    .firstOrNull()
    ?: throw PipeSabrException("YouTube home has no initial attestation challenge")
  val configCalls = extractObjectCallArguments(pageHtml, YTCFG_CALLEE)
    .filter { it.start < challengeCall.first.start }
    .mapNotNull { call ->
      val parsed = runCatching { pipeJson.parseToJsonElement(call.argument).jsonObject }.getOrNull()
      if (parsed == null) null else call to parsed
    }
  val configs = configCalls.map { it.second }
  val clientConfig = configs.lastOrNull { it["INNERTUBE_CONTEXT"] is JsonObject }
    ?: throw PipeSabrException("YouTube home has no client context")
  val eventId = configs.asSequence().mapNotNull { it.str("EVENT_ID") }.lastOrNull()
    ?: throw PipeSabrException("YouTube home has no EVENT_ID")
  val visitorData = (clientConfig.str("EOM_VISITOR_DATA") ?: clientConfig.str("VISITOR_DATA"))
    ?.replace("%3D", "=", ignoreCase = true)
    ?: throw PipeSabrException("YouTube home has no anonymous visitor data")
  val dataSyncId = configs.asSequence().mapNotNull { it.str("DATASYNC_ID") }.lastOrNull()
  val client = clientConfig.obj("INNERTUBE_CONTEXT")?.obj("client")
    ?: throw PipeSabrException("YouTube home has no Innertube client context")
  val clientName = client.str("clientName")
    ?: throw PipeSabrException("YouTube home has no client name")
  if (clientName != "WEB") {
    throw PipeSabrException("Unsupported YouTube home client: $clientName")
  }
  val clientVersion = client.str("clientVersion")
    ?: throw PipeSabrException("YouTube home has no client version")
  val watchConfig = clientConfig.obj("WEB_PLAYER_CONTEXT_CONFIGS")
    ?.obj("WEB_PLAYER_CONTEXT_CONFIG_ID_KEVLAR_WATCH")
  val experimentFlags = watchConfig?.str("serializedExperimentFlags")
    ?.let(::parseExperimentFlags)
    .orEmpty()
  val binding = when {
    experimentFlags["html5_generate_content_po_token"] == "true" -> YoutubePoTokenBinding.CONTENT
    experimentFlags["html5_generate_session_po_token"] == "true" -> YoutubePoTokenBinding.SESSION
    watchConfig == null -> YoutubePoTokenBinding.CONTENT
    else -> YoutubePoTokenBinding.NONE
  }
  return YoutubePageAttestationBootstrap(
    visitorData = visitorData,
    dataSyncId = dataSyncId,
    clientName = clientName,
    clientVersion = clientVersion,
    binding = binding,
    eventId = eventId,
    challenge = challengeCall.second,
    userSessionId = configs.asSequence().mapNotNull { it.str("USER_SESSION_ID") }.lastOrNull()
      ?: extractUserSessionId(dataSyncId),
  )
}

internal fun hasYoutubeInitialAttestationChallenge(pageHtml: String): Boolean =
  extractObjectCallArguments(pageHtml, INITIAL_ATTESTATION_CALLEE)
    .any { parseInitialAttestationChallenge(it.argument) != null }

private fun parseInitialAttestationChallenge(argument: String): SabrAttChallengeData? {
  val responseProperty = INITIAL_ATTESTATION_RESPONSE.find(argument) ?: return null
  val quote = responseProperty.groupValues[1].single()
  val rawChallenge = try {
    decodeJavascriptString(argument, responseProperty.range.last + 1, quote)
  } catch (_: IllegalArgumentException) {
    return null
  }
  return try {
    parseSabrAttChallengeData(rawChallenge)
  } catch (_: Exception) {
    null
  }
}

internal fun parseSabrAttChallengeData(rawAttestationData: String): SabrAttChallengeData {
  val root = pipeJson.parseToJsonElement(rawAttestationData).jsonObject
  val challenge = root.obj("bgChallenge")
    ?: throw PipeSabrException("Attestation response has no BotGuard challenge")
  val interpreterJavascript = challenge.obj("interpreterJavascript")
    ?.str("privateDoNotAccessOrElseSafeScriptWrappedValue")
  val rawInterpreterUrl = challenge.obj("interpreterUrl")
    ?.str("privateDoNotAccessOrElseTrustedResourceUrlWrappedValue")
  val interpreterUrl = rawInterpreterUrl?.let { if (it.startsWith("//")) "https:$it" else it }
  if (interpreterJavascript == null && interpreterUrl == null) {
    throw PipeSabrException("Attestation challenge has no interpreter script or URL")
  }
  val program = challenge.str("program")
    ?: throw PipeSabrException("Attestation challenge has no program")
  val globalName = challenge.str("globalName")
    ?: throw PipeSabrException("Attestation challenge has no globalName")
  return SabrAttChallengeData(program, globalName, interpreterJavascript, interpreterUrl)
}

private data class JavascriptObjectCall(val start: Int, val argument: String)

private fun extractObjectCallArguments(source: String, callee: String): List<JavascriptObjectCall> {
  val arguments = ArrayList<JavascriptObjectCall>()
  var searchFrom = 0
  while (true) {
    val callStart = source.indexOf(callee, searchFrom)
    if (callStart < 0) return arguments
    var openingParenthesis = callStart + callee.length
    while (openingParenthesis < source.length && source[openingParenthesis].isWhitespace()) {
      openingParenthesis++
    }
    if (openingParenthesis >= source.length || source[openingParenthesis] != '(') {
      searchFrom = callStart + callee.length
      continue
    }
    var objectStart = openingParenthesis + 1
    while (objectStart < source.length && source[objectStart].isWhitespace()) objectStart++
    if (objectStart >= source.length || source[objectStart] != '{') {
      searchFrom = openingParenthesis + 1
      continue
    }
    val objectEnd = findJavascriptObjectEnd(source, objectStart)
    if (objectEnd < 0) {
      searchFrom = objectStart + 1
      continue
    }
    arguments.add(JavascriptObjectCall(callStart, source.substring(objectStart, objectEnd + 1)))
    searchFrom = objectEnd + 1
  }
}

private fun findJavascriptObjectEnd(source: String, start: Int): Int {
  var depth = 0
  var quote = '\u0000'
  var escaped = false
  for (index in start until source.length) {
    val character = source[index]
    if (quote != '\u0000') {
      if (escaped) {
        escaped = false
      } else if (character == '\\') {
        escaped = true
      } else if (character == quote) {
        quote = '\u0000'
      }
      continue
    }
    when (character) {
      '\'', '"' -> quote = character
      '{' -> depth++
      '}' -> {
        depth--
        if (depth == 0) return index
      }
    }
  }
  return -1
}

private fun parseExperimentFlags(serializedFlags: String): Map<String, String> =
  serializedFlags.split("&").associate { part ->
    val separator = part.indexOf('=')
    if (separator < 0) part to "true"
    else part.substring(0, separator) to part.substring(separator + 1)
  }

private fun decodeJavascriptString(source: String, start: Int, quote: Char): String {
  val result = StringBuilder()
  var index = start
  while (index < source.length) {
    val character = source[index++]
    if (character == quote) return result.toString()
    if (character != '\\') {
      result.append(character)
      continue
    }
    require(index < source.length) { "Incomplete JavaScript string escape" }
    when (val escaped = source[index++]) {
      'b' -> result.append('\b')
      'f' -> result.append('\u000C')
      'n' -> result.append('\n')
      'r' -> result.append('\r')
      't' -> result.append('\t')
      'v' -> result.append('\u000B')
      'x' -> {
        result.append(readJavascriptHex(source, index, 2).toChar())
        index += 2
      }
      'u' -> {
        result.append(readJavascriptHex(source, index, 4).toChar())
        index += 4
      }
      '\n' -> Unit
      '\r' -> if (index < source.length && source[index] == '\n') index++
      else -> result.append(escaped)
    }
  }
  throw IllegalArgumentException("Unterminated JavaScript string")
}

private fun readJavascriptHex(source: String, start: Int, length: Int): Int {
  require(start + length <= source.length) { "Incomplete hexadecimal escape" }
  var value = 0
  repeat(length) { offset ->
    val digit = source[start + offset].digitToIntOrNull(16)
      ?: throw IllegalArgumentException("Invalid hexadecimal escape")
    value = value * 16 + digit
  }
  return value
}

private fun extractUserSessionId(dataSyncId: String?): String? {
  if (dataSyncId.isNullOrBlank()) return null
  val sep = dataSyncId.indexOf("||")
  if (sep < 0) return dataSyncId
  val second = dataSyncId.substring(sep + 2)
  return if (second.isEmpty()) dataSyncId.substring(0, sep) else second
}

private const val YTCFG_CALLEE = "ytcfg.set"
private const val INITIAL_ATTESTATION_CALLEE = "window.ytAtN"
private val INITIAL_ATTESTATION_RESPONSE = Regex("['\"]R['\"]\\s*:\\s*(['\"])")
