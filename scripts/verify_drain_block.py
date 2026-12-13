"""历史校核(修正版):格式切换降档后,新档请求是否被旧档 drain 阻塞。

- 会话边界:遇到 "SabrSession: sabrUrl" / "launch step: metadata" 重新计数;
  rn 在同一会话内唯一。
- 新档 itag 从切换行取:"switch grace skipped ... 直接切 itagN" 或
  "switch warm(...) itagN";再找触发后的第一笔 fetch rn=... itag=N。
- 旧档 drain = 触发前最近一笔 fetch(同会话)的完成时刻(REAL/exception)。

用法: python -I scripts/verify_drain_block.py Y:/download/bilitv/logs
"""
import os
import re
import sys
from datetime import datetime, timedelta

TRIGGER = re.compile(
    r"^(\d\d-\d\d) (\d\d:\d\d:\d\d\.\d+) .*buffer-critical downgrade: "
    r"bufS=\d+s itag0:(\d+)/\d+p@\d+ → (\d+)p@\d+"
)
FETCH = re.compile(r"^(\d\d-\d\d) (\d\d:\d\d:\d\d\.\d+) .*fetch rn=(\d+) itag=(\d+) ")
DONE = re.compile(r"^(\d\d-\d\d) (\d\d:\d\d:\d\d\.\d+) .*fetch rn=(\d+) (REAL|exception)")
STALL = re.compile(r"^(\d\d-\d\d) (\d\d:\d\d:\d\d\.\d+) .*stall detected")
TARGET = re.compile(r"(?:直接切 itag|switch warm\([^)]*\) itag)(\d+)")
SESSION = re.compile(r"SabrSession: sabrUrl=|launch step: metadata")


def parse_time(date_s, time_s, year=2026):
    return datetime.strptime(f"{year}-{date_s} {time_s}", "%Y-%m-%d %H:%M:%S.%f")


def main():
    root = sys.argv[1] if len(sys.argv) > 1 else r"Y:/download/bilitv/logs"
    rows = []
    files = 0
    total_triggers = 0
    for name in sorted(os.listdir(root)):
        if not name.endswith(".log"):
            continue
        path = os.path.join(root, name)
        try:
            with open(path, "r", encoding="utf-8", errors="replace") as f:
                lines = f.readlines()
        except OSError:
            continue
        files += 1
        if not any("buffer-critical downgrade" in ln for ln in lines):
            continue

        # 逐行转事件,同时维护会话号
        events = []  # (dt, kind, payload, session)
        session = 0
        for ln in lines:
            if SESSION.search(ln):
                session += 1
            m = TRIGGER.match(ln)
            if m:
                events.append((parse_time(m.group(1), m.group(2)), "trigger",
                               (int(m.group(3)), int(m.group(4))), session))
                continue
            m = FETCH.match(ln)
            if m:
                events.append((parse_time(m.group(1), m.group(2)), "fetch",
                               (int(m.group(3)), int(m.group(4))), session))
                continue
            m = DONE.match(ln)
            if m:
                events.append((parse_time(m.group(1), m.group(2)), "done",
                               (int(m.group(3)), m.group(4)), session))
                continue
            m = STALL.match(ln)
            if m:
                events.append((parse_time(m.group(1), m.group(2)), "stall", None, session))
                continue
            m = TARGET.search(ln)
            if m and "buffer-critical" not in ln:
                events.append((parse_time(ln[0:5], ln[6:18]), "target",
                               int(m.group(1)), session))

        # 每个 (session, rn) 的请求/完成
        rn_info = {}
        for dt, kind, payload, sess in events:
            if kind == "fetch":
                rn, itag = payload
                rn_info.setdefault((sess, rn), {"itag": itag, "start": dt, "end": None, "how": None})
            elif kind == "done":
                rn, how = payload
                info = rn_info.get((sess, rn))
                if info is not None and info["end"] is None:
                    info["end"] = dt
                    info["how"] = how

        for idx, (dt, kind, payload, sess) in enumerate(events):
            if kind != "trigger":
                continue
            src_itag, target_h = payload
            total_triggers += 1
            # 触发前最近一笔同会话请求(触发时在途的那笔)
            prev_rn = None
            for j in range(idx - 1, -1, -1):
                edt, ekind, epayload, esess = events[j]
                if esess != sess:
                    break
                if ekind == "fetch":
                    prev_rn = epayload[0]
                    break
            prev_info = rn_info.get((sess, prev_rn)) if prev_rn is not None else None
            drain_end = prev_info["end"] if prev_info and prev_info["end"] else None
            # 触发后的目标 itag:取第一条 target 行(同会话)
            target_itag = None
            for j in range(idx + 1, len(events)):
                edt, ekind, epayload, esess = events[j]
                if esess != sess:
                    break
                if ekind == "target":
                    target_itag = epayload
                    break
            if target_itag is None:
                continue
            # 触发后的第一笔目标档请求
            new_req = None
            for j in range(idx + 1, len(events)):
                edt, ekind, epayload, esess = events[j]
                if esess != sess:
                    break
                if ekind == "fetch" and epayload[1] == target_itag:
                    new_req = (edt, epayload[0])
                    break
            if new_req is None:
                continue
            # 触发后 30s 内 stall
            stall_after = None
            for j in range(idx + 1, len(events)):
                edt, ekind, epayload, esess = events[j]
                if esess != sess or edt - dt > timedelta(seconds=30):
                    break
                if ekind == "stall":
                    stall_after = (edt - dt).total_seconds()
                    break
            new_dt, new_rn = new_req
            delay_new = (new_dt - dt).total_seconds()
            delay_drain = (drain_end - dt).total_seconds() if drain_end else None
            rows.append({
                "file": name,
                "dt": dt,
                "src": src_itag,
                "target_h": target_h,
                "target_itag": target_itag,
                "prev_rn": prev_rn,
                "prev_itag": prev_info["itag"] if prev_info else None,
                "drain_end": drain_end,
                "delay_drain": delay_drain,
                "new_rn": new_rn,
                "delay_new": delay_new,
                "stall_after": stall_after,
            })

    print(f"files={files} triggers={total_triggers} analyzed={len(rows)}")
    delayed = [r for r in rows if r["delay_new"] > 2.0]
    print(f"new-format request delayed >2s: {len(delayed)}/{len(rows)}")
    if rows:
        ds = sorted(r["delay_new"] for r in rows)
        print("delay_new(s) p50/p90/max = %.2f / %.2f / %.2f" % (
            ds[len(ds) // 2], ds[int(len(ds) * 0.9)], ds[-1]))
    blocking = [r for r in rows if r["delay_drain"] is not None and r["delay_drain"] > 2.0]
    print(f"old drain still active >2s after decision: {len(blocking)}/{len(rows)}")
    if blocking:
        ds = sorted(r["delay_drain"] for r in blocking)
        print("drain_end-T(s) p50/p90/max = %.2f / %.2f / %.2f" % (
            ds[len(ds) // 2], ds[int(len(ds) * 0.9)], ds[-1]))
        blocked_stall = [r for r in blocking if r["stall_after"] is not None]
        print(f"  of which stall within 30s: {len(blocked_stall)}")
        print("  prev itag types: " + ", ".join(
            f"{k}x{v}" for k, v in sorted(
                __import__("collections").Counter(r["prev_itag"] for r in blocking).items())))
        print("-- blocked cases (drain_end-T >2s) --")
        for r in sorted(blocking, key=lambda x: -x["delay_drain"]):
            st = f"{r['stall_after']:.1f}s" if r["stall_after"] is not None else "-"
            print(f"{r['file']} {r['dt']} src={r['src']}->{r['target_itag']}({r['target_h']}p) "
                  f"prev=rn{r['prev_rn']}/itag{r['prev_itag']} drain_end-T={r['delay_drain']:.1f}s "
                  f"new_req-T={r['delay_new']:.1f}s stall_after={st}")

    print("\n-- 最慢 30 例 --")
    for r in sorted(rows, key=lambda x: -x["delay_new"])[:30]:
        de = f"{r['delay_drain']:.1f}" if r["delay_drain"] is not None else "-"
        st = f"{r['stall_after']:.1f}" if r["stall_after"] is not None else "-"
        print(f"{r['file']} {r['dt']} src={r['src']}->target={r['target_itag']}({r['target_h']}p) "
              f"prev=rn{r['prev_rn']}/itag{r['prev_itag']} drain_end-T={de}s "
              f"new_req-T={r['delay_new']:.1f}s stall_after={st}s")


if __name__ == "__main__":
    main()
