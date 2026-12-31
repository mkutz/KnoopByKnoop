#!/bin/sh
# Counts the Wi-Fi symbols in the demo status bar, from SystemUI's dump on standard input
# (`adb shell dumpsys activity service com.android.systemui/.SystemUIService`): prints the number
# shown in the first demo status bar, or nothing if the dump has none, e.g. outside demo mode.
#
# When Android rebuilds the status bar during demo mode, e.g. for a new screen size, SystemUI adds
# another Wi-Fi symbol beside the one there already (IconManager.addNewWifiIcon in Android 16).
set -eu

awk '
  { match($0, /^ */); indent = RLENGTH }
  inside && indent <= start { exit }
  inside && /^ *ModernStatusBarWifiView\(/ && /visibleState=ICON/ { symbols++ }
  !inside && /DemoStatusIcons\{/ { inside = 1; start = indent }
  END { if (inside) print symbols + 0 }
'
