package com.powerfast.downloads.storage

/** FAT has a 32-bit unsigned file size. FUSE and unknown providers do not establish a format. */
internal object FileSizeLimit {
    const val FAT_MAX_BYTES = 0xffff_ffffL

    fun knownFatVolume(mounts: Sequence<String>, volume: String): Boolean {
        if (!volume.matches(Regex("[A-Za-z0-9_-]+"))) return false
        return mounts.any { line ->
            val fields = line.split(' ', limit = 4)
            fields.size >= 3 && fields[2] in setOf("vfat", "msdos", "fat") &&
                (fields[1].equals("/mnt/media_rw/$volume", ignoreCase = true) ||
                    fields[1].equals("/storage/$volume", ignoreCase = true))
        }
    }
}
