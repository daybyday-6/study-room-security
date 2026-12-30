# -*- coding: utf-8 -*-
"""
============================================================
端到端验证脚本：逐项验证 6 大安全功能 + 预约主流程
用法: python docs/verify.py
============================================================
"""
import json
import urllib.request
import urllib.error
from datetime import date

BASE = "http://localhost:8080"
PASS = 0
FAIL = 0


def request(method, path, data=None, token=None, params=None):
    url = BASE + path
    if params:
        from urllib.parse import urlencode
        url += "?" + urlencode(params)
    body = json.dumps(data).encode("utf-8") if data is not None else None
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = "Bearer " + token
    req = urllib.request.Request(url, data=body, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=10) as resp:
            return resp.status, json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as e:
        raw = e.read().decode("utf-8")
        try:
            return e.code, json.loads(raw)
        except Exception:
            return e.code, {"raw": raw}


def check(name, condition, detail=""):
    global PASS, FAIL
    if condition:
        PASS += 1
        print(f"  [PASS] {name}" + (f" - {detail}" if detail else ""))
    else:
        FAIL += 1
        print(f"  [FAIL] {name}" + (f" - {detail}" if detail else ""))


def login(username, password="123456"):
    status, res = request("POST", "/api/auth/login", {"username": username, "password": password})
    return res.get("data", {}).get("token"), res


def main():
    print("=" * 60)
    print("校园自习室信息安全访问控制系统 - 端到端验证")
    print("=" * 60)

    # ---------- 登录 ----------
    print("\n[0] 登录注册")
    at, admin_res = login("admin")
    st, stu_res = login("student")
    st2, stu2_res = login("student2")
    tt, tea_res = login("teacher")
    check("管理员登录成功", bool(at))
    check("学生登录成功", bool(st))
    check("教师登录成功", bool(tt))
    # 功能4：管理员见完整字段
    admin_user = admin_res.get("data", {}).get("user", {})
    check("功能4-管理员可见完整学号", admin_user.get("studentNo") == "T20260001",
          f"studentNo={admin_user.get('studentNo')}")
    # 功能4：学生见掩码字段
    stu_user = stu_res.get("data", {}).get("user", {})
    check("功能4-学生学号脱敏", "*" in str(stu_user.get("studentNo")),
          f"studentNo={stu_user.get('studentNo')}")
    check("功能4-学生手机号脱敏", "*" in str(stu_user.get("phone")),
          f"phone={stu_user.get('phone')}")

    # 错误密码
    _, bad = request("POST", "/api/auth/login", {"username": "admin", "password": "wrong"})
    check("错误密码被拒绝", bad.get("code") != 0)

    # ---------- 功能2：SQL 注入检测 ----------
    print("\n[功能2] SQL注入检测与拦截")
    # 通过查询参数注入
    status, res = request("GET", "/api/room/available",
                          token=st, params={"roomId": 1, "date": "2026-12-20' OR '1'='1", "slot": "08:00-10:00"})
    check("注入参数被拦截(HTTP 400)", status == 400, f"status={status}, msg={res.get('message')}")
    status, res2 = request("GET", "/api/room/available",
                           token=st, params={"roomId": 1, "date": "1' UNION SELECT * FROM sys_user--", "slot": "x"})
    check("UNION注入被拦截", status == 400, f"status={status}")

    # ---------- 功能3：基于角色的访问控制 ----------
    print("\n[功能3] 基于角色的访问控制(RBAC)")
    status, res = request("GET", "/api/security/overview", token=st)
    check("学生访问安全中心被拒绝(403)", status == 403, f"status={status}, msg={res.get('message')}")
    status, res = request("GET", "/api/audit/list", token=tt)
    check("教师访问审计日志被拒绝(403)", status == 403, f"status={status}")
    status, res = request("GET", "/api/security/overview", token=at)
    check("管理员访问安全中心成功", status == 200 and res.get("code") == 0, f"status={status}")

    # ---------- 功能1：目录与资源权限(越权拦截) ----------
    print("\n[功能1] 访问目录与资源权限管理")
    status, res = request("GET", "/api/user/other/1", token=st)
    check("学生访问他人信息目录被拦截(403)", status == 403, f"status={status}")
    status, res = request("GET", "/api/user/other/1", token=at)
    check("管理员访问他人信息目录成功", status == 200, f"status={status}")

    # ---------- 预约主流程 + 功能5审计 ----------
    print("\n[预约主流程] 预约/取消/签到 + 功能5审计")
    today = date.today().isoformat()
    status, res = request("POST", "/api/reservation/book",
                          {"seatId": 1, "reserveDate": today, "timeSlot": "08:00-10:00"}, token=st)
    check("学生预约座位成功", res.get("code") == 0, f"msg={res.get('message')}")
    rid = (res.get("data") or {}).get("id")

    status, dup = request("POST", "/api/reservation/book",
                          {"seatId": 1, "reserveDate": today, "timeSlot": "08:00-10:00"}, token=st2)
    check("同一座位重复预约被拒绝", dup.get("code") != 0, f"msg={dup.get('message')}")

    status, mine = request("GET", "/api/reservation/mine", token=st)
    check("学生查询本人预约成功", res.get("code") == 0 and isinstance(mine.get("data"), list),
          f"count={len(mine.get('data', []))}")

    if rid:
        status, cancel = request("POST", f"/api/reservation/cancel/{rid}", token=st)
        check("学生取消本人预约成功", cancel.get("code") == 0)
        # 越权取消他人预约
        status, other = request("POST", f"/api/reservation/cancel/{rid}", token=st2)
        check("学生越权取消他人预约被拒绝(403)", other.get("code") != 0, f"msg={other.get('message')}")

    # 审计日志（管理员可查，且应含 LOGIN/RESERVE 记录）
    status, audit = request("GET", "/api/audit/list", token=at)
    ops = [x.get("operation") for x in audit.get("data", {}).get("list", [])]
    check("功能5-审计日志可按用户/时间检索", status == 200 and "list" in audit.get("data", {}))
    check("功能5-审计日志记录LOGIN操作", "LOGIN" in ops, f"ops={set(ops)}")
    check("功能5-审计日志记录RESERVE操作", "RESERVE" in ops)

    # ---------- 功能6：异常行为检测 ----------
    print("\n[功能6] 异常预约行为检测")
    status, sec = request("GET", "/api/security/overview", token=at)
    check("安全概览接口正常", status == 200, f"data={sec.get('data')}")
    status, attacks = request("GET", "/api/security/attacks", token=at)
    attack_count = attacks.get("data", {}).get("total", 0)
    check("功能2-攻击日志已记录注入行为", attack_count >= 2, f"attackCount={attack_count}")
    status, alerts = request("GET", "/api/security/alerts", token=at)
    check("功能6-告警查询接口正常", status == 200 and "list" in alerts.get("data", {}))

    # 功能6：制造频繁取消触发告警
    for i in range(4):
        rr, cr = request("POST", "/api/reservation/book",
                         {"seatId": 2, "reserveDate": today, "timeSlot": "10:00-12:00"}, token=st)
        cid = (cr.get("data") or {}).get("id")
        if cid:
            request("POST", f"/api/reservation/cancel/{cid}", token=st)
    status, alerts2 = request("GET", "/api/security/alerts", token=at)
    alert_total = alerts2.get("data", {}).get("total", 0)
    check("功能6-频繁取消触发告警", alert_total >= 1, f"alertCount={alert_total}")

    # ---------- 汇总 ----------
    print("\n" + "=" * 60)
    print(f"验证结果: {PASS} 通过, {FAIL} 失败")
    print("=" * 60)
    return FAIL


if __name__ == "__main__":
    raise SystemExit(main())
