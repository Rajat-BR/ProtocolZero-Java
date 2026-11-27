#!/usr/bin/env bash
set -a
source .env
set +a
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"

if [ -f target/protocolzero-1.0.0.jar ]; then
  "$JAVA_HOME/bin/java" -jar target/protocolzero-1.0.0.jar
else
  mvn spring-boot:run
fi
