package com.powerfast.downloads.storage

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FileSizeLimitTest {
    @Test fun usesTheChosenVolumeAndItsReportedFilesystem() {
        val mounts = listOf("/dev/1 /mnt/media_rw/ABCD-0123 vfat rw 0 0", "/dev/2 /storage/ABCD-0124 exfat rw 0 0", "/dev/fuse /storage/ABCD-0125 fuse rw 0 0")
        assertTrue(FileSizeLimit.knownFatVolume(mounts.asSequence(), "abcd-0123"))
        for (id in listOf("ABCD-0124", "ABCD-0125", "ABCD", "primary", "../")) {
            assertFalse(FileSizeLimit.knownFatVolume(mounts.asSequence(), id))
        }
    }
}
