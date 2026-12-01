/*
 * This file is a part of Telegram X
 * Copyright © 2014 (tgx-android@pm.me)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

// File with static configuration, that is meant to be adjusted only once

import tgx.gradle.*
import java.io.File
import java.util.*

object Config {
  const val MIN_SDK_VERSION = 21
  const val MIN_SDK_VERSION_HUAWEI = 17

  // FIXME(ndK): As of 16.08.2025, NDK team didn't release an update for r23's c++_shared.so with 16 KB ELF alignment
  const val SHARED_STL = false
  // Java 27 source/target compatibility (class file major version 71). `JavaVersion.VERSION_27`
  // exists in the Gradle API from Gradle 9.8.0 onwards (verified with javap against
  // gradle-stdlib-java-extensions-9.8.0.jar: the enum runs to VERSION_31 + VERSION_HIGHER),
  // and the toolchain that produces it is `java-toolchain-convention.gradle.kts`.
  // Bumping this alone is not enough: AGP 9.6.0-alpha02 pulls org.ow2.asm 9.9, which stops at
  // V26 = 70, so the ASM 9.10.1 force in buildSrc/build.gradle.kts is what keeps V27 readable.
  val JAVA_VERSION = org.gradle.api.JavaVersion.VERSION_27
  val ANDROIDX_MEDIA_EXTENSIONS = arrayOf(
    "decoder_ffmpeg",
    "decoder_flac",
    "decoder_opus",
    "decoder_vp9"
  )

  val FFMPEG_LIBS = arrayOf(
    "swresample",
    "avformat",
    "swscale",
    "avcodec",
    "avfilter",
    "avutil"
  )
  val SUPPORTED_ABI = arrayOf("armeabi-v7a", "arm64-v8a", "x86_64", "x86")
}

data class PullRequest (
  val id: Long,
  val commitShort: String,
  val commitLong: String,
  val commitDate: Long,
  val author: String
) {
  constructor(id: Long, properties: Properties) : this(
    id,
    properties.getOrThrow("pr.$id.commit_short"),
    properties.getOrThrow("pr.$id.commit_long"),
    properties.getLongOrThrow("pr.$id.date"),
    properties.getOrThrow("pr.$id.author")
  )
}

data class BuildVersions(
  val compileSdkVersion: Int,
  val targetSdkVersion: Int,
  val buildToolsVersion: String,
  val primaryNdkVersion: String,
  // tlottie (Rust) 編譯鏈版本，對應 version.properties 的 version.rust（用戶 5最/6最：最新 nightly）。
  val rustVersion: String
) {
  constructor(version: Properties) : this(
    compileSdkVersion =
      version.getIntOrThrow("version.sdk_compile"),
    targetSdkVersion =
      version.getIntOrThrow("version.sdk_target"),
    buildToolsVersion =
      version.getOrThrow("version.build_tools"),
    primaryNdkVersion =
      version.getOrThrow("version.ndk_primary"),
    rustVersion =
      version.getOrThrow("version.rust")
  )
}

data class ApplicationConfig(
  val sdkDir: String,
  // tgx 上游的 rust 編譯鏈參數（AppConfigurationSource 讀 local.properties 的 rust.dir 傳入）；
  // 本 fork 目前無 rust 消費者，默認空串保持零破壞。
  val rustDir: String = "",
  val msys2Dir: String,

  val applicationName: String,
  val applicationId: String,
  val extension: String,
  val sourceCodeUrl: String,

  val applicationVersion: Int,
  val majorVersion: Int,

  val isExperimentalBuild: Boolean,
  val isHuaweiBuild: Boolean,
  val googleServicesFile: String?,
  val forceOptimize: Boolean,
  val doNotObfuscate: Boolean,
  val build: BuildVersions,

  val nativeLibraryVersion: String,
  val leveldbVersion: String,
  val emojiVersion: Int,

  val telegramApiId: Int,
  val telegramApiHash: String,
  val safetyNetToken: String?,
  val appDownloadUrl: String?,
  val googlePlayUrl: String?,
  val galaxyStoreUrl: String?,
  val huaweiAppGalleryUrl: String?,
  val amazonAppStoreUrl: String?,

  val pullRequests: List<PullRequest>,

  val outputFileNamePrefix: String,
  val creationDateMillis: Long,

  val keystorePropertiesPath: String?
)

data class Keystore(
  val file: File,
  val password: String,
  val keyAlias: String,
  val keyPassword: String
) {
  constructor(configPath: String) : this(loadProperties(configPath))
  constructor(file: File) : this(loadProperties(file))
  // Kotlin 2.5.0-Beta1/2 拿掉了 org.jetbrains.kotlin.konan.properties.Properties
  // （2.4.20 時它是 java.util.Properties 的 typealias，所以舊寫法編得過）。本檔已有
  // import java.util.*，直接改用真身；getOrThrow 是 Map<*,*> 的擴充，行為不變。
  constructor(config: Properties) : this(
    file = File(config.getOrThrow("keystore.file")),
    password = config.getOrThrow("keystore.password"),
    keyAlias = config.getOrThrow("key.alias"),
    keyPassword = config.getOrThrow("key.password")
  )
}

class AbiVariant (val flavor: String, vararg val filters: String = arrayOf(), val displayName: String = filters[0]) {
  init {
    if (filters.isEmpty())
      fatal("Empty filters passed")
    for (filter in filters) {
      if (!Config.SUPPORTED_ABI.contains(filter))
        fatal("Unsupported abi filter: $filter")
    }
  }

  val is64Bit: Boolean
    get() {
      for (filter in filters) {
        if (filter != "arm64-v8a" && filter != "x86_64") {
          return false
        }
      }
      return true
    }

  val isUniversal: Boolean
    get() = flavor == Abi.VARIANTS[Abi.UNIVERSAL]!!.flavor

  val isTestingLab: Boolean
    get() = flavor == Abi.VARIANTS[Abi.LAB]!!.flavor

  val minSdk: Int
    get() = if (is64Bit) {
      21
    } else {
      16
    }
}

@Suppress("MemberVisibilityCanBePrivate")
object Abi {
  const val UNIVERSAL = 0
  const val ARMEABI_V7A = 1
  const val ARM64_V8A = 2
  const val X86 = 3
  const val X64 = 4
  const val LAB = 5

  val VARIANTS = mapOf(
    Pair(UNIVERSAL, AbiVariant("universal", displayName = "universal", filters = arrayOf("arm64-v8a", "armeabi-v7a"))),
    Pair(ARMEABI_V7A, AbiVariant("arm32", "armeabi-v7a")),
    Pair(ARM64_V8A, AbiVariant("arm64", "arm64-v8a")),
    Pair(X86, AbiVariant("x86", "x86")),
    Pair(X64, AbiVariant("x64", "x86_64", displayName = "x64")),
    Pair(LAB, AbiVariant("lab", displayName = "testing", filters = arrayOf("arm64-v8a", "armeabi-v7a", "x86_64", "x86"))),
  )

  // 上游（無 ABI flavor 的版本）用這組輔助函式解析模組層的 abiFilters；
  // 我方保留 ABI flavor 骨幹，這裡同時提供上游 API 以免嫁接進來的程式碼斷鏈。
  val FILTERS = Config.SUPPORTED_ABI.toList()

  fun toFilters(abi: String): List<String> =
    if (abi.isEmpty() || abi == "all") {
      FILTERS
    } else {
      // tgx 起支援 -Pabi=arm64,x64 這種逗號清單（上游在 enum 的 companion 裡做同一件事）；
      // 我方保留 ABI flavor 骨幹，照上游語意逐項換成 filters，再依 FILTERS 順序過濾回傳。
      val abiFilters = abi
        .split(',')
        .flatMap {
          toFilters(fromFilter(it.trim()))
        }
      FILTERS.filter {
        it in abiFilters
      }
    }

  fun toFilters(abi: Int): List<String> =
    if (abi == UNIVERSAL) {
      listOf("arm64-v8a", "armeabi-v7a")
    } else {
      VARIANTS[abi]?.filters?.toList() ?: FILTERS
    }

  fun fromFilters(abiFilters: List<String>): Int =
    if (abiFilters.isEmpty() || abiFilters.size > 1) {
      when (abiFilters.size) {
        2 if abiFilters.containsAll(listOf("arm64-v8a", "armeabi-v7a")) ->
          UNIVERSAL
        2 if abiFilters.containsAll(listOf("x86", "x86_64")) ->
          X64
        else ->
          UNIVERSAL
      }
    } else {
      fromFilter(abiFilters[0])
    }

  fun fromFilter(abiFilter: String): Int =
    when (abiFilter) {
      "arm32", "armeabi-v7a" -> ARMEABI_V7A
      "arm64", "arm64-v8a" -> ARM64_V8A
      "x86" -> X86
      "x64", "x86_64" -> X64
      "all", "universal" -> UNIVERSAL
      "arm" -> UNIVERSAL
      "intel" -> UNIVERSAL
      else -> {
        fatal("Unknown abi filter: $abiFilter")
      }
    }
}

data class SdkVariant(
  val minSdk: Int = Config.MIN_SDK_VERSION,
  val maxSdk: Int? = null,
  val flavor: String,
  val displayName: String? = flavor
) {
  val isLatest: Boolean =
    flavor == "latest"

  // tgx/main aa687c67c：isTens／isMarshmallow／isLollipop／isLegacy／jetpackMediaFlavor／
  // usesLegacyNdk 這組死 flavor 輔助我方已隨 legacy／lollipop／marshmallow 一併刪除
  // （見 scripts/merge-policy.txt 第 9 節），只留下測試產線真的用到的兩個。
  fun supportsSdk(sdk: Int): Boolean =
    (maxSdk ?: Int.MAX_VALUE) >= sdk

  // ART uses baseline profiles starting with Android 7.0
  val usesBaselineProfile: Boolean =
    supportsSdk(24)

  // Devices that run pointer authentication and BTI come with Android 12 or newer
  val usesBranchProtection: Boolean =
    supportsSdk(31)
}

object Sdk {
  const val LATEST = 3

  val VARIANTS = mapOf(
    Pair(LATEST, SdkVariant(
      flavor = "latest",
      minSdk = 33,
      displayName = null
    ))
  )
}

object App {
  // File extension to be detected as project's theme. Do not change unless you make changes to themes engine / add exclusive colors
  const val THEME_EXTENSION = "tgx-theme"
}

object Emoji {
  // Identifier of the built-in emoji set. Change it if built-in emoji pack is changed
  const val BUILTIN_ID = "apple"
}

object Telegram {
  // Cloud storage for emoji, icons, fonts, etc
  const val RESOURCES_CHANNEL = "Y2xvdWRfdGd4X2FuZHJvaWRfcmVzb3Vy"

  // Channel where to look up for new apks
  const val UPDATES_CHANNEL = "tgx_log"

  // Language pack on server. Do not change
  const val LANGUAGE_PACK = "android_x"
}