import networkx as nx

G = nx.Graph()

edges = [
    ("A","B"), ("A","B"),
    ("A","C"),
    ("B","C"),
    ("B","D"),
    ("C","D"),
    ("D","A")
]

G.add_edges_from(edges)

odd_nodes = [n for n in G.nodes() if G.degree(n) % 2 != 0]
print("Odd degree nodes:", odd_nodes)
