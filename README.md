# RSPSi

## Build for Evora 242

Use a JDK 8 distribution with JavaFX, such as Azul Zulu 8 FX. From the repository root in PowerShell, with that JDK on your PATH, run:

```powershell
java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain :Editor:jar :Plugins:OSRSPlugin:buildAndMove
```

Place `Editor/build/libs/Editor.jar` in an editor directory and copy
`Plugins/OSRSPlugin/build/libs/OSRSPlugin.jar` into its `plugins/active` subdirectory.
From that directory, run `java -jar Editor.jar`. In the launcher, choose the extracted
Evora 242 cache directory containing `main_file_cache.dat2` and select **Launch**.
The grouped map format in the Evora 242 Follow-Up cache does not require XTEA keys.

An example starting point is Edgeville, region 12342, at world tile (3072, 3456).
Save terrain and objects as separate editor exports. Import those into the Evora
cache with its cache tools if you need to deploy a map edit. Use the Evora cache
session to reopen the wide-format terrain exports.
