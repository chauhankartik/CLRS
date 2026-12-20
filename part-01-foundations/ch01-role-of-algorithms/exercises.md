# Chapter 1 — Exercises & Problems

> All numeric results are verified by [Chapter01Analysis.java](Chapter01Analysis.java).  
> Convention: $\lg n = \log_2 n$.

---

## Exercises 1.1

### 1.1-1
> Describe your own real-world example that requires sorting. Describe one that requires finding the convex hull.

- **Sorting**: Ordering bank transactions chronologically (or by amount) to generate a monthly statement and detect duplicate/suspicious charges.
- **Convex hull**: Given GPS coordinates of a fleet of wildlife sightings (or cellular towers), computing the smallest convex boundary polygon enclosing all points to estimate a territory's perimeter or coverage footprint.

### 1.1-2
> Other than speed, what other measures of efficiency might you need to consider in a real-world setting?

- **Memory / space usage** (critical on embedded devices, mobile apps, and massive datasets).
- **Energy / power consumption** (battery life on phones/IoT, cooling costs in data centers).
- **Network bandwidth & latency** (distributed systems and web APIs).
- **Disk / cache I/O** (database queries and external-memory algorithms).
- **Throughput vs. tail latency** (e.g., p99 response time under heavy load).
- **Engineering/maintainability cost** (simplicity, determinism, worst-case predictability).

### 1.1-3
> Select a data structure that you have seen, and discuss its strengths and limitations.

**Hash table** (preview of Ch 11):
- *Strengths*: Expected $O(1)$ lookup, insertion, and deletion by key; simple API for maps/sets.
- *Limitations*: Does not maintain keys in sorted order (poor for range queries, predecessor/successor, or ordered iteration); worst-case lookup can degrade to $O(n)$ with bad hashing/collisions; resizing causes occasional latency spikes; extra memory overhead for load factor.

*(Other great examples: dynamic array, linked list, balanced BST, heap.)*

### 1.1-4
> How are the shortest-path and traveling-salesperson problems given above similar? How are they different?

- **Similarities**: Both operate on weighted graphs (locations/cities and distances/costs) and seek a minimum-cost route.
- **Differences**:
  - **Shortest-path** finds the minimum-cost path between *two* given vertices (no requirement to visit all vertices). It has efficient polynomial-time algorithms (e.g., Dijkstra, Bellman-Ford — Ch 22).
  - **Traveling-salesperson (TSP)** must visit *every* vertex once and return to the start with minimum total cost. It is **NP-complete** (Ch 34) — no polynomial-time exact algorithm is known.

### 1.1-5
> Suggest a real-world problem in which only the best solution will do. Then come up with one in which a solution that is "approximately" the best is good enough.

- **Exact best required**: Sorting a ledger/payroll by exact amount or computing the exact balance/tax owed; checking cryptographic signature validity; finding the exact winning move in a strict tie-breaking auction.
- **Approximate is good enough**: Route planning for delivery trucks (TSP) where a route within 1–5% of optimal saves huge compute time; image/video compression; music/movie recommendations.

### 1.1-6
> Describe a real-world problem in which sometimes the entire input is available before you need to solve the problem, and sometimes it is not.

**Package/ride dispatch or scheduling** (preview of **Online Algorithms**, Ch 27):
- *Offline*: A shipping warehouse receives all next-day delivery orders by midnight before planning truck routes and loading sequences.
- *Online*: A ride-hailing or emergency ambulance system receives requests continuously in real time and must assign drivers immediately without knowing future requests.

*(Other examples: paging/caching, bin packing, stock/currency trading, compiler register allocation vs. JIT.)*

---

## Exercises 1.2

### 1.2-1
> Give an example of an application that requires algorithmic content at the application level, and discuss the function of the algorithms involved.

**Navigation / Maps application (e.g., Google Maps)**:
- **Graph shortest-path algorithms** (variants of Dijkstra / A* / contraction hierarchies) compute fastest routes across millions of road segments with live traffic weights.
- **Spatial indexing** (R-trees / quadtrees / geohashing) quickly finds nearby restaurants, intersections, and map tiles.
- **ETA prediction & routing updates** dynamically re-route when congestion changes.

### 1.2-2
> Insertion sort runs in $8n^2$ steps and merge sort runs in $64n \lg n$ steps on the same machine. For which values of $n$ does insertion sort beat merge sort?

We solve:
$$8n^2 < 64n \lg n$$

For $n \ge 1$, divide both sides by $8n$:
$$n < 8 \lg n \iff \frac{n}{8} < \lg n \iff 2^{n/8} < n$$

Checking boundary integers:
- $n = 1$: $8(1)^2 = 8 > 0 = 64(1)\lg 1$ (merge sort has fewer steps under the strict formula).
- $n = 2$: $8(2)^2 = 32 < 128 = 64(2)\lg 2$ (insertion sort is faster).
- $n = 43$: $8(43)^2 = 14{,}792 < 14{,}933.08 \approx 64(43)\lg 43$ (insertion sort is faster).
- $n = 44$: $8(44)^2 = 15{,}488 > 15{,}373.76 \approx 64(44)\lg 44$ (merge sort is faster).

**Answer**: Insertion sort beats merge sort for **$2 \le n \le 43$**.

### 1.2-3
> What is the smallest value of $n$ such that an algorithm running in $100n^2$ runs faster than an algorithm running in $2^n$ on the same machine?

We seek the smallest positive integer $n$ satisfying:
$$100n^2 < 2^n$$

Checking boundary values:
- $n = 14$: $100 \times 14^2 = 19{,}600 > 16{,}384 = 2^{14}$.
- $n = 15$: $100 \times 15^2 = 22{,}500 < 32{,}768 = 2^{15}$.

**Answer**: **$n = 15$**.

---

## Problem 1-1: Comparison of Running Times

For each function $f(n)$ and time $t$ (assuming each operation takes $1\ \mu\text{s} = 10^{-6}\text{ s}$), determine the **largest integer size $n$** of a problem solvable in time $t$.

Conventions used in [Chapter01Analysis.java](Chapter01Analysis.java):
- $1\text{ min} = 60\text{ s}$, $1\text{ hour} = 3{,}600\text{ s}$, $1\text{ day} = 86{,}400\text{ s}$
- $1\text{ month} = 30\text{ days} = 2{,}592{,}000\text{ s}$
- $1\text{ year} = 365\text{ days} = 31{,}536{,}000\text{ s}$
- $1\text{ century} = 100 \times 365\text{ days} = 3{,}153{,}600{,}000\text{ s}$ (ignoring leap years)

| $f(n)$ | 1 second ($10^6\ \mu\text{s}$) | 1 minute ($6\times 10^7$) | 1 hour ($3.6\times 10^9$) | 1 day ($8.64\times 10^{10}$) | 1 month ($2.592\times 10^{12}$) | 1 year ($3.154\times 10^{13}$) | 1 century ($3.154\times 10^{15}$) |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| $\lg n$ | $2^{10^6}$ | $2^{6.00\times 10^7}$ | $2^{3.60\times 10^9}$ | $2^{8.64\times 10^{10}}$ | $2^{2.592\times 10^{12}}$ | $2^{3.154\times 10^{13}}$ | $2^{3.154\times 10^{15}}$ |
| $\sqrt{n}$ | $1.00\times 10^{12}$ | $3.60\times 10^{15}$ | $1.30\times 10^{19}$ | $7.46\times 10^{21}$ | $6.72\times 10^{24}$ | $9.95\times 10^{26}$ | $9.95\times 10^{30}$ |
| $n$ | $1{,}000{,}000$ | $6.000\times 10^7$ | $3.600\times 10^9$ | $8.640\times 10^{10}$ | $2.592\times 10^{12}$ | $3.154\times 10^{13}$ | $3.154\times 10^{15}$ |
| $n \lg n$ | $62{,}746$ | $2{,}801{,}417$ | $133{,}378{,}058$ | $2{,}755{,}147{,}513$ | $71{,}870{,}856{,}404$ | $797{,}633{,}893{,}349$ | $68{,}610{,}956{,}750{,}570$ |
| $n^2$ | $1{,}000$ | $7{,}745$ | $60{,}000$ | $293{,}938$ | $1{,}609{,}968$ | $5{,}615{,}692$ | $56{,}156{,}922$ |
| $n^3$ | $100$ | $391$ | $1{,}532$ | $4{,}420$ | $13{,}736$ | $31{,}593$ | $146{,}645$ |
| $2^n$ | $19$ | $25$ | $31$ | $36$ | $41$ | $44$ | $51$ |
| $n!$ | $9$ | $11$ | $12$ | $13$ | $15$ | $16$ | $17$ |

**Insight**: Waiting a full **century** instead of **1 second** increases the solvable input size:
- For $n$: by $3.15 \times 10^9\times$
- For $n^2$: by $56{,}157\times$
- For $n^3$: by $1{,}466\times$
- For $2^n$: by only **+32** elements!
- For $n!$: by only **+8** elements!
