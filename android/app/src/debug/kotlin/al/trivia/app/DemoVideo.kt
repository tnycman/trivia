package al.trivia.app

import android.content.Context
import android.net.Uri
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Debug only: the owner's host video, copied from the phone's gallery into app-private storage (never in the APK or the repo). */
internal object DemoVideo {
    private const val NAME = "host.mp4"

    fun file(context: Context) = File(context.filesDir, NAME)

    fun uri(context: Context): String? = file(context).takeIf { it.exists() }?.let { Uri.fromFile(it).toString() }

    /** Copies to a temporary file first, so a failed copy never leaves a half-written video. */
    suspend fun copy(context: Context, source: Uri): Boolean = withContext(Dispatchers.IO) {
        val part = File(context.filesDir, "$NAME.part")
        val copied = runCatching {
            val input = context.contentResolver.openInputStream(source) ?: error("no stream for $source")
            input.use { from -> part.outputStream().use { from.copyTo(it) } }
            check(part.renameTo(file(context)))
        }.isSuccess
        if (!copied) part.delete()
        copied
    }

    fun remove(context: Context) = file(context).delete()
}
