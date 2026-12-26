#!/usr/bin/env bash
# Runs as container root: cut off private networks, then drop to "runner" without NET_ADMIN.
set -euo pipefail
dns=$(awk '/^nameserver/ {print $2; exit}' /etc/resolv.conf)
nft -f - <<NFT
table inet guard {
  chain output {
    type filter hook output priority 0; policy accept;
    oifname "lo" accept
    ip daddr $dns udp dport 53 accept
    ip daddr $dns tcp dport 53 accept
    ip daddr { 10.0.0.0/8, 100.64.0.0/10, 169.254.0.0/16, 172.16.0.0/12, 192.168.0.0/16 } drop
    ip6 daddr { fc00::/7, fe80::/10 } drop
  }
}
NFT
mkdir -p /cache/{tools,cargo,rustup,gradle,pub,vcpkg-downloads,vcpkg-binary}
chown runner:runner /cache /cache/*
export HOME=/home/runner USER=runner PATH="/cache/cargo/bin:$PATH"
exec setpriv --reuid runner --regid runner --init-groups \
  --inh-caps=-net_admin,-net_raw --bounding-set=-net_admin,-net_raw -- "$@"
