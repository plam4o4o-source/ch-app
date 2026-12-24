function artDimitar(){
  let s=`<defs>${grain(52)}<linearGradient id="dm1" x2="1"><stop offset="0" stop-color="#c4642a"/><stop offset=".4" stop-color="#a2553a"/><stop offset=".56" stop-color="#5f5a72"/><stop offset="1" stop-color="#2f5277"/></linearGradient>
  <linearGradient id="dm2" x2="0" y2="1"><stop offset="0" stop-color="#1a1420" stop-opacity=".28"/><stop offset=".28" stop-color="#1a1420" stop-opacity="0"/><stop offset=".47" stop-color="#1a1420" stop-opacity=".3"/><stop offset=".6" stop-color="#1a1420" stop-opacity=".66"/><stop offset="1" stop-color="#140f1a" stop-opacity=".84"/></linearGradient>
  <radialGradient id="dm3"><stop offset="0" stop-color="#ffd98a" stop-opacity=".9"/><stop offset=".45" stop-color="#ffb65c" stop-opacity=".35"/><stop offset="1" stop-color="#ffb65c" stop-opacity="0"/></radialGradient>
  <radialGradient id="dm4"><stop offset="0" stop-color="#e8f3ff" stop-opacity=".75"/><stop offset="1" stop-color="#cfe4fa" stop-opacity="0"/></radialGradient>
  <linearGradient id="dm5" x2="1"><stop offset="0" stop-color="#8a5330"/><stop offset=".45" stop-color="#5f3a2a"/><stop offset="1" stop-color="#2b2430"/></linearGradient>
  <linearGradient id="dm6" x2="1"><stop offset="0" stop-color="#d9973c"/><stop offset=".42" stop-color="#b77a3c"/><stop offset=".56" stop-color="#cfd9e6"/><stop offset="1" stop-color="#f4f8fd"/></linearGradient>
  <linearGradient id="dm7" x2="1"><stop offset="0" stop-color="#a35a2a"/><stop offset=".45" stop-color="#7a4f45"/><stop offset="1" stop-color="#6d8bac"/></linearGradient>
  <linearGradient id="dm8" x2="0" y2="1"><stop offset="0" stop-color="#1c1420" stop-opacity="0"/><stop offset="1" stop-color="#1c1420" stop-opacity=".5"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#dm1)"/>`;
  s+=`<circle cx="104" cy="250" r="230" fill="url(#dm3)"/><circle cx="104" cy="252" r="30" fill="#ffe9b4"/><circle cx="446" cy="190" r="190" fill="url(#dm4)"/>`;
  const r=rnd(77);
  // Балканът
  s+=`<path d="M0 372L70 336L128 356L204 314L270 344L342 300L404 336L468 296L540 330V470H0Z" fill="url(#dm7)"/><path d="M342 300L368 318L354 318L346 334L330 316ZM468 296L498 316L484 314L474 332L454 312ZM404 336L420 344L406 346Z" fill="#f4f8fd"/>`;
  s+=`<rect width="540" height="960" fill="url(#dm2)"/>`;
  s+=`<path d="M0 420C100 388 190 404 270 404C360 404 450 384 540 400V476C420 490 120 490 0 476Z" fill="url(#dm6)"/>`;
  // дървото: клони по рекурсия
  const B=[[],[],[],[]],snow=[],tips=[];
  const H=v=>Math.round(v*2)/2;
  const grow=(x,y,a,l,w,k)=>{const b=a+(r()-.5)*.3,x2=x+l*Math.cos(b),y2=y+l*Math.sin(b),mx=(x+x2)/2+(r()-.5)*l*.24,my=(y+y2)/2+(r()-.5)*l*.24;
    B[k].push([`M${H(x)} ${H(y)}Q${H(mx)} ${H(my)} ${H(x2)} ${H(y2)}`,w]);
    if(x2>284&&k<3&&Math.abs(Math.cos(b))>.25)snow.push(`M${H(x+(x2-x)*.15)} ${H(y+(y2-y)*.15-w*.42)}Q${H(mx)} ${H(my-w*.5)} ${H(x2)} ${H(y2-w*.35)}`);
    if(k>=2)tips.push([x2,y2]);if(k>=1)tips.push([mx,my]);
    if(k<3){const n=k===0?3:3;for(let i=0;i<n;i++){let c=b+(i-(n-1)/2)*(.62)+(r()-.5)*.2;c=Math.max(-3.05,Math.min(-.09,c));grow(x2,y2,c,l*(.7+r()*.12),w*.6,k+1);}}};
  s+=`<ellipse cx="272" cy="452" rx="120" ry="13" fill="#1c1420" opacity=".4"/>`;
  [[262,268,-2.75,66,15],[266,250,-2.15,66,15],[272,246,-1.57,64,15],[278,250,-1.0,66,15],[282,268,-.4,66,15]].forEach(a=>grow(...a,0));
  B.forEach((g,k)=>g.forEach(([d])=>{const x=+d.slice(1).split(' ')[0],key=x<272?0:1;(B['p'+k+key]=B['p'+k+key]||[]).push(d);}));
  const W=[15,9,5.2,2.6];
  const drawB=()=>{let o='';for(let k=3;k>=0;k--)[0,1].forEach(q=>{if(B['p'+k+q])o+=`<path d="${B['p'+k+q].join('')}" fill="none" stroke="${q?['#3a2d38','#3f3340','#463a48','#4d4352'][k]:['#6a402b','#6a402b','#744830','#7f5236'][k]}" stroke-width="${W[k]}" stroke-linecap="round"/>`;});return o;};
  s+=drawB();
  s+=`<path d="M214 456C236 444 244 420 244 384C244 342 242 300 250 262C254 244 288 244 292 262C300 304 296 342 298 384C300 420 310 444 332 456C304 450 296 462 272 454C250 464 238 450 214 456Z" fill="url(#dm5)"/><path d="M256 440C262 404 254 360 262 300M270 444C268 400 278 350 270 280M284 438C280 400 290 360 282 306" stroke="#22161c" stroke-width="2.600" fill="none" stroke-linecap="round" opacity=".6"/><path d="M250 430C256 396 248 350 256 296" stroke="#d58f56" stroke-width="2.600" fill="none" stroke-linecap="round" opacity=".7"/><path d="M292 420C290 380 298 340 288 290" stroke="#a8bdd6" stroke-width="2.200" fill="none" stroke-linecap="round" opacity=".6"/>`;
  s+=`<path d="${snow.join('')}" fill="none" stroke="#f6faff" stroke-width="3" stroke-linecap="round"/><path d="M296 446C306 440 322 448 334 456C318 458 304 456 296 446Z" fill="#f6faff"/>`;
  // есенната половина: дъбови листа
  const oak='M0 0C-3 -4 -9 -3 -8 -8C-12 -10 -10 -15 -6 -15C-7 -20 -2 -22 0 -26C2 -22 7 -20 6 -15C10 -15 12 -10 8 -8C9 -3 3 -4 0 0Z';
  const put=(x,y,a,q)=>oak.replace(/(-?[\d.]+) (-?[\d.]+)/g,(m,u,v)=>Math.round((x+q*(u*Math.cos(a)-v*Math.sin(a))))+' '+Math.round((y+q*(+u*Math.sin(a)+v*Math.cos(a)))));
  const C=['#8f3a1c','#b8501f','#d8772a','#eda33a','#f6c95c'],L=[[],[],[],[],[]];
  const warm=tips.filter(t=>t[0]<290);
  for(let i=0;i<190;i++){const t=warm[Math.floor(r()*warm.length)],x=t[0]+(r()-.5)*30,y=t[1]+(r()-.5)*28;if(x>286+(r()-.5)*16||y<96||x<18)continue;const c=Math.min(4,Math.floor(i/190*3+r()*2.4));L[c].push(put(x,y,r()*6.28,.72+r()*.38));}
  L.forEach((l,i)=>s+=`<path d="${l.join('')}" fill="${C[i]}"/>`);
  // листата отлитат и стават снежинки
  const one=(x,y,a,q,c)=>`<path d="${put(x,y,a,q)}" fill="${c}"/>`;
  [[316,150,1,.8,3],[338,214,2.2,.72,2],[312,250,4,.8,4],[356,176,5,.6,3],[330,330,.6,.8,2],[352,290,3,.62,3],[196,372,2,.9,3],[150,392,1,.9,1],[60,400,4,.9,2],[36,356,2.6,.8,3]].forEach(([x,y,a,q,c])=>s+=one(x,y,a,q,C[c]));
  const flake=(x,y,q,a)=>{let d='';for(let k=0;k<6;k++){const b=k*60*D,p=(u,v)=>P(u*Math.cos(b)-v*Math.sin(b))+' '+P(u*Math.sin(b)+v*Math.cos(b));d+=`M0 0L${p(12,0)}M${p(7,0)}L${p(10,3.6)}M${p(7,0)}L${p(10,-3.6)}`;}return `<path d="${d}" transform="translate(${x} ${y}) rotate(${a}) scale(${q})" stroke="#fff" stroke-width="1.900" stroke-linecap="round" fill="none"/>`;};
  s+=flake(404,112,1,10)+flake(470,96,.8,0)+flake(506,170,1.1,20)+flake(492,262,.9,5)+flake(420,300,.7,0)+flake(516,328,.8,14)+flake(380,350,.75,8)+flake(446,340,1,22)+flake(368,120,.6,5);
  for(let i=0;i<50;i++){const x=300+r()*236,y=74+r()*330;s+=`<circle cx="${P(x)}" cy="${P(y)}" r="${P(1+r()*1.9)}" fill="#fff" opacity="${P(.55+r()*.45)}"/>`;}
  // стадото се прибира
  const sheep=(x,y,k,c,h)=>`<g transform="translate(${x} ${y}) scale(${k} ${Math.abs(k)})"><ellipse cy="19" rx="27" ry="3.500" fill="#1c1420" opacity=".35"/><path d="M-13 6V18M-6 8V19M9 8V19M15 6V18" stroke="#3a2a2c" stroke-width="3.600" stroke-linecap="round"/><path d="M-20 8C-29 6 -30 -5 -22 -8C-22 -17 -10 -20 -5 -14C0 -21 12 -20 14 -13C23 -14 27 -4 21 2C22 10 12 13 7 9C2 14 -6 13 -9 9C-13 13 -19 12 -20 8Z" fill="${c}"/><path d="M-14 -7C-12 -11 -7 -10 -6 -6M0 -9C2 -13 8 -12 9 -8M-8 3C-6 -1 -1 0 0 3M8 1C10 -3 15 -2 16 1" stroke="${h}" stroke-width="2" fill="none" stroke-linecap="round"/><path d="M-22 -10C-27 -13 -34 -10 -36 -3C-38 2 -34 5 -30 4C-25 3 -20 -2 -22 -10Z" fill="#4a3638"/><path d="M-22 -9C-18 -10 -15 -8 -14 -5C-18 -4 -21 -5 -22 -9Z" fill="#6b4c4a"/><circle cx="-29" cy="-5" r="1.200" fill="#fff"/><path d="M-26 5a3.500 3.500 0 0 1 7 0v3h-7Z" fill="#e9b84a"/></g>`;
  s+=sheep(488,434,-.78,'#eef3fa','#b3c1d4').replace('scale(-0.78','scale(0.78')+sheep(436,440,.9,'#f6f8fc','#b3c1d4')+sheep(376,446,.98,'#ffffff','#b3c1d4')+sheep(166,448,1,'#f8ecd8','#c9ab82')+sheep(104,442,.95,'#f3e2c6','#c9a478')+sheep(48,434,.84,'#ecd8b8','#c09a6c');
  const gs=['#8f5a22','#c4842f','#e3a94a'];for(let i=0;i<30;i++){const x=6+i*8,h=8+r()*13;s+=`<path d="M${x} 478q${P((r()-.5)*4)} ${P(-h*.6)} ${P((r()-.5)*10)} ${P(-h)}" stroke="${gs[i%3]}" stroke-width="2.200" fill="none" stroke-linecap="round"/>`;}
  s+=`<path d="M0 440H540V476C420 490 120 490 0 476Z" fill="url(#dm8)"/>`;
  return s+grainRect(52)+bands(["...a.....b..","..a.a..b.b.b","aa.c.aa.bbb.","..a.a..b.b.b","...a.....b.."],{a:'#e8953a',b:'#dfeaf6',c:'#ffe0a0'});
}
card({
  id: 'dimitrovden', art: artDimitar, top: 502,
  colors: { ink: '#f5ebe2', title: '#fff3de', accent: '#f8c46a', muted: '#e2d6d2', line: 'rgba(248,196,106,.4)', head: '#ffe7bd', seal: '#f0a94a', panel: 'rgba(0,0,0,.2)', leaf: '#4a2418' },
  demo: { h: 'Честит<br>Димитровден!', w: 'Нека зимата ви завари с пълен хамбар, топло огнище и всички близки у дома!', l: 'Свети Георги лято носи, а свети Димитър — зима. Днес свършва стопанската година, стадата се прибират и се чака първият сняг.' },
});
