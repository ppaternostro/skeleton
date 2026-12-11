# skeleton
A *skeleton* code generator for Java applications. 

## Background

This utility was first developed and introduced in a [C/C++ Users Journal article](https://jacobfilipp.com/DrDobbs/articles/CUJ/1999/9907/paternos/paternos.htm) in 1999. In its original incarnation, it generated *skeleton* Java code for various JDK versions (at the time of the article's publication, JDK 1.x.x), component types (AWT and Swing), and program types (console, GUI, Applet, and a hybrid GUI/Applet). [Java applets](https://en.wikipedia.org/wiki/Java_applet) are now defunct and no longer supported by any of the major browser vendors.

I recently decided to dust off the code and modernize it a bit. Well, quite a bit. Support for specifying JDK versions has been dropped. If you read the original article, you'll understand why. Also dropped, unsurprisingly, is the ability to generate *skeleton* Applet or hybrid GUI/Applet code. I did, however, add some capabilities that weren't present in the original version, such as the ability to include a toolbar and status bar, but only for the appropriate component/program type (i.e., Swing/GUI). The generated *skeleton* console code is minimal, consisting simply of a Java class containing a `main` method.

The utility's original purpose was to provide a quick way to generate Java *skeleton* code. This was before the advent of sophisticated Integrated Development Environments (IDEs) and, of course, AI.

## Code Generation

Before generating code, select a destination folder different from the current folder. Depending on the selected options, this utility may generate multiple source files and an **images** folder. Using a separate destination folder helps keep generated files organized and avoids mixing them with existing files. The utility will prompt you for confirmation before overwriting any existing files.

## Screenshot (Nimbus Look & Feel)

<img width="722" height="319" alt="Main Window" src="https://github.com/user-attachments/assets/448dad9a-496d-4b31-a18f-4aeeca0535ae" />

## Requirements

Java 21 or later is required. The Maven wrapper downloads the required Maven version automatically.

## Building

The project uses Maven and follows the standard Maven directory layout.

```bash
mvnw clean package (./mvnw for Linux and macOS platforms)
```

The executable JAR is written to `target/skeleton-0.0.1-SNAPSHOT.jar`.

## Running

```bash
java -jar target/skeleton-0.0.1-SNAPSHOT.jar
```
