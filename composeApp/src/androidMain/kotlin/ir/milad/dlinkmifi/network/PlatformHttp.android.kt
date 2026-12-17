package ir.milad.dlinkmifi.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import java.net.InetAddress
import java.net.Proxy
import java.net.Socket
import java.util.concurrent.TimeUnit
import javax.net.SocketFactory

object AndroidContextHolder {
    @Volatile
    var appContext: Context? = null
}

private class WifiBoundSocketFactory(
    private val context: Context?
) : SocketFactory() {

    private fun activeDelegate(): SocketFactory {
        val ctx = context ?: return getDefault()
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return getDefault()
        val wifiNetwork = cm.allNetworks.firstOrNull { network ->
            val caps = cm.getNetworkCapabilities(network)
            caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
        }
        return wifiNetwork?.socketFactory ?: getDefault()
    }

    override fun createSocket(): Socket = activeDelegate().createSocket()

    override fun createSocket(host: String, port: Int): Socket =
        activeDelegate().createSocket(host, port)

    override fun createSocket(host: String, port: Int, localHost: InetAddress, localPort: Int): Socket =
        activeDelegate().createSocket(host, port, localHost, localPort)

    override fun createSocket(host: InetAddress, port: Int): Socket =
        activeDelegate().createSocket(host, port)

    override fun createSocket(address: InetAddress, port: Int, localAddress: InetAddress, localPort: Int): Socket =
        activeDelegate().createSocket(address, port, localAddress, localPort)
}

actual fun createModemHttpClient(): HttpClient = HttpClient(OkHttp) {
    engine {
        config {
            proxy(Proxy.NO_PROXY)
            socketFactory(WifiBoundSocketFactory(AndroidContextHolder.appContext))
            connectTimeout(5, TimeUnit.SECONDS)
            readTimeout(8, TimeUnit.SECONDS)
            writeTimeout(8, TimeUnit.SECONDS)
        }
    }
}
