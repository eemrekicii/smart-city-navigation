# Smart City Navigation System

Data Structures individual term project (Project 1). A Java console application that stores a city as a
weighted directed graph, finds the shortest route with Dijkstra's algorithm, and compares it with BFS.

Repository: https://github.com/eemrekicii/smart-city-navigation

## Install and run
You need JDK 17 or newer. `algs4.jar` is included in `lib/`.

| | Windows | Linux / macOS |
|---|---|---|
| Run | `.\run.bat` | `sh build.sh`, then `java -cp out:lib/algs4.jar smartcity.app.Main` |
| Test | `.\test.bat` | `sh build.sh`, then `java -ea -cp out:lib/algs4.jar smartcity.AllTests` |

After changing the code on Windows, run `.\build.bat` before `.\run.bat`.

Full speed test and route-quality comparison (Windows, after building):

    java -Xmx2g -cp "out;lib\algs4.jar" smartcity.tools.Benchmark

Generate a random city (locations, one-way roads, seed, output file):

    java -cp "out;lib\algs4.jar" smartcity.tools.MapGenerator 200 800 42 data\generated.csv

## Own code and library code
| Written for this project | Taken from algs4 |
|---|---|
| `IndexMinHeap`: binary heap with decrease-key | `EdgeWeightedDigraph`, `Digraph`, `DirectedEdge` |
| `DijkstraShortestPaths` | `BreadthFirstDirectedPaths` (BFS) |
| City map, file format, planner, menu, generator, tests | `SeparateChainingHashST`, `RedBlackBST`, `Queue`, `Stack` |
| | `DijkstraSP`, only to check and time our version |

## Structure
- `src/smartcity/core`: heap and Dijkstra
- `src/smartcity/model`: `CityMap`, `Road`
- `src/smartcity/route`: `RoutePlanner`, `Route`
- `src/smartcity/io`: reading and writing map files
- `src/smartcity/app`: menu
- `src/smartcity/tools`: map generator and benchmark
- `test/smartcity`: tests
- `data/riverton.csv`: invented city with 26 locations and 69 one-way roads
- `docs/Technical_Report.docx`: the technical report
- `docs`: also design, UML, a sample session, test output and measurements

## Map file format
    LOCATION,name
    ROAD,from,to,km,ONEWAY|TWOWAY

Changes made in the menu last until the program closes; the map file is not modified.

## AI assistance
This project was developed with help from Claude (Anthropic).

## Reference
R. Sedgewick and K. Wayne, *Algorithms*, 4th edition, https://algs4.cs.princeton.edu/code/
