#!/bin/sh
# Tests for android-wifi-symbols.sh, on excerpts of SystemUI's dump. Run from the repository root.
set -eu

fail() {
  echo "FAIL: $1" >&2
  exit 1
}

count() { sh .github/scripts/android-wifi-symbols.sh; }

wifi="ModernStatusBarWifiView(slot='wifi', isCollecting=false, visibleState"
bar() {
  echo '    com.android.systemui.statusbar.phone.DemoStatusIcons{83fef67 V.E...... 0,2-66,60}'
  for state in "$@"; do
    echo "      $wifi=$state); viewString=ModernStatusBarWifiView{ed48114 V.E......}"
    echo '        android.widget.ImageView{9023bd7 V.ED..... app:id/wifi_in}'
  done
  echo '    com.android.systemui.statusbar.phone.StatusIconContainer{1 G.E......}'
  echo "      $wifi=ICON); viewString=ModernStatusBarWifiView{2 V.E......}"
}

[ "$(bar ICON | count)" = 1 ] || fail "one symbol"
[ "$(bar ICON ICON | count)" = 2 ] || fail "a doubled symbol"
[ "$(bar ICON HIDDEN | count)" = 1 ] || fail "a hidden symbol is not counted"
[ "$(bar | count)" = 0 ] || fail "no symbol"
[ "$({ bar ICON; bar ICON ICON; } | count)" = 1 ] || fail "only the first demo status bar"
[ -z "$(echo '    StatusIconContainer{1 V.E......}' | count)" ] || fail "no demo status bar"

echo "android-wifi-symbols: ok"
