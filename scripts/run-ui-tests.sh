#!/usr/bin/env bash
# Runs the on-device tests on the connected device, then collects their screenshots.
set -u

./gradlew :app:connectedDebugAndroidTest --stacktrace
status=$?

adb pull /data/local/tmp/tuneflow-shots ui-screenshots || echo "No screenshots to collect."

exit "$status"
