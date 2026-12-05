Tema 1 APD - Black Friday Commands Manager
==========================================
 
> Ursescu Sebastian - 334CA : 2026-2027
 
# Table of Contents
 
- [General Overview](#general-overview)
  - [Synchronization](#synchronization)
- [Workers](#workers)
  - [Order Agent - Level 1 Worker](#order-agent-level-1-worker)
    - [Wave Processing](#wave-processing)
  - [Warehouse Agent - Level 2 Worker](#warehouse-agent-level-2-worker)
  - [Courier Agent - Level 3 Worker](#courier-agent-level-3-worker)
- [Loading Ramp](#loading-ramp)
- [Report](#report)
- [Miscellaneous](#miscellaneous)
  - [I/O](#io)
    - [InputFile](#inputfile)
    - [OutputFile](#outputfile)
  - [Thread Payload](#thread-payload)
  - [Stats](#stats)
  - [Buffer](#buffer)
 
# General Overview
 
The program creates `3 * P` threads at start, P for [Order Agent](#order-agent-level-1-worker), P for [Warehouse Agent](#warehouse-agent-level-2-worker) and P for [Courier Agent](#courier-agent-level-3-worker). All of them are started once and reused for the three waves.
 
Main only handles the arguments, prepares the [Thread Payloads](#thread-payload), starts the threads, joins them and closes the files.
 
Main also counts the `N` number of lines in `orders.txt` once, for start-end calculations. I'm sure there is a better way to handle the file size without this, even hinted in the forums, but I couldn't find it. The staff confirmed on the forum that this approach is accepted.
 
Orders are delivered in three waves: `EXPRESS` -> `STANDARD` -> `ECONOMY`. Every line is written to its output file right after the shipment happens, so the order of the waves comes from the real execution and nothing is kept to be written later.
 
Data flow: [Order Agents](#order-agent-level-1-worker) -> [Buffer](#buffer) -> [Warehouse Agents](#warehouse-agent-level-2-worker) -> [Loading Ramp](#loading-ramp) -> [Courier Agents](#courier-agent-level-3-worker).
 
## Synchronization
 
[OutputFile](#outputfile) has synchronized methods, so only one thread writes a line at a time. [Stats](#stats) keeps the per-tier counters (orders, products, trips) in static synchronized methods. All waiting is blocking, there is no busy waiting.
 
# Workers
 
Each thread spawn corresponds to a specific worker.
 
## Order Agent - Level 1 Worker
 
Each agent is responsible for reading its share of the orders in `orders.txt`. The range of lines of each agent is computed in the [Thread Payload](#thread-payload). Due to the way [InputFiles](#inputfile) are implemented, the reader must read the lines until the `end` of the work range, skipping the ones that are not corresponding to current agent.
 
After reading its part, process the current wave with [processWave](#wave-processing). All agents are supposed to wait for each other to finish the current wave before moving on to the next one.
 
A barrier ([ThreadPayload.barrier](#thread-payload)) is used for wave synchronization between agents.
 
The [LoadingRamp](#loading-ramp) must know when a wave ends. Here, one agent must tell it that it is done. The thread of `id == 0` is assigned for this job. The barrier is used twice per wave: the first time to be sure that all the products of the wave are on the ramp, so the agent of `id == 0` can call `endWave`, and the second time to hold the other agents until the ramp is empty. Agents without orders in a wave also reach both barriers.
 
After all the waves are processed, the thread of `id == 0` is responsible for closing the [LoadingRamp](#loading-ramp), signalling the writing of the [Report](#report) and the writing of stats.
Also, `POISON` is put inside the buffer after all waves are done, to signal the [Warehouse Agents](#warehouse-agent-level-2-worker) to stop execution.
 
This agent works with the `OrderItem` class.
 
### Wave Processing
 
To process a wave, all the items of an agent are stored in a list, as well as `OrderHandlers` for each item (see `OrderHandler.java`). Each item is then searched inside the shared `order_products_list` and put inside the [Buffer](#buffer) to be handled by a [Warehouse Agent](#warehouse-agent-level-2-worker).
 
`OrderHandlers` are responsible for knowing when the corresponding item is shipped so the orders output can be written. It knows the amount of items, and waits for the items to be done via synchronized function `awaitAll` that is using `wait()`.
 
The synchronized function `productDone()` decreases the internal amount and notifies all the threads.
 
## Warehouse Agent - Level 2 Worker
 
The job of each agent is to take from the shared [Buffer](#buffer), print it to `order_products_out.txt`, put it on the [Ramp](#loading-ramp) and add the item as shipped.
Also, signal that this task is done with `productDone()` (see [Wave Processing](#wave-processing)).
 
If the [Ramp](#loading-ramp) is full, wait for it to clear. The [Ramp](#loading-ramp) is responsible for waiting (no busy-waiting).
 
An agent does not check whether a product was already shipped or not. It receives some tasks, and executes them.
 
Each agent has a space to put tasks as shipped for the [Report task](#report). No need to fight with other agents over the same space.
 
## Courier Agent - Level 3 Worker
 
The agent is responsible with getting batches off the ramp. The [Ramp](#loading-ramp) handles almost everything, even waiting for items to be added if the wave is not ending to create a full batch, leaving this agent to just call the method `getBatch()` and see if it's null or not, when the ramp is closed.
 
# Loading Ramp
 
The ramp is a monitor (synchronized, wait/notifyAll) with a list of products, capacity 20, batch size 10 and two flags: `wave_ending` and `closed`.
 
Brief explanation of methods:
 
- `put`: waits while the ramp holds 20 products, adds the product, wakes the others
- `getBatch`: waits until there are at least 10 products, or, if the wave is ending, at least one. It removes `min(10, size)` products and counts one trip for the tier of the batch, all under the same lock. Returns `null` when the ramp is closed and nothing can be taken.
- `endWave`: sets `wave_ending` flag, wakes the couriers so they take the remainder, waits until the ramp is empty and clears the flag
- `close`: sets closed and wakes everyone, so the couriers exit
- `canTakeBatch`: internal method to check if a batch can be taken
 
The ramp is empty at the end of every wave, so a trip never mixes products from different waves. During a wave only full batches leave, and the remainder leaves in one partial trip at the end.
 
# Report
 
During delivery the [Warehouse Agents](#warehouse-agent-level-2-worker) only record the ids of the shipped products in their own lists. After the `ECONOMY` wave, agent of `id == 0` creates a `ForkJoinPool` with the extended constructor and maximumPoolSize = P,
so the pool never has more than P threads.
 
`CountTask` (see `CountTask.java`) works on the list of lists: a range with a single list is counted with a loop, otherwise it is split in two, both halves are forked, joined, and their maps are merged. The result is sorted sequentially, and the first 5 entries are written to `raport_out.txt`.
 
# Miscellaneous
 
## I/O
 
### InputFile
 
A helper class with static methods that catch the `IOException` inside, so the callers stay clean. Every call opens its own reader, so there is no shared reader and nothing to synchronize.
 
- `readLines`: reads all the non-empty lines of a file. Main uses it once for `order_products.txt`, which becomes the shared read-only `order_products_list`.
- `countLines`: counts the non-empty lines of a file. Main uses it once to get `N` for `orders.txt`.
- `readRange`: skips the first `start` lines and reads the lines up to `end`. Each [Order Agent](#order-agent-level-1-worker) calls it with its own range. Because of the skipping, every agent reads the file from the beginning, so the last one reads all of it. This is redundant, but the I/O optimizations are optional.
 
### OutputFile
 
A wrapper over a `BufferedWriter`, with one object for each output file (`orders_out.txt`, `order_products_out.txt`, `stats_out.txt` and `raport_out.txt`), shared by all the threads that write to it. `writeLine` and `close` are synchronized, so two lines never get mixed. Each line ends with `\n` and no BOM is written, like in the reference files. The data stays in the writer's buffer until the file is closed, so main closes all the files only after every thread was joined.
 
## Thread Payload
 
Holds what all the threads need. The static fields are set in main before any thread starts and are shared: the input folder and file, the four [OutputFiles](#outputfile), the [Buffer](#buffer), the [Loading Ramp](#loading-ramp), the barrier, `P`, `N`, the shared `order_products_list` and `shipped`, the list of lists used by the [Report](#report) (one list for each [Warehouse Agent](#warehouse-agent-level-2-worker)). After the start they are only read, and every mutable shared object protects itself (synchronized methods, blocking queue, barrier) or is touched by a single thread.
 
Each object also stores the thread `id` and its work range of `orders.txt`, computed with `start = id * N / P` and `end = min((id + 1) * N / P, N)`. The ranges are contiguous, differ by at most one order and cover each line exactly once, so every order is processed by exactly one agent.
 
## Stats
 
Three arrays indexed by the tier (`EXPRESS`, `STANDARD`, `ECONOMY`): number of orders, number of products and number of trips. All methods are static and synchronized, so they share one lock and no update is lost.
 
- `addOrder`: called by the [Order Agent](#order-agent-level-1-worker) after the line of an order was written. Adds one order and its product count to the tier.
- `addTrip`: called by the [Loading Ramp](#loading-ramp) when a batch is taken. A batch never mixes waves, so the tier of its first product is the tier of the trip.
- `toLine`: builds the `TIER,orders,products,trips` line. After the last wave, the agent of `id == 0` writes the three lines in tier order. The counters are final by then, because the last trips are counted before `endWave` returns.
 
## Buffer
 
A thin wrapper over an `ArrayBlockingQueue<PackageTask>` with capacity 1024, used as the work queue between the [Order Agents](#order-agent-level-1-worker) (producers) and the [Warehouse Agents](#warehouse-agent-level-2-worker) (consumers). `put` blocks when the queue is full and `get` blocks when it is empty, so there is no busy waiting. The wrapper catches the `InterruptedException`, so the callers don't have to.
 
The workers are stopped with a poison pill: a special `PackageTask.POISON` object. Each order agent puts one after its last wave, and each warehouse agent stops when it takes one. With P agents and P warehouse agents, every warehouse agent gets exactly one.
 
