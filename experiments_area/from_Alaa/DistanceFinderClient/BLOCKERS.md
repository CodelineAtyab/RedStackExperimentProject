# DistanceFinderClient blockers (#503)

## 1. Java could not read the API key

I saved `GOOGLE_MAPS_API_KEY` as a Windows user environment variable and ran the program from IntelliJ. The program stopped before sending the request.

```text
GOOGLE_MAPS_API_KEY is missing.
```

**Likely cause.** The variable was saved in Windows, but the running process still had an older copy of the environment.

**Resolution.** I checked the variable in PowerShell with `[bool]$env:GOOGLE_MAPS_API_KEY`. It returned `True` without displaying the key. On the next IntelliJ run, the program passed the key check and reached the Unirest call.

## 2. Unirest was missing at runtime

I ran `mvn clean test-compile` successfully, but running `Main` in IntelliJ failed at the request step.

```text
Exception in thread "main" java.lang.NoClassDefFoundError: kong/unirest/core/Unirest
    at com.RedStack.Main.main(Main.java:40)
Caused by: java.lang.ClassNotFoundException: kong.unirest.core.Unirest
    at java.base/jdk.internal.loader.BuiltinClassLoader.loadClass(BuiltinClassLoader.java:641)
    at java.base/jdk.internal.loader.ClassLoaders$AppClassLoader.loadClass(ClassLoaders.java:188)
    at java.base/java.lang.ClassLoader.loadClass(ClassLoader.java:525)
    ... 1 more
```

**Cause.** The IntelliJ launch command included Gson but omitted both Unirest JARs. The original Maven configuration used `provided` for Unirest core and `test` for its Gson module. Even after correcting the scopes, IntelliJ still used the old runtime classpath.

**Resolution.** I removed those scopes to use Maven's default compile scope and refreshed the Maven project in IntelliJ. The successful run included `unirest-java-core-4.13.1.jar` and `unirest-modules-gson-4.13.1.jar`.

## Successful runs

Both runs finished with exit code 0. The place names below match the console output.

| Console output | Screenshot |
| --- | --- |
| `Distance from Rewi to Seeb: 52.703 km` | [Rewi to Seeb](Results/Rewi_to_Seeb.png) |
| `Distance from Sohar to Muscat: 205.255 km` | [Sohar to Muscat](Results/Sohar_to_Muscat.png) |
