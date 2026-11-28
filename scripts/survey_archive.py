#!/usr/bin/env python3
"""Fetch released public puzzle pages slowly into a user-selected private cache.

Python standard library plus host curl. No authentication, input downloads, or answer submission.
The cache contains copyrighted material and must not be published or committed.
"""

import argparse
import json
import re
import subprocess
import time
from html.parser import HTMLParser
from pathlib import Path


class Articles(HTMLParser):
    def __init__(self):
        super().__init__(convert_charrefs=True)
        self.articles = []
        self.current = None
        self.paragraph = None
        self.kind = None

    def handle_starttag(self, tag, attrs):
        if tag == "article":
            self.current = []
        elif self.current is not None and tag in ("h2", "p", "li", "pre"):
            if self.paragraph is None:
                self.paragraph = []
                self.kind = tag

    def handle_data(self, data):
        if self.paragraph is not None:
            self.paragraph.append(data)

    def handle_endtag(self, tag):
        if tag == self.kind and self.paragraph is not None:
            self.current.append((tag, " ".join("".join(self.paragraph).split())))
            self.paragraph = None
            self.kind = None
        if tag == "article" and self.current is not None:
            self.articles.append(self.current)
            self.current = None


def excerpt(paragraphs, limit):
    """Choose rule-oriented paragraphs for triage, not a full statement substitute."""
    rules = re.compile(
        r"\b(each|every|must|only|exactly|rules?|instructions?|input|output|"
        r"adjacent|neighbors?|coordinates?|steps?|cost|distance|pairs?|"
        r"contains?|consists?|sequence|how many|what is|find|determine)\b", re.I
    )
    candidates = [(i, text) for i, (kind, text) in enumerate(paragraphs)
                  if kind in ("p", "li") and text]
    ranked = sorted(candidates, key=lambda p: (
        -(len(rules.findall(p[1])) / max(1, len(p[1]))), -p[0]
    ))
    selected = []
    budget = limit
    # Keep the closing question first, then high-signal rules in source order.
    if candidates:
        i, text = candidates[-1]
        selected.append((i, text[:budget]))
        budget -= len(text[:budget])
    for i, text in ranked:
        if any(existing == i for existing, _ in selected) or budget <= 0:
            continue
        selected.append((i, text[:budget]))
        budget -= len(text[:budget])
    return " | ".join(text for _, text in sorted(selected))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--year", type=int, required=True)
    parser.add_argument("--cache", type=Path, required=True)
    parser.add_argument("--delay", type=float, default=1.5)
    parser.add_argument("--excerpt-chars", type=int, default=1500)
    args = parser.parse_args()
    if not 2015 <= args.year <= 2025:
        parser.error("Only completed events 2015–2025 are supported.")
    if args.delay < 1:
        parser.error("Use at least one second between uncached requests.")
    if args.excerpt_chars < 1:
        parser.error("Excerpt length must be positive.")
    root = Path(__file__).resolve().parents[1]
    cache = args.cache.resolve()
    if cache == root or root in cache.parents:
        parser.error("Choose a private cache outside the repository.")
    cache.mkdir(parents=True, exist_ok=True, mode=0o700)
    days = 12 if args.year == 2025 else 25
    records = []
    for day in range(1, days + 1):
        url = f"https://adventofcode.com/{args.year}/day/{day}"
        path = cache / f"{args.year}-{day:02d}.html"
        if path.exists():
            html = path.read_text()
        else:
            try:
                # macOS curl uses the host trust configuration. Keep TLS verification
                # enabled; do not weaken it to accommodate a Python trust-store error.
                response = subprocess.run([
                    "curl", "--fail", "--silent", "--show-error", "--max-time", "30",
                    "--user-agent", "Kotlin-AoC-Archive-Research/1.0 (public statements; sequential cached requests)",
                    url,
                ], check=True, capture_output=True, text=True)
                html = response.stdout
            except subprocess.CalledProcessError as error:
                raise SystemExit(f"Fetch stopped: {url}: {error.stderr.strip()}; do not retry blindly.") from error
            path.write_text(html)
            path.chmod(0o600)
            time.sleep(args.delay)
        parsed = Articles()
        parsed.feed(html)
        if not parsed.articles:
            raise SystemExit(f"No puzzle article found: {url}")
        paragraphs = parsed.articles[0]
        title = next((text for kind, text in paragraphs if kind == "h2"), "")
        records.append({
            "year": args.year, "day": day, "url": url, "title": title,
            "article_count": len(parsed.articles),
            "statement_chars": sum(len(text) for _, text in paragraphs),
            "triage_excerpt": excerpt(paragraphs, args.excerpt_chars),
        })
    # Excerpts stay in the private cache, never in the repository's inventory.
    output = cache / f"{args.year}-triage.json"
    output.write_text(json.dumps(records, indent=2))
    output.chmod(0o600)
    for record in records:
        print(f"{record['year']}/{record['day']:02d} {record['title']} "
              f"[articles={record['article_count']}]\n{record['triage_excerpt']}\n")


if __name__ == "__main__":
    main()
