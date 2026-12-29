#!/usr/bin/env python3
#  Esquire frameworks (tm)
#  observability stack -- the full drive
#
#  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
#  mailto:mir0n.the.programmer@gmail.com
#
#  History:
# 12/25/2026 mir0n  created: every business operation, the socket, the standby pacMan and the three failures (broker
#                   down, move failed, move refused), so that o11y-verify can FAIL a meter which stayed empty
# 12/28/2026 mir0n  v2.0.7 -- the user group: create, add a user, read, save, remove the user, delete
"""
THE FULL DRIVE. Run after o11y-drive.py, on a LOCAL stack only: it writes, stops the broker and restarts services.

    BASE_URL, ESQ_USER, ESQ_PASS   as in o11y-drive.py
    HAUBERK_CONFIG                 the hauberk properties of this target; its cmd.* keys are the commands used here

Every step must succeed. The exit code is 1 when one did not, and what it made is deleted at the end.
"""
import importlib.util
import json
import os
import re
import subprocess
import sys
import threading
import time
import urllib.parse
import urllib.request

HERE = os.path.dirname(os.path.abspath(__file__))
HAUBERK = os.path.abspath(os.path.join(HERE, "..", "..", "hauberk"))
ORG, CLIENT, MERCHANT, ACCT_CLIENT, ACCT_MERCHANT = 20, 34, 36, 50, 52
GROUP, CLIENT_LINK = 60, 35
TEST_OFFICE = "Test House"
SOCKET_OFFICE = "hauberk-office-smoke"
CROSSED_MOVES = 3
MOVE_BURST = 40

_spec = importlib.util.spec_from_file_location("o11y_drive", os.path.join(HERE, "o11y-drive.py"))
drive = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(drive)

FAILED = []


def step(label, good, detail=""):
    print("  [%s] %s%s" % ("ok " if good else "FAIL", label, "" if good else "  -- " + str(detail)[:300]))
    if not good:
        FAILED.append(label)
    return good


def api(method, path, body=None, label=None, want=(200, 201, 202, 204)):
    status, text = drive._call(method, drive.BASE + "/api" + path, None if body is None else json.dumps(body))
    if label:
        step(label, status in want, "%s %s" % (status, text))
    return status, text


def new(kind, parent, body, label):
    status, text = api("POST", "/esq-cmd-new?kind=%d&parentId=%s&cmd=new" % (kind, parent), body, label)
    ret = None
    if status == 200:
        ret = str(json.loads(text)["id"])
    return ret


def move(kind, entity_id, dist_id):
    return api("POST", "/esq-move?kind=%d&id=%s&dist_id=%s" % (kind, entity_id, dist_id))[0]


def person(name, stamp):
    return {"desc": "o11y test", "registration": "S",
            "person": {"firstName": name, "lastName": "o11y", "email": "%s-%s@mir0n.pro" % (name, stamp),
                       "phone": "+14165551234"}}


def money(kind, acct, body, label):
    api("POST", "/esq-acct?kind=%d&id=%s&cmd=acct" % (kind, acct), dict({"refCode": "cc", "refCode2": "O11Y"}, **body),
        label)


def properties():
    ret = {}
    for name in ("hauberk.properties", os.environ.get("HAUBERK_CONFIG", "hauberk.properties")):
        with open(os.path.join(HAUBERK, name), encoding="ascii") as f:
            for line in f:
                if "=" in line and not line.startswith("#"):
                    key, value = line.rstrip("\r\n").split("=", 1)
                    ret[key.strip()] = value.strip()
    return ret


def shell(props, key, label):
    done = subprocess.run(props.get(key, "exit 1"), shell=True, capture_output=True, text=True)
    return step(label, done.returncode == 0, "%s: %s" % (key, done.stderr or done.stdout))


def direct_dictionary(props):
    """Past the BFF, which answers a dictionary from its own cache: a client of the gateway, with its own token."""
    token_url = "%s/realms/%s/protocol/openid-connect/token" % (props["kc.base"], props["kc.realm"])
    form = urllib.parse.urlencode({"grant_type": "client_credentials", "client_id": props["kc.client.id"],
                                   "client_secret": props["kc.client.secret"]}).encode()
    status = 0
    try:
        with urllib.request.urlopen(token_url, data=form, timeout=20) as r:
            token = json.load(r)["access_token"]
        req = urllib.request.Request(props["gw.base"] + "/esq-dict?kind=1000",
                                     headers={"Authorization": "Bearer " + token})
        with urllib.request.urlopen(req, timeout=20) as r:
            status = r.status
    except Exception as e:
        status = str(e)
    step("a client of the gateway reads a dictionary", status == 200, status)


def socket(made, root, stamp):
    """The hauberk's socket run takes the accounts of its own office; the office is made when it is not there."""
    status, text = api("GET", "/esq-enode?kind=%d&name=%s" % (ORG, SOCKET_OFFICE))
    if status == 200:
        office = str(json.loads(text)["id"])
    else:
        office = new(ORG, root, {"name": SOCKET_OFFICE, "desc": "o11y test"}, "create the office of the socket run")
        made.append((ORG, office))
    client = new(CLIENT, office, person("socket", stamp), "create a client")
    made.append((CLIENT, client))
    for _ in range(2):
        made.append((ACCT_CLIENT, new(ACCT_CLIENT, client, {"desc": "o11y", "ccy": "USD", "status": "O",
                                                            "negativeAllowed": "N"}, "create an account")))
    time.sleep(2)
    out = ""
    tries = 0
    #xxx: a connection from the PC to the local cluster can get lost before it reaches the ingress. A run that sent
    #     no command is repeated, and says so; a command that was sent and failed is not
    while tries < 3 and "> WS esq-acct" not in out:
        if tries > 0:
            print("  [note] the socket run sent no command: it is repeated")
        tries += 1
        out = run_hauberk("socket-tx-load", "--set", "super.tx.workers=1", "--set", "super.duration.seconds=10")
    step("the socket run", "> WS esq-acct" in out, reason(out))
    #xxx: a run that did nothing ends with exit 0 too, so the requests are looked for in its report
    for name in ("deposit", "transfer", "withdrawal"):
        step("a %s over the socket" % name, re.search(r"> WS esq-acct \(%s\) *\| *\d+ \| *[1-9]" % name, out) is not None,
             "none in the report")


def run_hauberk(*args):
    config = os.environ.get("HAUBERK_CONFIG", "hauberk.properties")
    done = subprocess.run([os.path.join(HAUBERK, "hauberk.cmd"), "run", *args, "--config", config],
                          cwd=HAUBERK, capture_output=True, text=True, errors="replace")
    return done.stdout + done.stderr


def reason(out):
    """The lines that name the error, without the Java stack under them."""
    lines = [re.sub(r"\x1b\[[0-9;]*m", "", line).strip() for line in out.splitlines()]
    named = [line for line in lines if re.search(r"Exception|Error|ERROR|FAIL", line) and not line.startswith("at ")]
    return " | ".join(named[:4]) or " | ".join(lines[-3:])


def wait_answer(kind, entity_id, seconds=180):
    """The restarted service answers again."""
    ret = False
    end = time.time() + seconds
    while not ret and time.time() < end:
        ret = api("GET", "/esq-cmd?kind=%d&id=%s" % (kind, entity_id))[0] == 200
        if not ret:
            time.sleep(2)
    return ret


def group(made, office, client, stamp):
    """A user group: every operation of its service."""
    grp = new(GROUP, office, {"name": "o11y-g-" + stamp, "desc": "o11y test"}, "create a user group")
    made.append((GROUP, grp))
    api("POST", "/esq-ugrp?kind=%d&id=%s&cmd=add&usr_id=%s" % (GROUP, grp, client), label="add the client to the group")
    api("GET", "/esq-cmd?kind=%d&id=%s" % (GROUP, grp), label="read the group")
    api("POST", "/esq-cmd-save?kind=%d&id=%s&cmd=save" % (GROUP, grp), {"desc": "changed"}, "save the group")
    api("POST", "/esq-cmd-del?kind=%d&id=%s~%s&cmd=delete" % (CLIENT_LINK, grp, client),
        label="remove the client from the group")
    if api("POST", "/esq-cmd-del?kind=%d&id=%s&cmd=delete" % (GROUP, grp), label="delete the group")[0] == 200:
        made.remove((GROUP, grp))


def business(made, root, stamp):
    a = new(ORG, root, {"name": "o11y-a-" + stamp, "desc": "o11y test"}, "create an organization")
    b = new(ORG, root, {"name": "o11y-b-" + stamp, "desc": "o11y test"}, "create a second organization")
    made.extend([(ORG, a), (ORG, b)])
    client = new(CLIENT, a, person("client", stamp), "create a client")
    merchant = new(MERCHANT, a, person("merchant", stamp), "create a merchant")
    usd = new(ACCT_CLIENT, client, {"desc": "o11y", "ccy": "USD", "status": "O", "negativeAllowed": "N"},
              "create an account in USD")
    eur = new(ACCT_MERCHANT, merchant, {"desc": "o11y", "ccy": "EUR", "status": "O", "negativeAllowed": "N"},
              "create an account in EUR")
    made.extend([(CLIENT, client), (MERCHANT, merchant), (ACCT_CLIENT, usd), (ACCT_MERCHANT, eur)])

    money(ACCT_CLIENT, usd, {"typeId": 1, "amount": 100}, "deposit")
    money(ACCT_CLIENT, usd, {"typeId": 3, "amount": -40, "id2": eur, "kind2": ACCT_MERCHANT, "rate": 2,
                             "refCode": "other"}, "transfer from USD to EUR")
    money(ACCT_CLIENT, usd, {"typeId": 2, "amount": -60}, "withdrawal")
    api("GET", "/esq-cmd?kind=%d&id=%s" % (ACCT_CLIENT, usd), label="read the account")
    api("POST", "/esq-cmd-save?kind=%d&id=%s&cmd=save" % (ACCT_CLIENT, usd), {"status": "C"}, "close the account")

    group(made, a, client, stamp)

    api("GET", "/esq-cmd?kind=%d&id=%s" % (CLIENT, client), label="read the client")
    api("POST", "/esq-cmd-save?kind=%d&id=%s&cmd=save" % (CLIENT, client), {"desc": "changed"}, "save the client")
    login = "client-%s@mir0n.pro" % stamp
    api("POST", "/esq-key-save?id=%s" % client,
        {"loginId": login, "email": login, "connectFlg": "Y", "pwdChangeForced": "Y", "tfaMethod": "N",
         "roles": [{"id": "8", "kind": 982, "name": "TREE"}, {"id": "6", "kind": 980, "name": "CLIENT"}]},
        "connect the client (KeyCloak gets a user)")
    api("GET", "/esq-key?id=%s" % client, label="read the client's access")
    step("move the client", move(CLIENT, client, b) == 202)
    return a, b, client


def pacman_itself(props, made, a, stamp):
    """The gateway sends the business to paacMan. For this step it sends it to pacMan, and then back."""
    if shell(props, "cmd.biz-to-pacman", "the gateway sends the business to pacMan"):
        step("the service is back", wait_answer(ORG, a))
        client = new(CLIENT, a, person("pacman", stamp), "create a client")
        acct = new(ACCT_CLIENT, client, {"desc": "o11y", "ccy": "USD", "status": "O", "negativeAllowed": "N"},
                   "create an account")
        made.extend([(CLIENT, client), (ACCT_CLIENT, acct)])
        money(ACCT_CLIENT, acct, {"typeId": 1, "amount": 10}, "deposit, by pacMan")
        money(ACCT_CLIENT, acct, {"typeId": 2, "amount": -10}, "withdrawal, by pacMan")
    shell(props, "cmd.biz-to-paacman", "the gateway sends the business to paacMan again")
    step("the service is back", wait_answer(ORG, a))


def move_failed(a, b, root):
    """A under B and B under A at the same time: both are taken, and the second one to run has to fail."""
    taken = 0
    for _ in range(CROSSED_MOVES):
        answers = []
        threads = [threading.Thread(target=lambda x, y: answers.append(move(ORG, x, y)), args=pair)
                   for pair in ((a, b), (b, a))]
        for t in threads:
            t.start()
        for t in threads:
            t.join()
        if answers == [202, 202]:
            taken += 1
        time.sleep(1)
        move(ORG, a, root)
        move(ORG, b, root)
        time.sleep(1)
    step("crossed moves", taken > 0, "never both taken")
    step("one of the two fails", wait_meter("esq_biz_move_failed_total"))


def move_refused(props, client, a, b):
    """A queue of one and many moves at once: the ones that find it full are refused with a 503."""
    answers = []
    if shell(props, "cmd.move-queue-small", "restart with a move queue of 1"):
        step("the service is back", wait_answer(CLIENT, client))
        for _ in range(5):
            threads = [threading.Thread(target=lambda d: answers.append(move(CLIENT, client, d)),
                                        args=(a if i % 2 else b,)) for i in range(MOVE_BURST)]
            for t in threads:
                t.start()
            for t in threads:
                t.join()
            if 503 in answers:
                break
        step("a full queue refuses a move", 503 in answers, sorted(set(answers)))
        step("the refused move is counted", wait_meter("esq_biz_move_refused_total"))
    shell(props, "cmd.move-queue-normal", "restart with the normal move queue")
    step("the service is back", wait_answer(CLIENT, client))


def wait_meter(name, seconds=120):
    """True once Prometheus has read the meter: a restart after that cannot lose it."""
    url = os.environ["PROM_URL"].rstrip("/") + "/api/v1/query?" + urllib.parse.urlencode({"query": "sum(%s)" % name})
    ret = False
    end = time.time() + seconds
    while not ret and time.time() < end:
        time.sleep(3)
        with urllib.request.urlopen(url, timeout=20) as r:
            ret = len(json.load(r)["data"]["result"]) > 0
    return ret


def broker_down(props, made, a, client, stamp):
    """Clients are made while the broker goes down: an event is held, and goes out when the broker is back."""
    stop = threading.Thread(target=shell, args=(props, "cmd.stop-amq", "stop the broker"))
    stop.start()
    #xxx: on k8s the pods leave the service soon after the broker is gone, and then no client can be made: so
    #     clients are made from the moment the broker starts to stop, not after it
    refused = False
    after = 0
    count = 0
    while not refused and after < 4:
        if not stop.is_alive():
            after += 1
        entity_id = new(CLIENT, a, person("nobroker%d" % count, stamp), None)
        count += 1
        made.append((CLIENT, entity_id))
        refused = entity_id is None
        time.sleep(1)
    stop.join()
    step("the event is held and sent again", wait_meter("messaging_retry_backoff_count"))
    shell(props, "cmd.start-amq", "start the broker")
    acct = None
    end = time.time() + 180
    while acct is None and time.time() < end:
        time.sleep(3)
        acct = new(ACCT_CLIENT, client, {"desc": "o11y", "ccy": "USD", "status": "O", "negativeAllowed": "N"}, None)
    made.append((ACCT_CLIENT, acct))
    status = 0
    while status != 200 and time.time() < end:
        time.sleep(3)
        status = api("POST", "/esq-acct?kind=%d&id=%s&cmd=acct" % (ACCT_CLIENT, acct),
                     {"typeId": 1, "amount": 5, "refCode": "cc", "refCode2": "O11Y"})[0]
    step("money moves again after the broker is back", status == 200, status)


def clean(made):
    left = []
    for kind, entity_id in reversed(made):
        if entity_id is not None:
            if kind == CLIENT:
                api("POST", "/esq-key-save?id=%s" % entity_id, {"connectFlg": "N"})
            status = 503
            tries = 0
            while status == 503 and tries < 20:     #xxx: the other replica may still be connecting to the broker
                tries += 1
                status, _ = api("POST", "/esq-cmd-del?kind=%d&id=%s&cmd=delete" % (kind, entity_id))
                if status == 503:
                    time.sleep(3)
            if status != 200:
                left.append("%d/%s %s" % (kind, entity_id, status))
    step("delete what this run made", not left, left)


def main():
    print("=== the full drive on %s ===" % drive.BASE)
    props = properties()
    drive.login()
    status, tree = api("GET", "/esq-tree?id=1")
    #xxx: only under this office can an account be deleted together with its transactions
    root = next(str(n["entityId"]) for n in json.loads(tree) if n.get("name") == TEST_OFFICE)
    stamp = format(int(time.time()), "x")

    made = []
    try:
        a, b, client = business(made, root, stamp)
        direct_dictionary(props)
        socket(made, root, stamp)
        pacman_itself(props, made, a, stamp)
        move_failed(a, b, root)
        move_refused(props, client, a, b)
        broker_down(props, made, a, client, stamp)
    finally:
        clean(made)

    print()
    print("%d step(s) failed" % len(FAILED))
    sys.exit(1 if FAILED else 0)


if __name__ == "__main__":
    main()
