# Smart City Navigation: design and plan

**Goal:** a console application that finds the shortest route in a city (Project 1).

## Approaches considered
- **Rebuild the algs4 graph after a road change (chosen).** Our own ordered table of roads is
  the source of truth. Simple, and it keeps using `EdgeWeightedDigraph`. The rebuild costs O(V + E log E).
- **Own mutable adjacency structure.** Cheaper removal, but it replaces the required library class.

## Decisions
- Own implementations: `IndexMinHeap` and `DijkstraShortestPaths`. algs4 `DijkstraSP` only checks them.
- BFS uses `BreadthFirstDirectedPaths`: the brief names `BreadthFirstPaths`, but that class takes an
  undirected `Graph` and would drive the wrong way down one-way roads.
- A two-way street is two directed roads. At most one road exists per direction between two places.
- Distances are positive, finite kilometres. Names are case-insensitive and contain no commas.
- A failed file load leaves the current map untouched.
- Out of scope: GUI, live traffic, saving edits made in the menu.

## Steps
1. Heap and Dijkstra, checked against algs4 on random graphs
2. City map, file format, sample data, generator
3. Menu and Dijkstra/BFS comparison
4. Benchmark on growing maps
5. README and report material

## Note on HashST
The brief says `HashST`. The current official `algs4.jar` has no class of that name; the textbook's hash
table is there as `SeparateChainingHashST`, which this project uses.
