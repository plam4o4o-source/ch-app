function artLiberation(){
  const cx=270,gy=424;
  let s=`<defs>${grain(21)}<linearGradient id="lb1" x2="0" y2="1"><stop offset="0" stop-color="#1b2c58"/><stop offset=".16" stop-color="#40538a"/><stop offset=".29" stop-color="#b98399"/><stop offset=".38" stop-color="#f4ad7c"/><stop offset=".45" stop-color="#fbd694"/><stop offset=".5" stop-color="#1a2647"/><stop offset="1" stop-color="#0d1530"/></linearGradient>
  <radialGradient id="lb2"><stop offset="0" stop-color="#fff0c2" stop-opacity=".95"/><stop offset=".35" stop-color="#ffd58a" stop-opacity=".5"/><stop offset="1" stop-color="#ffb46a" stop-opacity="0"/></radialGradient>
  <linearGradient id="lb3" x2="0" y2="1"><stop offset="0" stop-color="#d9c3ae"/><stop offset="1" stop-color="#8d7a78"/></linearGradient>
  <linearGradient id="lb4" x2="0" y2="1"><stop offset="0" stop-color="#6d6277"/><stop offset="1" stop-color="#3f3b55"/></linearGradient>
  <linearGradient id="lb5" x2="0" y2="1"><stop offset="0" stop-color="#4a5480"/><stop offset="1" stop-color="#2b3560"/></linearGradient>
  <linearGradient id="lb7" x2="0" y2="1"><stop offset="0" stop-color="#1a2647"/><stop offset=".25" stop-color="#1a2647"/><stop offset="1" stop-color="#182343" stop-opacity="0"/></linearGradient><linearGradient id="lb6" x2="0" y2="1"><stop offset="0" stop-color="#e9e6f0"/><stop offset=".3" stop-color="#8f97ba"/><stop offset="1" stop-color="#1a2647"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#lb1)"/><circle cx="${cx}" cy="318" r="230" fill="url(#lb2)"/>`;
  // облаци
  [[70,150,70],[455,300,60],[96,262,46],[470,128,52]].forEach(([x,y,w],i)=>s+=`<path d="M${x-w} ${y}Q${x} ${y-9} ${x+w} ${y}Q${x} ${y+6} ${x-w} ${y}Z" fill="#ffe3c0" opacity="${i%2?.35:.28}"/><path d="M${x-w*.4} ${y+9}Q${x+w*.3} ${y+3} ${x+w*1.1} ${y+9}Q${x+w*.3} ${y+14} ${x-w*.4} ${y+9}Z" fill="#ffe3c0" opacity=".22"/>`);
  // трибагреникът — коприна, която минава зад паметника
  const C=t=>[-30+600*t,304-150*t+44*Math.sin(t*9.2+.4)],W=t=>74+10*Math.sin(t*7),N=48,edge=k=>{const a=[];for(let i=0;i<=N;i++){const t=i/N,[x,y]=C(t);a.push(P(x+10*Math.sin(t*9)*(k-1.5))+' '+P(y+(k/3-.5)*W(t)));}return a;};
  ['#fbf8f1','#1f8a5b','#cf2b30'].forEach((c,k)=>s+=`<path d="M${edge(k).join('L')}L${edge(k+1).reverse().join('L')}Z" fill="${c}"/>`);
  const e0=edge(0),e3=edge(3);
  for(let i=0;i<N;i++){const q=Math.cos((i+.5)/N*9.2+.4),dark=q>0;s+=`<path d="M${e0[i]}L${e0[i+1]}L${e3[i+1]}L${e3[i]}Z" fill="${dark?'#1a1838':'#fff'}" opacity="${P(Math.abs(q)*(dark?.3:.2))}"/>`;}
  // далечни била
  s+=`<path d="M0 380L46 352L92 374L150 338L214 372L290 346L352 370L404 336L462 366L506 344L540 360V480H0Z" fill="#a48ba6"/><path d="M0 410L60 380L118 402L176 376L240 396H330L388 372L446 398L500 376L540 392V490H0Z" fill="url(#lb5)"/>`;
  s+=`<path d="M150 338L170 349L156 352L146 362L138 346Z M404 336L424 347L408 350L400 360L390 346Z M46 352L62 360L48 362L36 366L34 358Z" fill="#fff" opacity=".55"/>`;
  // върхът със сняг
  s+=`<path d="M0 470C70 462 128 446 176 ${gy-4}L372 ${gy-9}C420 446 480 458 540 468V520H0Z" fill="url(#lb6)"/>`;
  s+=`<path d="M176 ${gy+2}C140 440 100 456 40 466C100 462 150 452 196 ${gy+4}Z" fill="#fff" opacity=".7"/><path d="M372 ${gy-2}C400 440 440 452 500 462C440 460 396 450 350 ${gy+2}Z" fill="#26315a" opacity=".5"/>`;
  // паметникът: пресечена пирамида, лице на светло и страна в сянка
  const X=(x,y)=>P(x)+' '+P(y),top=166,L=y=>214-(y-top)*.098,R=y=>308+(y-top)*.052,S=y=>338+(y-top)*.11;
  s+=`<path d="M${X(L(top),top)}L${X(R(top),top)}L${X(R(gy),gy)}L${X(L(gy),gy)}Z" fill="url(#lb3)"/><path d="M${X(R(top),top)}L${X(S(top),top+3)}L${X(S(gy),gy-7)}L${X(R(gy),gy)}Z" fill="url(#lb4)"/>`;
  // зидария
  const r=rnd(5);let c1='',c2='',c3='';
  for(let y=top+12,i=0;y<gy-6;y+=11,i++){c1+=`M${X(L(y),y)}L${X(R(y),y)}`;c2+=`M${X(R(y),y)}L${X(S(y),y-(y-top)*.02)}`;for(let x=L(y)+(i%2?9:18);x<R(y)-6;x+=20+r()*3)c1+=`M${X(x,y)}v11`;}
  for(let i=0;i<26;i++){const y=top+12+11*Math.floor(r()*21),x=L(y)+4+r()*(R(y)-L(y)-26);c3+=`M${X(x,y)}h${P(12+r()*8)}v11h-14z`;}
  s+=`<path d="${c3}" fill="#fff" opacity=".13"/><path d="${c1}" stroke="#5a4a55" stroke-width=".8" opacity=".34" fill="none"/><path d="${c2}" stroke="#1d1b34" stroke-width=".8" opacity=".4" fill="none"/>`;
  // ъглови контрафорси
  s+=`<path d="M${X(L(top),top)}h13L${X(L(gy)+27,gy)}H${P(L(gy))}Z" fill="#ecd8bd" opacity=".75"/><path d="M${X(R(top)-12,top)}h12L${X(R(gy)+2,gy)}h-24Z" fill="#b8a195" opacity=".7"/>`;
  // корона с конзоли и зъбци
  s+=`<path d="M206 ${top-13}H316L310 ${top+7}H212Z" fill="#cdb49d"/><path d="M316 ${top-13}L346 ${top-9}L340 ${top+9}L310 ${top+7}Z" fill="#544c66"/>`;
  for(let i=0;i<9;i++)s+=`<path d="M${P(214+i*10.8)} ${top+7}v-8a3.6 3.6 0 0 1 7.2 0v8z" fill="#6c5a62" opacity=".75"/>`;
  s+=`<path d="M204 ${top-13}v-15h20v7h13v-7h14v7h20v-7h14v7h13v-7h20v15z" fill="#dfc8ae"/><path d="M318 ${top-13}v-15l9 1v7l8 1v-7l13 1v16z" fill="#5f5670"/><path d="M204 ${top-28}h20M237 ${top-28}h14M271 ${top-28}h14M298 ${top-28}h20" stroke="#fff3d8" stroke-width="2"/>`;
  // тесните прозорци
  [240,261,282].forEach(x=>s+=`<path d="M${x-5} 268V212a5 5 0 0 1 10 0V268Z" fill="#392f45"/><path d="M${x-5} 268V212a5 5 0 0 1 5-5" stroke="#f3e2c8" stroke-width="1.4" fill="none" opacity=".7"/>`);
  s+=`<path d="M232 272h58" stroke="#f3e2c8" stroke-width="2.4" opacity=".75"/><path d="M329 262V214q4-5 7 1V262Z" fill="#1f1c35" opacity=".8"/>`;
  // лъвът над входа
  s+=`<path d="M216 346H308L312 356H212Z" fill="#e8d3b8"/><path d="M212 356H312V361H211Z" fill="#4b3f4c" opacity=".6"/>`;
  let mane='';for(let i=0;i<13;i++){const q=i*360/13*D;mane+=`<circle cx="${P(31+15*Math.cos(q))}" cy="${P(27+17*Math.sin(q))}" r="6.4" fill="#4d3522"/>`;}
  s+=`<g transform="translate(224 293) scale(.7)"><path d="M100 24C114 20 120 32 113 44" stroke="#6b4a2c" stroke-width="3.6" fill="none" stroke-linecap="round"/><path d="M113 40C119 44 118 52 112 55C107 50 108 44 113 40Z" fill="#4d3522"/>
   <path d="M50 44L53 74H43L42 48ZM86 44C86 54 91 60 90 74H80C82 62 76 56 76 46Z" fill="#4d3522"/>
   <path d="M34 20C52 15 78 21 92 18C104 19 108 30 105 42C103 50 109 58 108 70L111 74H97C98 63 91 58 87 49C74 54 60 55 49 51C47 60 47 66 48 70L43 74H33C34 62 31 52 30 44Z" fill="#8a6238"/>
   <path d="M44 19C60 17 78 22 92 19C101 20 105 27 105 35C98 26 80 28 44 25Z" fill="#c8995a"/>${mane}<ellipse cx="31" cy="27" rx="15" ry="17" fill="#5d4129"/>
   <path d="M30 12C22 10 15 14 13 20L5 24C2 27 3 32 7 34L15 36C20 40 28 38 31 32C35 26 35 16 30 12Z" fill="#a4774a"/><path d="M5 24L9 23L9 27C7 28 4 27 5 24Z" fill="#33211a"/><path d="M6 31L14 31" stroke="#33211a" stroke-width="1.4"/><circle cx="18" cy="21" r="1.7" fill="#33211a"/><path d="M28 7C34 5 37 10 34 15L27 14Z" fill="#8a6238"/></g>`;
  // входът
  s+=`<path d="M236 ${gy}V390a26 24 0 0 1 52 0V${gy}Z" fill="#cbb29c"/><path d="M243 ${gy}V392a19 18 0 0 1 38 0V${gy}Z" fill="#2b2338"/><path d="M262 ${gy}V376" stroke="#5a4960" stroke-width="1.4"/>`;
  // стъпалата към върха
  for(let i=0;i<7;i++)s+=`<rect x="${P(226-i*4.6)}" y="${gy+i*5.5}" width="${P(72+i*9.2)}" height="5.5" fill="${i%2?'#a9a3bb':'#d5cfdd'}" opacity="${P(1-i*.11)}"/>`;
  s+=`<path d="M0 478C90 452 170 470 262 474C350 478 450 456 540 474V560H0Z" fill="url(#lb7)"/>`;
  s+=sparkle(60,92,7,'#ffe2a8',.7)+sparkle(486,86,6,'#ffe2a8',.6)+sparkle(418,184,4,'#fff',.55);
  const M=["wwww....wwww","gggg.gg.gggg","rrrr.gg.rrrr"];
  return s+grainRect(21,.14)+bands(M,{w:'#fbf6ea',g:'#2c9a68',r:'#d8383b'},5);
}
card({
  id: 'liberation', art: artLiberation, top: 492,
  colors: { ink: '#e9ebf5', title: '#fff6e4', accent: '#f6c27c', muted: '#c5cbe0', line: 'rgba(246,194,124,.36)', head: '#f8dfb4', seal: '#f6c27c', panel: 'rgba(0,0,0,.14)', leaf: '#1a2647' },
  demo: { h: 'Честит<br>Трети март!', w: 'Поклон пред всички, дали живота си за свободата. Да я пазим с достойнство и единство!', l: 'На 3 март 1878 г. в Сан Стефано е подписан мирният договор, който слага край на Руско-турската война и възстановява българската държава.' },
});
