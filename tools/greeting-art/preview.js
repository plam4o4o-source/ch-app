// Всички картички с истинските текстове: node preview.js [мащаб] → out/all/<id>.png (данните са от preview.py).
const {chromium}=require('playwright'),fs=require('fs'),dir=__dirname;
const items=JSON.parse(fs.readFileSync(dir+'/out/preview.json')).filter(x=>fs.existsSync(`${dir}/art/${x.art}.js`)),scale=+process.argv[2]||1;
(async()=>{fs.mkdirSync(dir+'/out/all',{recursive:true});const b=await chromium.launch(),ctx=await b.newContext({viewport:{width:540,height:960},deviceScaleFactor:scale});
  const one=async x=>{const p=await ctx.newPage();p.on('pageerror',e=>console.log('ГРЕШКА',x.id,e.message));const f=`${dir}/out/_${x.id}.html`;
    fs.writeFileSync(f,`<!doctype html><meta charset="utf-8"><link rel="stylesheet" href="../card.css"><style>body{padding:0;width:540px;display:block}</style><body><script src="../qr.js"></script><script src="../lib.js"></script><script src="../art/${x.art}.js"></script><script>Object.assign(DEMO,${JSON.stringify({initial:x.initial,date:x.date})});const c=CARDS[0];c.demo=${JSON.stringify(x.demo)};document.body.innerHTML=cardHtml(c)</script>`);
    await p.goto('file://'+f);await p.evaluate(()=>document.fonts.ready);
    const [t,u]=await p.evaluate(()=>[document.querySelector('.body').getBoundingClientRect().bottom,document.querySelector('.foot').getBoundingClientRect().top]);
    await p.screenshot({path:`${dir}/out/all/${x.id}.png`});await p.close();fs.unlinkSync(f);if(t>u-6)console.log('ЗАСТЪПВА СЕ',x.id,Math.round(t-u))};
  for(let i=0;i<items.length;i+=6)await Promise.all(items.slice(i,i+6).map(one));await b.close();console.log(items.length,'готови')})();
