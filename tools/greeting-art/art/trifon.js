function artTrifon(){
  let s=`<defs>${grain(45)}<linearGradient id="tf1" x2="0" y2="1"><stop offset="0" stop-color="#3a0d2a"/><stop offset=".22" stop-color="#7a1d3a"/><stop offset=".36" stop-color="#d0563f"/><stop offset=".43" stop-color="#f6a859"/><stop offset=".5" stop-color="#5a1230"/><stop offset="1" stop-color="#25071a"/></linearGradient>
  <radialGradient id="tf2"><stop offset="0" stop-color="#ffe9a6" stop-opacity=".9"/><stop offset=".4" stop-color="#ffc169" stop-opacity=".45"/><stop offset="1" stop-color="#ff9a52" stop-opacity="0"/></radialGradient>
  <linearGradient id="tf3" x2="0" y2="1"><stop offset="0" stop-color="#ffe3cf"/><stop offset=".45" stop-color="#d79bb0"/><stop offset="1" stop-color="#6e2446"/></linearGradient>
  <linearGradient id="tf4" x2="1"><stop offset="0" stop-color="#3b1d17"/><stop offset=".4" stop-color="#8a5538"/><stop offset=".6" stop-color="#6a3c28"/><stop offset="1" stop-color="#26100f"/></linearGradient>
  <radialGradient id="tf5" cx=".38" cy=".34" r=".78"><stop offset="0" stop-color="#e9b071"/><stop offset=".55" stop-color="#b06f36"/><stop offset="1" stop-color="#65361a"/></radialGradient>
  <linearGradient id="tf6" x2="1" y2="1"><stop offset="0" stop-color="#f4f6f8"/><stop offset=".5" stop-color="#a9b1bd"/><stop offset="1" stop-color="#5f6876"/></linearGradient>
  <linearGradient id="tf7" x2="0" y2="1"><stop offset="0" stop-color="#e0304c"/><stop offset="1" stop-color="#8f0f2e"/></linearGradient>
  <linearGradient id="tf8" x2="0" y2="1"><stop offset="0" stop-color="#5a1230" stop-opacity="0"/><stop offset="1" stop-color="#3d0c25"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#tf1)"/>`;
  const r=rnd(23);
  s+=`<circle cx="176" cy="330" r="210" fill="url(#tf2)"/><circle cx="176" cy="326" r="42" fill="#ffefbf"/>`;
  s+=`<path d="M0 368C60 340 118 352 170 344C240 332 300 358 366 338C430 320 490 336 540 326V420H0Z" fill="#8c3350" opacity=".9"/><path d="M0 388C90 360 190 376 280 368C380 358 460 370 540 352V440H0Z" fill="#6b2142"/>`;
  s+=`<path d="M0 396C120 376 220 384 320 380C420 376 490 380 540 374V960H0Z" fill="url(#tf3)"/><path d="M0 424H540V521H0Z" fill="url(#tf8)"/><rect y="520" width="540" height="440" fill="#3d0c25"/>`;
  // редовете на лозето
  for(let k=-6;k<=6;k++){const x0=300+k*20,x1=300+k*112;if(k===0)continue;s+=`<path d="M${x0} 384L${x1} 500" stroke="#8d3d62" stroke-width="2.4" opacity=".35"/>`;
    for(let j=0;j<5;j++){const t=[.03,.13,.28,.5,.82][j],x=x0+(x1-x0)*t,y=384+116*t,h=9+t*44;if(x<-10||x>550||(x>30&&x<420&&t>.2)||(x<190&&t>.6))continue;s+=`<path d="M${P(x)} ${P(y)}v${P(-h)}" stroke="#4a1d2c" stroke-width="${P(1.2+t*3)}" stroke-linecap="round"/><path d="M${P(x)} ${P(y-h*.55)}q${P(-h*.35)} ${P(-h*.12)} ${P(-h*.5)} ${P(-h*.5)}M${P(x)} ${P(y-h*.55)}q${P(h*.35)} ${P(-h*.1)} ${P(h*.55)} ${P(-h*.42)}" stroke="#4a1d2c" stroke-width="${P(.8+t*2)}" fill="none" stroke-linecap="round"/>`;}}
  // старата лоза — усукани стъбла
  s+=`<ellipse cx="262" cy="468" rx="104" ry="13" fill="#3d0c25" opacity=".5"/>`;
  const st=(d,w,c)=>`<path d="${d}" fill="none" stroke="#220d0d" stroke-width="${w+5}" stroke-linecap="round" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="${c}" stroke-width="${w}" stroke-linecap="round" stroke-linejoin="round"/>`;
  const hi=(d,w=2.6,c='#d99a6a',o=.8)=>`<path d="${d}" fill="none" stroke="${c}" stroke-width="${w}" stroke-linecap="round" opacity="${o}"/>`;
  s+=st('M238 462C262 430 288 410 272 372C258 340 226 330 238 292C244 276 254 272 262 262',19,'#5d3322')+st('M286 464C272 436 230 418 236 380C242 348 284 336 278 298C274 282 262 274 256 266',22,'#7a4a32')+st('M262 466C254 440 262 424 268 408',17,'#5d3322');
  s+=st('M250 280C228 262 206 268 184 256C174 250 166 244 158 240',17,'#6d402b')+st('M268 280C284 258 296 266 318 252',16,'#6d402b')+st('M260 276C262 252 274 244 270 220',14,'#7a4a32');
  s+=`<path d="M234 296C238 262 284 260 286 296C286 316 236 318 234 296Z" fill="#7a4a32"/>`;
  s+=hi('M280 456C266 430 226 414 231 378C236 346 276 336 273 302')+hi('M288 450C278 430 248 412 246 386C246 358 288 344 285 306',2.2,'#2a110f',.6)+hi('M232 458C256 430 280 408 268 376')+hi('M236 326C230 312 232 300 238 290',2.2)+hi('M246 268C226 254 206 260 186 250')+hi('M274 268C286 252 298 258 314 247')+hi('M258 262C258 248 268 240 265 224')+hi('M244 298C254 288 270 290 278 300',2.2,'#2a110f',.6)+hi('M248 306C256 298 266 300 272 308',2,'#2a110f',.5);
  s+=[[236,356,-20],[282,390,30],[236,430,-30]].map(([x,y,a])=>`<path d="M0 0C10 -5 20 -4 26 -12C24 2 12 8 0 0Z" fill="#a8704a" stroke="#220d0d" stroke-width="1.4" transform="translate(${x} ${y}) rotate(${a})"/>`).join('');
  // пресните резове
  const cut=(x,y,a,q)=>`<g transform="translate(${x} ${y}) rotate(${a})"><ellipse rx="${q}" ry="${P(q*.66)}" fill="#f6dfac" stroke="#7c4a2b" stroke-width="1.8"/><ellipse rx="${P(q*.5)}" ry="${P(q*.32)}" fill="none" stroke="#b98a52" stroke-width="1.2"/><circle r="1.5" fill="#8a5a34"/></g>`;
  // пръчката с пъпки
  s+=`<g fill="none" stroke-linecap="round"><path d="M196 258C176 226 142 214 134 180C128 152 140 126 164 114" stroke="#220d0d" stroke-width="10"/><path d="M196 258C176 226 142 214 134 180C128 152 140 126 164 114" stroke="#8a5236" stroke-width="6.5"/><path d="M194 254C174 224 140 212 132 180C126 152 138 128 160 116" stroke="#e0a373" stroke-width="1.8"/><path d="M134 184C112 182 96 166 102 150C107 138 121 142 117 153C114 160 106 158 108 151" stroke="#c07a50" stroke-width="2.6"/><path d="M164 114C182 100 202 106 201 120C200 131 187 130 190 121" stroke="#c07a50" stroke-width="2.6"/></g>`;
  s+=[[158,220,-140],[136,190,-10],[133,152,-150],[160,117,-50]].map(([x,y,a])=>`<path d="M0 0C4 -8 13 -8 18 0C13 6 4 6 0 0Z" fill="#eaa76f" stroke="#4a2418" stroke-width="1.4" transform="translate(${x} ${y}) rotate(${a})"/>`).join('');
  s+=cut(156,239,64,10)+cut(270,217,0,9)+cut(321,250,60,9);
  s+=`<path d="M170 239C186 240 214 256 236 262C228 266 210 262 196 260C186 257 172 250 170 239ZM284 264C290 250 304 248 312 243C314 252 298 262 284 264Z" fill="#fff3ea"/>`;
  // отрязаните пръчки на снега
  s+=`<g stroke-linecap="round" fill="none"><path d="M196 484L262 468M206 472L274 486M190 478L280 478" stroke="#4a2418" stroke-width="5"/><path d="M196 483L262 467M206 471L274 485M190 477L280 477" stroke="#c98658" stroke-width="1.4"/></g>`;
  // косерът
  s+=`<g transform="translate(96 428) rotate(28)"><path d="M-9 20L-11 -8L-32 -14V-44L-11 -38C-12 -66 12 -84 48 -70C26 -62 13 -48 13 -28L10 20L9 72H-9Z" fill="#2b0a18" opacity=".3" transform="translate(8 5)"/>
   <path d="M-9 22L-11 -8L-30 -14Q-34 -29 -30 -44L-11 -38C-12 -66 12 -84 48 -70C26 -62 13 -48 13 -28L10 22Z" fill="url(#tf6)" stroke="#3b4350" stroke-width="1.6" stroke-linejoin="round"/><path d="M48 -70C26 -62 13 -48 13 -28L10 18" fill="none" stroke="#fff" stroke-width="3"/><path d="M-30 -44Q-34 -29 -30 -14" fill="none" stroke="#fff" stroke-width="3"/><path d="M-6 16L-7 -34C-6 -52 4 -62 18 -66" fill="none" stroke="#6d7686" stroke-width="1.6"/>
   <path d="M-9 20H10L12 64Q12 78 1 78Q-10 78 -10 64Z" fill="url(#tf5)" stroke="#4a2410" stroke-width="1.6"/><rect x="-11" y="17" width="23" height="8" rx="2" fill="#c9a24d" stroke="#6d4f16" stroke-width="1"/><circle cx="1" cy="38" r="2.4" fill="#f3d9a4"/><circle cx="1" cy="58" r="2.4" fill="#f3d9a4"/></g>`;
  // струята вино и петното в снега
  s+=`<path d="M284 468C300 452 326 458 344 454C366 450 396 458 402 466C396 480 370 476 352 484C330 490 312 480 300 480C290 478 280 476 284 468Z" fill="#8f0f2e"/><path d="M302 468C318 460 332 464 346 460C362 458 380 462 386 466C376 472 360 470 344 474C328 478 310 474 302 468Z" fill="#d22a48"/>`;
  s+=`<path d="M350 212C338 226 335 260 336 310C337 360 334 410 330 462C332 470 350 470 352 462C348 412 350 360 349 312C348 266 350 240 364 226Z" fill="url(#tf7)"/><path d="M350 222C343 240 341 280 342 320C343 360 341 410 340 456" fill="none" stroke="#ff9aa8" stroke-width="2.4" stroke-linecap="round" opacity=".8"/>`;
  s+=[[322,446,5],[364,444,6],[312,430,3.4],[376,428,3.6],[356,424,3],[328,420,2.6],[390,446,3]].map(([x,y,q])=>`<circle cx="${x}" cy="${y}" r="${q}" fill="#d22a48"/><circle cx="${P(x-q*.3)}" cy="${P(y-q*.3)}" r="${P(q*.28)}" fill="#ffc2c8"/>`).join('');
  // бъклицата
  s+=`<g transform="translate(428 154) rotate(-38)"><path d="M-48 -44C-60 -104 58 -108 50 -44" fill="none" stroke="#8a2030" stroke-width="7"/><path d="M-48 -44C-60 -104 58 -108 50 -44" fill="none" stroke="#f1c98a" stroke-width="2.400" stroke-dasharray="5 5"/>
   <rect x="-13" y="-94" width="26" height="34" rx="4" fill="url(#tf5)" stroke="#5a2f16" stroke-width="1.600" transform="rotate(-90 0 0) translate(0 0)"/>
   <circle r="68" fill="#2b0a18" opacity=".35" cx="5" cy="8"/><circle r="66" fill="url(#tf5)"/><circle r="66" fill="none" stroke="#55290f" stroke-width="3"/><circle r="55" fill="none" stroke="#55290f" stroke-width="2"/><circle r="51" fill="none" stroke="#f3cd90" stroke-width="1.600"/>`;
  for(let i=0;i<24;i++){const a=i*15*D;s+=`<path d="M${P(56*Math.cos(a))} ${P(56*Math.sin(a))}L${P(64*Math.cos(a+.13))} ${P(64*Math.sin(a+.13))}L${P(56*Math.cos(a+.26))} ${P(56*Math.sin(a+.26))}Z" fill="#6a3516" opacity=".7"/>`;}
  for(let i=0;i<12;i++)s+=`<path d="${leaf(40,7.5)}" transform="rotate(${i*30}) translate(8 0)" fill="${i%2?'#7c421c':'#f0c281'}" stroke="#55290f" stroke-width="1"/>`;
  s+=`<circle r="10" fill="#a3202f" stroke="#f3cd90" stroke-width="2"/><ellipse cx="-24" cy="-34" rx="20" ry="9" fill="#fff" opacity=".18" transform="rotate(-38 -24 -34)"/></g>`;
  return s+grainRect(45)+bands(["....aa....bb","...aaaa..bb.","..aabbaabb..","...aaaa..bb.","....aa....bb"],{a:'#c23a5a',b:'#f0b36b'});
}
card({
  id: 'trifon', art: artTrifon, top: 494,
  colors: { ink: '#f6e3dc', title: '#fff1df', accent: '#f6b26b', muted: '#e2c2c0', line: 'rgba(246,178,107,.38)', head: '#f8d9ae', seal: '#e79a55', panel: 'rgba(0,0,0,.15)', leaf: '#3a0c22' },
  demo: { h: 'Честит<br>Трифон Зарезан!', w: 'Пълни бъчви, сладко вино и весела дружина! Нека годината ви бъде плодородна.', l: 'Лозарят отрязва първите три пръчки и полива лозата с червено вино. После мъжете си избират цар на лозята и го венчават с корона от лозови пръчки.' },
});
