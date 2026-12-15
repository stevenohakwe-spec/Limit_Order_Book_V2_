# Limit_Order_Book_V2_
# Limit Order Book (LOB)

## Project Overview

A multi-company limit order book simulator designed to model the order management and matching processes used in financial markets. The project focuses on computational efficiency, data structure optimization, object-oriented programming, and price-time priority.

Originally developed in C++ using a linked-list-based architecture, the project is being redesigned in Java using hash maps, direct-indexed arrays, and FIFO queues to reduce computational overhead during order insertion and matching.

## Project Objectives

- Simulate the submission, cancellation, and execution of stock market orders.
- Implement price-time priority and partial order fulfillment.
- Support multiple companies within a centralized order management system.
- Minimize the time complexity of order insertion and retrieval.
- Investigate trade-offs between computational efficiency and memory consumption.
- Compare alternative data structure architectures.

## System Architecture

The Java implementation utilizes several interconnected data structures:

| Data Structure | Purpose |
|---|---|
| HashMap | Company storage and retrieval using stock symbols |
| Arrays | Direct indexing of individual price levels |
| FIFO Queues | Chronological order priority within each price level |
| Classes and Objects | Representation of companies, orders, and price levels |
| Enumerations | Menu navigation and operation selection |

Each company maintains independent buying and selling arrays alongside variables representing the highest bid and lowest ask.

Price levels are initialized dynamically when orders are introduced, reducing unnecessary object allocation.

## Algorithmic Efficiency

Rather than repeatedly sorting orders by price, the redesigned architecture uses integer prices as direct array indices. The matching engine is designed to prioritize the highest available bid and lowest available ask, minimizing unnecessary array traversal.

### Theoretical Time Complexity

| Operation | Time Complexity |
|---|---|
| Company lookup | O(1) average |
| Price level lookup | O(1) |
| Order insertion | O(1) amortized |
| Best price retrieval | O(1) |
| Individual order match (planned) | O(1), excluding price level discovery |
| Next occupied price level discovery | O(p) worst case |

Here, p represents the number of price levels that may need to be traversed.

These complexities represent theoretical architectural performance and have not yet been experimentally benchmarked.

## Implementation History

### Version 1 — C++

- Linked-list-based order management.
- Initial investigation of order priority and data structure selection.
- Foundational limit order book architecture.

### Version 2 — Java

- Object-oriented architecture.
- HashMap-based multi-company management.
- Direct-indexed price levels.
- FIFO order queues.
- Dynamic price level initialization.
- Best bid and ask tracking architecture.
- Reduced dependence on sorting and sequential order traversal.

## Development Progress

- [x] Company registration
- [x] Duplicate company detection
- [x] Multi-company data storage
- [x] Buy order insertion
- [x] Dynamic price level initialization
- [x] Highest bid tracking during insertion
- [ ] Sell order insertion
- [ ] Lowest ask tracking
- [ ] Order cancellation
- [ ] Order book visualization
- [ ] Order matching engine
- [ ] Partial order fulfillment
- [ ] Performance benchmarking
- [ ] Comprehensive input validation

## Potential Future Expansions

- REST API integration
- Remote order submission through a client-server architecture
- SQL database integration for transaction history
- Concurrent order processing
- Cloud deployment
- Graphical user interface
- Memory and execution time benchmarking
- Comparison with alternative data structures

## Technologies and Concepts

- Java
- C++
- Object-Oriented Programming
- Data Structures and Algorithms
- Hash Maps
- Linked Lists
- FIFO Queues
- Time and Space Complexity Analysis
- Financial Market Simulation

## Project Status

Actively under development. This project is intended for educational purposes and experimentation with efficient financial market software architecture. It is not connected to a live financial exchange.
