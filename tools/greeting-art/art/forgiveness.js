function artForgive(){
  let s=`<defs>${grain(46)}<linearGradient id="fg1" x2="0" y2="1"><stop offset="0" stop-color="#161a44"/><stop offset=".3" stop-color="#39306f"/><stop offset=".47" stop-color="#7c3f6e"/><stop offset=".6" stop-color="#241a45"/><stop offset="1" stop-color="#0f0d28"/></linearGradient>
  <radialGradient id="fg2"><stop offset="0" stop-color="#ffcf6b" stop-opacity=".85"/><stop offset=".4" stop-color="#ff8a35" stop-opacity=".45"/><stop offset="1" stop-color="#ff5a2a" stop-opacity="0"/></radialGradient>
  <linearGradient id="fg3" x2="0" y2="1"><stop offset="0" stop-color="#ff5a22" stop-opacity=".75"/><stop offset="1" stop-color="#e02f1a"/></linearGradient>
  <linearGradient id="fg4" x2="0" y2="1"><stop offset="0" stop-color="#ffb02e"/><stop offset="1" stop-color="#ff6a1f"/></linearGradient>
  <linearGradient id="fg5" x2="0" y2="1"><stop offset="0" stop-color="#ffe98a"/><stop offset="1" stop-color="#fff7cf"/></linearGradient>
  <radialGradient id="fg6" cx=".4" cy=".34" r=".78"><stop offset="0" stop-color="#ffffff"/><stop offset=".55" stop-color="#fbeedd"/><stop offset=".85" stop-color="#eebf95"/><stop offset="1" stop-color="#d98a5c"/></radialGradient>
  <linearGradient id="fg7" x2="0" y2="1"><stop offset="0" stop-color="#8a5a3c"/><stop offset=".5" stop-color="#5d3828"/><stop offset="1" stop-color="#2d1a20"/></linearGradient>
  <linearGradient id="fg8" x2="1"><stop offset="0" stop-color="#2d1a20"/><stop offset=".7" stop-color="#6a4130"/><stop offset="1" stop-color="#c0764a"/></linearGradient>
  <linearGradient id="fg9" x2="1"><stop offset="0" stop-color="#c0764a"/><stop offset=".3" stop-color="#6a4130"/><stop offset="1" stop-color="#2d1a20"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#fg1)"/>`;
  const r=rnd(14);
  for(let i=0;i<46;i++){const x=40+r()*460,y=112+r()*180;s+=`<circle cx="${P(x)}" cy="${P(y)}" r="${P(.6+r()*1.2)}" fill="#ffeecb" opacity="${P(.3+r()*.6)}"/>`;}
  // хълмове и село
  s+=`<path d="M0 372C70 336 130 350 190 338C270 322 330 346 400 326C460 312 500 330 540 322V480H0Z" fill="#3c2a60"/>`;
  const hut=(x,y,w)=>`<path d="M${x} ${y}V${y-w*.42}H${x+w}V${y}Z" fill="#1f1840"/><path d="M${P(x-w*.14)} ${P(y-w*.4)}L${P(x+w*.2)} ${P(y-w*.76)}H${P(x+w*.8)}L${P(x+w*1.14)} ${P(y-w*.4)}Z" fill="#171234"/><rect x="${P(x+w*.2)}" y="${P(y-w*.32)}" width="${P(w*.18)}" height="${P(w*.2)}" fill="#ffc659"/><rect x="${P(x+w*.62)}" y="${P(y-w*.32)}" width="${P(w*.18)}" height="${P(w*.2)}" fill="#ffc659"/>`;
  s+=hut(62,360,30)+hut(108,354,24)+hut(414,344,30)+hut(460,342,24)+hut(382,350,20);
  // далечни огньове по хълмовете
  s+=[[158,340],[350,334],[498,326]].map(([x,y])=>`<circle cx="${x}" cy="${y-4}" r="18" fill="url(#fg2)"/><path d="M${x} ${y-14}C${x+7} ${y-6} ${x+5} ${y} ${x} ${y}C${x-5} ${y} ${x-7} ${y-6} ${x} ${y-14}Z" fill="#ffb648"/>`).join('');
  s+=`<path d="M0 408C100 378 180 396 270 398C360 400 450 380 540 396V960H0Z" fill="#241a45"/><ellipse cx="270" cy="440" rx="250" ry="46" fill="url(#fg2)"/>`;
  s+=`<circle cx="270" cy="350" r="245" fill="url(#fg2)"/>`;
  // големият огън
  const F=(d,f,o=1)=>`<path d="${d}" fill="${f}" opacity="${o}"/>`;
  s+=F('M270 438C196 440 158 402 170 352C176 326 196 318 194 288C212 300 218 318 214 334C226 312 228 282 212 256C246 270 256 300 254 322C270 296 276 250 262 206C304 238 316 282 308 322C322 312 328 296 324 274C346 296 348 322 342 338C352 334 358 326 358 312C380 352 378 436 270 438Z','url(#fg3)');
  s+=F('M270 438C214 440 186 406 200 366C206 348 220 340 220 320C234 334 236 348 232 360C250 344 262 312 256 278C286 302 294 332 286 362C300 356 308 342 308 326C326 348 324 362 320 374C328 372 332 366 334 358C344 394 328 438 270 438Z','url(#fg4)');
  s+=F('M270 438C232 438 216 412 228 386C234 374 244 370 246 354C256 364 258 376 254 386C268 376 276 356 272 338C292 354 296 376 290 394C298 392 304 384 304 376C316 402 306 438 270 438Z','url(#fg5)');
  s+=`<g stroke-linecap="round"><path d="M192 446L334 426M206 424L350 446M178 438H362" stroke="#1c0f1c" stroke-width="15"/><path d="M194 442L332 423M208 421L348 442M182 434H358" stroke="#a8522a" stroke-width="3.500"/><path d="M230 434l14 0M270 434l20 0M308 434l12 0" stroke="#ffd45e" stroke-width="4"/></g>`;
  for(let i=0;i<44;i++){const y=130+r()*230,x=270+(r()-.5)*(120+(360-y)*.95);if(x<50||x>490)continue;s+=`<circle cx="${P(x)}" cy="${P(y)}" r="${P(.9+r()*2.1)}" fill="${['#ffd36b','#ffab3f','#ff7a35'][i%3]}" opacity="${P(.5+r()*.5)}"/>`;}
  // хорото край огъня — само силуети
  const man=(x,y,k)=>`<g transform="translate(${x} ${y}) scale(${k} ${Math.abs(k)})" fill="#120d2c"><circle cy="-52" r="6"/><path d="M-7 -57C-7 -66 7 -66 7 -57L9 -55H-9Z"/><path d="M-8 -45H8L9 -22H-9Z"/><path d="M-9 -24H9L12 -8L8 0H3L1 -14L-5 0H-10L-7 -12Z"/></g>`;
  const wom=(x,y,k)=>`<g transform="translate(${x} ${y}) scale(${k} ${Math.abs(k)})" fill="#120d2c"><path d="M-7 -50C-8 -62 8 -62 7 -50L9 -42H-9Z"/><path d="M-7 -45H7L6 -30L14 -3H-14L-6 -30Z"/><path d="M-6 -4L-8 1H-2ZM5 -4L3 1H9Z"/></g>`;
  const arms=(a,b,y)=>`<path d="M${a} ${y}Q${(a+b)/2} ${y+14} ${b} ${y}" fill="none" stroke="#120d2c" stroke-width="4.6" stroke-linecap="round"/>`;
  s+=arms(66,98,421)+arms(98,130,424)+arms(130,160,428)+arms(380,410,428)+arms(410,442,424)+arms(442,474,421);
  s+=wom(66,462,1)+man(98,465,1)+wom(130,468,.98)+man(160,471,.98)+man(380,471,-.98)+wom(410,468,-.98)+man(442,465,-1)+wom(474,462,-1);
  // чардакът: греда и колони
  const post=(x,w,f)=>`<path d="M${x} 92H${x+w}V486H${x}Z" fill="url(#${f})"/>`;
  s+=post(0,30,'fg8')+post(510,30,'fg9')+`<path d="M30 106C36 134 62 142 84 106ZM510 106C504 134 478 142 456 106Z" fill="#3d2428"/>`;
  s+=`<rect y="80" width="540" height="30" fill="url(#fg7)"/><path d="M0 110H540" stroke="#ff9a55" stroke-width="2" opacity=".7"/><path d="M12 90C80 86 120 96 200 90S360 96 420 90M320 101C380 97 440 104 528 99M40 102C90 98 140 104 190 101" stroke="#2d1a20" stroke-width="1.500" fill="none" opacity=".6"/>`;
  s+=`<path d="M0 474H540V486H0Z" fill="#3d2428"/><path d="M0 474H540" stroke="#c0764a" stroke-width="2" opacity=".8"/><path d="M0 486H540V500H0Z" fill="#0f0d28" opacity=".3"/>`;
  // люлеещото се яйце на конец
  const E=(a,o)=>`<g transform="rotate(${a} 270 96)" opacity="${o}"><path d="M270 96V168" stroke="#ff8f7a" stroke-width="2"/><path d="${egg(37,47)}" transform="translate(270 214)" fill="#ffe9cf"/></g>`;
  s+=E(29,.16)+E(17,.26);
  s+=`<g transform="rotate(4 270 96)"><path d="M270 100V170" stroke="#5a0f18" stroke-width="5" opacity=".5" transform="translate(2 1)"/><path d="M270 98V176" stroke="#e8323a" stroke-width="3.600"/><path d="M270 98V176" stroke="#ff9a8a" stroke-width="1.200" stroke-dasharray="4 4"/><path d="${egg(39,50)}" transform="translate(270 216)" fill="url(#fg6)"/><path d="M270 168C262 184 258 238 270 265M270 168C278 184 282 238 270 265" fill="none" stroke="#e8323a" stroke-width="3"/><path d="M231 226C250 236 290 236 309 226" fill="none" stroke="#e8323a" stroke-width="3"/><path d="M270 168C256 152 246 160 254 168C260 173 266 172 270 168C284 152 294 160 286 168C280 173 274 172 270 168Z" fill="none" stroke="#e8323a" stroke-width="3"/><ellipse cx="253" cy="198" rx="8" ry="14" fill="#fff" opacity=".9" transform="rotate(18 253 198)"/></g>`;
  s+=[258,264,270,276,282].map((x,i)=>`<path d="M${x-3} 78L${x+3} 112" stroke="${i%2?'#ff7a6a':'#d4262f'}" stroke-width="4"/>`).join('');
  return s+grainRect(46)+bands(["a.........","aa...b...a",".aa.bcb.aa","..aabcbaa.","...aabaa..","....aaa...",".....a...."],{a:'#e2572b',b:'#ffb23e',c:'#fff0b8'});
}
card({
  id: 'forgiveness', art: artForgive, top: 502,
  colors: { ink: '#ece2f3', title: '#fff1dc', accent: '#ffb35c', muted: '#cfc2e0', line: 'rgba(255,179,92,.36)', head: '#ffd9a6', seal: '#f58a3c', panel: 'rgba(0,0,0,.2)', leaf: '#1b1540' },
  demo: { h: 'Простено да ти е!', to: 'За моето семейство', w: 'Прости ми, ако с нещо съм те наранил. Нека огънят отнесе лошото и остане само обичта.', l: 'На Сирни заговезни се иска и се дава прошка, палят се огньове, а на трапезата яйце на червен конец се люлее от уста на уста — това е хамкането.' },
});
