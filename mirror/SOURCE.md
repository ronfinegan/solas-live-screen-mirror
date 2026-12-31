# Screen Mirror corresponding source

`receiver-source/` contains the receiver source used for the Solas Live build,
including the EmberCast adaptations, Windows system-receiver shortcut, local
capture code and Solas presentation changes. Upstream receiver:
https://github.com/jqssun/android-airplay-server at
`c8defdd70d7e6a04f4f1b71d353653682d594106`; EmberCast adaptations derive from
https://github.com/mmorrone90/embercast at
`55ea12e14a87683f38e1f8431144d3478a832828`.

Application/receiver modifications and build scripts are GPL-3.0; retain LICENSE
and upstream notices. The supplied Solas Live marks identify the publisher and
are not a grant to impersonate Solas Live. Kotlin/AndroidX/Gradle dependencies
retain their respective licences. Native dependency source repositories and
exact revisions are recorded in `receiver-source/native-dependencies.json`.
Their individual copyright/licence files remain in their source trees.

To prepare a fresh source build, run `python3 scripts/prepare-native.py` from
this directory. This downloads pinned native source, including nested
dependencies, into ignored build directories. Then run `./build.sh` with JDK17,
SDK36, NDK27.0.12077973 and CMake3.22.1 available. The build applies the eight
included UxPlay patches in order. `npm ci` and the SVG renderer regenerate the
omitted PNG resources. `PTV_BUILD_VARIANT=release ./build.sh` creates an unsigned
release APK, to be signed using the publisher's private key outside this tree.

The optional `PTV_NATIVE_LIBRARIES` build path reuses verified unchanged ARM
native libraries for UI/release packaging. Those native libraries come from the
same pinned sources and patches. Native source builds need the full toolchain;
do not confuse a cached-native build with a new native compilation.

Release preparation adds a LifecycleService superclass call, declares Media3
unstable-API use and annotates the existing Android O picture-in-picture
helper. Native codecs and network protocols are unchanged.
