package io.github.jqssun.airplay.discovery

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import android.util.Log

class NsdServiceManager(
    private val ctx: Context,
    private val onStatus: (Status) -> Unit = {}
) {

    enum class State { IDLE, REGISTERING, ADVERTISING, ERROR }

    data class Status(
        val state: State,
        val advertisedName: String? = null,
        val detail: String? = null
    )

    private val nsdManager = ctx.getSystemService(Context.NSD_SERVICE) as NsdManager
    private var multicastLock: WifiManager.MulticastLock? = null
    private var raopRegistration: NsdManager.RegistrationListener? = null
    private var airplayRegistration: NsdManager.RegistrationListener? = null
    private var phoneRegistration: NsdManager.RegistrationListener? = null
    private val registrationQueue = ArrayDeque<() -> Unit>()
    private var registrationInFlight = false
    private var requireRaop = false
    private var requireAirplay = false
    private var raopReady = false
    private var airplayReady = false
    private var actualAirplayName: String? = null

    fun configureAirPlayServices(requireRaop: Boolean, requireAirplay: Boolean) {
        this.requireRaop = requireRaop
        this.requireAirplay = requireAirplay
        raopReady = !requireRaop
        airplayReady = !requireAirplay
        actualAirplayName = null
        onStatus(Status(State.REGISTERING, detail = "Publishing receiver on the local network"))
    }

    fun acquireMulticastLock() {
        val wifi = ctx.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        multicastLock = wifi.createMulticastLock("airplay_mdns").apply {
            setReferenceCounted(false)
            acquire()
        }
    }

    fun registerRaop(serviceName: String, port: Int, txtRecords: Map<String, String>) {
        val info = NsdServiceInfo().apply {
            this.serviceName = serviceName
            serviceType = "_raop._tcp"
            this.port = port
            txtRecords.forEach { (k, v) -> setAttribute(k, v) }
        }

        val listener = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(info: NsdServiceInfo) {
                Log.i(TAG, "RAOP registered: ${info.serviceName}")
                raopReady = true
                registrationFinished()
            }
            override fun onRegistrationFailed(info: NsdServiceInfo, code: Int) {
                Log.e(TAG, "RAOP registration failed: $code")
                registrationFailed("AirPlay audio discovery failed ($code)")
            }
            override fun onServiceUnregistered(info: NsdServiceInfo) {
                Log.i(TAG, "RAOP unregistered")
            }
            override fun onUnregistrationFailed(info: NsdServiceInfo, code: Int) {
                Log.e(TAG, "RAOP unregister failed: $code")
            }
        }
        raopRegistration = listener
        enqueueRegistration { nsdManager.registerService(info, NsdManager.PROTOCOL_DNS_SD, listener) }
    }

    fun registerAirplay(serviceName: String, port: Int, txtRecords: Map<String, String>) {
        val info = NsdServiceInfo().apply {
            this.serviceName = serviceName
            serviceType = "_airplay._tcp"
            this.port = port
            txtRecords.forEach { (k, v) -> setAttribute(k, v) }
        }

        val listener = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(info: NsdServiceInfo) {
                Log.i(TAG, "AirPlay registered: ${info.serviceName}")
                airplayReady = true
                actualAirplayName = info.serviceName
                registrationFinished()
            }
            override fun onRegistrationFailed(info: NsdServiceInfo, code: Int) {
                Log.e(TAG, "AirPlay registration failed: $code")
                registrationFailed("Screen Mirroring discovery failed ($code)")
            }
            override fun onServiceUnregistered(info: NsdServiceInfo) {
                Log.i(TAG, "AirPlay unregistered")
            }
            override fun onUnregistrationFailed(info: NsdServiceInfo, code: Int) {
                Log.e(TAG, "AirPlay unregister failed: $code")
            }
        }
        airplayRegistration = listener
        enqueueRegistration { nsdManager.registerService(info, NsdManager.PROTOCOL_DNS_SD, listener) }
    }

    fun registerPhoneMirror(serviceName: String, port: Int) {
        val info = NsdServiceInfo().apply {
            this.serviceName = serviceName
            serviceType = "_firemirror._tcp"
            this.port = port
            setAttribute("version", "1")
        }
        val listener = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(info: NsdServiceInfo) {
                Log.i(TAG, "Phone receiver registered: ${info.serviceName}")
                registrationFinished()
            }
            override fun onRegistrationFailed(info: NsdServiceInfo, code: Int) {
                Log.e(TAG, "Phone receiver registration failed: $code")
                registrationFailed("Android phone discovery failed ($code)", airPlayStillAvailable = true)
            }
            override fun onServiceUnregistered(info: NsdServiceInfo) {
                Log.i(TAG, "Phone receiver unregistered")
            }
            override fun onUnregistrationFailed(info: NsdServiceInfo, code: Int) {
                Log.e(TAG, "Phone receiver unregister failed: $code")
            }
        }
        phoneRegistration = listener
        enqueueRegistration { nsdManager.registerService(info, NsdManager.PROTOCOL_DNS_SD, listener) }
    }

    private fun enqueueRegistration(block: () -> Unit) {
        registrationQueue.addLast(block)
        startNextRegistration()
    }

    private fun startNextRegistration() {
        if (registrationInFlight || registrationQueue.isEmpty()) return
        registrationInFlight = true
        try {
            registrationQueue.removeFirst().invoke()
        } catch (e: Exception) {
            Log.e(TAG, "Service registration could not start", e)
            registrationFailed("Network discovery could not start")
        }
    }

    private fun registrationFinished() {
        registrationInFlight = false
        publishReadyStatusIfComplete()
        startNextRegistration()
    }

    private fun registrationFailed(detail: String, airPlayStillAvailable: Boolean = false) {
        registrationInFlight = false
        if (!airPlayStillAvailable || !(raopReady && airplayReady)) {
            onStatus(Status(State.ERROR, actualAirplayName, detail))
        } else {
            publishReadyStatusIfComplete()
        }
        startNextRegistration()
    }

    private fun publishReadyStatusIfComplete() {
        if (raopReady && airplayReady && (requireRaop || requireAirplay)) {
            onStatus(Status(State.ADVERTISING, actualAirplayName))
        }
    }

    fun unregisterAll() {
        registrationQueue.clear()
        registrationInFlight = false
        raopRegistration?.let {
            try { nsdManager.unregisterService(it) } catch (_: Exception) {}
            raopRegistration = null
        }
        airplayRegistration?.let {
            try { nsdManager.unregisterService(it) } catch (_: Exception) {}
            airplayRegistration = null
        }
        phoneRegistration?.let {
            try { nsdManager.unregisterService(it) } catch (_: Exception) {}
            phoneRegistration = null
        }
        raopReady = false
        airplayReady = false
        actualAirplayName = null
        onStatus(Status(State.IDLE))
    }

    fun release() {
        unregisterAll()
        multicastLock?.release()
        multicastLock = null
    }

    companion object {
        private const val TAG = "NsdServiceManager"
    }
}
