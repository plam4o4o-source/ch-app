function artAndrey(){
  let s=`<defs>${grain(56)}<linearGradient id="an_1" x2="0" y2="1"><stop offset="0" stop-color="#8fa39a"/><stop offset=".25" stop-color="#c6d0c3"/><stop offset=".45" stop-color="#ece9d8"/><stop offset="1" stop-color="#e4dcc4"/></linearGradient>
  <radialGradient id="an_2"><stop offset="0" stop-color="#fff6dc" stop-opacity=".95"/><stop offset="1" stop-color="#fff6dc" stop-opacity="0"/></radialGradient>
  <radialGradient id="an_3" cx=".5" cy=".3" r=".75"><stop offset="0" stop-color="#9a6238"/><stop offset=".55" stop-color="#6d4024"/><stop offset="1" stop-color="#3c2114"/></radialGradient>
  <radialGradient id="an_4" cx=".5" cy=".4" r=".7"><stop offset="0" stop-color="#a86e42"/><stop offset=".6" stop-color="#7c4a2b"/><stop offset="1" stop-color="#4f2c19"/></radialGradient>
  <radialGradient id="an_5" cx=".5" cy=".35" r=".75"><stop offset="0" stop-color="#e3bd8c"/><stop offset="1" stop-color="#b17f50"/></radialGradient>
  <radialGradient id="an_6"><stop offset="0" stop-color="#fbeac6"/><stop offset=".7" stop-color="#f0d29b"/><stop offset="1" stop-color="#dcb274"/></radialGradient>
  <linearGradient id="an_7" x2="0" y2="1"><stop offset="0" stop-color="#fff0a0"/><stop offset=".5" stop-color="#f6c63a"/><stop offset="1" stop-color="#cf8a17"/></linearGradient>
  <linearGradient id="an_8" x2="1"><stop offset="0" stop-color="#d06a3a"/><stop offset=".4" stop-color="#b34d28"/><stop offset="1" stop-color="#6b2614"/></linearGradient>
  <linearGradient id="an_9" x2="0" y2="1"><stop offset="0" stop-color="#e8e2cd" stop-opacity="0"/><stop offset="1" stop-color="#e8e2cd"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#an_1)"/>`;
  const r=rnd(29),cx=270,cy=336;
  s+=`<circle cx="270" cy="200" r="250" fill="url(#an_2)"/>`;
  // гората в мъглата
  const pine=(x,y,h,c)=>{let d='';const w=h*.23;d+=`M${P(x-h*.018)} ${y}V${P(y-h*.2)}H${P(x+h*.018)}V${y}Z`;for(let k=0;k<6;k++){const q=w*(1-k*.15),t=y-h*.12-k*h*.145,p=h*.24;d+=`M${P(x-q)} ${P(t)}Q${P(x-q*.4)} ${P(t-p*.35)} ${P(x)} ${P(t-p)}Q${P(x+q*.4)} ${P(t-p*.35)} ${P(x+q)} ${P(t)}Q${P(x+q*.5)} ${P(t-p*.08)} ${P(x)} ${P(t-p*.02)}Q${P(x-q*.5)} ${P(t-p*.08)} ${P(x-q)} ${P(t)}Z`;}return `<path d="${d}" fill="${c}"/>`;};
  [[30,390,250],[104,384,220],[160,380,180],[210,378,170],[326,378,170],[380,380,190],[440,384,226],[512,390,256]].forEach(([x,y,h])=>s+=pine(x,y,h,'#b3c0b4'));
  s+=`<path d="M0 360C120 334 420 334 540 360V440H0Z" fill="#dfe2d2" opacity=".75"/>`;
  [[-2,428,320],[70,424,262],[134,420,200],[410,420,204],[472,424,268],[544,428,326]].forEach(([x,y,h])=>s+=pine(x,y,h,'#7f978a'));
  s+=`<path d="M0 404C120 376 420 376 540 404V470H0Z" fill="#e4e4d4" opacity=".8"/>`;
  s+=pine(24,462,250,'#476357')+pine(516,462,256,'#476357');
  // мечката
  const fur=(x,y,a,l,c,w=2.400)=>`<path d="M${P(x)} ${P(y)}l${P(l*Math.cos(a*D))} ${P(l*Math.sin(a*D))}" stroke="${c}" stroke-width="${w}" stroke-linecap="round"/>`;
  s+=`<ellipse cx="270" cy="470" rx="190" ry="16" fill="#4d4a38" opacity=".35"/>`;
  s+=`<path d="M270 178C330 178 372 206 396 252C420 300 424 360 412 408C406 440 396 462 382 472H158C144 462 134 440 128 408C116 360 120 300 144 252C168 206 210 178 270 178Z" fill="url(#an_3)"/>`;
  // уши
  [[-1],[1]].forEach(([d])=>s+=`<g transform="translate(270 0) scale(${d} 1)"><path d="M52 122C46 92 62 74 84 78C108 84 112 114 94 134Z" fill="#6d4024"/><path d="M62 120C58 100 68 88 82 91C97 96 98 114 88 126Z" fill="#c08a68"/><path d="M60 122C62 112 68 108 74 112M70 126C72 118 78 114 84 118" stroke="#6d4024" stroke-width="4" stroke-linecap="round" fill="none"/></g>`);
  // глава
  s+=`<path d="M270 92C316 90 354 116 364 158C372 176 380 190 372 204C366 236 326 262 270 262C214 262 174 236 168 204C160 190 168 176 176 158C186 116 224 90 270 92Z" fill="url(#an_4)"/>`;
  s+=`<path d="M176 160L160 172L172 174L158 190L172 192L164 208L178 208L174 224L192 224M364 160L380 172L368 174L382 190L368 192L376 208L362 208L366 224L348 224" fill="#6b3f24" stroke="#6b3f24" stroke-width="5" stroke-linejoin="round"/>`;
  s+=`<path d="M270 100C262 122 262 146 266 168H274C278 146 278 122 270 100Z" fill="#c48a58" opacity=".55"/><path d="M226 132C236 122 250 124 256 134M314 132C304 122 290 124 284 134" stroke="#c48a58" stroke-width="7" stroke-linecap="round" fill="none" opacity=".7"/>`;
  // муцуна
  s+=`<path d="M270 166C304 164 322 190 318 214C314 240 296 252 270 252C244 252 226 240 222 214C218 190 236 164 270 166Z" fill="url(#an_5)"/><path d="M248 184C250 172 290 172 292 184C292 198 278 206 270 206C262 206 248 198 248 184Z" fill="#2a1713"/><ellipse cx="262" cy="181" rx="8" ry="3.600" fill="#fff" opacity=".45"/><path d="M270 206V220M270 220C264 232 250 234 242 226M270 220C276 232 290 234 298 226" stroke="#3c2114" stroke-width="4" stroke-linecap="round" fill="none"/>`;
  s+=[[238,208],[232,216],[242,217],[302,208],[308,216],[298,217]].map(([x,y])=>`<circle cx="${x}" cy="${y}" r="1.700" fill="#6d4024"/>`).join('');
  // очи
  s+=[234,306].map(x=>`<ellipse cx="${x}" cy="153" rx="10.500" ry="10" fill="#4a2817"/><circle cx="${x}" cy="154" r="8" fill="#1a0f0c"/><circle cx="${x-2.6}" cy="150.500" r="2.900" fill="#fff"/><circle cx="${x+3}" cy="157" r="1.300" fill="#fff" opacity=".7"/>`).join('');
  // козина
  for(let i=0;i<40;i++){const u=r()*6.28,q=.55+r()*.4,x=270+88*q*Math.cos(u),y=172+74*q*Math.sin(u);if(Math.hypot((x-270)/62,(y-196)/60)<1||(Math.abs(y-153)<16&&Math.abs(Math.abs(x-270)-36)<17))continue;s+=fur(x,y,Math.atan2(y-150,x-270)/D+(r()-.5)*30,7+r()*6,r()>.4?'#b87c4c':'#7f4c2c',2);}
  for(let i=0;i<44;i++){const d=i%2?1:-1,y=270+r()*170,x=270+d*(108+r()*30);s+=fur(x,y,90-d*(8+r()*22),9+r()*8,r()>.5?'#a86e42':'#3c2114',2.400);}
  // дървеният медальон
  s+=`<ellipse cx="${cx+3}" cy="${cy+9}" rx="104" ry="103" fill="#1f110b" opacity=".45"/><circle cx="${cx}" cy="${cy}" r="102" fill="#5b3a24"/>`;
  for(let i=0;i<40;i++)s+=`<path d="M0 -96V-104" stroke="${i%3?'#7d5535':'#3c2414'}" stroke-width="${i%2?6:4}" stroke-linecap="round" transform="translate(${cx} ${cy}) rotate(${i*9+(i%4)})"/>`;
  s+=`<circle cx="${cx}" cy="${cy}" r="93" fill="url(#an_6)" stroke="#a87440" stroke-width="2"/>`;
  [86,79,70.500].forEach((q,i)=>s+=`<ellipse cx="${cx+i-1}" cy="${cy+1-i}" rx="${q}" ry="${q-1.500}" fill="none" stroke="#b9844c" stroke-width="${1.800-i*.3}" opacity="${P(.6-i*.14)}"/>`);
  s+=`<path d="M186 300L200 306M350 384L338 376M330 262L322 274" stroke="#a87440" stroke-width="2.200" stroke-linecap="round" opacity=".7"/>`;
  s+=`${initialSlot({x:270,y:368,size:124,fill:'#5a2c14'})}${dateSlot({x:270,y:394,size:9.5,spacing:2.2,fill:'#6b3a1c'})}`;
  // лапите отгоре върху ръба
  [-1,1].forEach(d=>{s+=`<g transform="translate(270 0) scale(${d} 1)"><path d="M146 262C154 296 150 330 130 352C114 366 86 362 80 344C74 326 86 312 98 300C108 288 112 270 118 256Z" fill="url(#an_4)"/><path d="M80 344C74 326 86 312 98 300C112 302 128 314 134 330C132 350 114 362 100 361C90 360 82 354 80 344Z" fill="#8a5432"/><path d="M92 326C86 332 84 340 86 348M104 330C98 338 97 346 99 354M117 336C112 343 111 349 113 356" stroke="#4f2c19" stroke-width="3" stroke-linecap="round" fill="none"/>${[[84,344,14],[96,352,8],[110,354,0]].map(([x,y,a])=>`<path d="M-4.500 0C-4 8 -2 13 0 16C3 12 4.500 7 4.500 0Z" fill="#f0e2c8" stroke="#5a3a24" stroke-width="1.100" transform="translate(${x} ${y}) rotate(${a})"/>`).join('')}<path d="M136 276C142 296 140 314 132 326" stroke="#c48a58" stroke-width="2.600" fill="none" stroke-linecap="round" opacity=".6"/></g>`;});
  // мамули
  const cob=(x,y,a,q)=>{let o=`<g transform="translate(${x} ${y}) rotate(${a}) scale(${q})"><path d="M-20 30C-44 10 -40 -26 -30 -52C-20 -30 -10 -6 -4 34Z" fill="#c9b878" stroke="#8a7a3c" stroke-width="1.400"/><path d="M-19 26C-22 -10 -16 -54 0 -66C16 -54 22 -10 19 26C12 38 -12 38 -19 26Z" fill="#cf8a17"/>`;
    for(let j=0;j<11;j++){const t=j/10,yy=-56+j*8.4,w=5+14.5*Math.sin(Math.min(1,.18+t*1.15)*1.57);for(let i=0;i<4;i++){const xx=-w+w*2*(i+.5)/4;o+=`<rect x="${P(xx-w/4+.3)}" y="${P(yy-3.8)}" width="${P(w/2-.6)}" height="7.600" rx="3" fill="${(i*7+j*5)%9===0?'#fff0a0':(i+j)%3?'#f6c63a':'#eab02a'}"/>`;}}
    return o+`<path d="M20 30C46 8 42 -20 34 -44C22 -26 12 -4 2 36Z" fill="#e0d197" stroke="#8a7a3c" stroke-width="1.400"/><path d="M-10 34C-4 10 -2 2 2 -10C8 6 10 20 12 34C6 42 -4 42 -10 34Z" fill="#d3c284" stroke="#8a7a3c" stroke-width="1.400"/><path d="M28 -30C24 -8 16 12 8 30M2 -2V30" stroke="#8a7a3c" stroke-width="1.200" fill="none" opacity=".7"/></g>`;};
  s+=`<ellipse cx="92" cy="474" rx="78" ry="9" fill="#4d4a38" opacity=".35"/><ellipse cx="450" cy="474" rx="72" ry="9" fill="#4d4a38" opacity=".35"/>`;
  s+=cob(482,420,24,.92)+cob(420,424,-26,.92)+cob(452,424,2,1.02);
  // паница с варено жито и царевица
  s+=`<path d="M22 414C24 452 50 474 92 474C134 474 160 452 162 414Z" fill="url(#an_8)"/><path d="M29 436C54 452 130 452 155 436" stroke="#f3d9a4" stroke-width="3" fill="none" stroke-dasharray="1 7" stroke-linecap="round"/><path d="M34 446C56 460 128 460 150 446" stroke="#f3d9a4" stroke-width="2.400" fill="none"/><ellipse cx="92" cy="414" rx="70" ry="17" fill="#7a2e18"/><path d="M28 412C34 392 62 382 92 382C122 382 150 392 156 412C136 426 48 426 28 412Z" fill="#c98a2e"/>`;
  for(let i=0;i<62;i++){const u=r()*6.28,q=Math.sqrt(r()),x=92+58*q*Math.cos(u),y=404+16*q*Math.sin(u)-(1-q)*5;s+=`<ellipse cx="${P(x)}" cy="${P(y)}" rx="${i%3?5:4.200}" ry="${i%3?4:2.800}" fill="${['#f6c63a','#ffe07a','#d9a25a','#fff0b0','#b97a3a'][i%5]}" stroke="#9a6a1c" stroke-width=".7" transform="rotate(${Math.round(r()*180)} ${P(x)} ${P(y)})"/>`;}
  s+=`<path d="M22 414C24 420 27 424 32 427" stroke="#f0a27a" stroke-width="3" fill="none" stroke-linecap="round"/>`;
  s+=`<rect y="452" width="540" height="40" fill="url(#an_9)" opacity=".7"/>`;
  return s+grainRect(56,.12)+bands(["aa..aa..b...","aa..aa.bcb..","..aa...bcb..",".aaaa..bcb..",".aaaa..bcb..","..aa....b..."],{a:'#6b3f22',b:'#d39a1f',c:'#f0c948'});
}
card({
  id: 'andreevden', art: artAndrey, top: 502,
  colors: { ink: '#3b3222', title: '#4a2613', accent: '#8f5209', muted: '#5a4d36', line: 'rgba(100,70,30,.3)', head: '#33483e', seal: '#5a3319', panel: 'rgba(255,255,255,.42)', leaf: '#f6cf62' },
  demo: { h: 'Честит Андреевден!', to: 'За Андрея и Андрей', w: 'Нека здравето и късметът ви наедряват с всеки изминал ден!', l: 'Мечкин ден: вари се царевица и жито, за да не напада мечката стадата. Казват, че от днес денят „наедрява“ колкото едно зърно.' },
});
