#!/usr/bin/env python3
"""preview_slash.py - see a drawn slash (drawn_slash/*.txt) without the game: the strip, bent whole, and five moments of the swing.

    python preview_slash.py FILE.txt [MORE.txt ...] [-o preview.png]

Needs a JDK 17 or newer (javac), as any mod does. It runs the kit's own SlashDrawing and SlashRing. It also says how many bytes the drawing takes and which
numbers were outside their limits.
"""
import argparse
import subprocess
import sys
import tempfile
from pathlib import Path

KIT = Path(__file__).resolve().parent.parent / "kit/common"
MAIN = """package com.example.examplemod.editor;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
public class Preview {
    public static void main(String[] a) throws Exception {
        int z = 3, cell = 2 * 60, wide = 6 * cell, high = 24 * z + 8 + cell + 14;
        BufferedImage out = new BufferedImage(wide * 2, high * (a.length - 1) * 2, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < out.getHeight(); y++) for (int x = 0; x < out.getWidth(); x++) out.setRGB(x, y, 0x5B7A4A);
        for (int f = 1; f < a.length; f++) {
            String text = Files.readString(Path.of(a[f]));
            SlashDrawing d = SlashDrawing.of(text);
            if (d == null) { System.err.println(a[f] + ": cannot be read"); System.exit(1); }
            for (String l : text.split("\\\\R")) {
                String[] w = l.trim().split("\\\\s+");
                int now = switch (w[0]) { case "arc" -> d.span; case "thickness" -> d.thick; case "size" -> d.size; case "tilt" -> d.tilt; case "ticks" -> d.life; default -> -999; };
                if (now != -999 && w.length > 1 && Integer.parseInt(w[1]) != now) System.out.println(a[f] + ": " + l.trim() + " is outside the limits, taken as " + now);
            }
            System.out.println(a[f] + ": " + d.bytes().length + " bytes of " + SlashDrawing.MOST_BYTES);
            int top = (f - 1) * high;
            for (int y = 0; y < 24 * z; y++) for (int x = 0; x < 128 * z; x++) { int t = d.tone(x / z, y / z); dot(out, x + 4, top + y + 4, t == 0 ? 0x23202B : d.color(t)); }
            SlashRing.Sheet whole = SlashRing.bake(d, false, true), sheet = SlashRing.bake(d, true);
            int[] stages = {5, 0, 1, 2, 4, 6};
            for (int i = 0; i < 6; i++) {
                SlashRing.Sheet s = i == 0 ? whole : sheet;
                for (int y = 0; y < s.cell(); y++) for (int x = 0; x < s.cell(); x++) {
                    int c = s.pixels()[(stages[i] / 4 * s.cell() + y) * s.width() + stages[i] % 4 * s.cell() + x];
                    if (c != 0) dot(out, i * cell + (cell - s.cell()) / 2 + x, top + 24 * z + 10 + (cell - s.cell()) / 2 + y, c);
                }
            }
        }
        javax.imageio.ImageIO.write(out, "png", new java.io.File(a[0]));
    }
    static void dot(BufferedImage o, int x, int y, int c) {
        for (int i = 0; i < 4; i++) o.setRGB(x * 2 + i % 2, y * 2 + i / 2, c);
    }
}
"""


def main():
    ap = argparse.ArgumentParser(description="Shows drawn slashes as a picture.")
    ap.add_argument("files", nargs="+")
    ap.add_argument("-o", default="preview.png")
    a = ap.parse_args()
    with tempfile.TemporaryDirectory() as tmp:
        (Path(tmp) / "Preview.java").write_text(MAIN, encoding="utf-8")
        try:
            subprocess.run(["javac", "-encoding", "UTF-8", "-d", tmp, str(Path(tmp) / "Preview.java"), str(KIT / "SlashDrawing.java"), str(KIT / "SlashRing.java")], check=True)
            subprocess.run(["java", "-Djava.awt.headless=true", "-cp", tmp, "com.example.examplemod.editor.Preview", a.o, *a.files], check=True)
        except FileNotFoundError:
            sys.exit("preview_slash.py: no javac on the path. Install a JDK 17 or newer, or set the path to the one the mod is built with")
        except subprocess.CalledProcessError:
            sys.exit("preview_slash.py: stopped, see above")
    print("wrote " + a.o + ": the strip; below it the whole slash, then five moments of the swing. The ground is grass green to judge the contrast")


if __name__ == "__main__":
    main()
