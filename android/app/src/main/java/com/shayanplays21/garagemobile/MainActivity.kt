package com.shayanplays21.garagemobile

import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket

class MainActivity : Activity() {
    private lateinit var content: LinearLayout
    private lateinit var networkValue: TextView
    private lateinit var addressValue: TextView
    private lateinit var portValue: TextView
    private lateinit var noteValue: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
        refreshDiagnostics()
    }

    private fun render() {
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(36), dp(24), dp(32))
            setBackgroundColor(0xFF10111A.toInt())
        }
        scroll.addView(content)
        setContentView(scroll)
        text("GARAGE MOBILE", 13, 0xFFB6A6FF.toInt(), true)
        text("PS5 Save Editor", 30, 0xFFFFFFFF.toInt(), true).setPadding(0, dp(8), 0, dp(8))
        text("Android port • Early development", 14, 0xFF9DA0B3.toInt())
        section("Connection diagnostics")
        networkValue = value("Network: checking…")
        addressValue = value("Phone address: checking…")
        portValue = value("Transfer ports: checking…")
        section("What this build does")
        noteValue = value("This early diagnostics build does not yet receive, decrypt, edit, or send PS5 saves.")
        val button = TextView(this).apply {
            text = "RECHECK CONNECTION"
            textSize = 14f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(16), dp(16), dp(16))
            setBackgroundColor(0xFF6250C8.toInt())
            setOnClickListener { refreshDiagnostics() }
        }
        content.addView(button, params(top = 22))
        text("Keep the PS5 and phone on the same Wi-Fi network. Guest Wi-Fi and client isolation can block device-to-device traffic.", 13, 0xFF9DA0B3.toInt())
    }

    private fun refreshDiagnostics() {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val active = cm.activeNetwork
        val caps = active?.let { cm.getNetworkCapabilities(it) }
        val wifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        networkValue.text = if (wifi) "Network: connected to Wi-Fi" else "Network: not on Wi-Fi"
        val addresses = localIpv4()
        addressValue.text = if (addresses.isEmpty()) "Phone address: unavailable" else "Phone address: " + addresses.joinToString()
        val p1004 = canBind(1004)
        val p1005 = canBind(1005)
        portValue.text = "Local port availability: 1004 " + status(p1004) + " • 1005 " + status(p1005)
        noteValue.text = "Port checks only confirm Android can bind these ports now. They do not start the PS5 transfer service or prove a console can connect."
    }

    private fun localIpv4(): List<String> {
        val result = mutableListOf<String>()
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val iface = interfaces.nextElement()
                if (!iface.isUp || iface.isLoopback) continue
                val addresses = iface.inetAddresses
                while (addresses.hasMoreElements()) {
                    val address = addresses.nextElement()
                    if (address is Inet4Address && !address.isLoopbackAddress && !address.isLinkLocalAddress) {
                        result.add(address.hostAddress ?: continue)
                    }
                }
            }
        } catch (_: Exception) { }
        return result.distinct()
    }

    private fun canBind(port: Int): Boolean = try {
        ServerSocket().use { socket ->
            socket.reuseAddress = false
            socket.bind(java.net.InetSocketAddress("0.0.0.0", port), 1)
        }
        true
    } catch (_: Exception) { false }

    private fun status(ok: Boolean) = if (ok) "available" else "in use/blocked"

    private fun section(label: String) {
        val view = text(label, 17, 0xFFFFFFFF.toInt(), true)
        view.setPadding(0, dp(28), 0, dp(10))
    }

    private fun value(label: String): TextView =
        text(label, 14, 0xFFE0E1EA.toInt()).apply {
            setPadding(dp(14), dp(15), dp(14), dp(15))
            setBackgroundColor(0xFF1B1D2A.toInt())
            content.addView(this, params(bottom = 8))
        }

    private fun text(label: String, size: Int, color: Int, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = label
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            content.addView(this, params(bottom = 2))
        }

    private fun params(top: Int = 0, bottom: Int = 0) =
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(top)
            bottomMargin = dp(bottom)
        }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
