function artChildrenDay(){
  let s=`<defs>${grain(31)}<radialGradient id="cd1" cx=".46" cy=".28" r=".9"><stop offset="0" stop-color="#6a7382"/><stop offset=".5" stop-color="#4a5362"/><stop offset="1" stop-color="#2c333f"/></radialGradient>
  <linearGradient id="cd2" x2="0" y2="1"><stop offset="0" stop-color="#fff" stop-opacity=".55"/><stop offset=".4" stop-color="#fff" stop-opacity=".05"/><stop offset="1" stop-color="#000" stop-opacity=".32"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#cd1)"/>`;
  const r=rnd(71);
  // асфалтът: зрънца
  const sp=['','',''];for(let i=0;i<420;i++){const q=.7+r()*1.5;sp[i%3]+=`M${P(r()*540)} ${P(r()*960)}h${P(q)}v${P(q)}h-${P(q)}z`;}
  s+=`<path d="${sp[0]}" fill="#a7b0be" opacity=".5"/><path d="${sp[1]}" fill="#1d232d" opacity=".6"/><path d="${sp[2]}" fill="#d9dee6" opacity=".28"/>`;
  // тебеширен щрих: мека прашна следа, цвят и зърнисти пропуски
  const ck=(d,c,w=5)=>`<path d="${d}" stroke="${c}" stroke-width="${w+3.500}" opacity=".18" fill="none" stroke-linecap="round" stroke-linejoin="round"/><path d="${d}" stroke="${c}" stroke-width="${w}" opacity=".9" fill="none" stroke-linecap="round" stroke-linejoin="round"/><path d="${d}" stroke="#4a5362" stroke-width="${P(w*.34)}" stroke-dasharray="1.500 5 3 7 1 4" opacity=".55" fill="none" transform="translate(.8 .9)"/>`;
  // защриховане в ромбоидна област
  const hatch=(pts,c,w=4)=>{let d='M'+pts[0].join(' ');pts.slice(1).forEach(p=>d+='L'+p.join(' '));return `<path d="${d}" stroke="${c}" stroke-width="${w}" opacity=".62" fill="none" stroke-linecap="round" stroke-linejoin="round"/>`;};
  const zz=(x0,x1,yt,yb,st)=>{const a=[];let up=true;for(let x=x0;x<=x1;x+=st){const j=(r()-.5)*3;a.push([P(x+j),P(up?yt(x):yb(x))]);up=!up;}return a;};
  // дъга
  ['#ff6b6b','#ffa24d','#ffe066','#6fd98a','#5cb8f2','#b58bf0'].forEach((c,i)=>{const q=196-i*15;s+=ck(`M${270-q} 372C${270-q-2} ${P(372-q*.72)} ${P(270-q*.6)} ${P(372-q*1.06)} 270 ${P(372-q*1.07)}C${P(270+q*.6)} ${P(372-q*1.08)} ${270+q+1} ${P(372-q*.7)} ${270+q} 372`,c,9);});
  // слънце
  s+=hatch(zz(66,120,x=>132-Math.sqrt(Math.max(0,28*28-(x-93)**2)),x=>132+Math.sqrt(Math.max(0,28*28-(x-93)**2)),5),'#ffd94a',5)+ck('M93 102C112 102 123 116 123 132C123 150 110 162 92 162C74 162 63 149 63 132C63 114 76 101 93 102','#ffd94a',5);
  let sr='';for(let i=0;i<12;i++){const a=(i*30+8)*D,u=i%2?1:.86;sr+=`M${P(93+40*Math.cos(a))} ${P(132+40*Math.sin(a))}L${P(93+58*u*Math.cos(a+.03))} ${P(132+58*u*Math.sin(a+.03))}`;}s+=ck(sr,'#ffd94a',4.500);
  s+=ck('M82 128v1M104 128v1','#fff8e0',5)+ck('M80 139C86 149 100 149 106 139','#fff8e0',3.600);
  // облак
  s+=ck('M398 128C388 128 384 112 398 108C400 94 422 92 428 102C438 92 456 98 456 110C472 108 476 128 462 130C446 133 414 131 398 128Z','#f4f7fb',5)+hatch([[404,120],[414,106],[420,122],[430,108],[438,123],[446,110],[456,122]],'#f4f7fb',4);
  // хвърчило
  s+=hatch([[452,176],[468,190],[446,190],[478,204],[440,204],[478,218],[444,218],[470,232],[450,232],[462,244]],'#ff8fb8',4.500)+ck('M456 166L486 206L460 252L432 208ZM456 166L460 252M432 208L486 206','#ff8fb8',4.500)+ck('M460 252C452 272 478 280 468 300C460 318 486 326 478 346','#fff8e0',3)+ck('M457 270l14 8l-3-13ZM464 306l14 6l-2-13Z','#6fd98a',3.500);
  // трева и цветя
  let gr='M42 386';for(let x=42;x<500;x+=9)gr+=`L${P(x+3+r()*2)} ${P(376-r()*9)}L${x+9} ${P(385+r()*3)}`;s+=ck(gr,'#6fd98a',4);
  // къщичка
  s+='<g transform="translate(-34 0)">'+hatch([[204,300],[216,284],[222,300],[230,270],[240,300],[248,268],[258,300],[266,282],[272,300],[280,296]],'#ff6b6b',5)+ck('M198 304L242 258L288 303Z','#ff6b6b',5)+ck('M206 306L205 372H280L279 306','#fff8e0',5)+ck('M233 372V338C234 332 251 332 252 338V371','#ffa24d',4.500)+ck('M214 318h16v16h-16zM222 318v16M214 326h16M257 318h16v16h-16zM265 318v16M257 326h16','#5cb8f2',3.200)+ck('M264 278V262H274V288','#fff8e0',4)+ck('M270 254C262 248 276 242 268 234','#f4f7fb',3)+'</g>';
  // деца, хванати за ръце — рисунка на дете
  const kid=(x,c,girl,hair)=>{let o=ck(`M${x} 312C${x+9} 311 ${x+12} 319 ${x+11} 325C${x+10} 333 ${x+4} 336 ${x-1} 335C${x-9} 334 ${x-12} 328 ${x-11} 322C${x-10} 315 ${x-6} 312 ${x} 312`,'#ffe2c4',4);o+=ck(`M${x-4} 322v.6M${x+4} 322v.6`,'#fff8e0',3)+ck(`M${x-5} 328Q${x} 332 ${x+5} 327`,'#ff6b6b',2.600);
    o+=girl?ck(`M${x-11} 318C${x-20} 316 ${x-20} 328 ${x-15} 332M${x+11} 318C${x+20} 316 ${x+20} 328 ${x+15} 332M${x-9} 314C${x-4} 307 ${x+5} 307 ${x+9} 314`,hair,4)+hatch([[x-2,340],[x-6,350],[x+5,346],[x-9,358],[x+8,354],[x-11,364],[x+11,362]],c,5)+ck(`M${x} 338L${x-14} 366H${x+14}Z`,c,4.500):ck(`M${x-10} 315L${x-6} 306L${x-2} 312L${x+2} 305L${x+6} 312L${x+10} 308L${x+10} 316`,hair,4)+ck(`M${x-8} 339H${x+8}V360H${x-8}Z`,c,4.500)+hatch([[x-6,342],[x+6,346],[x-6,350],[x+6,354],[x-6,358]],c,5);
    return o+ck(`M${x-6} ${girl?368:362}V382M${x+6} ${girl?368:362}V382M${x-7} 383h-4M${x+7} 383h4`,'#ffe2c4',4);};
  s+=kid(286,'#5cb8f2',0,'#ffa24d')+kid(327,'#b58bf0',1,'#ffe066')+kid(368,'#6fd98a',0,'#e0a878');
  s+=ck('M294 344L305 351L315 346M339 346L349 351L360 344M277 344L268 331M377 344L387 331','#ffe2c4',4);
  const fl=(x,y,c)=>{let d='';for(let k=0;k<6;k++){const a=k*60*D;d+=`M${P(x+3*Math.cos(a))} ${P(y+3*Math.sin(a))}L${P(x+9*Math.cos(a))} ${P(y+9*Math.sin(a))}`;}return ck(`M${x} ${y+10}L${x-1} 386`,'#6fd98a',3.500)+ck(d,c,5)+ck(`M${x} ${y}v.5`,'#ffe066',6);};
  s+=fl(56,350,'#ff8fb8')+fl(82,338,'#ffe066')+fl(488,352,'#ff6b6b');
  // истинските тебешири върху асфалта
  const st=(x,y,l,a,c,lt,dk)=>`<g transform="translate(${x} ${y}) rotate(${a})"><path d="M4 9H${l+8}A9 7 0 0 1 ${l+8} 23H10Z" fill="#141922" opacity=".45"/><path d="M8-10H${l}A6 10 0 0 1 ${l} 10H8L-1 6L-3-2L2-8Z" fill="${c}"/><path d="M8-10H${l}A6 10 0 0 1 ${l} 10H8L-1 6L-3-2L2-8Z" fill="url(#cd2)"/><ellipse cx="${l}" cy="0" rx="6" ry="10" fill="${lt}"/><ellipse cx="${l+.500}" cy=".5" rx="3.400" ry="6.500" fill="${c}" opacity=".55"/><path d="M8-10L2-8L-3-2L-1 6L8 10C5 4 5-4 8-10Z" fill="${dk}" opacity=".5"/><path d="M16-6H${l-8}" stroke="#fff" stroke-width="2.400" opacity=".6" stroke-linecap="round"/></g>`;
  const dust=(x,y,c)=>{let d='';for(let i=0;i<20;i++){const q=.8+r()*1.8;d+=`M${P(x+(r()-.5)*46)} ${P(y+(r()-.5)*20)}h${P(q)}v${P(q)}h-${P(q)}z`;}return `<path d="${d}" fill="${c}" opacity=".7"/>`;};
  s+=dust(66,446,'#ff8fb8')+dust(196,452,'#ffe066')+dust(330,448,'#6fd98a')+dust(456,440,'#5cb8f2');
  s+=st(74,434,82,12,'#f283ae','#ffc6da','#b84a78')+st(202,444,86,-9,'#f7cf4a','#fff0b0','#b88a1a')+st(336,430,80,10,'#66c983','#bdf0cb','#2f8a4e')+st(448,440,56,-16,'#58aee6','#bfe3fb','#2470a8');
  return s+grainRect(31,.2)+bands(["a..b..c..d..",".a..b..c..d.","..a..b..c..d",".a..b..c..d.","a..b..c..d.."],{a:'#ff8fb8',b:'#ffe066',c:'#6fd98a',d:'#5cb8f2'},4);
}
card({
  id: 'children_day', art: artChildrenDay, top: 492,
  colors: { ink: '#eef2f7', title: '#fffaf0', accent: '#ffe066', muted: '#cdd5e0', line: 'rgba(255,224,102,.36)', head: '#fff0b8', seal: '#ffe066', panel: 'rgba(15,20,30,.22)', leaf: '#3a4250' },
  demo: { h: 'Честит празник,<br>деца!', w: 'Растете здрави, смели и любопитни. Нека всеки ден има поне по една голяма усмивка!', l: '1 юни е Международният ден на детето — с рисунки с тебешир на асфалта, игри на открито и песни.' },
});
