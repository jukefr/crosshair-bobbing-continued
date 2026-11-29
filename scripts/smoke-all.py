#!/usr/bin/env python3
"""Install and smoke-test every JAR in gradle/targets.properties.

A row whose ``environment`` is ``server`` gets the strict test: install the real
loader, put the mod JAR and its declared Fabric API dependency in mods/, start a
dedicated server, wait for the starter line and readiness, send stop, and require
a clean exit.

A row whose ``environment`` is ``client`` cannot load on a dedicated server, so
the test launches the client through Gradle (``runClient``) under a virtual
display, waits for the mod's own readiness line in the client log, keeps reading
for a settle window so mixin errors raised while the HUD classes load are still
caught, and then stops the client. There is no clean-exit signal for a client,
so the pass condition is the readiness line plus the absence of a mixin, mod-load
or crash marker; the script says so in the output rather than pretending the two
tests are the same.
"""

import argparse
import json
import os
import re
import select
import shutil
import signal
import subprocess
import sys
import time
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DEFAULT_JAVA = {
    21: "/usr/lib/jvm/java-21-openjdk",
    25: "/usr/lib/jvm/java-25-openjdk",
}
STARTUP = "Crosshair Bobbing Continued loaded"
FABRIC_INSTALLER_URL = "https://meta.fabricmc.net/v2/versions/installer"


def load_properties(path):
    values = {}
    with open(path) as handle:
        for raw in handle:
            line = raw.strip()
            if not line or line.startswith("#"):
                continue
            key, _, value = line.partition("=")
            values[key] = value
    return values


def load_targets():
    values = load_properties(ROOT / "gradle/targets.properties")
    targets = []
    for target_id in values["targets"].split(","):
        target_id = target_id.strip()
        if not target_id:
            continue
        target = {"id": target_id}
        for field in ("loader", "minecraft", "java", "loaderVersion", "apiVersion", "neoVersion"):
            target[field] = values.get(f"{target_id}.{field}")
        target["environment"] = values.get(f"{target_id}.environment", "server")
        targets.append(target)
    return targets


def java_env(java_home):
    env = os.environ.copy()
    env["JAVA_HOME"] = java_home
    env["PATH"] = os.path.join(java_home, "bin") + os.pathsep + env["PATH"]
    return env


def download(url, destination):
    destination = Path(destination)
    if destination.exists():
        return destination
    destination.parent.mkdir(parents=True, exist_ok=True)
    print(f"  downloading {url}", flush=True)
    with urllib.request.urlopen(url, timeout=120) as response, open(destination, "wb") as handle:
        shutil.copyfileobj(response, handle)
    return destination


def run_install(command, env, log):
    log = Path(log)
    with open(log, "ab") as handle:
        return subprocess.run(
            command, env=env, cwd=log.parent,
            stdout=handle, stderr=subprocess.STDOUT, timeout=900,
        ).returncode


def fabric_installer(cache):
    if not (cache / "fabric-installer.jar").exists():
        with urllib.request.urlopen(FABRIC_INSTALLER_URL, timeout=60) as response:
            versions = json.load(response)
        url = next(item["url"] for item in versions if item.get("stable"))
        download(url, cache / "fabric-installer.jar")
    return cache / "fabric-installer.jar"


def fabric_api_jar(cache, version):
    filename = f"fabric-api-{version}.jar"
    return download(
        f"https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/{version}/{filename}",
        cache / filename,
    )


def install_fabric(target, directory, env, cache):
    launch = directory / "fabric-server-launch.jar"
    if not launch.exists():
        log = cache / f"{target['id']}-install.log"
        command = [
            "java", "-jar", str(fabric_installer(cache)), "server",
            "-dir", str(directory),
            "-mcversion", target["minecraft"],
            "-loader", target["loaderVersion"],
            "-downloadMinecraft",
        ]
        code = run_install(command, env, log)
        if code != 0:
            raise RuntimeError(f"Fabric installer failed with {code}; see {log}")
    mods = directory / "mods"
    mods.mkdir(exist_ok=True)
    for old in mods.glob("*.jar"):
        old.unlink()
    shutil.copy(jar_path(target), mods)
    shutil.copy(fabric_api_jar(cache, target["apiVersion"]), mods)
    return ["java", "-Xmx2G", "-jar", "fabric-server-launch.jar", "nogui"]


def install_neoforge(target, directory, env, cache):
    installer = directory / "installer.jar"
    if not installer.exists():
        url = (
            "https://maven.neoforged.net/releases/net/neoforged/neoforge/"
            f"{target['neoVersion']}/neoforge-{target['neoVersion']}-installer.jar"
        )
        download(url, installer)
    if not (directory / "run.sh").exists():
        log = cache / f"{target['id']}-install.log"
        code = run_install(["java", "-jar", str(installer), "--installServer", str(directory)], env, log)
        if code != 0:
            raise RuntimeError(f"NeoForge installer failed with {code}; see {log}")
    mods = directory / "mods"
    mods.mkdir(exist_ok=True)
    for old in mods.glob("*.jar"):
        old.unlink()
    shutil.copy(jar_path(target), mods)
    (directory / "user_jvm_args.txt").write_text("-Xmx2G\n")
    return ["sh", "run.sh", "nogui"]


def jar_path(target):
    properties = load_properties(ROOT / "gradle.properties")
    artifact = properties["mod_artifact"]
    version = properties["mod_version"]
    loader = target["loader"]
    path = (
        ROOT / loader / "targets" / target["id"] / "build" / "libs"
        / f"{artifact}-{loader}-{version}+mc{target['minecraft']}.jar"
    )
    if not path.exists():
        raise RuntimeError(f"missing {path}; run ./gradlew clean build first")
    return path


def run_server(target, directory, command, env, port, timeout):
    process = subprocess.Popen(
        command, cwd=directory, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
        stdin=subprocess.PIPE, text=True, bufsize=1, env=env,
    )
    started = time.time()
    ready = loaded = stopping = saved = stopped = False
    lines = []
    while time.time() - started < timeout:
        readable, _, _ = select.select([process.stdout], [], [], 1)
        if readable:
            line = process.stdout.readline()
            if not line:
                break
            clean = re.sub(r"\x1b\[[0-9;]*m", "", line)
            lines.append(clean)
            if "Done (" in clean:
                ready = True
            if STARTUP in clean:
                loaded = True
            if "Stopping server" in clean:
                stopping = True
            if "All dimensions are saved" in clean or "Saving worlds" in clean:
                saved = True
            if ready and loaded and not stopped:
                process.stdin.write("stop\n")
                process.stdin.flush()
                stopped = True
        if process.poll() is not None:
            break
    if process.poll() is None:
        process.terminate()
    try:
        process.wait(timeout=60)
    except subprocess.TimeoutExpired:
        process.kill()
        process.wait()
    return ready and loaded and stopping and saved and process.returncode == 0, lines, process.returncode


CLIENT_CRASH_MARKERS = (
    "Mixin apply failed",
    "InvalidInjectionException",
    "InjectionError",
    "Failed to load mod",
    "A crash report",
    "Crash report saved",
    "Fatal error",
    "Unable to launch",
)


def run_client(target, env, timeout, settle):
    """Start the client through Gradle and stop it once the mod line has settled.

    ``settle`` is the number of seconds to keep reading the log after the
    readiness line. The mod logs during client init, before the HUD classes it
    mixes into are loaded, so stopping on the first matching line would miss a
    mixin failure that happens a moment later.

    A client has no clean shutdown we can trigger from outside, so this returns
    the same tuple shape as run_server with `stopping` meaning "the readiness
    line was seen and nothing crashed", and the exit code is whatever the
    terminated Gradle process produced (never 0).
    """
    directory = ROOT / target["loader"] / "targets" / target["id"]
    log_path = directory / "run" / "logs" / "latest.log"
    if log_path.exists():
        log_path.unlink()
    # A crash that happens before the game opens a window sometimes only writes a crash report,
    # not a line this script's markers would match, so a new report file is a failure too.
    crash_dir = directory / "run" / "crash-reports"
    reports_before = set(crash_dir.glob("*.txt")) if crash_dir.is_dir() else set()
    command = [str(ROOT / "gradlew"), f":{target['loader']}:{target['id']}:runClient",
               "--console=plain", "-q"]
    display = None
    if shutil.which("xvfb-run"):
        # Software rendering on a virtual display keeps the run off the desktop.
        command = ["xvfb-run", "-a", "-s", "-screen 0 1280x720x24"] + command
        display = "xvfb"
    started = time.time()
    process = subprocess.Popen(
        command, cwd=ROOT, env=env, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
        text=True, bufsize=1, start_new_session=True,
    )
    loaded = crashed = False
    lines = []
    settle_deadline = None
    while time.time() - started < timeout:
        if process.poll() is not None and not log_path.exists():
            break
        if log_path.exists():
            try:
                text = log_path.read_text(errors="replace")
            except OSError:
                text = ""
            fresh = text[len("".join(lines)):] if text.startswith("".join(lines)) else text
            for raw in fresh.splitlines(keepends=True):
                clean = re.sub(r"\x1b\[[0-9;]*m", "", raw)
                lines.append(clean)
                if STARTUP in clean:
                    loaded = True
                if any(marker in clean for marker in CLIENT_CRASH_MARKERS):
                    crashed = True
        if not crashed and crash_dir.is_dir():
            if any(path not in reports_before for path in crash_dir.glob("*.txt")):
                crashed = True
        if crashed:
            break
        if loaded:
            if settle_deadline is None:
                settle_deadline = time.time() + settle
            elif time.time() >= settle_deadline:
                break
        time.sleep(1)
    try:
        os.killpg(os.getpgid(process.pid), signal.SIGTERM)
    except (ProcessLookupError, PermissionError):
        pass
    try:
        process.wait(timeout=120)
    except subprocess.TimeoutExpired:
        try:
            os.killpg(os.getpgid(process.pid), signal.SIGKILL)
        except (ProcessLookupError, PermissionError):
            pass
        process.wait()
    return loaded and not crashed, lines, process.returncode, display


def write_server_files(directory, port):
    (directory / "eula.txt").write_text("eula=true\n")
    (directory / "server.properties").write_text(
        "online-mode=false\n"
        f"server-port={port}\n"
        "server-ip=127.0.0.1\n"
        "white-list=false\n"
        "max-players=2\n"
        "motd=Hearth smoke test\n"
        "level-type=flat\n"
        "level-name=world\n"
        "view-distance=4\n"
        "simulation-distance=4\n"
        "sync-chunk-writes=false\n"
        "enable-command-block=false\n"
        "spawn-protection=0\n"
        "network-compression-threshold=-1\n"
    )


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("only", nargs="*", help="target ids to test; default is every row")
    parser.add_argument("--work-dir", default="/tmp/hearth-smoke")
    parser.add_argument("--java-21", default=DEFAULT_JAVA[21])
    parser.add_argument("--java-25", default=DEFAULT_JAVA[25])
    parser.add_argument("--port", type=int, default=25600)
    parser.add_argument("--timeout", type=int, default=300)
    parser.add_argument("--client-timeout", type=int, default=600)
    parser.add_argument(
        "--client-settle", type=int, default=25,
        help="seconds to keep reading the client log after the readiness line",
    )
    args = parser.parse_args()

    java_homes = {21: args.java_21, 25: args.java_25}
    for version, home in java_homes.items():
        if not Path(home, "bin", "java").exists():
            parser.error(f"Java {version} not found at {home}")

    work = Path(args.work_dir)
    cache = work / "_cache"
    cache.mkdir(parents=True, exist_ok=True)

    selected = set(args.only)
    failures = 0
    for target in load_targets():
        if selected and target["id"] not in selected:
            continue
        directory = work / target["id"]
        directory.mkdir(parents=True, exist_ok=True)
        env = java_env(java_homes[int(target["java"])])
        print(f"=== {target['id']} ({target['loader']} {target['minecraft']} {target['environment']})", flush=True)
        if target["environment"] == "client":
            jar_path(target)  # the build must have produced an installable JAR
            # Gradle itself runs on 25 even for the rows that compile to and launch on 21:
            # Loom 1.19.4 refuses to run on an older JVM, and each row's toolchain decides
            # which JVM the game process gets.
            env["JAVA_HOME"] = java_homes[25]
            env["PATH"] = os.path.join(java_homes[25], "bin") + os.pathsep + env["PATH"]
            ok, lines, code, display = run_client(target, env, args.client_timeout, args.client_settle)
            log = cache / f"{target['id']}-run.log"
            log.write_text("".join(lines))
            print(
                f"=== {target['id']}: {'PASS' if ok else 'FAIL'} client={display or 'display'} "
                f"settle={args.client_settle}s exit={code} log={log}",
                flush=True,
            )
            if not ok:
                failures += 1
                for line in lines[-40:]:
                    print(line, end="")
            continue
        if target["loader"] == "fabric":
            command = install_fabric(target, directory, env, cache)
        else:
            command = install_neoforge(target, directory, env, cache)
        write_server_files(directory, args.port)
        ok, lines, code = run_server(
            target, directory, command, env, args.port, args.timeout
        )
        log = cache / f"{target['id']}-run.log"
        log.write_text("".join(lines))
        print(f"=== {target['id']}: {'PASS' if ok else 'FAIL'} exit={code} log={log}", flush=True)
        if not ok:
            failures += 1
            for line in lines[-40:]:
                print(line, end="")
    return 1 if failures else 0


if __name__ == "__main__":
    sys.exit(main())
