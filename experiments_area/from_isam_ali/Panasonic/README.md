# PanasonicRemote

A minimal Java command-line program: a virtual air-conditioner remote that can be turned ON/OFF and can show the current temperature.

## JDK version
<!-- Replace this line with the exact output of: java -version  (and javac -version). Example format: JDK 21.0.x -->
JDK: `<paste the exact version from "javac -version">`

This program uses an enhanced `switch`, so it needs **JDK 14 or newer**.

## Compile and run
Open Windows Command Prompt (or the VS Code Integrated Terminal) in this folder and run:

```
javac PanasonicRemote.java
java PanasonicRemote
```

`javac` creates `PanasonicRemote.class` in the same folder. No IDE is needed.

## Menu
```
1) on   2) off   3) temp   4) exit
```
Type the number or the word (`1` or `on`, `2` or `off`, `3` or `temp`, `4` or `exit`). The menu shows again after every action except `exit`.

## How Java runs this program (JVM pipeline)
`javac` compiles the `.java` source file into platform-independent byte-code and saves it in a `.class` file. When I run `java PanasonicRemote`, the JVM loads that byte-code, checks it, and starts executing it. The JVM watches which parts of the code run most often (the hotspots). The JIT (Just-In-Time) compiler translates those hotspots into native machine code while the program is running, so they run faster.

## Troubleshooting
If the degree sign in `Current temperature: 24°C` shows as `?` or a strange character in Command Prompt, run `chcp 65001` first and start the program again.