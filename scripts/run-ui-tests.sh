#!/usr/bin/env bash
# Runs the on-device tests on the connected device, then collects their screenshots.
# Arguments are passed to Gradle, for example to choose which tests run.
set -u

adb logcat -c
./gradlew :app:connectedDebugAndroidTest --stacktrace "$@"
status=$?

if [ "$status" -ne 0 ]; then
    echo "Stack traces of the failures, from the device log:"
    adb logcat -d | grep -A60 -E "TestRunner: failed|FATAL EXCEPTION" | head -300
fi

echo "Touch report:"
adb logcat -d -s TOUCH_REPORT:I

adb pull /data/local/tmp/tuneflow-shots ui-screenshots || echo "No screenshots to collect."

exit "$status"
