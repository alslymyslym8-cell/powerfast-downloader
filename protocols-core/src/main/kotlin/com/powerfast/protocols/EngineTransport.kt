package com.powerfast.protocols

import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.transport.TransportRequest
import com.powerfast.core.transport.TransportResponse
import java.io.ByteArrayInputStream
import java.io.Closeable
import java.io.IOException

/**
 * Presents a [TransferEngine] as a `:core` [Transport], so `SegmentedDownloader`, the two-slot CRC
 * journal, the checkpoint trigger, the tail-CRC resume check and the retry rules are reused unchanged
 * for FTP, FTPS, SFTP, SCP and WebDAV.
 *
 * Mapping to what the engine of `:core` expects from HTTP:
 *  - a ranged request on a resumable file answers 206 with `Content-Range`;
 *  - the validator ([RemoteInfo.validator]: size + modification time, or the server's own) is sent as `ETag`;
 *    a request whose `If-Range` no longer matches answers 200, which the downloader treats as "resource changed";
 *  - a file that cannot be read from an offset answers 200 with `Content-Length` (one stream, no resume);
 *  - wrong credentials answer 401, a missing file 404, a refused TLS certificate or SSH host key 495: all are
 *    final, not retried; [lastRefusal] holds the reason.
 *
 * The URL handed to the downloader must be [RemoteTarget.redactedUrl]: credentials travel in [credentials] only.
 */
class EngineTransport(
    private val engine: TransferEngine,
    private val target: RemoteTarget,
    private val credentials: Credentials,
) : Transport {

    /**
     * The reason behind the last final refusal (401, 404 or [CODE_PEER_NOT_TRUSTED]). The downloader only
     * reports the code; the caller reads the exception here to tell the user what happened
     * ([AuthFailedException], [RemoteNotFoundException], [TlsValidationException], [HostKeyRejectedException]).
     */
    @Volatile var lastRefusal: IOException? = null
        private set

    override fun newCall(request: TransportRequest): TransportCall = Call(request)

    private inner class Call(private val request: TransportRequest) : TransportCall {
        private val cancel = CancelSignal()

        override fun execute(): TransportResponse {
            cancel.throwIfCancelled()
            val isProbe = request.segmentIndex == -1 && request.rangeEndInclusive == null && (request.rangeStart ?: 0L) == 0L && request.ifRange == null
            try {
                if (isProbe) return probeResponse(engine.probe(target, credentials, cancel))
                val start = request.rangeStart
                if (start == null) {
                    val read = engine.open(target, credentials, 0, null, cancel)
                    return response(200, read.info, read, mapOf("Content-Length" to read.info.size.toString()))
                }
                // One connection per request: the engine reads size and time on the connection it then transfers on.
                val read = engine.open(target, credentials, start, request.rangeEndInclusive?.let { it - start + 1 }, cancel)
                val info = read.info
                val refuse = when {
                    info.isDirectory -> 404
                    !info.resumable || info.size < 0 -> 200
                    request.ifRange != null && request.ifRange != info.validator -> 200 // the remote file changed
                    start >= info.size -> 416
                    else -> 0
                }
                if (refuse != 0) {
                    read.close()
                    return empty(refuse, info)
                }
                val endInclusive = minOf(request.rangeEndInclusive ?: (info.size - 1), info.size - 1)
                return response(206, info, read, mapOf("Content-Range" to "bytes $start-$endInclusive/${info.size}"))
            } catch (e: RangeNotSupportedException) {
                return empty(200, null)
            } catch (e: AuthFailedException) {
                return refused(401, e)
            } catch (e: RemoteNotFoundException) {
                return refused(404, e)
            } catch (e: TlsValidationException) {
                return refused(CODE_PEER_NOT_TRUSTED, e)
            } catch (e: HostKeyRejectedException) {
                return refused(CODE_PEER_NOT_TRUSTED, e)
            }
        }

        private fun probeResponse(info: RemoteInfo): TransportResponse {
            if (info.isDirectory) return empty(404, info)
            return if (info.resumable && info.size > 0) {
                empty(206, info, mapOf("Content-Range" to "bytes 0-${info.size - 1}/${info.size}"))
            } else {
                empty(200, info, if (info.size >= 0) mapOf("Content-Length" to info.size.toString()) else emptyMap())
            }
        }

        private fun headers(info: RemoteInfo?, extra: Map<String, String>): Map<String, List<String>> {
            val h = LinkedHashMap<String, List<String>>()
            info?.validator?.let { h["ETag"] = listOf(it) }
            info?.contentType?.let { h["Content-Type"] = listOf(it) }
            extra.forEach { (k, v) -> h[k] = listOf(v) }
            return h
        }

        private fun refused(code: Int, e: IOException): TransportResponse {
            lastRefusal = e
            return empty(code, null)
        }

        private fun empty(code: Int, info: RemoteInfo?, extra: Map<String, String> = emptyMap()) =
            TransportResponse(code, target.scheme, headers(info, extra), ByteArrayInputStream(ByteArray(0)), Closeable { }, target.redactedUrl)

        private fun response(code: Int, info: RemoteInfo, read: RangedRead, extra: Map<String, String>) =
            TransportResponse(code, target.scheme, headers(info, extra), read.stream, Closeable { read.close() }, target.redactedUrl)

        override fun cancel() = cancel.cancel()
    }

    companion object {
        /**
         * Answer code for "the server's TLS certificate or SSH host key was not accepted". It is outside the
         * codes `:core` retries, so the task stops at once instead of knocking on an untrusted server again.
         */
        const val CODE_PEER_NOT_TRUSTED = 495
    }
}
