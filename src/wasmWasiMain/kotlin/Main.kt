import kotlin.wasm.unsafe.UnsafeWasmMemoryApi
import kotlin.wasm.unsafe.withScopedMemoryAllocator

@OptIn(ExperimentalWasmInterop::class)
@WasmImport("wasi_snapshot_preview1", "fd_read")
external fun wasiFdRead(fd: Int, iovs: Int, iovsLen: Int, nread: Int): Int

@OptIn(UnsafeWasmMemoryApi::class)
fun wasiReadln(): String? {
    var result: String? = null

    withScopedMemoryAllocator { allocator ->
        // Declare buffer size and allocate memory for it
        val bufferSize = 1024
        val buffer = allocator.allocate(bufferSize)

        // Allocate memory for iovs and for nread
        val iovs = allocator.allocate(8)
        val nread = allocator.allocate(4)

        // iovs:
        //  first 4 bytes: pointer to the buffer where we will store the stdin data
        //  second 4 bytes: size of the buffer
        iovs.storeInt(buffer.address.toInt())
        (iovs + 4).storeInt(bufferSize)

        // Call to the WASI function fd_read with the parameters that we prepared earlier
        val errCode = wasiFdRead(0, iovs.address.toInt(), 1, nread.address.toInt())
        if (errCode == 0) {
            val readBytes = nread.loadInt()
            if (readBytes > 0) {
                // Convert the bytes that we read from the stdin to a ByteArray and convert it to a String
                val bytes = ByteArray(readBytes) { i -> (buffer + i).loadByte() }
                result = bytes.decodeToString().trimEnd('\r', '\n')
            }
        }
    }

    return if (result.isNullOrEmpty()) null else result
}

fun main() {
    println("WASM WASI binary executed. Write something and use (Ctrl + C)/(Ctrl + D)/(Intro with no content) to end the program")

    while (true) {
        // If nothing was read, end the loop
        val input = wasiReadln() ?: break
        println("[WASM RECEIVED]: $input")
    }
}