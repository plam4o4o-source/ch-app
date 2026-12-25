"""TEMPORARY helpers of the 1.2.61 check (w41c.sh, debug/w30-check → emulator-results/v161check).
  w41c.py news OUT N     the fake /data/news.json: three base articles and the first N new ones (newest first)
  w41c.py msgs OUT N     the fake /data/app-messages.json: one base message and the first N new ones
  w41c.py wmjob LOG CLS  the Job Id of the ENQUEUED work of class CLS in the WorkManager diagnostics (logcat)
"""
import json
import re
import sys

BASE = [
    ('test-c', '2026-12-22', 'Тестова новина В — репетиция на хора'),
    ('test-b', '2026-12-21', 'Тестова новина Б — нови книги в библиотеката'),
    ('test-a', '2026-12-20', 'Тестова новина А — коледна работилница'),
]
NEW = [
    ('test-new-1', '2026-12-28', 'Нова тестова публикация 1 — концерт в читалището'),
    ('test-new-2', '2026-12-28', 'Нова тестова публикация 2 — вечерна новина'),
]


def art(i, d, t):
    return {'id': i, 'title': t, 'date': d, 'category': 'Събитие', 'excerpt': f'{t}. Тестов текст за проверката на приложението.',
            'content': f'<p>{t}.</p><p>Тестов текст само за проверката на известията (v161check).</p>', 'tags': ['тест']}


def cmd_news(out, n):
    items = [art(*a) for a in reversed(NEW[:int(n)])] + [art(*a) for a in BASE]
    json.dump(items, open(out, 'w', encoding='utf-8'), ensure_ascii=False)


def cmd_msgs(out, n):
    items = [{'id': 'test-m1', 'title': 'Тестово съобщение 1', 'body': 'Старо тестово съобщение.', 'createdAt': '2026-12-27T09:00:00Z'}]
    if int(n) >= 1:
        items.insert(0, {'id': 'test-m2', 'title': 'Тестово съобщение 2 — ново', 'body': 'Ново тестово съобщение (v161check).',
                         'createdAt': '2026-12-29T09:00:00Z'})
    json.dump(items, open(out, 'w', encoding='utf-8'), ensure_ascii=False)


def cmd_wmjob(log, cls):
    best = ''
    for l in open(log, encoding='utf-8', errors='replace'):
        if cls in l and 'ENQUEUED' in l:
            m = re.search(cls + r'\s+(\d+)\s+ENQUEUED', l) or re.search(r'\b(\d+)\s+ENQUEUED', l)
            if m:
                best = m.group(1)
    print(best)


if __name__ == '__main__':
    c, args = sys.argv[1], sys.argv[2:]
    {'news': cmd_news, 'msgs': cmd_msgs, 'wmjob': cmd_wmjob}[c](*args)
