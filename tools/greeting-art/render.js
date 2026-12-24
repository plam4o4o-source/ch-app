// Преглед на картичките: node render.js [id …] — цели картички в out/<id>.png и общ лист out/sheet-<първото id>.png.
const {chromium}=require('playwright'),fs=require('fs'),path=require('path');
const dir=__dirname,all=fs.readdirSync(dir+'/art').filter(f=>f.endsWith('.js')).map(f=>f.slice(0,-3)).sort();
const ids=process.argv.slice(2).length?process.argv.slice(2):all;
(async()=>{
  fs.mkdirSync(dir+'/out',{recursive:true});
  const b=await chromium.launch(),ctx=await b.newContext({viewport:{width:540,height:960},deviceScaleFactor:2});
  const one=async id=>{
    const p=await ctx.newPage();p.on('pageerror',e=>console.log('ГРЕШКА',id,e.message));
    const f=`${dir}/out/_${id}.html`;
    fs.writeFileSync(f,`<!doctype html><meta charset="utf-8"><link rel="stylesheet" href="../card.css"><style>body{padding:0;width:540px;display:block}</style><body><script src="../qr.js"></script><script src="../lib.js"></script><script src="../art/${id}.js"></script><script>document.body.innerHTML=cardHtml(CARDS[0])</script>`);
    await p.goto('file://'+f);await p.evaluate(()=>document.fonts.ready);
    const r=await p.evaluate(()=>{const q=s=>document.querySelector(s).getBoundingClientRect();return [q('.body').bottom,q('.foot').top].map(Math.round)});
    await p.locator('.card').screenshot({path:`${dir}/out/${id}.png`});await p.close();fs.unlinkSync(f);
    console.log(id,'текст до',r[0],'/ долен ред от',r[1],r[0]>r[1]-6?'  ← ЗАСТЪПВА СЕ':'');
  };
  for(let i=0;i<ids.length;i+=4)await Promise.all(ids.slice(i,i+4).map(one));
  const s=await b.newPage({viewport:{width:1500,height:900}});
  const sheet=`${dir}/out/_sheet_${ids[0]}.html`;
  fs.writeFileSync(sheet,`<body style="margin:0;background:#e8e2d6;display:grid;grid-template-columns:repeat(4,360px);gap:12px;padding:12px;width:1476px">`+ids.map(i=>`<img src="${i}.png" width=360>`).join(''));
  await s.goto('file://'+sheet);await s.screenshot({path:`${dir}/out/sheet-${ids[0]}.png`,fullPage:true});fs.unlinkSync(sheet);await b.close();
})();
