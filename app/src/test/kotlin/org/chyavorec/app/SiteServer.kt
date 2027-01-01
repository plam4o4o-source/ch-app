package org.chyavorec.app

import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockWebServer
import okhttp3.tls.HandshakeCertificates
import okhttp3.tls.HeldCertificate
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.Socket
import java.net.SocketAddress
import java.net.UnknownHostException
import javax.net.SocketFactory

/**
 * https://chyavorec.org на локалния [server]: адресът в заявката остава истинският — личните заявки стигат само до него
 * (NetworkModule.onlyTo) и се вижда на снимките, — а връзката отива към сървъра на теста, както при подменен DNS.
 * Друг адрес не се намира, т.е. тестът не излиза в мрежата.
 */
class SiteServer(private val server: MockWebServer) {
    private val cert = HeldCertificate.Builder().addSubjectAlternativeName(HOST).build()
    private val clientTls = HandshakeCertificates.Builder().addTrustedCertificate(cert.certificate).build()

    val client: OkHttpClient = OkHttpClient.Builder()
        .sslSocketFactory(clientTls.sslSocketFactory(), clientTls.trustManager)
        .proxy(Proxy.NO_PROXY)
        .dns(
            object : Dns {
                override fun lookup(hostname: String): List<InetAddress> =
                    if (hostname == HOST) listOf(InetAddress.getLoopbackAddress()) else throw UnknownHostException(hostname)
            },
        )
        .socketFactory(ToServer())
        .build()

    fun start() {
        server.useHttps(HandshakeCertificates.Builder().heldCertificate(cert).build().sslSocketFactory(), false)
        server.start()
    }

    /** Вместо порт 443 — портът на сървъра. OkHttp ползва само [createSocket] без адрес. */
    private inner class ToServer : SocketFactory() {
        override fun createSocket(): Socket = object : Socket() {
            override fun connect(endpoint: SocketAddress, timeout: Int) =
                super.connect(InetSocketAddress(InetAddress.getLoopbackAddress(), server.port), timeout)
        }

        override fun createSocket(host: String, port: Int): Socket = throw UnsupportedOperationException()
        override fun createSocket(host: String, port: Int, localHost: InetAddress, localPort: Int): Socket = throw UnsupportedOperationException()
        override fun createSocket(host: InetAddress, port: Int): Socket = throw UnsupportedOperationException()
        override fun createSocket(address: InetAddress, port: Int, localAddress: InetAddress, localPort: Int): Socket = throw UnsupportedOperationException()
    }

    companion object {
        const val HOST = "chyavorec.org"
    }
}
