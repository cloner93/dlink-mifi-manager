package ir.milad.dlinkmifi.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import java.net.Proxy
import java.util.concurrent.TimeUnit

actual fun createModemHttpClient(): HttpClient = HttpClient(OkHttp) {
    engine {
        config {
            proxy(Proxy.NO_PROXY)
            connectTimeout(5, TimeUnit.SECONDS)
            readTimeout(8, TimeUnit.SECONDS)
            writeTimeout(8, TimeUnit.SECONDS)
        }
    }
}
