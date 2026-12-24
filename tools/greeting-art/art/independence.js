function artIndependence(){
  let s=`<defs>${grain(23)}<linearGradient id="in1" x2="0" y2="1"><stop offset="0" stop-color="#4a0f2a"/><stop offset=".16" stop-color="#8d1f35"/><stop offset=".29" stop-color="#d2503a"/><stop offset=".38" stop-color="#f3a04e"/><stop offset=".47" stop-color="#5a1230"/><stop offset="1" stop-color="#2a0716"/></linearGradient>
  <radialGradient id="in2"><stop offset="0" stop-color="#fff6d2"/><stop offset=".7" stop-color="#ffe08c"/><stop offset="1" stop-color="#ffc65e"/></radialGradient>
  <radialGradient id="in3"><stop offset=".3" stop-color="#ffd978" stop-opacity=".6"/><stop offset="1" stop-color="#ff9e4a" stop-opacity="0"/></radialGradient>
  <linearGradient id="in4" x2="1" y2="0"><stop offset="0" stop-color="#f3d9ae"/><stop offset="1" stop-color="#c58d66"/></linearGradient>
  <linearGradient id="in5" x2="0" y2="1"><stop offset="0" stop-color="#7a3a3c"/><stop offset="1" stop-color="#3d1428"/></linearGradient>
  <linearGradient id="in6" x2="0" y2="1"><stop offset="0" stop-color="#fbb765"/><stop offset="1" stop-color="#8a2a3a"/></linearGradient>
  <linearGradient id="in8" x2="0" y2="1"><stop offset="0" stop-color="#561130"/><stop offset=".25" stop-color="#561130"/><stop offset="1" stop-color="#52102d" stop-opacity="0"/></linearGradient><linearGradient id="in7" x2="0" y2="1"><stop offset="0" stop-color="#b98260"/><stop offset="1" stop-color="#7a4244"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#in1)"/><circle cx="276" cy="222" r="240" fill="url(#in3)"/><circle cx="276" cy="222" r="112" fill="url(#in2)"/>`;
  // златни фойерверки
  [[92,140,46],[452,150,52],[404,86,24],[150,92,22]].forEach(([x,y,q],j)=>{let d='';for(let i=0;i<22;i++){const a=(i*360/22+j*7)*D,u=i%2?.72:1;d+=`M${P(x+q*.3*Math.cos(a))} ${P(y+q*.3*Math.sin(a))}Q${P(x+q*.75*u*Math.cos(a))} ${P(y+q*.7*u*Math.sin(a))} ${P(x+q*u*Math.cos(a))} ${P(y+q*u*Math.sin(a)+q*.1)}`;s+=`<circle cx="${P(x+q*u*Math.cos(a))}" cy="${P(y+q*u*Math.sin(a)+q*.1)}" r="${i%2?1.3:1.9}" fill="#fff0bd"/>`;}s+=`<path d="${d}" stroke="#ffd779" stroke-width="1.3" fill="none" stroke-linecap="round" opacity=".8"/>`;});
  // далечни хълмове
  s+=`<path d="M0 352C60 322 110 330 160 344C250 330 330 326 400 338C450 318 500 322 540 334V480H0Z" fill="#a83f3f" opacity=".75"/>`;
  const W=(pts,h,f,mer)=>{let d='M'+pts.map(p=>p.join(' ')).join('L');const rev=[...pts].reverse().map(([x,y])=>`${x} ${y+h}`).join('L');let o=`<path d="${d}L${rev}Z" fill="${f}"/>`,m='';for(let i=1;i<pts.length;i++){const [x0,y0]=pts[i-1],[x1,y1]=pts[i],l=Math.hypot(x1-x0,y1-y0),k=Math.floor(l/mer);for(let j=0;j<k;j++){const t=(j+.2)/k,x=x0+(x1-x0)*t,y=y0+(y1-y0)*t,dx=(x1-x0)/l*mer*.55,dy=(y1-y0)/l*mer*.55;m+=`M${P(x)} ${P(y+1)}v-6l${P(dx)} ${P(dy)}v6z`;}}return o+`<path d="${m}" fill="${f}"/>`;};
  // хълмът
  s+=`<path d="M22 452C60 420 92 392 128 366C160 344 196 318 236 306C262 300 300 300 328 308C372 322 420 356 458 388C486 410 510 436 528 456Z" fill="url(#in5)"/>`;
  s+=`<path d="M128 366C160 344 196 318 236 306C262 300 290 300 300 302C250 316 200 350 160 390C130 418 90 440 40 452H22C60 420 92 392 128 366Z" fill="#e07a4a" opacity=".28"/>`;
  const tree=(x,y,q,c)=>`<path d="M${x} ${P(y-q*1.5)}C${P(x+q*.9)} ${P(y-q*1.4)} ${P(x+q)} ${P(y-q*.3)} ${P(x+q*.5)} ${y}H${P(x-q*.5)}C${P(x-q)} ${P(y-q*.3)} ${P(x-q*.9)} ${P(y-q*1.4)} ${x} ${P(y-q*1.5)}Z" fill="${c}"/>`;
  const r=rnd(17);
  for(let i=0;i<54;i++){const x=70+r()*400,h=x<270?306+(270-x)*.62:306+(x-290)*.55,y=h+22+r()*(438-h-22);s+=tree(P(x),P(y),P(6+r()*7),['#4b2430','#5d2c33','#73393a','#3a1628'][Math.floor(r()*4)]);}
  // горната крепостна стена на Патриаршията
  s+=W([[184,322],[222,303],[276,297],[334,304],[374,326]],22,'url(#in7)',9);
  [[180,344,13],[196,342,10],[212,336,9],[362,342,11],[378,348,13],[344,336,9],[240,330,8],[318,330,8]].forEach(([x,y,q],i)=>s+=tree(x,y,q,['#5d2c33','#73393a','#4b2430'][i%3]));
  // Патриаршеската църква: кула-камбанария и купол
  s+=`<rect x="246" y="226" width="86" height="76" fill="url(#in4)"/><path d="M240 228L289 204L338 228Z" fill="#9a3b34"/><path d="M289 204L338 228H289Z" fill="#6f2630"/>`;
  s+=`<rect x="284" y="184" width="34" height="28" fill="#e2b98c"/><rect x="304" y="184" width="14" height="28" fill="#a66f58" opacity=".7"/><path d="M280 186C282 170 294 164 301 162C308 164 320 170 322 186Z" fill="#b5493a"/><path d="M301 162C308 164 320 170 322 186H306C308 176 305 168 301 162Z" fill="#782b33"/><path d="M301 163V146M296 152H306" stroke="#782b33" stroke-width="2.4"/>`;
  [289,297,305,313].forEach(x=>s+=`<path d="M${x-2} 206V194a2 2 0 0 1 4 0V206Z" fill="#5a2430"/>`);
  s+=`<rect x="204" y="150" width="44" height="154" fill="url(#in4)"/><rect x="236" y="150" width="12" height="154" fill="#8f5548" opacity=".6"/><path d="M198 152L226 112L254 152Z" fill="#b5493a"/><path d="M226 112L254 152H230Z" fill="#782b33"/><path d="M226 113V92M220 99H232" stroke="#ffe9a8" stroke-width="2.4"/>`;
  // редуване на камък и тухла
  let br='';for(let y=164;y<300;y+=12)br+=`M204 ${y}h44`;for(let y=236;y<300;y+=12)br+=`M248 ${y}h84`;s+=`<path d="${br}" stroke="#a8463a" stroke-width="2.6" opacity=".55"/>`;
  s+=`<path d="M211 192V172a6 6 0 0 1 12 0V192ZM229 192V172a6 6 0 0 1 12 0V192Z" fill="#4a1a2a"/><path d="M217 173C221 174 220 181 223 185H211C214 181 213 174 217 173ZM235 173C239 174 238 181 241 185H229C232 181 231 174 235 173Z" fill="#ffd36e"/><path d="M222 226V212a4 4 0 0 1 8 0V226Z" fill="#4a1a2a"/>`;
  [262,289,316].forEach(x=>s+=`<path d="M${x-7} 288V256a7 7 0 0 1 14 0V288Z" fill="#7a3038"/><path d="M${x-4} 288V258a4 4 0 0 1 8 0V288Z" fill="#ffd06a"/>`);
  s+=`<path d="M218 304V288a8 8 0 0 1 16 0V304Z" fill="#4a1a2a"/>`;
  // долната стена, порта и кули
  s+=W([[52,424],[104,394],[166,384],[214,392]],26,'url(#in7)',11)+W([[214,392],[300,398],[380,388],[436,372],[492,414]],26,'url(#in7)',11);
  const tower=(x,y,w,h)=>{let m='';const k=4,q=w/(k*2-1);for(let i=0;i<k;i++)m+=`M${P(x-3+i*(w+6)/(k-.35))} ${y}v-8h${P((w+6)/(k*1.65))}v8z`;return `<rect x="${x}" y="${y}" width="${w}" height="${h}" fill="url(#in4)"/><rect x="${P(x+w*.62)}" y="${y}" width="${P(w*.38)}" height="${h}" fill="#7d4344" opacity=".62"/><rect x="${x-3}" y="${y-2}" width="${w+6}" height="7" fill="#d9ab80"/><path d="${m}" fill="#ecca9c"/><path d="M${P(x+w*.4)} ${y+30}v-10a3 3 0 0 1 6 0v10z" fill="#4a1a2a"/><path d="M${x} ${y+14}h${w}M${x} ${y+38}h${w}M${x} ${y+50}h${w}" stroke="#9a5548" stroke-width="1" opacity=".5"/>`;};
  s+=tower(88,372,32,58)+tower(424,344,40,72);
  s+=tower(196,366,44,64)+`<path d="M206 430V412a12 12 0 0 1 24 0V430Z" fill="#3a1024"/><path d="M212 430V414a6 7 0 0 1 12 0V430Z" fill="#ffc862" opacity=".85"/>`;
  // знамето
  s+=`<path d="M444 336V276" stroke="#f3d9ae" stroke-width="2.4" stroke-linecap="round"/><path d="M445 278C458 272 470 284 488 277V288C470 295 458 283 445 289Z" fill="#fff8ea"/><path d="M445 289C458 283 470 295 488 288V299C470 306 458 294 445 300Z" fill="#23875a"/><path d="M445 300C458 294 470 306 488 299V310C470 317 458 305 445 311Z" fill="#c8202c"/>`;
  // Янтра
  s+=`<path d="M0 452C90 432 170 436 262 440C350 444 450 438 540 450V500H0Z" fill="url(#in6)"/>`;
  [[60,456,60],[180,450,44],[300,458,70],[420,454,50],[236,466,40],[486,464,34],[110,468,36]].forEach(([x,y,w])=>s+=`<path d="M${x-w/2} ${y}Q${x} ${y-3} ${x+w/2} ${y}" stroke="#ffe3a0" stroke-width="2" fill="none" stroke-linecap="round" opacity=".6"/>`);
  s+=`<path d="M0 478C80 462 170 482 270 476C370 470 460 484 540 470V560H0Z" fill="url(#in8)"/>`;
  s+=`<path d="M356 176q6-6 11 0q5-6 11 0q-6-2-11 4q-5-6-11-4ZM150 214q5-5 9 0q4-5 9 0q-5-2-9 3q-4-5-9-3ZM386 214q4-4 8 0q4-4 8 0q-4-1-8 3q-4-4-8-3Z" fill="#4a0f2a"/>`;
  const M=["y..yy..y","yyyyyyyy",".y.rr.y.",".yryyry.",".y.rr.y.","yyyyyyyy"];
  return s+grainRect(23,.14)+bands(M,{y:'#edbd62',r:'#e2574a'},3);
}
card({
  id: 'independence', art: artIndependence, top: 494,
  colors: { ink: '#f8e6dc', title: '#fff2dc', accent: '#f4c266', muted: '#e6c6c0', line: 'rgba(244,194,102,.38)', head: '#ffe2a6', seal: '#f4c266', panel: 'rgba(0,0,0,.16)', leaf: '#4a0f2a' },
  demo: { h: 'Честит Ден на<br>Независимостта!', w: 'Да носим с гордост името български и да градим заедно онова, което остава след нас.', l: 'На 22 септември 1908 г. в църквата „Св. Четиридесет мъченици“ и на Царевец в Търново е провъзгласена независимостта на България.' },
});
