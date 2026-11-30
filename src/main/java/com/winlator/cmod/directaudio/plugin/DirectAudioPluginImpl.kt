package com.winlator.cmod.directaudio.plugin

import android.content.Context
import android.util.Log
import com.winlator.cmod.directaudio.api.DirectAudioContract
import com.winlator.cmod.directaudio.api.DirectAudioLaunch
import com.winlator.cmod.directaudio.api.DirectAudioPlugin
import java.io.File

/** Installs the glibc Wine driver path and the relay binary. The shell execs the relay. */
class DirectAudioPluginImpl : DirectAudioPlugin {
    override fun attach(context: Context) {}

    override fun noteUnloaded() {}

    override fun supports(wineVersion: String?): Boolean = DirectAudioContract.supportsWine(wineVersion)

    override fun prepare(context: Context): DirectAudioLaunch? {
        val root = File(context.filesDir, "tuning-modules/${DirectAudioContract.MODULE_ID}")
        val wine = File(root, "wine")
        val unix = File(wine, "aarch64-unix/winedirectaudio.so")
        val pe64 = File(wine, "aarch64-windows/winedirectaudio.drv")
        val pe32 = File(wine, "i386-windows/winedirectaudio.drv")
        if (!unix.isFile || !pe64.isFile || !pe32.isFile) {
            Log.w(TAG, "Wine driver files missing under ${wine.path}")
            return null
        }
        val relaySrc = File(root, "lib/arm64-v8a/${DirectAudioContract.RELAY_LIB}")
        if (!relaySrc.isFile) {
            Log.w(TAG, "Relay binary missing at ${relaySrc.path}")
            return null
        }
        val runDir = File(context.filesDir, "directaudio")
        if (!runDir.isDirectory && !runDir.mkdirs()) return null
        val relay = File(runDir, DirectAudioContract.RELAY_LIB)
        if (!copyExecutable(relaySrc, relay)) return null
        val socket = File(runDir, "relay.sock")
        // A leftover name is not a listener. Unlink so the new helper can bind it.
        socket.delete()
        val home = context.filesDir.absolutePath
        return DirectAudioLaunch(
            wineDllPath = wine.absolutePath,
            relaySocket = socket.absolutePath,
            relayCommand = "${relay.absolutePath} --socket ${socket.absolutePath}",
            relayEnv = listOf("HOME=$home", "TMPDIR=$home"),
        )
    }

    private fun copyExecutable(src: File, dst: File): Boolean {
        val tmp = File(dst.parentFile, dst.name + ".new")
        return try {
            src.inputStream().use { input -> tmp.outputStream().use { input.copyTo(it) } }
            tmp.setReadable(true, false)
            tmp.setExecutable(true, false)
            if (!tmp.renameTo(dst)) {
                tmp.copyTo(dst, overwrite = true)
                tmp.delete()
            }
            dst.setReadable(true, false)
            dst.setExecutable(true, false)
            dst.isFile
        } catch (t: Throwable) {
            tmp.delete()
            Log.w(TAG, "Could not install relay binary", t)
            false
        }
    }

    private companion object {
        const val TAG = "DirectAudio"
    }
}
