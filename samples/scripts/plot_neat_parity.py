#!/usr/bin/env python3

import argparse
import pandas
import seaborn as sns
import matplotlib.pyplot as plt

from pathlib import Path

# Any fitness greater or equal to that has found a solution
WINNING_FITNESS = 800*0.99

def plot(result_filename, destination_dir: Path):
	data = pandas.read_csv(result_filename)
 
	plot_pct_solution(result_filename, destination_dir, data)
	plot_avg_connection_solutions_enabled(result_filename, destination_dir, data)
	plot_avg_connection_enabled(result_filename, destination_dir, data)
	plot_avg_nodes_enabled(result_filename, destination_dir, data)
	plot_avg_nodes_solution_enabled(result_filename, destination_dir, data)
	plot_avg_generations(result_filename, destination_dir, data)
	plot_avg_disabled_connections(result_filename, destination_dir, data)
	plot_avg_duration(result_filename, destination_dir, data)
 
def plot_pct_solution(result_filename, destination_dir: Path, data):
	# Percentage of rows with best_fitness > 800*0.99 per add_connection/add_node
	grouped = (
		data.groupby(["add_connection", "add_node"])["best_fitness"]
			.apply(lambda s: 100 * (s > WINNING_FITNESS).mean())
			.reset_index(name="pct_above_winning_fitness")
	)

	# Pivot for heatmap
	heatmap_data = grouped.pivot(index="add_connection", columns="add_node", values="pct_above_winning_fitness")

	# Plot
	plt.figure(figsize=(10, 6))
	ax = sns.heatmap(
		heatmap_data,
		annot=True,
		fmt=".1f",
		cmap="viridis",
		cbar_kws={"label": "Percentage of runs with solution found"},
	)

	# Format axis tick labels as percentages
	ax.set_xticklabels([f"{value * 100:.1f}%" for value in heatmap_data.columns])
	ax.set_yticklabels([f"{value * 100:.1f}%" for value in heatmap_data.index], rotation=0)

	plt.title("Percentage of runs with solution found by add_connection and add_node")
	plt.xlabel("add_node (probability)")
	plt.ylabel("add_connection (probability)")
	plt.tight_layout()
	ax.figure.savefig(destination_dir / 'pct_solution.png')

def plot_avg_connection_solutions_enabled(result_filename, destination_dir: Path, data):
	# Average num_connections_enabled per add_connection/add_node
	grouped = (
		data[data['best_fitness'] >= WINNING_FITNESS]
 			.groupby(["add_connection", "add_node"])["num_connections_enabled"]
			.mean()
			.reset_index(name="avg_connections_enabled")
	)

	heatmap_data = grouped.pivot(index="add_connection", columns="add_node", values="avg_connections_enabled")

	plt.figure(figsize=(10, 6))
	ax = sns.heatmap(
		heatmap_data,
		annot=True,
		fmt=".1f",
		cmap="mako",
		cbar_kws={"label": "Average num_connections_enabled"},
	)

	ax.set_xticklabels([f"{value * 100:.1f}%" for value in heatmap_data.columns])
	ax.set_yticklabels([f"{value * 100:.1f}%" for value in heatmap_data.index], rotation=0)

	plt.title("Average Enabled Connections with solution found by add_connection/add_node")
	plt.xlabel("add_node (probability)")
	plt.ylabel("add_connection (probability)")
	plt.tight_layout()
	ax.figure.savefig(destination_dir / 'avg_connections_enabled_solutions.png')

def plot_avg_connection_enabled(result_filename, destination_dir: Path, data):
	# Average num_connections_enabled per add_connection/add_node
	grouped = (
	data.groupby(["add_connection", "add_node"])["num_connections_enabled"]
		.mean()
		.reset_index(name="avg_connections_enabled")
	)

	heatmap_data = grouped.pivot(index="add_connection", columns="add_node", values="avg_connections_enabled")

	plt.figure(figsize=(10, 6))
	ax = sns.heatmap(
		heatmap_data,
		annot=True,
		fmt=".1f",
		cmap="mako",
		cbar_kws={"label": "Average num_connections_enabled"},
	)

	ax.set_xticklabels([f"{value * 100:.1f}%" for value in heatmap_data.columns])
	ax.set_yticklabels([f"{value * 100:.1f}%" for value in heatmap_data.index], rotation=0)

	plt.title("Average Enabled Connections by add_connection/add_node")
	plt.xlabel("add_node (probability)")
	plt.ylabel("add_connection (probability)")
	plt.tight_layout()
	ax.figure.savefig(destination_dir / 'avg_connections_enabled.png')


def plot_avg_nodes_solution_enabled(result_filename, destination_dir: Path, data):
	# Average num_connections_enabled per add_connection/add_node
	grouped = (
		data[data['best_fitness'] >= WINNING_FITNESS]
			.groupby(["add_connection", "add_node"])["num_nodes"]
			.mean()
			.reset_index(name="avg_num_nodes")
	)

	heatmap_data = grouped.pivot(index="add_connection", columns="add_node", values="avg_num_nodes")

	plt.figure(figsize=(10, 6))
	ax = sns.heatmap(
		heatmap_data,
		annot=True,
		fmt=".1f",
		cmap="mako",
		cbar_kws={"label": "Average Number of Nodes"},
	)

	ax.set_xticklabels([f"{value * 100:.1f}%" for value in heatmap_data.columns])
	ax.set_yticklabels([f"{value * 100:.1f}%" for value in heatmap_data.index], rotation=0)

	plt.title("Average Number of Nodes with solution found by add_connection/add_node")
	plt.xlabel("add_node (probability)")
	plt.ylabel("add_connection (probability)")
	plt.tight_layout()
	ax.figure.savefig(destination_dir / 'avg_nodes_solution_enabled.png')

def plot_avg_nodes_enabled(result_filename, destination_dir: Path, data):
	# Average num_connections_enabled per add_connection/add_node
	grouped = (
		data.groupby(["add_connection", "add_node"])["num_nodes"]
			.mean()
			.reset_index(name="avg_num_nodes")
	)

	heatmap_data = grouped.pivot(index="add_connection", columns="add_node", values="avg_num_nodes")

	plt.figure(figsize=(10, 6))
	ax = sns.heatmap(
		heatmap_data,
		annot=True,
		fmt=".1f",
		cmap="mako",
		cbar_kws={"label": "Average Number of Nodes"},
	)

	ax.set_xticklabels([f"{value * 100:.1f}%" for value in heatmap_data.columns])
	ax.set_yticklabels([f"{value * 100:.1f}%" for value in heatmap_data.index], rotation=0)

	plt.title("Average Number of Nodes by add_connection/add_node")
	plt.xlabel("add_node (probability)")
	plt.ylabel("add_connection (probability)")
	plt.tight_layout()
	ax.figure.savefig(destination_dir / 'avg_nodes_enabled.png')

def plot_avg_generations(result_filename, destination_dir: Path, data):

	# Average num_connections_enabled per add_connection/add_node
	grouped = (
		data.groupby(["add_connection", "add_node"])["generation"]
			.mean()
			.reset_index(name="avg_generation")
	)

	heatmap_data = grouped.pivot(index="add_connection", columns="add_node", values="avg_generation")

	plt.figure(figsize=(10, 6))
	ax = sns.heatmap(
		heatmap_data,
		annot=True,
		fmt=".1f",
		cmap="mako",
		cbar_kws={"label": "Average Number of Generations"},
	)

	ax.set_xticklabels([f"{value * 100:.1f}%" for value in heatmap_data.columns])
	ax.set_yticklabels([f"{value * 100:.1f}%" for value in heatmap_data.index], rotation=0)

	plt.title("Average Number of Generations by add_connection/add_node")
	plt.xlabel("add_node (probability)")
	plt.ylabel("add_connection (probability)")
	plt.tight_layout()
	ax.figure.savefig(destination_dir / 'avg_generations.png')


def plot_avg_disabled_connections(result_filename, destination_dir: Path, data):

	# Average num_connections_enabled per add_connection/add_node
	grouped = (
	data.groupby(["add_connection", "add_node"])["num_connections_disabled"]
		.mean()
		.reset_index(name="avg_connections_disabled")
	)

	heatmap_data = grouped.pivot(index="add_connection", columns="add_node", values="avg_connections_disabled")

	plt.figure(figsize=(10, 6))
	ax = sns.heatmap(
		heatmap_data,
		annot=True,
		fmt=".1f",
		cmap="mako",
		cbar_kws={"label": "Average num_connections_disabled"},
	)

	ax.set_xticklabels([f"{value * 100:.1f}%" for value in heatmap_data.columns])
	ax.set_yticklabels([f"{value * 100:.1f}%" for value in heatmap_data.index], rotation=0)

	plt.title("Average Disabled Connections by add_connection/add_node")
	plt.xlabel("add_node (probability)")
	plt.ylabel("add_connection (probability)")
	plt.tight_layout()
	ax.figure.savefig(destination_dir / 'avg_disabled_connections.png')


def plot_avg_duration(result_filename, destination_dir: Path, data):

	# Average num_connections_enabled per add_connection/add_node
	data["duration_micros"] = data["duration_ns"] / 1000.0
	data["duration_ms"] = data["duration_micros"] / 1000.0
	data["duration_s"] = data["duration_ms"] / 1000.0

	grouped = (
	data.groupby(["add_connection", "add_node"])["duration_s"]
		.mean()
		.reset_index(name="avg_duration_s")
	)

	heatmap_data = grouped.pivot(index="add_connection", columns="add_node", values="avg_duration_s")

	plt.figure(figsize=(10, 6))
	ax = sns.heatmap(
		heatmap_data,
		annot=True,
		fmt=".1f",
		cmap="mako",
		cbar_kws={"label": "Average duration in second"},
	)

	ax.set_xticklabels([f"{value * 100:.1f}%" for value in heatmap_data.columns])
	ax.set_yticklabels([f"{value * 100:.1f}%" for value in heatmap_data.index], rotation=0)

	plt.title("Average duration in second by add_connection/add_node")
	plt.xlabel("add_node (probability)")
	plt.ylabel("add_connection (probability)")
	plt.tight_layout()
	ax.figure.savefig(destination_dir / 'avg_duration.png')


def main():
    parser = argparse.ArgumentParser(allow_abbrev=False)
    parser.add_argument("-c", "--csv", type=str, help="Results csv")
    parser.add_argument("-d", "--destination-dir", type=str, help="Destination directory")
    parser.add_argument("--title", default=None, type=str, help="Title for the plot")
    args = parser.parse_args()

    dest_path = Path(args.destination_dir)
    dest_path.mkdir(parents=True, exist_ok=True)

    plot(args.csv, dest_path)


if __name__ == "__main__":
	main()
