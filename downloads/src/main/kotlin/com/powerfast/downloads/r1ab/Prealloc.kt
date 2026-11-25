package com.powerfast.downloads.r1ab

import android.os.ParcelFileDescriptor
import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
import java.io.File

/** A-0085: reserves the whole file with posix_fallocate, so "disk full" cannot appear in the middle of a download. */
internal object Prealloc {
    enum class Result { RESERVED, NO_SPACE, UNSUPPORTED }

    fun reserve(file: File, size: Long): Result = try {
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_WRITE or ParcelFileDescriptor.MODE_CREATE).use { pfd ->
            Os.posix_fallocate(pfd.fileDescriptor, 0, size)
        }
        Result.RESERVED
    } catch (e: ErrnoException) {
        if (e.errno == OsConstants.ENOSPC) Result.NO_SPACE else Result.UNSUPPORTED
    } catch (e: Exception) {
        Result.UNSUPPORTED
    }
}
