# Building AndroidWM

Use JDK 21 and the checked-in Gradle wrapper. Set `ANDROID_HOME` to your Android SDK.
Install SDK Platform 37.0, Build Tools 37.0.0, NDK 30.0.16248370 and CMake 4.4.5.
Only the full library needs the NDK and CMake.

```sh
./gradlew check assembleRelease
./gradlew connectedDebugAndroidTest
./gradlew publish
```

`check` runs unit tests, Android Lint, Checkstyle and PMD. The connected tests need an
Android device or emulator at API 24 or higher. They exercise visible placement,
tiling, native bit encoding and LSB text and image recovery through PNG.

`publish` stages both modules in `build/repo/` on your machine. To test an unpublished
build, point the Maven repository in the [installation instructions](README.md#installation)
at that directory. The light module comes from the original `light` branch at
`14ba5b0` and retains its separate Java package and sizing behavior.

## Releasing

1. Update `VERSION_NAME` in `gradle.properties` and the installation examples in both READMEs.
2. Merge the tested change to `master`. Tag that commit with `v` followed by the version
   and push the tag.
3. The Android workflow checks both libraries, the sample and native alignment.
   A separate write-enabled job verifies the tag and publishes the tested files to
   the public `maven` branch and GitHub Releases. Existing version directories are
   immutable. Use an exact dependency version.
4. Verify that a clean consumer resolves each artifact from the public repository
   and that the downloaded AARs match the release's `SHA256SUMS`.

Publishing uses the workflow's GitHub token. The build and pull request jobs have
read-only repository access.
