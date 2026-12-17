package ir.milad.dlinkmifi.network

import io.ktor.client.HttpClient

expect fun createModemHttpClient(): HttpClient
