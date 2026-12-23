/* Образецът за YavoraRetrieverTest и YavoraLocalBrainTest: какво отговаря самият сайт.
   Пуска се с node върху файловете от site-yavorec (без мрежа, без пакети):
     node tools/yavora_fixture.js <папката javora на сайта>
   и презаписва в shared/src/test/resources: yavora-index.json.gz, yavora-quick-answers.json.gz (копия на
   данните) и yavora-expected.json (отговорите). Пуска се наново, когато сайтът смени данните или логиката. */
'use strict';
const fs = require('fs'), path = require('path'), zlib = require('zlib');
const dir = path.resolve(process.argv[2] || '.'), out = path.join(__dirname, '..', 'shared', 'src', 'test', 'resources');
const R = require(path.join(dir, 'javora-retrieve.js')), J = require(path.join(dir, 'javora-search.js'));
const rawIndex = fs.readFileSync(path.join(dir, 'index.json')), rawQuick = fs.readFileSync(path.join(dir, 'quick-answers.json'));
const index = JSON.parse(rawIndex), quick = JSON.parse(rawQuick), TODAY = '2026-12-23';

const FIND = [
  'Къде гостува фолклорната група през септември?', 'Кой е председател на читалището?', 'Колко струва членството?',
  'С кого да се свържа ако искам да пея в групата', 'ще и на', 'декларации за частни интереси',
  'читалище Яворец история театър библиотека', 'Кога е осветена църквата', 'Кой е построил читалището?',
  'Какви награди спечели фолклорна група „Явор“?', 'какво предстои тази седмица', 'какви събития има скоро',
  'Коледно тържество', 'какво стана миналата есен', 'новини от това лято', 'какво се случи през 2025 г.',
  'Има ли танци за деца', 'училището в Яворец кога е затворено', 'Кой е Васил Левски', 'Как да дари човек книги на библиотеката',
  'театрална трупа', 'проект за ремонт', 'стопанският двор ТКЗС', 'снимки от стария Яворец', 'Кои са родовете в селото',
  'през май кулинарен събор', 'Кой обучава танцьорите', 'телефон', 'работно време на библиотеката', 'УСТАВ на читалището!!!',
  'Ден на четенето', 'баба марта мартеници', 'кога пристига дядо Коледа', '1922', 'zdravei', 'фестивал във Водица миналия месец',
];
const PERIOD = [
  ['през септември', TODAY], ['през септември', '2026-03-01'], ['какво предстои през септември', '2026-03-01'], ['тази есен', TODAY],
  ['миналата есен', TODAY], ['есента', '2026-05-01'], ['през 2025 г.', TODAY], ['лятото на 2024', TODAY], ['миналото лято', TODAY],
  ['пролетта', '2026-02-10'], ['този месец', TODAY], ['миналия месец', '2026-01-05'], ['миналия месец', TODAY], ['миналата година', TODAY],
  ['предишната година през май', TODAY], ['тази година', TODAY], ['годината', TODAY], ['кой е председател', TODAY], ['Декември', TODAY],
];
/* без книгите — каталогът в приложението се търси по друг начин */
const CHAT = [
  'здравей', 'Здравейте, как си?', 'как си', 'благодаря много', 'довиждане', 'какво можеш?', 'помощ',
  'кой е председателят', 'здравейте, кой е председателят', 'Кога работи библиотеката?', 'Кой води танцовия клуб?', 'Кой ръководи фолклорната група',
  'Има ли танци за деца', 'къде пя групата през август', 'какво предстои през януари', 'какво има през декември', 'прояви през май',
  'какво има този уикенд', 'какво има следващата седмица', 'какво има следващия месец', 'какво има тази седмица', 'събития на 6 декември', 'коледа през декември',
  'кога е Никулден?', 'кога е Коледа', 'кога е Празник на пелина', 'кога е роден Васил Левски?', 'Кога е осветена църквата',
  'Къде гостува фолклорната група през септември?', 'Какви награди спечели фолклорна група „Явор“?', 'история на Яворец', 'устав', 'Устав на читалището',
  'кззз щщщ ффф', 'документи', 'новини', 'Никулден', 'имате ли устав', 'какво има утре', 'Хорът на сцене', 'vazov',
];

const db = R.build(index, quick), round = (x) => (x === undefined ? 0 : Number(x.toFixed(9)));
const find = FIND.map((q) => ({ q, hits: R.find(db, q, TODAY).map((h) => ({
  title: h.title, url: h.url, kind: h.kind, date: h.date, score: round(h.score), length: h.text.length, snippet: R.snippet(h.text, q, 190, h.title) })) }));
const words = [...new Set(index.docs.flatMap((d) => R.terms(d.title)).concat(quick.flatMap((d) => R.terms(d.title))))];

global.window = { Javora: J, JavoraRetrieve: R };
require(path.join(dir, 'javora-chat.js'));
J.configure({ quickAnswers: quick }); J._setRecords([]); J._setContent(index.docs);
J._setToday(new Date(2026, 11, 23));
const text = (s) => s.replace(/<[^>]*>/g, '').replace(/&quot;/g, '"').replace(/&#39;/g, "'").replace(/&amp;/g, '&').trim();
const chat = CHAT.map((q) => {
  global.window.JavoraChat.compose('помощ');                    // без памет от предишния въпрос
  const o = global.window.JavoraChat.compose(q), h = o.html;
  const kind = /^Аз съм/.test(h) ? 'Help' : /^Моля!/.test(h) ? 'Thanks' : /^Довиждане/.test(h) ? 'Goodbye' : /^Добре съм/.test(h) ? 'HowAreYou'
    : /^Здравейте!/.test(h) ? 'Greeting' : /^Най-близкото/.test(h) ? 'Near' : /^Намерих/.test(h) ? 'Results' : /^Не открих/.test(h) ? 'Nothing'
    : /обявени прояви|<b>[^<]*<\/b> има|още не е публикуван/.test(h) ? 'Events' : /<\/b> (е|беше) (на|в)/.test(h) && /Културен календар/.test(h) ? 'When' : 'Quick';
  const rows = [...h.matchAll(/<b>((?:(?!<\/b>).)*)<\/b><small>/g)].map((m) => text(m[1]));
  return { q, kind, rows: kind === 'Help' ? [] : rows, title: kind === 'Quick' ? text(/<b>(.*?)\.<\/b>/.exec(h)[1]) : '', full: o.ai === 'full' };
});

fs.writeFileSync(path.join(out, 'yavora-index.json.gz'), zlib.gzipSync(rawIndex, { level: 9 }));
fs.writeFileSync(path.join(out, 'yavora-quick-answers.json.gz'), zlib.gzipSync(rawQuick, { level: 9 }));
fs.writeFileSync(path.join(out, 'yavora-expected.json'), JSON.stringify({ today: TODAY, find, chat, stems: words,
  period: PERIOD.map(([q, t]) => ({ q, today: t, range: R.period(q, t) || [] })) }).replace(/\},\{"q"/g, '},\n{"q"') + '\n');
