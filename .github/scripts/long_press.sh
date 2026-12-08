#!/usr/bin/env bash
# Long-press a screen coordinate on the emulator.
#
# `adb shell input` is unreliable right after boot on API 36/37 images
# because the input service can still be missing. Fall back to raw
# multitouch events when that happens.
set -u

X="${1:-540}"
Y="${2:-1600}"
DURATION_MS="${3:-1200}"

if adb shell service check input 2>/dev/null | grep -q "found" &&
  adb shell input swipe "$X" "$Y" "$X" "$Y" "$DURATION_MS"; then
  exit 0
fi

DEVICE="$(adb shell getevent -lp 2>/dev/null |
  awk '/add device/ { dev = $NF } /ABS_MT_POSITION_X/ { print dev; exit }')"
if [ -z "$DEVICE" ]; then
  echo "No touchscreen input device found" >&2
  exit 1
fi

echo "Using sendevent on $DEVICE"
adb shell "sendevent $DEVICE 3 57 1; \
sendevent $DEVICE 3 53 $X; sendevent $DEVICE 3 54 $Y; sendevent $DEVICE 3 58 1; \
sendevent $DEVICE 1 330 1; sendevent $DEVICE 0 0 0"
sleep "$(awk "BEGIN { print $DURATION_MS / 1000 }")"
adb shell "sendevent $DEVICE 1 330 0; sendevent $DEVICE 0 0 0"
