# UML class diagram

```mermaid
classDiagram
    class ConsoleMenu { -CityMap map; +run(firstFile) }
    class CityMap {
        -List names
        -SeparateChainingHashST vertices
        -RedBlackBST roads
        +addLocation(name)
        +addRoad(from, to, km)
        +addTwoWayRoad(a, b, km)
        +removeRoad(from, to) boolean
        +roadsFrom(name) Iterable~Road~
        +weightedGraph() EdgeWeightedDigraph
        +unweightedGraph() Digraph
    }
    class Road { <<record>> from; to; km }
    class Route { <<record>> stops; km; +segments() int }
    class RoutePlanner {
        +shortestRoute(from, to) Optional~Route~
        +fewestRoadsRoute(from, to) Optional~Route~
    }
    class DijkstraShortestPaths {
        -double[] distTo
        -DirectedEdge[] edgeTo
        +distTo(v) double
        +hasPathTo(v) boolean
        +pathTo(v) Iterable~DirectedEdge~
    }
    class IndexMinHeap {
        -int[] heap
        -int[] slotOf
        -double[] keys
        +insert(v, key)
        +decreaseKey(v, key)
        +removeMin() int
    }
    class CityMapFile { +load(file)$ CityMap; +save(map, file)$ }
    class MapGenerator { +generate(locations, roads, seed)$ CityMap }
    class Benchmark { +run(out, largestSize)$ }

    ConsoleMenu --> CityMap
    ConsoleMenu ..> RoutePlanner
    ConsoleMenu ..> CityMapFile
    ConsoleMenu ..> Benchmark
    RoutePlanner --> CityMap
    RoutePlanner ..> DijkstraShortestPaths
    RoutePlanner ..> Route
    DijkstraShortestPaths *-- IndexMinHeap
    CityMap ..> Road
    CityMapFile ..> CityMap
    MapGenerator ..> CityMap
    Benchmark ..> MapGenerator
    Benchmark ..> DijkstraShortestPaths
```
