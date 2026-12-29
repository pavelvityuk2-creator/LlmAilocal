from pathlib import Path
import re
import sys

root = Path(sys.argv[1]).resolve()
cpp = root / "examples/llama.android/lib/src/main/cpp/ai_chat.cpp"
cmake = root / "examples/llama.android/lib/src/main/cpp/CMakeLists.txt"
gradle = root / "examples/llama.android/lib/build.gradle.kts"
for path in (cpp, cmake, gradle):
    if not path.is_file():
        raise SystemExit(f"Missing upstream Android source: {path}")

source = cpp.read_text()
for key, old, new in (
    ("N_THREADS_MAX", "4", "6"),
    ("DEFAULT_CONTEXT_SIZE", "8192", "4096"),
    ("BATCH_SIZE", "512", "256"),
):
    pattern = r"(constexpr\s+int\s+" + key + r"\s*=\s*)(" + old + "|" + new + r")(\s*;)"
    source, count = re.subn(pattern, lambda m: m.group(1) + new + m.group(3), source)
    if count != 1:
        raise SystemExit(f"Expected one {key} setting, found {count}")
cpp.write_text(source)

cmake_text = cmake.read_text()
for flag in ("GGML_CPU_KLEIDIAI ON", "GGML_OPENMP ON"):
    if flag not in cmake_text:
        raise SystemExit(f"Upstream build missing {flag}")

g = gradle.read_text()
old_abis = 'abiFilters += listOf("arm64-v8a", "x86_64")'
new_abis = 'abiFilters += listOf("arm64-v8a")'
if old_abis in g:
    g = g.replace(old_abis, new_abis)
elif new_abis not in g:
    raise SystemExit("Could not locate upstream ABI filter")
gradle.write_text(g)
print("ARM64 mobile profile patched")
