package com.powerfast.downloads.unique

import android.app.Service
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Binder
import android.os.IBinder
import android.os.Parcel
import android.os.RemoteException
import com.powerfast.core.unique.RangeReader
import com.powerfast.core.unique.Unpacker
import java.io.IOException
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.TimeUnit

/**
 * R27: reads archives in a process without files, network or permissions (isolatedProcess). A harmful archive that
 * takes over this process reaches nothing. Plain binder calls: the app runs it, and it asks the app for every piece.
 */
class UnpackService : Service() {
    override fun onBind(intent: Intent?): IBinder = object : Binder() {
        override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
            if (code != RUN) return super.onTransact(code, data, reply, flags)
            val host = data.readStrongBinder()
            val kind = Unpacker.Kind.entries[data.readInt()]
            val size = data.readLong()
            val error = try {
                Unpacker.run(kind, Unpacker.Asked(size) { at, n -> call(host, READ, { it.writeLong(at); it.writeInt(n) }) { it.createByteArray() ?: ByteArray(0) } }, object : Unpacker.Sink {
                    override fun begin(name: String, size: Long) = call(host, BEGIN, { it.writeString(name.take(4096)); it.writeLong(size) }) { }
                    override fun data(b: ByteArray, off: Int, len: Int) {
                        var p = off
                        while (p < off + len) { val n = minOf(Unpacker.PIECE, off + len - p); call(host, DATA, { it.writeByteArray(b, p, n) }) { }; p += n }
                    }
                    override fun end() = call(host, END, {}) { }
                })
                null
            } catch (e: Exception) {
                e.message ?: e.javaClass.simpleName
            } catch (e: OutOfMemoryError) {
                "the archive needs too much memory"
            }
            reply!!.writeString(error?.take(300))
            return true
        }
    }

    internal companion object {
        const val RUN = IBinder.FIRST_CALL_TRANSACTION
        const val READ = RUN + 1
        const val BEGIN = RUN + 2
        const val DATA = RUN + 3
        const val END = RUN + 4

        /** The answer starts with an error text or null. */
        fun <T> call(b: IBinder, code: Int, write: (Parcel) -> Unit, read: (Parcel) -> T): T {
            val d = Parcel.obtain(); val r = Parcel.obtain()
            try {
                write(d)
                if (!b.transact(code, d, r, 0)) throw IOException("the unpacker does not answer")
                r.readString()?.let { throw IOException(it) }
                return read(r)
            } catch (e: RemoteException) {
                throw IOException("the unpacker stopped; the archive may be harmful", e)
            } finally {
                d.recycle(); r.recycle()
            }
        }

        /** Runs [reader] through the isolated process; [sink] gets and checks what comes out. Not for the main thread. */
        fun unpack(context: Context, kind: Unpacker.Kind, reader: RangeReader, sink: Unpacker.Checked, onRead: (Long) -> Unit) {
            val ready = ArrayBlockingQueue<IBinder>(1)
            val c = object : ServiceConnection {
                override fun onServiceConnected(n: ComponentName, b: IBinder) { ready.offer(b) }
                override fun onServiceDisconnected(n: ComponentName) = Unit
            }
            if (!context.bindService(Intent(context, UnpackService::class.java), c, Context.BIND_AUTO_CREATE)) { context.unbindService(c); throw IOException("the unpacker did not start") }
            try {
                val b = ready.poll(20, TimeUnit.SECONDS) ?: throw IOException("the unpacker did not start")
                // The reason of a failure on this side is kept here, so that the other process cannot replace it.
                var own: Exception? = null
                val host = object : Binder() {
                    override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
                        if (code !in READ..END) return super.onTransact(code, data, reply, flags)
                        try {
                            own?.let { throw it }
                            var out: ByteArray? = null
                            when (code) {
                                READ -> {
                                    val from = data.readLong(); val n = data.readInt()
                                    if (n !in 1..Unpacker.PIECE || from < 0 || from + n > reader.size) throw IOException("outside the file")
                                    out = reader.read(from, n); onRead(from + n)
                                }
                                BEGIN -> sink.begin(data.readString() ?: throw IOException("no name"), data.readLong())
                                DATA -> (data.createByteArray() ?: throw IOException("no data")).let { sink.data(it, 0, it.size) }
                                END -> sink.end()
                            }
                            reply!!.writeString(null)
                            out?.let { reply.writeByteArray(it) }
                        } catch (e: Exception) {
                            own = own ?: e
                            reply!!.setDataPosition(0); reply.writeString("stopped")
                        }
                        return true
                    }
                }
                try {
                    call(b, RUN, { it.writeStrongBinder(host); it.writeInt(kind.ordinal); it.writeLong(reader.size) }) { }
                } catch (e: IOException) {
                    throw own ?: e
                }
                own?.let { throw it }
            } finally {
                context.unbindService(c)
            }
        }
    }
}
