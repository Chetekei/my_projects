import networkx as nx
import matplotlib.pyplot as plt

# Create a multigraph
G = nx.MultiGraph()

# Add nodes
nodes = ["A", "B", "C", "D"]
G.add_nodes_from(nodes)

# Add edges (bridges)
edges = [
    ("A", "B"), ("A", "B"),  # two bridges
    ("A", "C"),
    ("B", "C"),
    ("B", "D"),
    ("C", "D"),
    ("D", "A")
]
G.add_edges_from(edges)

# Draw the graph
pos = nx.circular_layout(G)  # positions nodes in a circle
nx.draw_networkx_nodes(G, pos, node_color='lightblue', node_size=1000)
nx.draw_networkx_labels(G, pos, font_size=16, font_weight='bold')
nx.draw_networkx_edges(G, pos, width=2)

# Show degrees
degrees = dict(G.degree())
print("Degrees:", degrees)

# Highlight odd degree nodes
odd_nodes = [node for node in G.nodes() if degrees[node] % 2 != 0]
print("Odd degree nodes:", odd_nodes)

plt.title("Bridge Graph Visualization")
plt.axis('off')
plt.show()