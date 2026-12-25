#!/usr/bin/env bash
set -euo pipefail

cd -- "$(dirname -- "${BASH_SOURCE[0]}")/../.."
root=$PWD
export LC_ALL=C

fork_version="2.4.21-0.2.0-01"
compiler_sha256="42147dbf4e31187b8d42223021de8a77835ec333d00740bc7a8db28c02645141"
release_version="${RELEASE_VERSION:-0.0.0}"
staging_dir="${OHOS_STAGING_DIR:-$root/ohos/build/staging-ohos}"

scratch=$(mktemp -d /tmp/star-ui-ohos.XXXXXXXX)
trap 'rm -rf -- "${scratch:?}"' EXIT

export KONAN_DATA_DIR="${KONAN_DATA_DIR:-${GRADLE_USER_HOME:-$HOME/.gradle}/caches/star-ui/konan-ohos}"
cache_dir="${GRADLE_USER_HOME:-$HOME/.gradle}/caches/star-ui/ohos"
mkdir -p "$KONAN_DATA_DIR/dependencies/cache" "$cache_dir"

fetch_checked() {
    local url=$1 checksum=$2 archive=$3
    printf 'Downloading %s\n' "$url"
    curl --fail --show-error --progress-bar --retry 3 --retry-delay 2 \
        --connect-timeout 30 --max-time 1800 --proto '=https' --output "$archive" "$url"
    printf '%s  %s\n' "$checksum" "$archive" | sha256sum --check --strict
    gzip -t "$archive"
}

cpf="https://maven.eazytec-cloud.com/nexus/repository"
compiler_name="kotlin-native-prebuilt-linux-x86_64-$fork_version"
compiler_home="$KONAN_DATA_DIR/$compiler_name"

if [[ ! -x "$compiler_home/bin/cinterop" ]]; then
    cached="$cache_dir/$compiler_name-$compiler_sha256.tar.gz"
    if [[ -f "$cached" ]] && printf '%s  %s\n' "$compiler_sha256" "$cached" | sha256sum --check --status; then
        archive="$cached"
    else
        archive="$scratch/$compiler_name.tar.gz"
        fetch_checked "$cpf/maven-public/org/jetbrains/kotlin/kotlin-native-prebuilt/$fork_version/kotlin-native-prebuilt-$fork_version-linux-x86_64.tar.gz" \
            "$compiler_sha256" "$archive"
        cp -- "$archive" "$cached"
    fi
    tar -xzf "$archive" --no-same-owner -C "$KONAN_DATA_DIR"
fi
test -x "$compiler_home/bin/cinterop"

fetch_dependency() {
    local name=$1 relative=$2 checksum=$3
    if [[ -d "$KONAN_DATA_DIR/dependencies/$name" ]] && \
        grep -Fxq "$name" "$KONAN_DATA_DIR/dependencies/.extracted" 2>/dev/null; then
        return
    fi
    local archive="$KONAN_DATA_DIR/dependencies/cache/$name.tar.gz"
    if [[ ! -f "$archive" ]]; then
        if [[ -f "$cache_dir/$name.tar.gz" ]] && \
            printf '%s  %s\n' "$checksum" "$cache_dir/$name.tar.gz" | sha256sum --check --status; then
            cp -- "$cache_dir/$name.tar.gz" "$archive"
        else
            fetch_checked "$cpf/file-storage/$relative" "$checksum" "$scratch/$name.tar.gz"
            mv -- "$scratch/$name.tar.gz" "$cache_dir/$name.tar.gz"
            cp -- "$cache_dir/$name.tar.gz" "$archive"
        fi
    else
        printf '%s  %s\n' "$checksum" "$archive" | sha256sum --check --strict
    fi
}

fetch_dependency cpf-llvm-19-x86_64-linux-dev-24 llvm/cpf-llvm-19-x86_64-linux-dev-24.tar.gz \
    a6cde6d9807ff25173e388d70889e33b488c09d9fad6eee22a4bd9e5b897c84b
fetch_dependency sysroot-ohos-26.0.0.38-01 sysroot-ohos-26.0.0.38-01.tar.gz \
    8f37196b1c1aaadc5684a49e2776db6320747403902d980c8c678a8156a3a619
fetch_dependency sysroot-hms-26.0.0.38-01 sysroot-hms-26.0.0.38-01.tar.gz \
    172f1561bc0ee078877e5887666d88cd6389447e54a784f5cf2e31f31db95473

rm -rf "$staging_dir"
"$root/gradlew" --no-daemon --console=plain --max-workers="${GRADLE_MAX_WORKERS:-4}" \
    -p ohos \
    "-Pkotlin.native.home=$compiler_home" \
    "-Pkotlin.user.home=$root/ohos/build/kotlin-tooling" \
    "-PreleaseVersion=$release_version" \
    "-PstagingRepository=$staging_dir" \
    stageOhos

for artifact in star-ui-tokens-ohos star-ui-tokens-ohos-arm64 star-ui-compose-ohos star-ui-compose-ohos-arm64; do
    if ! compgen -G "$staging_dir/com/zxhhyj/$artifact/$release_version/$artifact-"*.pom >/dev/null; then
        printf 'Missing OHOS artifact POM in %s/com/zxhhyj/%s/%s\n' "$staging_dir" "$artifact" "$release_version" >&2
        exit 1
    fi
done
printf 'OHOS artifacts staged for %s\n' "$release_version"
