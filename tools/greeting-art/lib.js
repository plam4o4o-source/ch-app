const P=n=>Math.round(n*100)/100, D=Math.PI/180;
const LEAF="M50 4 Q56 13 60 19 Q63 23 64 27 Q73 20 84 21 Q80 31 74 39 Q84 43 92 52 Q80 57 68 57 Q59 59 55 66 Q53 70 53 73 Q51 75 50 75 Q49 75 47 73 Q47 70 45 66 Q41 59 32 57 Q20 57 8 52 Q16 43 26 39 Q20 31 16 21 Q27 20 36 27 Q37 23 40 19 Q44 13 50 4 Z";
const leafSvg=c=>`<svg viewBox="0 0 100 100"><path d="${LEAF}" fill="${c}"/><path d="M50 72 C50 82 44 90 33 93" stroke="${c}" stroke-width="6" fill="none" stroke-linecap="round"/></svg>`;
function rnd(seed){let s=seed;return()=>(s=(s*16807)%2147483647)/2147483647;}
function star(cx,cy,R,r,n,rot=0){let d='';for(let i=0;i<n*2;i++){const a=rot*D+i*Math.PI/n-Math.PI/2,q=i%2?r:R;d+=(i?'L':'M')+P(cx+q*Math.cos(a))+' '+P(cy+q*Math.sin(a));}return d+'Z';}
function band(y,rows,colors,cell){const mw=rows[0].length,out={};for(let x0=0;x0<540/cell;x0+=mw)rows.forEach((row,j)=>[...row].forEach((ch,i)=>{if(ch!=='.')(out[ch]=out[ch]||[]).push(`M${(x0+i)*cell} ${y+j*cell}h${cell}v${cell}h${-cell}z`)}));return Object.entries(out).map(([k,v])=>`<path d="${v.join('')}" fill="${colors[k]}"/>`).join('');}
const M1=["......aa......","....aabbaa....","..aabb..bbaa..","aabb..cc..bbaa","..aabb..bbaa..","....aabbaa....","......aa......"];
const M2=["a...b...","aa.....a",".aa...aa","..aa.aa.","...aaa..","c...a..."];
const M3=["..a.....a...","..a..b..a...","aaaa.b.aaaa.","..a.bbb.a...","aaaa.b.aaaa.","..a..b..a...","..a.....a..."];
function bands(m,colors,cell=3){const h=m.length*cell;return band(10,m,colors,cell)+band(960-10-h,m,colors,cell);}
function egg(w,h){return `M0 ${-h}C${P(.58*w)} ${-h} ${w} ${P(-.25*h)} ${w} ${P(.22*h)}C${w} ${P(.78*h)} ${P(.56*w)} ${h} 0 ${h}C${P(-.56*w)} ${h} ${-w} ${P(.78*h)} ${-w} ${P(.22*h)}C${-w} ${P(-.25*h)} ${P(-.58*w)} ${-h} 0 ${-h}Z`;}
function leaf(l,w){return `M0 0C${P(l*.3)} ${-w} ${P(l*.7)} ${-w} ${l} 0C${P(l*.7)} ${w} ${P(l*.3)} ${w} 0 0Z`;}
function sparkle(x,y,s,c,o=1){return `<path d="${star(x,y,s,s*.16,4)}" fill="${c}" opacity="${o}"/>`;}
const grain=id=>`<filter id="g${id}" x="0" y="0" width="100%" height="100%"><feTurbulence type="fractalNoise" baseFrequency=".85" numOctaves="2" seed="${id}"/><feColorMatrix type="saturate" values="0"/><feComponentTransfer><feFuncA type="linear" slope=".55"/></feComponentTransfer></filter>`;
const grainRect=(id,o=.16)=>`<rect width="540" height="960" filter="url(#g${id})" opacity="${o}" style="mix-blend-mode:soft-light"/>`;
function qrSvg(){const n=QR.length;let d='';QR.forEach((r,y)=>r.forEach((c,x)=>{if(c)d+=`M${x} ${y}h1v1h-1z`}));return `<svg viewBox="0 0 ${n} ${n}" shape-rendering="crispEdges"><path d="${d}" fill="#1b1410"/></svg>`;}
function rule(c){let d='';for(let i=0;i<7;i++){const x=30+i*15,s=i===3?4.5:2.6;d+=`M${x} ${4.5-s}L${x+s} 4.5L${x} ${4.5+s}L${x-s} 4.5Z`;}return `<svg class="rule" viewBox="0 0 150 9"><path d="M0 4.5h18M132 4.5h18" stroke="${c}" stroke-width="1"/><path d="${d}" fill="${c}"/></svg>`;}
const CARDS=[];const card=c=>CARDS.push(c);
// Местата за жив текст — в приложението го пише Compose, затова конверторът ги изважда от рисунката.
const DEMO={year:'2027',initial:'С',date:'27 ДЕКЕМВРИ'};
const slot=(k,o,extra)=>`<text data-slot="${k}" x="${o.x}" y="${o.y}" text-anchor="middle" font-size="${o.size}" fill="${o.fill}" opacity="${o.opacity??1}" font-weight="600" ${extra}>${DEMO[k]}</text>`;
const yearSlot=o=>slot('year',o,'font-family="Cg"');
const initialSlot=o=>slot('initial',o,'font-family="Cg"');
const dateSlot=o=>slot('date',o,`font-family="Rw" letter-spacing="${o.spacing??3.4}"`);
function cardHtml(c){
  const k=c.colors,d=c.demo;
  return `<div class="card" id="${c.id}" style="${Object.entries(k).map(([a,b])=>`--${a}:${b}`).join(';')};--top:${c.top}px">
  <svg class="art" viewBox="0 0 540 960">${c.art()}</svg>
  <div class="head">${leafSvg(k.head)}ЧЕСТИТКА ОТ ЯВОРЕЦ</div>
  <div class="body"><h1>${d.h}</h1>${d.to?`<p class="to">${d.to}</p>`:''}<p class="wish${d.q?' q':''}">${d.w}</p>${rule(k.accent)}<div class="lore"><span>${d.label??"ОБИЧАЯТ"}</span>${d.l}</div></div>
  <div class="foot"><div class="who"><i>${leafSvg(k.leaf)}</i><div><b>НЧ „Васил Левски – 1922“</b><small>с. Яворец · chyavorec.org</small></div></div><div class="qr">${qrSvg()}</div></div></div>`;
}
