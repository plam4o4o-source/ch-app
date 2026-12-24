function artIgnat(){
  let s=`<defs>${grain(54)}<linearGradient id="ig1" x2="0" y2="1"><stop offset="0" stop-color="#e9cfa8"/><stop offset=".3" stop-color="#f8e8cc"/><stop offset=".55" stop-color="#fbf0dc"/><stop offset="1" stop-color="#f0dcba"/></linearGradient>
  <radialGradient id="ig2"><stop offset="0" stop-color="#ffc766" stop-opacity=".95"/><stop offset=".45" stop-color="#ff8f35" stop-opacity=".45"/><stop offset="1" stop-color="#ff6a24" stop-opacity="0"/></radialGradient>
  <linearGradient id="ig3" x2="0" y2="1"><stop offset="0" stop-color="#2a1512"/><stop offset=".6" stop-color="#4a1f14"/><stop offset="1" stop-color="#7a3416"/></linearGradient>
  <linearGradient id="ig4" x2="0" y2="1"><stop offset="0" stop-color="#e8452a"/><stop offset="1" stop-color="#c92a1c"/></linearGradient>
  <linearGradient id="ig5" x2="0" y2="1"><stop offset="0" stop-color="#ffb43a"/><stop offset="1" stop-color="#ff7420"/></linearGradient>
  <linearGradient id="ig6" x2="0" y2="1"><stop offset="0" stop-color="#fff09a"/><stop offset="1" stop-color="#fffbe2"/></linearGradient>
  <linearGradient id="ig7" x2="0" y2="1"><stop offset="0" stop-color="#b9793f"/><stop offset="1" stop-color="#6b3c1c"/></linearGradient>
  <radialGradient id="ig8" cx=".4" cy=".28" r=".85"><stop offset="0" stop-color="#f7d08c"/><stop offset=".55" stop-color="#d6954a"/><stop offset="1" stop-color="#94541f"/></radialGradient>
  <linearGradient id="ig9" x2="1"><stop offset="0" stop-color="#fffdf2"/><stop offset=".5" stop-color="#f6e6bd"/><stop offset="1" stop-color="#d3b87c"/></linearGradient>
  <clipPath id="igc"><path d="M136 446V280C136 190 196 158 270 158C344 158 404 190 404 280V446Z"/></clipPath></defs>
  <rect width="540" height="960" fill="url(#ig1)"/>`;
  const r=rnd(41);
  // измазаната стена
  for(let i=0;i<16;i++){const x=r()*520,y=90+r()*330;s+=`<path d="M${P(x)} ${P(y)}q${P(10+r()*16)} ${P(-4+r()*8)} ${P(24+r()*30)} 0" stroke="#c9a676" stroke-width="2" stroke-linecap="round" fill="none" opacity=".35"/>`;}
  s+=`<circle cx="270" cy="350" r="290" fill="url(#ig2)" opacity=".5"/>`;
  // комин и тухлена дъга
  s+=`<path d="M96 446V270C96 166 170 122 270 122C370 122 444 166 444 270V446Z" fill="#8d3f24"/>`;
  for(let i=0;i<17;i++){const a=(180+i*180/16)*D,a2=6.2*D,p=(q,b)=>`${P(270+q*1.0*Math.cos(b))} ${P(284+q*.95*Math.sin(b))}`;const t=a;s+=`<path d="M${p(136,t-a2)}L${p(171,t-a2*.86)}L${p(171,t+a2*.86)}L${p(136,t+a2)}Z" fill="${['#c4603a','#b45030','#d37548','#a9482b'][(i*3)%4]}"/>`;}
  for(let j=0;j<6;j++){const y=300+j*25;s+=`<rect x="99" y="${y}" width="35" height="21" rx="2.500" fill="${['#c4603a','#b45030','#d37548'][j%3]}"/><rect x="406" y="${y}" width="35" height="21" rx="2.500" fill="${['#b45030','#d37548','#c4603a'][j%3]}"/>`;}
  s+=`<path d="M136 446V280C136 190 196 158 270 158C344 158 404 190 404 280V446Z" fill="url(#ig3)"/><g clip-path="url(#igc)"><circle cx="270" cy="390" r="190" fill="url(#ig2)"/>`;
  // веригата
  for(let i=0;i<7;i++)s+=`<ellipse cx="270" cy="${166+i*14}" rx="${i%2?2.4:5}" ry="9" fill="none" stroke="#120a0a" stroke-width="3.600"/><ellipse cx="270" cy="${166+i*14}" rx="${i%2?2.4:5}" ry="9" fill="none" stroke="#c9703a" stroke-width="1.200" opacity=".7"/>`;
  s+=`<path d="M270 258V272C270 284 256 284 256 274" stroke="#120a0a" stroke-width="5" fill="none" stroke-linecap="round"/></g>`;
  // огънят
  s+=`<path d="M262 434C196 434 172 398 188 362C196 344 212 336 212 314C226 326 228 340 224 352C240 338 246 318 238 296C264 308 272 332 268 350C284 334 292 312 288 288C314 312 320 342 310 366C324 358 330 346 330 332C352 366 356 434 262 434Z" fill="url(#ig4)"/><path d="M264 434C212 434 200 404 212 380C218 366 230 362 232 346C242 356 244 368 240 378C254 368 260 350 258 334C278 348 282 366 276 384C290 374 296 360 296 346C316 370 326 432 264 434Z" fill="url(#ig5)"/><path d="M264 434C234 434 224 414 234 398C240 390 246 386 246 376C256 384 258 392 254 402C266 396 270 384 268 374C284 386 288 398 282 410C288 408 292 402 292 398C300 414 294 434 264 434Z" fill="url(#ig6)"/>`;
  const log=(x1,y1,x2,y2,w)=>{const a=Math.atan2(y2-y1,x2-x1)/D,L=Math.hypot(x2-x1,y2-y1);return `<g transform="translate(${x1} ${y1}) rotate(${P(a)})"><rect y="${-w/2}" width="${P(L)}" height="${w}" rx="${P(w*.3)}" fill="#3a1c12"/><path d="M8 ${P(-w*.32)}H${P(L-10)}" stroke="#e8772e" stroke-width="2.800" stroke-linecap="round"/><path d="M14 ${P(w*.1)}h${P(L*.3)}M${P(L*.55)} ${P(w*.16)}h${P(L*.28)}" stroke="#8a4526" stroke-width="1.800" stroke-linecap="round"/><ellipse cx="2" rx="${P(w*.3)}" ry="${P(w*.48)}" fill="#d99a5c" stroke="#5a2a14" stroke-width="1.600"/><ellipse cx="2" rx="${P(w*.13)}" ry="${P(w*.24)}" fill="none" stroke="#8a4f26" stroke-width="1.200"/></g>`;};
  s+=log(172,440,336,418,20)+log(188,418,372,440,20)+log(166,430,300,438,15);
  s+=`<path d="M214 432h20M262 430h26M306 432h12" stroke="#ffd96a" stroke-width="4" stroke-linecap="round"/>`;
  // плочата пред огнището
  s+=`<path d="M-10 444H550V476H-10Z" fill="#a5947f"/><path d="M-10 476H550V486H-10Z" fill="#6f604f"/><path d="M-10 444H550" stroke="#ffd59a" stroke-width="3"/><path d="M44 444L14 476M176 444L160 476M286 444L290 476M392 444L412 476M500 444L532 476" stroke="#7d6d5a" stroke-width="1.800" opacity=".7"/><ellipse cx="268" cy="452" rx="130" ry="7" fill="#ffb648" opacity=".45"/>`;
  // дряновата клонка, с която полазникът разравя огъня
  const bud=(x,y,a,q=1)=>`<g transform="translate(${x} ${y}) rotate(${a}) scale(${q})"><path d="M0 0V-7" stroke="#6a4a2c" stroke-width="2.600"/><path d="M0 -5C-8 -7 -8 -18 0 -22C8 -18 8 -7 0 -5Z" fill="#a8b04a" stroke="#6d6a20" stroke-width="1.200"/><path d="M0 -5C-3 -9 -3 -17 0 -22" stroke="#e6e08a" stroke-width="1.400" fill="none"/></g>`;
  const blo=(x,y,q)=>{let o=`<g transform="translate(${x} ${y}) scale(${q})">`;for(let k=0;k<9;k++)o+=`<path d="M0 0L0 -11" stroke="#b99a1c" stroke-width="1.300" transform="rotate(${k*40})"/><circle cy="-12" r="3.400" fill="${k%2?'#ffe14f':'#f6c21e'}" transform="rotate(${k*40})"/>`;return o+`<circle r="4.600" fill="#ffee8a"/></g>`;};
  const tw=(d,w)=>`<path d="${d}" stroke="#4a2c1a" stroke-width="${w+2.4}" fill="none" stroke-linecap="round"/><path d="${d}" stroke="#8d6038" stroke-width="${w}" fill="none" stroke-linecap="round"/><path d="${d}" stroke="#d3a26c" stroke-width="${P(w*.25)}" fill="none" stroke-linecap="round" transform="translate(-1 -${P(w*.22)})"/>`;
  s+=tw('M446 324C452 290 448 262 462 232',4)+tw('M414 358C446 352 474 358 500 344',4)+tw('M382 382C384 352 376 334 388 306',3.600)+tw('M456 262C470 250 484 248 494 232',3)+tw('M290 424C352 402 412 364 470 296C482 280 494 268 514 262',8);
  s+=bud(464,234,14)+bud(446,276,-56,.9)+bud(496,232,38,.9)+bud(502,344,74)+bud(462,350,8,.85)+bud(389,306,16)+bud(380,340,-62,.85)+bud(514,262,72)+bud(488,282,-14,.8)+bud(436,336,-40,.8);
  s+=`<circle cx="292" cy="423" r="9" fill="#ffd96a"/><circle cx="292" cy="423" r="22" fill="url(#ig2)"/>`;
  // искрите — „колкото искри, толкова пилета, агнета, ярета“
  for(let i=0;i<62;i++){const a=(-150+r()*120)*D,q=36+r()*225,x=280+q*Math.cos(a)*.62,y=404+q*Math.sin(a);if(y<166||x<146||x>396)continue;const l=2+r()*7;s+=`<path d="M${P(x)} ${P(y)}l${P(l*Math.cos(a))} ${P(l*Math.sin(a))}" stroke="${['#fff0a0','#ffc84a','#ff9a3a'][i%3]}" stroke-width="${P(1.800+r()*2)}" stroke-linecap="round" opacity="${P(.6+r()*.4)}"/>`;}
  // пред огнището: хляб със свещ, жито и орехи
  const nut=(x,y,a,q=1)=>`<g transform="translate(${x} ${y}) rotate(${a}) scale(${q})"><ellipse cx="2" cy="12" rx="15" ry="4" fill="#3a2418" opacity=".3"/><ellipse rx="13.500" ry="12.500" fill="#b9824a" stroke="#6f4520" stroke-width="1.600"/><path d="M0 -12.500C-3 -4 3 4 0 12.500M-7 -9C-10 -3 -4 2 -8 8M7 -9C10 -3 4 2 8 8" stroke="#6f4520" stroke-width="1.500" fill="none" stroke-linecap="round"/><path d="M-8 -6C-6 -9 -4 -10 -2 -10" stroke="#f0cd9a" stroke-width="2" fill="none" stroke-linecap="round"/></g>`;
  s+=`<ellipse cx="88" cy="462" rx="66" ry="8" fill="#3a2418" opacity=".3"/><path d="M28 440C26 458 52 466 88 466C124 466 150 458 148 440C146 418 116 410 88 410C60 410 30 418 28 440Z" fill="url(#ig8)"/>`;
  for(let i=0;i<15;i++){const a=i*24*D;s+=`<ellipse cx="${P(88+50*Math.cos(a))}" cy="${P(435+18*Math.sin(a))}" rx="8.500" ry="6" fill="#e6b066" stroke="#94541f" stroke-width="1"/>`;}
  s+=`<path d="M58 431C74 426 102 426 118 431V438C102 442 74 442 58 438Z" fill="#dc9c50" stroke="#94541f" stroke-width="1"/><circle cx="88" cy="352" r="50" fill="url(#ig2)" opacity=".45"/><path d="M80 372Q88 368 96 372V434Q88 438 80 434Z" fill="url(#ig9)"/><path d="M88 372V364" stroke="#4a2812" stroke-width="2"/><path d="M88 326C100 344 103 356 88 370C73 356 76 344 88 326Z" fill="#ffbf3c"/><path d="M88 342C94 352 95 360 88 368C81 360 82 352 88 342Z" fill="#fffbe0"/>`;
  s+=nut(402,456,12,1.05)+nut(432,462,-30,1.05)+nut(416,438,40,.98)+nut(464,458,70,1);
  return s+grainRect(54,.12)+bands(["a..a..a.....","aa.a.aa..b..",".aaaaa..bcb.","..aaa..bcacb",".aaaaa..bcb.","aa.a.aa..b..","a..a..a....."],{a:'#b23c22',b:'#d9971f',c:'#7d7a24'});
}
card({
  id: 'ignazhden', art: artIgnat, top: 504,
  colors: { ink: '#4c2d1a', title: '#8c2a17', accent: '#a5480f', muted: '#6c4a30', line: 'rgba(160,80,30,.32)', head: '#7a3016', seal: '#b23c22', panel: 'rgba(255,255,255,.45)', leaf: '#ffe7ae' },
  demo: { h: 'Честит Игнажден!', to: 'За Искра и Пламен', w: 'Нека първият гост прекрачи прага ви с добро сърце и донесе късмет за цялата година!', l: 'Първият гост е полазник. Той разравя огнището с клонка и нарича: колкото искри, толкова пилета, агнета, ярета и пари.' },
});
