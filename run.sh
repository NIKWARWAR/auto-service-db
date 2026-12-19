#!/bin/sh
cd "$(dirname "$0")" || exit 1
java -cp "app/auto-service-1.0.jar:lib/*" sto.Main
