"""TEMPORARY (v162perf, w42x): screenshot strips without uiautomator.
  w42x.py diff A.png B.png Y0 Y1   mean absolute difference (0–255) of the rows Y0..Y1 of two screenshots
"""
import sys
from PIL import Image, ImageChops, ImageStat


def strip(p, y0, y1):
    im = Image.open(p).convert('L')
    return im.crop((0, max(0, y0), im.width, min(im.height, y1)))


if __name__ == '__main__' and sys.argv[1] == 'diff':
    a, b, y0, y1 = sys.argv[2], sys.argv[3], int(sys.argv[4]), int(sys.argv[5])
    d = ImageChops.difference(strip(a, y0, y1), strip(b, y0, y1))
    print(f"{ImageStat.Stat(d).mean[0]:.1f}")
