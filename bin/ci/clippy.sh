#!/bin/bash

#
# Copyright 2026 Signal Messenger, LLC
# SPDX-License-Identifier: AGPL-3.0-only
#

set -euo pipefail

# shellcheck source=bin/ci/check-helpers.sh
. "$(dirname "$0")"/check-helpers.sh

cd "$(dirname "$0")"/../..

NOTE="fix the warnings above"

clippy() {
    local name=$1
    shift
    run_step "Clippy (${name})" "${NOTE}" cargo clippy "$@"
}

clippy "workspace" --workspace --all-targets -- -D warnings
clippy "with sim" --all-targets --features sim -- -D warnings
clippy "Android & iOS" --package ringrtc --target aarch64-linux-android --target aarch64-apple-ios -- -D warnings
clippy "Electron" --package ringrtc --features electron,virtual_audio -- -D warnings
clippy "group_call" --package ringrtc --bin group_call --features native,sim_http -- -D warnings
clippy "call_link" --package ringrtc --bin call_link --features uuid,sim,sim_http,rand/chacha -- -D warnings
clippy "call_sim-cli" --package ringrtc --bin call_sim-cli --features call_sim -- -D warnings
clippy "call_sim" --package call_sim -- -D warnings
clippy "mrp" --package mrp -- -D warnings
clippy "protobuf" --package ringrtc-protobuf --features call_sim -- -D warnings
clippy "signaling_server" --manifest-path call_sim/docker/signaling_server/Cargo.toml -- -D warnings
clippy "direct" --package ringrtc --bin direct --features=direct

finish_steps
