"""Usage: python zcat_reference_fronts.py ../resources/referenceFronts

Reference fronts of ZCAT13 and ZCAT16 (Zapotecas-Martinez et al., Swarm and Evolutionary
Computation 81, 2023) with 5, 7, 8 and 10 objectives. The generator of the authors' C code gives
wrong intervals of the first position variable, y1, for these two problems. The definitions and the
optimal intervals come from the script of the same name of jMetal, which generates the fronts with
2, 3, 4 and 6 objectives.

- ZCAT13: f1, ..., f(M-1) decrease with y1 and f(M) = M^2 (1 - h(y1)), where h is the last
  function of ZCAT12, so the intervals of y1 are those of ZCAT12 mirrored (1 - y1). The points are
  a well-spread subset of random Pareto-optimal solutions.
- ZCAT16: with three or more objectives, f(M-1) is not monotonic, so the second and the fourth
  interval are longer than those of the problem with two objectives. The front is a curve, and its
  points are evenly spread along y1.
"""
import sys
from pathlib import Path

import numpy as np

POINTS = 1000
CANDIDATES = 100000
GRID = np.linspace(0, 1, 200001)


def h(y1, k):
    return (np.cos((2 * k - 1) * y1 * np.pi) + 2 * y1 + 4 * k * (1 - y1) - 1) / (4 * k)


def zcat13(y):
    m = y.shape[1] + 1
    s, c = np.sin(y * np.pi / 2), np.cos(y * np.pi / 2)
    f = [1 - s.sum(axis=1) / (m - 1)]
    for j in range(2, m):
        f.append(1 - (s[:, : m - j].sum(axis=1) + c[:, m - j]) / (m - j + 1))
    f.append(1 - h(y[:, 0], 3))
    return np.column_stack(f) * np.arange(1, m + 1) ** 2


def zcat16(y1, m):
    s = np.sin(y1 * np.pi / 2)
    f = [s] + [s ** (1 + (j - 1) / (m - 2)) for j in range(2, m - 1)]
    f += [(1 + np.sin(5 * np.pi * y1 - np.pi / 2)) / 2, h(y1, 5)]
    return np.column_stack(f) * np.arange(1, m + 1) ** 2


def optimal_zcat13():
    """y1 is optimal when every larger value has a larger last objective."""
    last = 1 - h(GRID, 3)
    smallest_after = np.minimum.accumulate(last[::-1])[::-1]
    return np.append(last[:-1] < smallest_after[1:], True)


def optimal_zcat16():
    """y1 is optimal when no smaller value is as good in the last two objectives."""
    a, b = (1 + np.sin(5 * np.pi * GRID - np.pi / 2)) / 2, h(GRID, 5)
    optimal = np.empty(GRID.size, dtype=bool)
    for i in range(GRID.size):
        optimal[i] = not np.any((a[:i] <= a[i]) & (b[:i] <= b[i]))
    return optimal


def spread(optimal):
    """POINTS values of y1 evenly spread over the optimal part of the grid."""
    values = GRID[optimal]
    return values[np.linspace(0, values.size - 1, POINTS).round().astype(int)]


def well_spread(points):
    """POINTS of the given points, chosen by the greedy max-min distance on normalized values."""
    normalized = (points - points.min(axis=0)) / np.ptp(points, axis=0)
    chosen = [int(np.argmin(normalized[:, 0]))]
    distance = np.full(len(points), np.inf)
    for _ in range(POINTS - 1):
        difference = normalized - normalized[chosen[-1]]
        distance = np.minimum(distance, np.einsum("ij,ij->i", difference, difference))
        chosen.append(int(np.argmax(distance)))
    return points[chosen]


def main(folder):
    rng = np.random.default_rng(1)
    optimal_y1 = GRID[optimal_zcat13()]
    curve_y1 = spread(optimal_zcat16())
    for m in (5, 7, 8, 10):
        y = np.column_stack([rng.choice(optimal_y1, CANDIDATES), rng.random((CANDIDATES, m - 2))])
        fronts = {"ZCAT13": well_spread(zcat13(y)), "ZCAT16": zcat16(curve_y1, m)}
        for name, front in fronts.items():
            np.savetxt(folder / f"{name}.{m}D.csv", front, delimiter=",", fmt="%.12g")


if __name__ == "__main__":
    main(Path(sys.argv[1]))
