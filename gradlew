#!/bin/sh
set -eu
APP_HOME=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
JAR="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"
if [ ! -f "$JAR" ]; then
  echo 'Download the official Gradle 8.13 Wrapper JAR (https://services.gradle.org/distributions/gradle-8.13-wrapper.jar)' >&2
  echo 'to gradle/wrapper/gradle-wrapper.jar and verify SHA-256:' >&2
  echo '81a82aaea5abcc8ff68b3dfcb58b3c3c429378efd98e7433460610fecd7ae45f' >&2
  exit 1
fi
JAVA_EXE=java
if [ -n "${JAVA_HOME:-}" ]; then JAVA_EXE="$JAVA_HOME/bin/java"; fi
exec "$JAVA_EXE" -Xmx64m -Xms64m -cp "$JAR" org.gradle.wrapper.GradleWrapperMain "$@"
