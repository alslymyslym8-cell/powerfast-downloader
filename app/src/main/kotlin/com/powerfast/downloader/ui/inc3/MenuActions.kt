package com.powerfast.downloader.ui.inc3

import android.content.Context
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.common.Platform
import com.powerfast.downloader.ui.list.DownloadsViewModel
import com.powerfast.model.DownloadItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Runs one row-menu action; the list and the details screen share it. */
fun performMenuAction(
    action: MenuAction,
    item: DownloadItem,
    vm: DownloadsViewModel,
    context: Context,
    scope: CoroutineScope,
    onOpenWith: (DownloadItem) -> Unit,
    onDialog: (ListDialog) -> Unit,
    onProperties: (Long) -> Unit,
    onDelete: (Long) -> Unit,
) {
    val id = item.id
    when (action) {
        MenuAction.OPEN -> scope.launch { ListPlatform.openDirect(context, runCatching { vm.targetForUser(id, context) }.getOrNull(), item.mimeType) }
        MenuAction.OPEN_WITH -> onOpenWith(item)
        MenuAction.OPEN_FOLDER -> ListPlatform.openFolder(context, item.destinationLabel)
        MenuAction.SHARE_FILE -> scope.launch { ListPlatform.shareFile(context, runCatching { vm.targetForUser(id, context) }.getOrNull(), item.mimeType) }
        MenuAction.MOVE_PRIVATE -> com.powerfast.downloader.vault.PrivateActions.moveIn(context, id)
        MenuAction.PAUSE -> vm.pause(id)
        MenuAction.RESUME -> vm.resume(id)
        MenuAction.RETRY -> vm.retry(id)
        MenuAction.START_NOW -> vm.startNow(id)
        MenuAction.FORCE_START -> vm.forceStart(id)
        MenuAction.REDOWNLOAD -> vm.redownload(id)
        MenuAction.EDIT -> onDialog(ListDialog.Edit(id))
        MenuAction.REFRESH_LINK -> onDialog(ListDialog.RefreshLink(id))
        MenuAction.ADD_MIRROR -> onDialog(ListDialog.AddMirror(id))
        MenuAction.HASH -> onDialog(ListDialog.Hash(id))
        MenuAction.COPY_LINK -> Platform.copyText(context, context.getString(R.string.details_link), item.url)
        MenuAction.SHARE_LINK -> Platform.shareText(context, item.url)
        MenuAction.MOVE_TOP, MenuAction.MOVE_UP, MenuAction.MOVE_DOWN, MenuAction.MOVE_BOTTOM -> {
            val to = RowMenuLogic.moveOf(action)
            if (to != null) vm.move(id, to)
        }
        MenuAction.SELECT -> vm.toggleSelection(id)
        MenuAction.PROPERTIES -> onProperties(id)
        MenuAction.DELETE -> onDelete(id)
    }
}
