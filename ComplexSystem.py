#implemenation of Erdos-Renyi model on social network
#import require modules
import networkx as nx
import matplotlib
matplotlib.use('Agg')  # Use non-interactive backend
import matplotlib.pyplot as plt
import random

#distribution graph for Erdos-Renyi model
def distribution_graph(g):
    all_node_degree=list(dict((nx.degree(g))).values())

    unique_degrees = set(all_node_degree)
    unique_degrees = sorted(list(unique_degrees))
    nodes_with_degree = []
    for i in unique_degrees:
        nodes_with_degree.append(all_node_degree.count(i))

      
    plt.plot(unique_degrees, nodes_with_degree)
    plt.xlabel('Degree')
    plt.ylabel('Number of Nodes')
    plt.title('Degree Distribution')
    plt.savefig('degree_distribution.png')
    plt.close()

# take N number of nodes from user
print("Enter number of nodes:")
N = int(input())

# take p probability value for edges
print("Enter value of probability of every node")
p = float(input())
# create Erdos-Renyi graph
g = nx.Graph()

# add nodes to the graph
g.add_nodes_from(range(1, N+1))

# add edges to graph randomly
for i in g.nodes():
    for j in g.nodes():
        if(i < j):
            # take random number R
            R = random.random()
            # Check if R is less than p, add the edge to the graph else ignore
            if(R < p):
                g.add_edge(i, j)

pos = nx.circular_layout(g)

# display the social network graph
nx.draw(g, pos, with_labels=1)
plt.savefig('network_graph.png')
plt.close()

# display the degree distribution graph
distribution_graph(g)
