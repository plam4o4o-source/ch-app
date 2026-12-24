function artSpas(){
  let s=`<defs>${grain(48)}<linearGradient id="sp1" x2="0" y2="1"><stop offset="0" stop-color="#3f93cf"/><stop offset=".3" stop-color="#8cc9ea"/><stop offset=".5" stop-color="#dff1f8"/><stop offset="1" stop-color="#eaf5f6"/></linearGradient>
  <radialGradient id="sp2"><stop offset="0" stop-color="#fffbe0"/><stop offset=".35" stop-color="#ffeeb0" stop-opacity=".85"/><stop offset=".7" stop-color="#ffe49a" stop-opacity=".3"/><stop offset="1" stop-color="#ffe49a" stop-opacity="0"/></radialGradient>
  <linearGradient id="sp3" x2="0" y2="1"><stop offset="0" stop-color="#ffffff"/><stop offset=".6" stop-color="#f3f6fb"/><stop offset="1" stop-color="#b7d3e8"/></linearGradient>
  <linearGradient id="sp4" x2="0" y2="1"><stop offset="0" stop-color="#fff6d8"/><stop offset=".6" stop-color="#fdeee2"/><stop offset="1" stop-color="#e6bfcd"/></linearGradient>
  <linearGradient id="sp5" x2="0" y2="1"><stop offset="0" stop-color="#f9c9dc"/><stop offset=".6" stop-color="#ee94ba"/><stop offset="1" stop-color="#c75a92"/></linearGradient>
  <linearGradient id="sp6" x2="0" y2="1"><stop offset="0" stop-color="#7fb65a"/><stop offset="1" stop-color="#eaf5f6"/></linearGradient>
  <linearGradient id="sp7" x2="0" y2="1"><stop offset="0" stop-color="#8a4a6a"/><stop offset=".5" stop-color="#5f8a45"/><stop offset="1" stop-color="#3f7a3f"/></linearGradient>
  <linearGradient id="sp8" x2="0" y2="1"><stop offset="0" stop-color="#e6f3f5" stop-opacity="0"/><stop offset="1" stop-color="#e6f3f5"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#sp1)"/>`;
  const cx=270,cy=206;
  // отвореното небе
  s+=`<ellipse cx="${cx}" cy="${cy}" rx="250" ry="215" fill="url(#sp2)"/>`;
  for(let i=0;i<24;i++){const a=i*15,L=i%2?330:250;s+=`<path d="M0 -70L${i%2?-11:-7} -${L}H${i%2?11:7}Z" fill="#fff6cf" opacity="${i%2?.3:.42}" transform="translate(${cx} ${cy}) rotate(${P(a)})"/>`;}
  [[96,'.7',2],[112,'.45',1.4],[130,'.3',1]].forEach(([q,o,w])=>s+=`<ellipse cx="${cx}" cy="${cy}" rx="${q}" ry="${P(q*1.12)}" fill="none" stroke="#e9b84a" stroke-width="${w}" opacity="${o}"/>`);
  const cloud=(x,y,k,f,o=1)=>`<g transform="translate(${x} ${y}) scale(${k} ${Math.abs(k)})" opacity="${o}"><path d="M-104 26C-134 26 -138 -6 -112 -12C-116 -40 -78 -52 -62 -34C-54 -66 -6 -72 8 -42C24 -60 60 -52 62 -26C90 -38 118 -14 104 8C122 14 116 28 98 27Z" fill="url(#${f})"/><path d="M-104 4C-92 -8 -78 -4 -72 6M-52 -14C-40 -28 -20 -26 -12 -12M14 -20C26 -30 42 -26 48 -14M66 -6C76 -12 88 -8 92 2" stroke="#fff" stroke-width="5" stroke-linecap="round" fill="none" opacity=".9"/><path d="M-84 16C-60 22 -20 20 0 14M20 18C44 22 70 20 86 14" stroke="#9fbfd9" stroke-width="3" stroke-linecap="round" fill="none" opacity=".45"/></g>`;
  s+=cloud(70,118,.78,'sp3',.9)+cloud(476,126,-.8,'sp3',.9)+cloud(42,206,.95,'sp4')+cloud(502,212,-.98,'sp4')+cloud(98,292,.98,'sp3')+cloud(446,298,-1,'sp3');
  // далечни хълмове и поляна
  s+=`<path d="M0 372C80 342 150 356 230 362C330 366 420 336 540 356V470H0Z" fill="#a9cfc0"/><path d="M0 398C100 374 190 392 290 390C390 388 470 370 540 384V480H0Z" fill="#8fc27a"/><path d="M0 418C120 398 230 414 320 410C420 406 490 398 540 406V530H0Z" fill="url(#sp6)"/>`;
  // росенът
  const rot=(d,b)=>d.replace(/(-?[\d.]+) (-?[\d.]+)/g,(m,x,y)=>Math.round(x*Math.cos(b*D)-y*Math.sin(b*D))+' '+Math.round(+x*Math.sin(b*D)+y*Math.cos(b*D)));
  const five=d=>[-74,-26,26,74,170].map(b=>rot(d,b)).join('');
  const PET=five('M0 0C-10 -8 -15 -24 0 -36C15 -24 10 -8 0 0Z'),VEN=five('M0 -5L0 -28M0 -11L-6 -21M0 -11L6 -21M0 -18L-4 -26M0 -18L4 -26');
  let ST='',AN='';for(let k=0;k<6;k++){const b=k-2.5,ex=P(b*5+7),ey=P(35-Math.abs(b)*2.4);ST+=`M0 2C${P(b*2)} 14 ${P(b*4)} 24 ${ex} ${ey}`;AN+=`M${ex} ${ey}h.1`;}
  const flower=(x,y,q,a,m=1,big=1)=>`<g transform="translate(${P(x)} ${P(y)}) rotate(${P(a)}) scale(${P(q*m)} ${q})"><path d="${PET}" fill="url(#sp5)" stroke="#a83f7a" stroke-width="1.1"/>${big?`<path d="${VEN}" stroke="#8f2a66" stroke-width="1.2" fill="none" stroke-linecap="round" opacity=".7"/>`:''}<path d="${ST}" stroke="#fbd3e4" stroke-width="1.7" fill="none" stroke-linecap="round"/><path d="${AN}" stroke="#7d8f22" stroke-width="5" stroke-linecap="round"/><circle r="3.6" fill="#9cc04e"/></g>`;
  const bud=(x,y,q,a)=>`<g transform="translate(${P(x)} ${P(y)}) rotate(${P(a)}) scale(${q})"><path d="M0 0C-8 -6 -7 -20 0 -27C7 -20 8 -6 0 0Z" fill="url(#sp5)" stroke="#b34d84" stroke-width="1"/><path d="M0 -5V-22" stroke="#8f2a66" stroke-width="1.200" opacity=".6"/><path d="M-6 -3C-3 3 3 3 6 -3C3 -8 -3 -8 -6 -3Z" fill="#7d5a63"/></g>`;
  const pin=(x,y,a,l,k)=>{let o=`<g transform="translate(${x} ${y}) rotate(${a})"><path d="M0 0Q${P(l*.5)} ${-l*.1} ${l} 0" stroke="#3a6e35" stroke-width="3" fill="none" stroke-linecap="round"/>`;for(let i=1;i<=4;i++){const t=i/4.6,x0=P(l*t),y0=P(-l*.2*t*(1-t)*2),w=P(l*(.36-.03*i));o+=[-58,58].map((b,j)=>`<g transform="translate(${x0} ${y0}) rotate(${b})"><path d="${leaf(w,w*.34)}" fill="${['#4f9a48','#3c8440','#68b058'][(i+j+k)%3]}"/>${l>100?`<path d="M2 0H${P(w*.85)}" stroke="#c9e8a4" opacity=".7"/>`:''}</g>`).join('');}return o+`<g transform="translate(${l} 0)"><path d="${leaf(l*.34,l*.11)}" fill="#5aa650"/></g></g>`;};
  const plant=(x,y,h,q,n,sw)=>{let o=`<path d="M${x} ${y}C${x-sw} ${y-h*.4} ${x+sw} ${y-h*.7} ${x} ${y-h}" stroke="url(#sp7)" stroke-width="${P(6.5*q)}" fill="none" stroke-linecap="round"/>`;
    const fx=t=>{const u=1-t;return u*u*u*x+3*u*u*t*(x-sw)+3*u*t*t*(x+sw)+t*t*t*x;},fy=t=>{const u=1-t;return u*u*u*y+3*u*u*t*(y-h*.4)+3*u*t*t*(y-h*.7)+t*t*t*(y-h);};
    for(let i=n+3;i>=0;i--){const t=.42+.56*i/(n+3),X=fx(t),Y=fy(t),d=i%2?1:-1,f=1-i/(n+8),L=(38*f+7)*q;const ex=X+d*L,ey=Y-L*.42;o+=`<path d="M${P(X)} ${P(Y)}Q${P(X+d*L*.6)} ${P(Y)} ${P(ex)} ${P(ey)}" stroke="#8a4a6a" stroke-width="${P(2.6*q)}" fill="none"/>`;o+=i<n?flower(ex,ey,P(q*(1.12-.06*i)),d*16,d,q>.8):bud(ex,ey,P(q*(1-.05*i)),d*38);}
    return o+bud(x,y-h+4,P(q*.55),0);};
  s+=pin(92,470,-128,74,1)+pin(96,470,-50,70,2)+pin(452,470,-52,72,0)+pin(446,470,-130,70,1);
  s+=plant(94,474,210,.62,5,10)+plant(450,474,196,.62,5,-10);
  s+=`<ellipse cx="270" cy="478" rx="96" ry="10" fill="#4d8a4f" opacity=".3"/>`+pin(268,474,-150,118,0)+pin(272,474,-30,118,1)+pin(268,470,-118,104,2)+pin(272,470,-62,104,0);
  s+=plant(270,476,366,1.06,9,12);
  const r=rnd(6),gs=['#5f9f4a','#7cbb5c','#4b8a42'];
  for(let x=4;x<540;x+=12){const h=8+r()*20,dx=(r()-.5)*12;s+=`<path d="M${x} 482Q${P(x+dx*.2)} ${P(482-h*.6)} ${P(x+dx)} ${P(482-h)}" stroke="${gs[Math.floor(r()*3)]}" stroke-width="2.600" fill="none" stroke-linecap="round"/>`;}
  s+=`<rect y="440" width="540" height="62" fill="url(#sp8)"/><rect y="501" width="540" height="459" fill="#e6f3f5"/>`;
  const m=["......a.....",".....aba....","a...ab.ba...","ba.ab.c.ba.a","..b..ccc..b.","......c.....","............"];
  return s+grainRect(48,.08)+band(10,m,{a:'#fff',b:'#ffe9a6',c:'#c24f86'},3)+band(929,m,{a:'#2c77ad',b:'#8cc0de',c:'#c24f86'},3);
}
card({
  id: 'ascension', art: artSpas, top: 496,
  colors: { ink: '#264a63', title: '#17466d', accent: '#a83873', muted: '#42637a', line: 'rgba(44,119,173,.28)', head: '#0c2e4e', seal: '#2c77ad', panel: 'rgba(255,255,255,.55)', leaf: '#fff' },
  demo: { h: 'Светъл Спасовден!', w: 'Нека небето бъде отворено за молитвите ви, а здравето да цъфти у дома като росен на поляна!', l: 'Празнува се на четиридесетия ден след Великден. Вярва се, че който преспи на Спасовден на поляна с цъфнал росен, оздравява.' },
});
