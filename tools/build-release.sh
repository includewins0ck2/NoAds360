#!/usr/bin/env bash
# ============================================================
# 一键出发布包：设置合规包名 → 清理构建 → 签名 → 校验 → 输出到 dist/
#
# 用法:
#   bash tools/build-release.sh <github用户名> [versionCode] [versionName]
# 示例:
#   bash tools/build-release.sh zhangsan 1 1.0
#   → 产出 dist/io.github.zhangsan.noads360-1.0.apk
#   → Release 的 tag 应为 1-1.0
#
# 说明:
#   * 包名规则来自 LSPosed 仓库要求：无自有域名时必须用 io.github.<用户名> 前缀
#   * 签名使用 keystore/noads360-release.jks（首次出包前请备份该文件与密钥口令）
#   * 每次发新版本都要把 versionCode 加 1，tag 用 <versionCode>-<versionName>
# ============================================================
set -euo pipefail

USER_ARG="${1:-}"
VC="${2:-1}"
VN="${3:-1.0}"

if [ -z "$USER_ARG" ]; then
    echo "用法: bash tools/build-release.sh <github用户名> [versionCode] [versionName]"
    echo "示例: bash tools/build-release.sh zhangsan 1 1.0"
    exit 1
fi

APPID="io.github.${USER_ARG}.noads360"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

export JAVA_HOME="${JAVA_HOME:-/c/AndroidDev/jdk/jdk-17}"
export ANDROID_HOME="${ANDROID_HOME:-/c/AndroidDev/sdk}"
export ANDROID_SDK_ROOT="$ANDROID_HOME"

if [ ! -f keystore.properties ]; then
    echo "缺少 keystore.properties，无法签名。请先按 publish/README.md 第 2 步准备密钥。"
    exit 1
fi

echo "==> 包名: $APPID"
echo "==> 版本: $VN (versionCode $VC)"
echo "==> 开始构建 release ..."

./gradlew clean assembleRelease --no-daemon \
    -PmoduleAppId="$APPID" \
    -PmoduleVersionCode="$VC" \
    -PmoduleVersionName="$VN" 2>&1 | grep -E "BUILD|error|FAILURE" || true

APK_SRC="$(ls -t app/build/outputs/apk/release/*.apk 2>/dev/null | head -1)"
if [ -z "$APK_SRC" ]; then
    echo "构建失败：未找到 release APK"
    exit 1
fi

mkdir -p dist
OUT="dist/${APPID}-${VN}.apk"
cp "$APK_SRC" "$OUT"

echo
echo "==> 产物: $OUT"
ls -lh "$OUT"

echo
echo "==> 签名信息"
APKSIGNER="$ANDROID_HOME/build-tools/36.0.0/apksigner.bat"
if [ -f "$APKSIGNER" ]; then
    "$APKSIGNER" verify --print-certs "$OUT" 2>&1 | head -6 || echo "（apksigner 校验失败，请手动检查）"
else
    echo "未找到 apksigner，跳过校验"
fi

echo
echo "==> SHA-256"
sha256sum "$OUT" || certutil -hashfile "$OUT" SHA256 2>/dev/null || true

echo
echo "==> 提交用信息"
echo "    Release tag   : ${VC}-${VN}"
echo "    Release title : ${VN}"
echo "    APK 附件      : $(basename "$OUT")"
