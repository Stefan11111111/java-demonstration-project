#!/usr/bin/env sh
set -eu

mvn -q -DskipTests package
mvn -q exec:java -Dexec.mainClass=com.example.erp.profiling.ProfilingMain -Dexec.args="${1:-config/profiling.properties}"
