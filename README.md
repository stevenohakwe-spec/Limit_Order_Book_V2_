
# Multi-Company Limit Order Book & Matching Engine

**Version 2.0 — Java Backend Prototype**

## Project Overview

A Java-based multi-company limit order book and matching engine designed to simulate the fundamental order processing mechanisms of a financial exchange.

The project emphasizes algorithmic efficiency, price-time priority, memory management, and scalable data structures. It supports multiple independent company order books, buy and sell order submission, lazy order cancellation, partial order fulfillment, and automated best-price recalculation.

The long-term objective is to develop this backend into a full-stack financial trading simulator with a web-based trading interface, user authentication, persistent transaction storage, and real-time order book updates.

## Current Features

- Multi-company order book management
- Dynamic company registration
- Buy and sell order submission
- Unique order ID validation
- Direct price-to-array indexing
- FIFO order queues at each price level
- Price-time priority matching
- Lazy order cancellation
- Partial and complete order fulfillment
- Single-match and repeated-matching modes
- Automatic highest bid and lowest ask recalculation
- Dynamic price-level initialization and cleanup
- Company-specific order book visualization
- Input validation for prices, quantities, and company symbols

## System Architecture

The matching engine uses a combination of HashMaps, arrays, queues, and object references to minimize unnecessary searches and sorting operations.

```text
Company HashMap
│
├── Company A
│   ├── Buy Price-Level Array
│   │   ├── Price Level → FIFO Order Queue
│   │   └── Price Level → FIFO Order Queue
│   │
│   ├── Sell Price-Level Array
│   │   ├── Price Level → FIFO Order Queue
│   │   └── Price Level → FIFO Order Queue
│   │
│   ├── Highest Bid
│   └── Lowest Ask
│
└── Company B
    └── Independent Order Book

Global Order ID HashMap
└── Order ID → Order Object Reference
```

### Data Structures

| Data Structure | Purpose |
|---|---|
| HashMap<String, Company> | Company registration and lookup |
| HashMap<Integer, Order> | Direct order lookup and cancellation |
| PriceLevel[] | Direct access to individual price levels |
| Queue<Order> | FIFO order processing |
| ArrayDeque | Efficient queue insertion and removal |
| Order object references | Shared access to order information |

## Matching Engine

The matching engine operates according to price-time priority.

Buy orders are prioritized from highest to lowest price, while sell orders are prioritized from lowest to highest price. Orders submitted at identical prices are processed in FIFO order.

A match is possible when:

```java
company.highestBid >= company.lowestAsk
```

The matched quantity is determined by the smaller quantity of the two participating orders:

```java
int matchedQuantity = Math.min(
    buyer.quantity,
    seller.quantity
);

buyer.quantity -= matchedQuantity;
seller.quantity -= matchedQuantity;
```

Fully fulfilled orders are removed from their respective queues and the global order lookup HashMap. Partially fulfilled orders retain their remaining quantity and queue position.

When a price level becomes empty, its array reference is set to null, allowing the associated object to become eligible for garbage collection.

The matching engine then recalculates the next available highest bid or lowest ask.

## Order Cancellation

The system implements lazy deletion to avoid searching through individual order queues during cancellation.

Orders are retrieved directly through their unique IDs:

```java
Order order = allOrders.get(orderID);
order.isActive = false;
```

Cancelled orders remain temporarily stored within their queues but are marked as inactive.

During price-level maintenance, inactive orders reaching the front of a queue are physically removed from both the queue and the global order lookup HashMap.

This approach provides average constant-time logical cancellation while deferring physical removal until necessary.

## Computational Complexity

| Operation | Time Complexity |
|---|---|
| Company lookup | O(1) average |
| Order ID lookup | O(1) average |
| Order insertion | O(1) amortized average |
| Logical order cancellation | O(1) average |
| Price-level access | O(1) |
| Queue head retrieval | O(1) |
| Matched quantity calculation | O(1) |
| Fulfilled order removal | O(1) average |
| Cached best-price retrieval | O(1) |
| Best-price recalculation | O(g + c) |
| Multiple order matches | O(k + g + c) |

Where:

- g represents the number of price indices examined.
- c represents the number of cancelled orders discarded.
- k represents the number of individual matches performed.

Individual matches can be processed in average constant time when no additional price-level traversal or cancelled-order cleanup is required.

These complexities represent theoretical algorithmic performance. Throughput and latency benchmarks are planned for future iterations.

## Memory Management

The current implementation uses direct price indexing, where an order's integer price corresponds directly to its position within a price-level array.

```java
company.buyOrders[order.price]
company.sellOrders[order.price]
```

This eliminates the need for sorting algorithms or additional price-to-index lookups.

Price-level objects are initialized only when an order is submitted at a previously unoccupied price.

```java
if (company.buyOrders[order.price] == null)
{
    company.buyOrders[order.price] = new PriceLevel();
}
```

Empty price levels are subsequently released by assigning null to their corresponding array slots.

The primary architectural tradeoff is the allocation of fixed-size reference arrays in exchange for constant-time price-level access and simplified price traversal.

Alternative architectures, including sparse HashMap-based indexing, were explored during development.

## Example Order Book

```text
AVAILABLE COMPANIES:

Apple Inc. - AAPL
Microsoft Corporation - MSFT

BUY ORDERS:

ID: 101 | Price: $105 | Quantity: 20
ID: 102 | Price: $105 | Quantity: 15
ID: 103 | Price: $103 | Quantity: 50

SELL ORDERS:

ID: 104 | Price: $106 | Quantity: 10
ID: 105 | Price: $107 | Quantity: 25
ID: 106 | Price: $110 | Quantity: 30
```

## Version History

### V1.0 — C++ Architectural Prototype

The original implementation explored fundamental order book concepts using C++.

- Doubly linked lists
- Pointer-based order management
- Dynamic memory allocation
- Order insertion and removal logic
- Initial exploration of price-level structures

This version served as an architectural proof of concept.

### V2.0 — Java Matching Engine Prototype

The second iteration introduced a redesigned architecture focused on efficient order access, multi-company support, and matching functionality.

- Object-oriented Java implementation
- HashMap-based company and order lookup
- Direct-indexed price-level arrays
- FIFO order queues
- Lazy deletion
- Partial order fulfillment
- Best-price tracking
- Price-level cleanup
- Single and repeated matching modes

## Running the Program

### Requirements

- Java Development Kit (JDK 8 or newer)
- Java-compatible IDE or command-line environment

Compile:

```bash
javac Main.java
```

Run:

```bash
java Main
```

### Main Menu

```text
1. Add Order
2. Add Company
3. Remove Order
4. Display Order Book
5. Match
6. Exit Limit Order Book
```

## Current Limitations

- Fixed-size price-level arrays
- Whole-dollar integer pricing
- Console-based user interface
- Manually initiated matching
- Single-threaded execution
- In-memory order storage
- No persistent trade history
- Execution-price policy still under development
- Comprehensive correctness testing and performance benchmarking pending

## Development Roadmap

### Backend Refinement

- [ ] Comprehensive edge-case testing
- [ ] Automated unit testing
- [ ] Trade execution-price determination
- [ ] Integer-cent pricing
- [ ] Separation of business logic from console input
- [ ] Automated continuous matching
- [ ] Throughput and latency benchmarking
- [ ] Memory consumption analysis

### API and Network Integration

- [ ] Spring Boot integration
- [ ] REST API development
- [ ] JSON-based order submission
- [ ] Remote client connectivity
- [ ] WebSocket-based order book updates
- [ ] Concurrent request handling

### Full-Stack Trading Simulator

- [ ] TypeScript frontend
- [ ] React-based trading dashboard
- [ ] Interactive order book visualization
- [ ] User registration and authentication
- [ ] Simulated account balances
- [ ] Portfolio management
- [ ] SQL database integration
- [ ] Persistent transaction history
- [ ] Cloud deployment

### Long-Term Performance Optimization

- [ ] Alternative price-level architecture benchmarking
- [ ] Parallel processing across independent company order books
- [ ] Memory layout optimization
- [ ] High-throughput order processing
- [ ] Potential optimized C++ matching engine implementation

## Technical Concepts Demonstrated

- Object-oriented programming
- Data structures and algorithms
- Algorithmic complexity analysis
- Hash-based indexing
- Direct addressing
- FIFO queue management
- Object reference manipulation
- Lazy deletion
- Dynamic object allocation
- Memory-performance tradeoffs
- Financial market microstructure
- Matching engine architecture
- Software scalability

## Project Status

**V2.0 — Functional Matching Engine Prototype**

The core order management and matching architecture has been implemented. Further development will focus on correctness testing, backend refinement, performance evaluation, and full-stack integration.

This project is intended for educational and software engineering development purposes and is not designed for live financial trading.
