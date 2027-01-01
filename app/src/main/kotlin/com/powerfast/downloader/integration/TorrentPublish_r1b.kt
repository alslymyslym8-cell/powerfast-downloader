package com.powerfast.downloader.integration

import android.content.Context
import com.powerfast.downloads.storage.TreePublish
import com.powerfast.torrent.TorrentFilePublisher

/**
 * Finished torrent files go to Download/PowerFast through the downloads module (r1b): the same folder, name
 * rules, MediaStore / FileProvider handling as HTTP downloads. The file is copied (libtorrent keeps seeding from
 * its own copy) and the folder tree of the torrent is kept.
 */
class SharedTorrentPublisher(context: Context) : TorrentFilePublisher {
    private val app = context.applicationContext

    override fun publish(items: List<TorrentFilePublisher.Item>): List<String> =
        items.map { item -> TreePublish.publishCopy(app, item.source, item.relativePath, null).uri }

    override fun unpublish(uris: List<String>) {
        for (u in uris) TreePublish.deletePublished(app, u)
    }
}
