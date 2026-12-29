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
build, add `maven { url = uri("/absolute/path/to/AndroidWM/build/repo") }` before
`mavenCentral()` in the consumer's dependency repositories. The light module comes
from the original `light` branch at `14ba5b0` and retains its separate Java package and sizing behavior.

## Releasing

1. Update `VERSION_NAME` in `gradle.properties` and the installation examples in both READMEs.
2. Merge the tested change to `master`. Tag that commit with `v` followed by the version
   and push the tag.
3. The Android workflow checks both libraries, the sample and native alignment.
   A separate write-enabled job verifies the tag and publishes the tested files to
   the public `maven` branch and GitHub Releases. Existing version directories are
   immutable. Use an exact dependency version.
4. Download and extract the tag workflow's `maven-repo` artifact into a clean
   `build/from-ci/` directory. Check that it contains `io/github/huangyz0918/`.
   From the matching checkout, run the following with GnuPG, shasum and zip installed.

   ```sh
   SIGNING_KEY="YOUR_FULL_FINGERPRINT" scripts/central-bundle.sh build/from-ci
   ```

5. Upload `build/androidwm-<version>-central.zip` to the
   [Central Portal](https://central.sonatype.com/publishing/deployments) using an
   account verified for `io.github.huangyz0918`. Check both coordinates and publish
   after validation. The [public signing key](https://central.sonatype.org/publish/requirements/gpg/)
   must be available on a supported keyserver.
6. Verify that a clean consumer resolves both artifacts with only `google()` and
   `mavenCentral()`. Compare the downloaded AARs with the GitHub release's `SHA256SUMS`.

The GitHub release job uses the workflow's GitHub token. The build and pull request
jobs have read-only repository access. Signing runs locally so the private key stays
out of CI. For a local dry run, omit the script argument to sign `build/repo/`.
