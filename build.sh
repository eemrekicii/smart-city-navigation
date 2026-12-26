#!/bin/sh
# Compiles sources and tests into out/. On Windows use build.bat.
cd "$(dirname "$0")" || exit 1
rm -rf out && mkdir out
javac --release 17 -Xlint:all -encoding UTF-8 -cp lib/algs4.jar -d out $(find src test -name '*.java')
