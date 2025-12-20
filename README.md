# Sliding Window Metrics Processor

## Overview
This project implements a **sliding window metrics processor**. It calculates various metrics (MAX, MIN, AVG, COUNT, EWMA) over time-based windows for multiple keys. The system supports **overlapping windows** and handles late or out-of-order events based on a configurable allowed delay.

The processor is useful for scenarios like:
- Real-time monitoring of sensor or application metrics
- Streaming analytics
- Event-driven systems requiring rolling metric calculations

---

## Features
- **Sliding Windows**: Compute metrics over overlapping time windows.
- **Tumbling Windows**: Compute metrics over separated windows.
- **Multi-Key Support**: Each key is processed independently.
- **Metrics Computed**:
    - `MAX` – Maximum value in the window
    - `MIN` – Minimum value in the window
    - `AVG` – Average of values in the window
    - `COUNT` – Number of events in the window
    - `EWMA` – Exponentially Weighted Moving Average
- **Late Event Handling**: Events arriving after the allowed delay are ignored.

---
## 🔧 Architecture
1. **Event Stream** → Events are ingested per key.
2. **Window Assignment** → Each event is assigned to one or more windows based on timestamp.
3. **Metric Computation** → Calculates `MAX`, `MIN`, `AVG`, `COUNT`, and `EWMA` for each window.
4. **Late Event Handling** → Events beyond allowed delay are dropped to prevent data inconsistency.
5. **Result Storage** → Computed metrics are stored per window for downstream processing or reporting.

---
