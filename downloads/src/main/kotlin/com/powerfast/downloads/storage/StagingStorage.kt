package com.powerfast.downloads.storage

import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
import com.powerfast.core.storage.FileChannelStorage
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile

/** Reserves real blocks for the active payload where the Android filesystem supports it. */
internal class StagingStorage private constructor(
    private val handle: RandomAccessFile,
    private val reservation: (Boolean) -> Unit,
) : FileChannelStorage(handle.channel, onClose = { handle.close() }) {
    constructor(file: File, reservation: (Boolean) -> Unit) : this(RandomAccessFile(file, "rw"), reservation)

    override fun presize(size: Long) {
        if (size <= 0) return
        try {
            Os.posix_fallocate(handle.fd, 0L, size)
            reservation(true)
        } catch (e: ErrnoException) {
            when (e.errno) {
                OsConstants.EOPNOTSUPP, OsConstants.ENOSYS, OsConstants.EINVAL -> {
                    super.presize(size)
                    reservation(false)
                }
                else -> throw IOException("reserve staging file: ${e.message}", e)
            }
        }
    }

    companion object {
        /** Sparse logical length includes holes. Only allocated sectors reduce the outstanding requirement. */
        fun remaining(file: File, total: Long?, committed: Long): Long? {
            if (total == null) return null
            val allocated = try {
                Os.stat(file.path).st_blocks * 512L
            } catch (e: ErrnoException) {
                if (e.errno == OsConstants.ENOENT) 0L else committed
            }
            return total - allocated.coerceIn(0L, total)
        }
    }
}
