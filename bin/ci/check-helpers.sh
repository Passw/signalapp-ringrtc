# shellcheck shell=bash

#
# Copyright 2026 Signal Messenger, LLC
# SPDX-License-Identifier: AGPL-3.0-only
#

# Helpers for the CI check scripts.
#
#   run_step NAME NOTE COMMAND...
#
# Runs COMMAND. On failure, prints NOTE (how to fix it) and keeps going; finish_steps then lists the
# failures and exits 1. With CI_MODE=true, the first failure stops the script and is reported as a
# GitHub Actions annotation.
#
# set -e doesn't apply inside a function run as COMMAND, so it must return non-zero itself.

FAILED_NAMES=()
FAILED_NOTES=()
FAILED_COMMANDS=()

run_step() {
    local name=$1 note=$2
    shift 2
    echo "==== ${name} ===="
    "$@" && return 0
    local status=$?
    local command="$*"
    echo "error: ${name} failed (exit status ${status}): ${command}" >&2
    if [[ -n "${note}" ]]; then
        echo "note: ${note}" >&2
    fi
    if [[ "${CI_MODE:-}" == "true" ]]; then
        echo "::error title=${name} failed::${note:-${command}}"
    fi
    FAILED_NAMES+=("${name}")
    FAILED_NOTES+=("${note}")
    FAILED_COMMANDS+=("${command}")
    if [[ "${CI_MODE:-}" == "true" ]]; then
        finish_steps
    fi
}

finish_steps() {
    if [[ ${#FAILED_NAMES[@]} -eq 0 ]]; then
        return 0
    fi
    echo >&2
    echo "error: ${#FAILED_NAMES[@]} step(s) failed:" >&2
    local i name note command last_note=
    for i in "${!FAILED_NAMES[@]}"; do
        name=${FAILED_NAMES[i]}
        note=${FAILED_NOTES[i]}
        command=${FAILED_COMMANDS[i]}
        # truncate command to max 160 characters
        if [[ ${#command} -gt 160 ]]; then
            command="${command:0:160}..."
        fi
        echo "  - ${name}: ${command}" >&2
        if [[ -n "${note}" && "${note}" != "${last_note}" ]]; then
            echo "    note: ${note}" >&2
        fi
        last_note=${note}
    done
    exit 1
}

require_command() {
    local command=$1 install=$2
    if ! command -v "${command}" >/dev/null 2>&1; then
        echo "error: ${command} is not installed" >&2
        echo "note: ${install}" >&2
        return 1
    fi
}

require_python_module() {
    local module=$1
    if ! python3 -m "${module}" --version >/dev/null 2>&1; then
        echo "error: the ${module} Python module is not installed" >&2
        echo "note: run 'pip3 install ${module}'" >&2
        return 1
    fi
}

require_node_modules() {
    if [[ ! -d src/node/node_modules ]]; then
        echo "error: src/node/node_modules does not exist" >&2
        echo "note: run 'npm ci' in src/node first" >&2
        return 1
    fi
}

require_git_checkout() {
    if ! git rev-parse --is-inside-work-tree >/dev/null 2>&1; then
        echo "error: $(pwd) is not in a git checkout" >&2
        echo "note: run this in a git clone" >&2
        return 1
    fi
}
