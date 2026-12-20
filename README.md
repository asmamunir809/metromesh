# MetroMesh City Planner

A Java console program that plans a city's road network: location
lookup (hashing), network check (BFS/DFS), fibre cable (Kruskal/Prim),
ambulance routing (Dijkstra) and fire station planning (Floyd-Warshall).

## City Graph
![City Graph](images/graph.png)

## How to Run
1. Open the folder in VS Code or Eclipse.
2. javac -d bin src/*.java
3. java -cp bin Main

## Module Screenshots
### Module 1: Location Directory
![Module 1](images/module1.png)
### Module 2: City Map
![Module 2](images/module2.png)
(isi tarah Module 3, 4, 5, 6)

## Time Complexity
| Algorithm | Complexity |
|---|---|
| Hash table | O(1) average |
| BFS / DFS | O(V + E) |
| Kruskal | O(E log E) |
| Prim (heap) | O(E log V) |
| Dijkstra (heap) | O((V + E) log V) |
| Floyd-Warshall | O(V^3) |
