import networkx as nx

# Create graph
G = nx.Graph()

# Nodes (land masses)
nodes = ["A", "B", "C", "D"]
G.add_nodes_from(nodes)

# Edges (bridges)
edges = [
    ("A","B"), ("A","B"),  # two bridges
    ("A","C"),
    ("B","C"),
    ("B","D"),
    ("C","D"),
    ("D","A")
]

G.add_edges_from(edges)

# Check odd degree nodes
odd_nodes = [node for node in G.nodes() if G.degree(node) % 2 != 0]

print("Degrees:", dict(G.degree()))
print("Odd degree nodes:", odd_nodes)

if len(odd_nodes) in [0,2]:
    print("Euler path exists")
else:
    print("No Euler path exists")
