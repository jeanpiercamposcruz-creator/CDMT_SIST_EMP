#!/bin/sh
# Compila y ejecuta sin Maven ni NetBeans (requiere JDK 11 o superior en el PATH).
cd "$(dirname "$0")" || exit 1
rm -rf target/classes && mkdir -p target/classes
javac -encoding UTF-8 -cp "lib/*" -d target/classes $(find src/main/java -name '*.java') || exit 1
cp -r src/main/resources/. target/classes/
java -Dfile.encoding=UTF-8 -cp "target/classes:lib/*" com.cdtm.erp.view.Login
