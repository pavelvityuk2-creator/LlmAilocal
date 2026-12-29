#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
DEST="$ROOT/third_party/llama.cpp"
PIN="7bbd213072979b31829186d401fdfd8bd917e655"
mkdir -p "$ROOT/third_party"
if [[ ! -d "$DEST/.git" ]]; then
  git clone --filter=blob:none https://github.com/ggml-org/llama.cpp.git "$DEST"
fi
git -C "$DEST" fetch --depth 1 origin "$PIN"
git -C "$DEST" checkout --detach "$PIN"
python3 "$ROOT/scripts/patch_llama.py" "$DEST"
