package com.example.myapplication

import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.View
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import coil3.ImageLoader
import com.arkivanov.decompose.defaultComponentContext
import com.example.myapplication.presentation.root.RootComponent
import com.example.myapplication.ui.RootContent
import com.example.myapplication.ui.list.AnimeCardPreview
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.jsoup.Jsoup
import org.koin.android.ext.android.get
import org.koin.core.parameter.parametersOf

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val rootContext = defaultComponentContext()
        val rootComponent = get<RootComponent> { parametersOf(rootContext) }

        setContent {
            RootContent(component = rootComponent)
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )

    doCall()
}

fun doCall() {
    CoroutineScope(Dispatchers.Main).launch {
        val url = withContext(Dispatchers.IO) {
            getKodikStreamUrl(//"https://kodikplayer.com/seria/1485035/f1a769cfe9e9486f5c6e0c3d581c2d78/720p")
                "//kodikplayer.com/season/107303/ceb8cab90ced6ceed4a6d1c27498c1fc/720p?translations=false&only_episode=true&only_season=true&episode=1"
            )
        }
        Log.d("LINK", url ?: "EMPTY")
    }
}

fun getKodikStreamUrl(urlFromApi: String): String? {
    val KODIK_TOKEN = "72d1f9000d122ea8eff8b55891b09bac"
    // 1. Приводим ссылку к правильному виду
    val targetUrl = if (urlFromApi.startsWith("//")) "https:$urlFromApi" else urlFromApi

    val client = OkHttpClient.Builder().build()

    // Обязательные заголовки, чтобы Kodik не сбросил соединение
    val headers = mapOf(
        "User-Agent" to "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
        "Referer" to "https://yummyanime.tv",
        "Origin" to "https://kodikplayer.com"
    )

    try {
        // Шаг 1: Загружаем HTML-страницу плеера
        /*val request = Request.Builder()
            .url(targetUrl)
            .apply { headers.forEach { (k, v) -> addHeader(k, v) } }
            .build()*/

        val urlBuilder = "https://kodik-api.com/search".toHttpUrlOrNull()?.newBuilder()?.apply {
            addQueryParameter("token", KODIK_TOKEN)
            addQueryParameter("id", "107303")
            addQueryParameter("hash", "ceb8cab90ced6ceed4a6d1c27498c1fc")
            addQueryParameter("with_links", "true") // Обязательный флаг для выгрузки потоков
        }

        val url = urlBuilder?.build()

        // 3. Собираем сам HTTP GET запрос
        val request = Request.Builder()
            .url(url!!)
            .build()
        val response = client.newCall(request).execute()
        val html = response.body?.string() ?: return null

        // Шаг 2: Извлекаем параметры для POST запроса через Jsoup/Regex
            val doc = Jsoup.parse(html)

        // Скрипты Kodik часто хранят параметры в объекте конфигурации на странице
        // Ищем строку вида: urlParams = '{...}' или аналогичные переменные
        val scriptText = doc.select("script").html()

        // Регулярные выражения для поиска необходимых параметров в JS-коде страницы
        val type =
            findParam(scriptText, "videoInfo\\.type|type\\s*:\\s*['\"]([^'\"]+)['\"]") ?: "video"
        val id = findParam(scriptText, "videoInfo\\.id|id\\s*:\\s*['\"]([^'\"]+)['\"]") ?: ""
        val hash = findParam(scriptText, "videoInfo\\.hash|hash\\s*:\\s*['\"]([^'\"]+)['\"]") ?: ""

        if (id.isEmpty() || hash.isEmpty()) return null

        // Шаг 3: Отправляем POST запрос к API Kodik за ссылками (/gcom или /get-link)
        // В зависимости от текущей версии Kodik эндпоинт может называться /gcom
        val formBody = FormBody.Builder()
            .add("id", id)
            .add("hash", hash)
            .add("type", type)
            .add("bad_user", "false")
            .build()

        val postRequest = Request.Builder()
            .url("https://kodikplayer.com")
            .post(formBody)
            .apply { headers.forEach { (k, v) -> addHeader(k, v) } }
            .build()

        val postResponse = client.newCall(postRequest).execute()
        val jsonResponse = postResponse.body?.string() ?: return null

        // Шаг 4: Разбираем JSON и дешифруем ссылку
        val jsonObject = JSONObject(jsonResponse)
        val links = jsonObject.optJSONObject("links") ?: return null

        // Берем максимальное доступное качество (например, "720")
        val qualityKey =
            links.keys().asSequence().firstOrNull { it.contains("1080") }
                ?: links.keys().asSequence().firstOrNull { it.contains("720") }
                ?: links.keys().next()
        val encryptedData = links.getJSONArray(qualityKey).getJSONObject(0).getString("src")

        // Шаг 5: Дешифровка строки (Kodik использует Base64 со сдвигом символов)
        return decodeKodikUrl(encryptedData)

    } catch (e: Exception) {
        e.printStackTrace()
    }
    return null
}

// Помощник для поиска параметров регулярным выражением
private fun findParam(text: String, patternStr: String): String? {
    val pattern = java.util.regex.Pattern.compile(patternStr)
    val matcher = pattern.matcher(text)
    return if (matcher.find()) matcher.group(1) else null
}

// Универсальный алгоритм расшифровки ссылок Kodik (Base64 + XOR/Сдвиг)
private fun decodeKodikUrl(encrypted: String): String {
    // Современный Kodik часто использует инверсию строк или замену таблиц.
    // Простейший вариант — очистка от спецсимволов и стандартный Base64 декод:
    val cleaned = encrypted.replace(Regex("[_\\-]"), "")
    val decodedBytes = Base64.decode(cleaned, Base64.DEFAULT)
    var result = String(decodedBytes, Charsets.UTF_8)

    if (!result.startsWith("http")) {
        // Если ссылка не начинается с http, значит применен шифр Цезаря / ZOR.
        // Код дешифратора адаптируется под изменения скрипта player.js от Kodik
        result = decodeCaesar(result)
    }
    return result
}

private fun decodeCaesar(text: String): String {
    // Встроенный в плеер Kodik алгоритм смены символов (примерный рабочий паттерн)
    return text.map { char ->
        if (char.isLetter()) {
            val base = if (char.isUpperCase()) 'A' else 'a'
            ((char - base - 13 + 26) % 26 + base.code).toChar()
        } else char
    }.joinToString("")
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MyApplicationTheme {
        Greeting("Android")
    }
}

@Composable
fun M(modifier: Modifier = Modifier) {
    AndroidView(
        factory = { context ->


            WebView(context).apply {
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    databaseEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                    mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    userAgentString =
                        "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
                }


                val cookieManager = CookieManager.getInstance()
                cookieManager.setAcceptCookie(true)
                cookieManager.setAcceptThirdPartyCookies(this, true)

                addJavascriptInterface(KodikBridge { streamUrl ->
                    val i = streamUrl
                    /*   activity?.runOnUiThread {
                           // Ссылка поймана! Передаем в ExoPlayer
                           startExoPlayer(streamUrl)

                           // Уничтожаем WebView
                           webView.stopLoading()
                           webView.destroy()
                       }*/
                }, "AndroidBridge")

                webViewClient = object : WebViewClient() {
                    /*  override fun shouldInterceptRequest(
                          view: WebView?,
                          request: WebResourceRequest?
                      ): WebResourceResponse? {
                          val url = request?.url?.toString() ?: ""

                          // Перехватываем только основной поток манифеста HLS
                          if (url.contains(".m3u8") || url.contains(".mp4") || url.contains(".mpd") || url.contains(
                                  "video"
                              )
                          ) {
                              val u = url
                              /* activity?.runOnUiThread {
                                   // 1. Ссылка найдена! Передаем её в ExoPlayer
                                   startExoPlayer(url)

                                   // 2. Уничтожаем WebView, чтобы он не тратил память и трафик
                                   webView.stopLoading()
                                   webView.destroy()
                               }*/
                          }
                          return super.shouldInterceptRequest(view, request)
                      }*/

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)

                        // Автокликер: запускаем видео программно через 1.5 секунды после загрузки страницы.
                        // Kodik генерирует кликабельный overlay-элемент, по которому нужно попасть.
                        val clickScript = """
              setTimeout(function() {
                  var playButton = document.querySelector('.play_btn') || document.querySelector('.play') || document.body;
                  if (playButton) { playButton.click(); }
              }, 1500);
          """.trimIndent()

                        // view?.evaluateJavascript(clickScript, null)
                    }
                }
                val extraHeaders = HashMap<String, String>()
                extraHeaders["Referer"] = "https://yummyanime.tv" // Или "https://yani.tv"
                extraHeaders["Origin"] = "https://yummyanime.tv"

                setLayerType(View.LAYER_TYPE_SOFTWARE, null)

                loadUrl(
                    "https://kodikplayer.com/season/107303/ceb8cab90ced6ceed4a6d1c27498c1fc/720p?translations=false&only_episode=true&only_season=true&episode=1",
                    extraHeaders
                )
            }
        },
        modifier = modifier
    )
}

class KodikBridge(private val onUrlFound: (String) -> Unit) {
    @JavascriptInterface
    fun onStreamFound(url: String) {
        Log.d("KodikIntercept", "Ссылка успешно перехвачена через JS: $url")
        onUrlFound(url)
    }
}