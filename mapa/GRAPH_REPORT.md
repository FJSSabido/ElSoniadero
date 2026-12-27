# Graph Report - ElSoniadero  (2026-12-27)

## Corpus Check
- cluster-only mode — file stats not available

## Summary
- 383 nodes · 929 edges · 20 communities (5 shown, 15 thin omitted)
- Extraction: 96% EXTRACTED · 4% INFERRED · 0% AMBIGUOUS · INFERRED: 37 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `d4d000a0`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- android.app.Activity
- steps
- Alarm
- MainActivity
- android.content.Context
- RecordActivity
- DreamCard.java
- AlarmService.java
- DreamDetailActivity
- android.net.Uri
- FlowLayout
- DreamShare

## God Nodes (most connected - your core abstractions)
1. `MainActivity` - 26 edges
2. `Ui` - 23 edges
3. `DreamStore` - 21 edges
4. `DreamDetailActivity` - 20 edges
5. `Dream` - 20 edges
6. `RecordActivity` - 18 edges
7. `Sheet` - 17 edges
8. `DreamShare` - 15 edges
9. `ShareProvider` - 13 edges
10. `RingActivity` - 12 edges

## Surprising Connections (you probably didn't know these)
- `MainActivity` --references--> `Alarm`  [EXTRACTED]
  ElSoniadero/app/src/main/java/com/elsonadero/app/MainActivity.java → ElSoniadero/app/src/main/java/com/elsonadero/app/AlarmStore.java
- `MainActivity` --references--> `Dream`  [EXTRACTED]
  ElSoniadero/app/src/main/java/com/elsonadero/app/MainActivity.java → ElSoniadero/app/src/main/java/com/elsonadero/app/DreamStore.java
- `DreamDetailActivity` --references--> `Dream`  [EXTRACTED]
  ElSoniadero/app/src/main/java/com/elsonadero/app/DreamDetailActivity.java → ElSoniadero/app/src/main/java/com/elsonadero/app/DreamStore.java
- `DreamDetailActivity` --references--> `FlowLayout`  [EXTRACTED]
  ElSoniadero/app/src/main/java/com/elsonadero/app/DreamDetailActivity.java → ElSoniadero/app/src/main/java/com/elsonadero/app/FlowLayout.java

## Import Cycles
- None detected.

## Communities (20 total, 15 thin omitted)

### Community 1 - "steps"
Cohesion: 0.06
Nodes (31): defaults, runs-on, steps, run, GH_TOKEN, KEYSTORE_B64, SHA, jobs (+23 more)

### Community 2 - "Alarm"
Cohesion: 0.12
Nodes (5): AlarmReceiver, AlarmScheduler, AlarmStore, Alarm, BootReceiver

### Community 3 - "MainActivity"
Cohesion: 0.10
Nodes (5): MainActivity, AlarmAdapter, DreamAdapter, TextWatcher, GestureDetector.SimpleOnGestureListener

### Community 4 - "android.content.Context"
Cohesion: 0.19
Nodes (3): CalendarLink, DreamStore, Dream

### Community 14 - "DreamShare"
Cohesion: 0.29
Nodes (3): DreamShare, Cancelled, Progress

## Knowledge Gaps
- **15 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MainActivity` connect `MainActivity` to `android.app.Activity`, `Alarm`, `android.content.Context`, `RecordActivity`, `DreamDetailActivity`, `MainActivity.java`?**
  _High betweenness centrality (0.089) - this node is a cross-community bridge._
- **Should `android.app.Activity` be split into smaller, more focused modules?**
  _Cohesion score 0.13691026827012026 - nodes in this community are weakly interconnected._
- **Why does `DreamDetailActivity` connect `DreamDetailActivity` to `android.app.Activity`, `android.content.Context`, `RecordActivity`, `RingActivity.java`, `FlowLayout`?**
  _High betweenness centrality (0.053) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.05873015873015873 - nodes in this community are weakly interconnected._
- **Why does `Dream` connect `android.content.Context` to `android.app.Activity`, `Alarm`, `MainActivity`, `RecordActivity`, `DreamCard.java`, `DreamDetailActivity`, `DreamShare`?**
  _High betweenness centrality (0.047) - this node is a cross-community bridge._
- **Should `Alarm` be split into smaller, more focused modules?**
  _Cohesion score 0.12096774193548387 - nodes in this community are weakly interconnected._
- **Should `MainActivity` be split into smaller, more focused modules?**
  _Cohesion score 0.09879032258064516 - nodes in this community are weakly interconnected._