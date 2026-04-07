fun main() {
    println("WASM WASI binary executed. Write something or use Ctrl + C to end the program")

    while (true) {
        val input = readlnOrNull() ?: break
        println("Wasm received: $input")
    }
}