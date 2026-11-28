#!/usr/bin/env bash
# Neon Shield 一键构建脚本（无需 Gradle）
# 需要：JDK 11+、Android SDK（platforms/android-34 + build-tools 34.0.0）
set -e

ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT"

# 定位 Android SDK
SDK="${ANDROID_HOME:-$ANDROID_SDK_ROOT}"
if [ -z "$SDK" ]; then
  for d in /d/AndroidSdk /c/AndroidSdk "$HOME/AppData/Local/Android/Sdk" /opt/android-sdk; do
    [ -d "$d" ] && SDK="$d" && break
  done
fi
if [ -z "$SDK" ] || [ ! -d "$SDK" ]; then
  echo "未找到 Android SDK，请设置 ANDROID_HOME 或 ANDROID_SDK_ROOT"; exit 1
fi

BT="$SDK/build-tools/34.0.0"
AJAR="$SDK/platforms/android-34/android.jar"
if [ ! -d "$BT" ] || [ ! -f "$AJAR" ]; then
  echo "需要 build-tools 34.0.0 与 platforms/android-34，当前 SDK: $SDK"; exit 1
fi

# 构建目录
mkdir -p build/gen build/classes
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
mkdir -p "$TMP/classes" "$TMP/dex"

echo "[1/5] 编译资源..."
"$BT/aapt2.exe" compile --dir src/main/res -o build/compiled.flata
"$BT/aapt2.exe" link -o build/base.apk -I "$AJAR" \
  --manifest src/main/AndroidManifest.xml build/compiled.flata \
  --java build/gen --min-sdk-version 23 --target-sdk-version 34 --auto-add-overlay

echo "[2/5] 编译 Java..."
javac --release 11 -cp "$AJAR" -d "$TMP/classes" \
  build/gen/com/youlong/shield/R.java src/main/java/com/youlong/shield/*.java \
  2>&1 | grep -v '^注:' || true

echo "[3/5] 生成 dex..."
(cd "$TMP" && find classes -name '*.class' > list.txt)
java -cp "$BT/lib/d8.jar" com.android.tools.r8.D8 \
  --lib "$AJAR" --min-api 23 --output "$TMP/dex" @"$TMP/list.txt"

echo "[4/5] 打包..."
python -c "
import zipfile, shutil, sys
shutil.copy('build/base.apk','$TMP/unsigned.apk')
with zipfile.ZipFile('$TMP/unsigned.apk','a',zipfile.ZIP_DEFLATED) as z:
    z.write('$TMP/dex/classes.dex','classes.dex')
d=zipfile.ZipFile('$TMP/unsigned.apk').read('classes.dex')
for s in ['主动防护','病毒特征库','扫描本机应用']:
    if s.encode('utf-8') not in d:
        print('警告：dex 中未找到', s); sys.exit(1)
print('dex OK', len(d))
"

echo "[5/5] 签名..."
if [ ! -f debug.jks ]; then
  keytool -genkeypair -keystore debug.jks -storepass 123456 -keypass 123456 \
    -alias shield -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Neon Shield, OU=Dev, O=Dev, L=CN, ST=CN, C=CN" 2>/dev/null
fi
"$BT/apksigner.bat" sign --ks debug.jks --ks-pass pass:123456 --key-pass pass:123456 \
  --v1-signing-enabled true --v2-signing-enabled true \
  --out "Neon Shield.apk" "$TMP/unsigned.apk"
"$BT/apksigner.bat" verify "Neon Shield.apk"

echo "完成：$(pwd)/Neon Shield.apk"
ls -lh "Neon Shield.apk"
