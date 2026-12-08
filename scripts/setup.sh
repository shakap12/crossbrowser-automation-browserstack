#!/usr/bin/env bash
# One-command setup: checks prerequisites, downloads dependencies, runs the smoke tests locally and
# (optionally) on BrowserStack. Usage:  ./scripts/setup.sh            # local only
#                                       ./scripts/setup.sh --browserstack
set -euo pipefail
cd "$(dirname "$0")/.."

green() { printf '\033[32m%s\033[0m\n' "$1"; }
red()   { printf '\033[31m%s\033[0m\n' "$1"; }
step()  { printf '\n\033[1m==> %s\033[0m\n' "$1"; }

step "1/4 Checking Java 17+"
command -v java >/dev/null || { red "Java not found. Install JDK 17+ (https://adoptium.net)"; exit 1; }
JV=$(java -version 2>&1 | head -1 | sed -E 's/.*"([0-9]+).*/\1/')
[ "$JV" -ge 17 ] || { red "Java $JV found, need 17+"; exit 1; }
green "Java $JV"

step "2/4 Checking Maven"
command -v mvn >/dev/null || { red "Maven not found. Install it (https://maven.apache.org/install.html)"; exit 1; }
green "$(mvn -v | head -1)"

step "3/4 Downloading dependencies and compiling"
mvn -B -q -ntp test-compile
green "Build OK"

step "4/4 Running smoke tests on local headless Chrome"
mvn -B -ntp test -Dsuite=smoke | grep -E "RESULT|BUILD" || true

if [ "${1:-}" = "--browserstack" ]; then
  step "BrowserStack smoke run"
  if [ -z "${BROWSERSTACK_USERNAME:-}" ] || [ -z "${BROWSERSTACK_ACCESS_KEY:-}" ]; then
    read -rp "BrowserStack username: " BROWSERSTACK_USERNAME
    read -rsp "BrowserStack access key: " BROWSERSTACK_ACCESS_KEY; echo
    export BROWSERSTACK_USERNAME BROWSERSTACK_ACCESS_KEY
  fi
  mvn -B -ntp test -Dsuite=smoke -Drun.on=browserstack | grep -E "RESULT|BUILD" || true
  green "See the sessions at https://automate.browserstack.com/dashboard"
fi

green "Done. Run the app yourself with: mvn compile exec:java  ->  http://localhost:8085"
