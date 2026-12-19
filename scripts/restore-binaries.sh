#!/bin/sh
# Restore binary files stored as base64 text (snapshot push is text-only)
# and uapi symlinks. Run from repo root in CI after checkout.
set -e
find . -name '*.b64' -type f | while read -r f; do
  out="${f%.b64}"
  mkdir -p "$(dirname "$out")"
  base64 -d "$f" > "$out"
  case "$f" in
    ./manager/app/src/main/res/*|manager/app/src/main/res/*) rm -f "$f" ;;
  esac
done
chmod +x userspace/ksud/bin/*/* manager/gradlew kernel/*.sh scripts/*.sh scripts/*.py kernel/.vscode/*.py 2>/dev/null || true
ln -sfn ../../uapi kernel/include/uapi
ln -sfn ../../../../../uapi manager/app/src/main/cpp/uapi
echo "binaries restored"
