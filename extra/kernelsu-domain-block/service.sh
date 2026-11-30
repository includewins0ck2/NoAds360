#!/system/bin/sh
# 360智慧生活 广告接口封锁
# 原理：App 的 Flutter(Dart) 层使用自带 DNS，会绕过 hosts；
#      但 TLS ClientHello 里的 SNI 是明文，可用 iptables string 匹配域名，
#      因此按域名拦截，不受 CDN 换 IP 影响。
# 仅对 com.qihoo.smart 的进程生效（-m owner --uid-owner），不影响其他 App。

MODDIR=${0%/*}
PKG=com.qihoo.smart
HOST=ad.iot.360.cn
LOG=/data/local/tmp/noads360_block.log

log() { echo "[$(date '+%m-%d %H:%M:%S')] $*" >> "$LOG"; }

get_uid() {
    pm list packages -U 2>/dev/null | grep "^package:$PKG " | sed -n 's/.*uid:\([0-9]*\).*/\1/p'
}

# ---- 等待 PackageManager 就绪 ----
UID_APP=""
i=0
while [ $i -lt 40 ]; do
    UID_APP=$(get_uid)
    [ -n "$UID_APP" ] && break
    i=$((i + 1))
    sleep 2
done

if [ -z "$UID_APP" ]; then
    log "未找到 $PKG，退出"
    exit 0
fi

# ---- 内核是否支持 xt_string ----
if ! iptables -m string -h >/dev/null 2>&1; then
    log "内核不支持 xt_string，改用 IP 方式失败，退出"
    exit 0
fi

apply_one() {
    PORT=$1
    if iptables -C OUTPUT -m owner --uid-owner "$UID_APP" -p tcp --dport "$PORT" \
        -m string --algo bm --string "$HOST" -j REJECT 2>/dev/null; then
        return 0
    fi
    iptables -I OUTPUT 1 -m owner --uid-owner "$UID_APP" -p tcp --dport "$PORT" \
        -m string --algo bm --string "$HOST" -j REJECT 2>/dev/null
}

apply_all() {
    ok=0
    for p in 443 80; do
        apply_one $p && ok=$((ok + 1))
    done
    [ $ok -gt 0 ] && log "已封锁 $HOST (uid=$UID_APP, 端口 443/80) 共 $ok 条" \
                  || log "封锁失败 uid=$UID_APP"
}

apply_all

# ---- 守护：规则被网络切换/防火墙刷新清掉时补回 ----
(
    while true; do
        sleep 600
        U=$(get_uid)
        [ -n "$U" ] || continue
        UID_APP=$U
        apply_one 443
        apply_one 80
    done
) &

exit 0
