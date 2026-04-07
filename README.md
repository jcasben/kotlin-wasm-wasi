# Kotlin WASM targeting WASI Environment

This project is a Kotlin Multiplatform implementation that compiles to a WebAssembly binary, specifically targeting the **WASI (WebAssembly System Interface)** environment for non-browser execution.

## Program Logic

Upon execution, the program enters a continuous loop that:
1. Listens for text input from `stdin`.
2. Echoes the input back to `stdout` with a specific prefix: `[WASM RECEIVED]: <input>`.

## Development Process & Technical Challenges

This project follows an iterative process to handle the current limitations of the Kotlin/Wasm toolchain:

1.  **Multiplatform Configuration**: Configured `build.gradle.kts` using the `kotlin("multiplatform")` plugin with a `wasmWasi` target and `binaries.executable()`.
2.  **Standard I/O Attempt**: Initial implementation used `readlnOrNull()`.
3.  **The WASI Sandbox Constraint**: Discovered that the current Kotlin `stdlib` implementation for WASI throws an `UnsupportedOperationException` (or a generic Wasm exception) when calling `readln()`, as the high-level API for synchronous terminal input is not yet fully bridged.
4.  **Low-Level Interop**: Resolved the issue by implementing a custom `wasiReadln()` function. This uses Kotlin's `@WasmImport` to communicate directly with the WASI host via the `fd_read` function from the `wasi_snapshot_preview1` module.
5.  **Manual Memory Management**: Implemented manual buffer allocation using `withScopedMemoryAllocator` to manage the linear memory exchange (pointers) between the Wasm module and the host environment.

## Requirements

- **JDK 21+**
- **Wasmtime CLI**: Required to run the binary (must support WasmGC and Exceptions).

## How to Run

To compile and execute the project automatically using the custom Gradle task:

```bash
./gradlew runWasm -q --console=plain