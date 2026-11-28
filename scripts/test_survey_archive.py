"""Offline tests with independently authored fixtures; no puzzle text or inputs."""

import csv
import unittest
from pathlib import Path

from survey_archive import Articles, excerpt


class ArticleTests(unittest.TestCase):
    def test_extracts_articles_and_decodes_inline_markup(self):
        parsed = Articles()
        parsed.feed('<p>Outside</p><article><h2>Toy puzzle</h2>'
                    '<p>Each <em>node</em> holds A &amp; B.</p>'
                    '<pre>example</pre><ul><li>Move once.</li></ul>'
                    '</article><article><p>Second part.</p></article>')
        self.assertEqual(len(parsed.articles), 2)
        self.assertEqual(parsed.articles[0][0], ('h2', 'Toy puzzle'))
        self.assertIn(('p', 'Each node holds A & B.'), parsed.articles[0])
        self.assertIn(('li', 'Move once.'), parsed.articles[0])
        self.assertEqual(parsed.articles[1], [('p', 'Second part.')])

    def test_excerpt_omits_code_blocks_and_preserves_question(self):
        paragraphs = [('h2', 'Toy'), ('p', 'Each node has exactly one edge.'),
                      ('pre', 'PRIVATE EXAMPLE'), ('p', 'How many nodes remain?')]
        result = excerpt(paragraphs, 100)
        self.assertNotIn('PRIVATE EXAMPLE', result)
        self.assertTrue(result.endswith('How many nodes remain?'))
        self.assertLess(result.index('Each node'), result.index('How many'))

    def test_short_excerpt_and_no_paragraphs(self):
        self.assertEqual(excerpt([('p', 'How many nodes remain?')], 4), 'How ')
        self.assertEqual(excerpt([('pre', 'example')], 10), '')


class InventoryTests(unittest.TestCase):
    def test_exact_archive_coverage_and_known_tags(self):
        path = Path(__file__).resolve().parents[1] / 'docs/archive-inventory.tsv'
        with path.open() as source:
            rows = list(csv.DictReader(source, delimiter='\t'))
        expected = {(year, day) for year in range(2015, 2026)
                    for day in range(1, 13 if year == 2025 else 26)}
        actual = [(int(row['year']), int(row['day'])) for row in rows]
        self.assertEqual(len(actual), 262)
        self.assertEqual(len(set(actual)), len(actual))
        self.assertEqual(set(actual), expected)
        allowed = {'simulation', 'grid', 'text', 'search', 'math', 'geometry',
                   'sequences', 'graph', 'counting', 'vm', 'constraints', 'bits',
                   'combinatorics', 'tree', 'transforms', 'intervals', 'hashing', 'cycles'}
        for row in rows:
            tags = row['tags'].split(',')
            self.assertTrue(set(tags) <= allowed)
            self.assertEqual(len(tags), len(set(tags)))
            self.assertTrue(row['part1_hint'].strip())


if __name__ == '__main__':
    unittest.main()
