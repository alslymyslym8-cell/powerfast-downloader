package com.powerfast.downloads.storage

import androidx.core.content.FileProvider

/** Own subclass so the app may declare its own FileProvider without a manifest-merge clash. */
class PfFileProvider : FileProvider()
