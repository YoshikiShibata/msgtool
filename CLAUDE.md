# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

MessagingTool is a LAN peer-to-peer chat tool written in Java (originally Java 1.0.2, 1996; lineage goes back to a Mesa/XDE version). Every running instance is both client and server. No external dependencies — only the JDK.

## Build & run

NetBeans Ant project (`build.xml` → `nbproject/build-impl.xml`). Sources target Java 1.8 (`javac.source/target` in `nbproject/project.properties`), source encoding UTF-8.

```sh
ant jar          # compile to build/classes, produce dist/MessagingTool.jar AND dist/MsgSend.jar (via -post-jar)
ant clean-jar    # clean + jar (clean also deletes stray *.class files under src/)
ant msgsend-jar  # same as jar; kept as an explicit target for MsgSend.jar
ant javadoc      # dist/javadoc

java -jar dist/MessagingTool.jar            # Swing UI, client + server
java -jar dist/MessagingTool.jar -awt       # AWT UI instead of Swing
java -jar dist/MessagingTool.jar -client    # client-only: don't bind server sockets
java -jar dist/MsgSend.jar <recipients> <message>   # CLI sender
java -jar dist/MsgSend.jar -m <room> <message>      # CLI post to a meeting room
```

There are no tests (`test/` does not exist) and no linter configured. `ant.result.txt` is a stale log, not a reference.

Only one non-`-client` instance can run per host: startup fails with "already running" if the server ports are taken.

## Architecture

Entry points are in the default package: `src/MessagingTool.java` (GUI app) and `src/MsgSend.java` (CLI that reuses `msgtool.protocol` + `msgtool.db`). Everything else is under `src/msgtool/`.

**Networking (`msgtool.protocol`)** — all protocol classes are singletons (`getInstance()`):
- `MessageProtocol` — TCP server on port `591117 & 0xffff` (= 1293); one-to-one messages.
- `MiscProtocol` — TCP server on port 1294; online checks, command-line messages, misc requests.
- `MBProtocol` — UDP broadcast/datagram transport on port 1293 carrying `MBPDataUnit`s. Incoming units are routed by client type (`MBPClientTypeDef`) to registered `MBPDispatcher`s; `MessagingTool.addDispatchers()` wires `MessageProtocol`, `MiscProtocol` and `MeetingProtocol` (meeting rooms) into it.
- `FTP` — ephemeral-port TCP server used for file transfer (retrieval only).
Protocols notify the UI through listener interfaces (`MessageProtocolListener`, `MiscProtocolListener`, `MeetingListener`, `FTPListener*`), implemented in `msgtool.common` / `msgtool.meeting`.

**Dual UI toolkits** — the GUI is implemented twice, in parallel packages `msgtool.awt` and `msgtool.swing`, with mostly same-named classes (`MainFrame`, `UIFactoryImpl`, `DedicatedUIImpl`, `MeetingRoomUIImpl`, …). Toolkit-neutral interfaces live in `msgtool.ui` (`UIFactory`, `MainUI`, `DedicatedUI`, `MeetingRoomUI`, …) and shared logic in `msgtool` (`MainFrameFeaturesImpl`, `DelivererImpl`) and `msgtool.common`. `-awt` selects the AWT frame; `SwingWrapper.setSwingMode()` records the choice. A UI behavior change usually needs to be made in both `awt/` and `swing/` unless it is Swing-only (e.g. `swing/tools/` sticky notes, `RedStrikeThroughEditorKit`).

**Threading** — startup runs on a thread in `XThreadGroup` (uncaught-exception handling); protocol servers run as daemon threads. All GUI components must be created/touched on the EDT — `MessagingTool.runOnEventThread()` exists because creating frames off-EDT deadlocked (AWT tree lock vs. document read lock). Keep new GUI work on the EDT.

**Persistence (`msgtool.db`)** — singleton DBs (`PropertiesDB`, `AddressDB`, `MeetingRoomDB`, `RecipientHintsDB`, `RecordedMsgHintsDB`) stored as files under `user.home` (paths built by `util.FileUtil`; e.g. `MessagingTool.prop`).

**i18n** — UI strings come from `ResourceBundle` `msgtool.MessageResources` via `util.StringDefs`. `MessageResources_ja.java` must stay ASCII with `\uXXXX` escapes; `MessageResources_ja.txt` is the human-readable UTF-8 source of the same table. When editing Japanese strings, update both.

## Conventions

- Files carry a header (`File: X.java - last edit: <name> <date>`) and a trailing `// LOG` changelog; preserve this style.
- Field naming: `f` prefix for instance fields, `g` for statics, `k` for constants.
- `.editorconfig`: LF line endings.
