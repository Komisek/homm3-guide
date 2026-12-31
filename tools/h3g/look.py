"""How a picture looks, in 64 digits. The app compares them when a document or a picture of a site has changed."""
from __future__ import annotations

import numpy as np


def fingerprint(pixels: np.ndarray, cells: int = 8) -> str:
    """The brightness of the picture in 8 × 8 parts, one hexadecimal digit each, row by row from the top left."""
    grey = pixels @ np.array([0.299, 0.587, 0.114])
    height, width = grey.shape
    out = []
    for row in range(cells):
        y0, y1 = height * row // cells, height * (row + 1) // cells
        for col in range(cells):
            x0, x1 = width * col // cells, width * (col + 1) // cells
            out.append(min(15, int(grey[y0 : max(y0 + 1, y1), x0 : max(x0 + 1, x1)].mean() / 16)))
    return "".join(f"{v:x}" for v in out)
