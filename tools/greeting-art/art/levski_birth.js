function artLevskiBirth(){
  let s=`<defs>${grain(26)}<linearGradient id="lv1" x2="0" y2="1"><stop offset="0" stop-color="#f7b46c"/><stop offset=".2" stop-color="#fdd592"/><stop offset=".36" stop-color="#fff0c6"/><stop offset=".5" stop-color="#f6efd6"/><stop offset="1" stop-color="#e6e6c4"/></linearGradient>
  <radialGradient id="lv2"><stop offset="0" stop-color="#fffbe4"/><stop offset=".3" stop-color="#fff0b0" stop-opacity=".85"/><stop offset="1" stop-color="#ffe08a" stop-opacity="0"/></radialGradient>
  <linearGradient id="lv3" x2="0" y2="1"><stop offset="0" stop-color="#7fa3a0"/><stop offset="1" stop-color="#c9d6b4"/></linearGradient>
  <linearGradient id="lv4" x2="0" y2="1"><stop offset="0" stop-color="#3f7468"/><stop offset="1" stop-color="#94b487"/></linearGradient>
  <linearGradient id="lv5" x2="0" y2="1"><stop offset="0" stop-color="#5f9150"/><stop offset="1" stop-color="#2f6a3d"/></linearGradient>
  <linearGradient id="lv6" x2="0" y2="1"><stop offset="0" stop-color="#d4683d"/><stop offset="1" stop-color="#a03c26"/></linearGradient>
  <linearGradient id="lv7" x2="1" y2="0"><stop offset="0" stop-color="#fffaf0"/><stop offset="1" stop-color="#e6d3b2"/></linearGradient>
  <linearGradient id="lv8" x2="0" y2="1"><stop offset="0" stop-color="#8fc07a"/><stop offset="1" stop-color="#2f6f44"/></linearGradient>
  <linearGradient id="lv9" x2="0" y2="1"><stop offset="0" stop-color="#4f8f56"/><stop offset="1" stop-color="#1d4f35"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#lv1)"/>`;
  // изгревът над Стара планина
  let ry='';for(let i=0;i<19;i++){const a=(-180+i*10)*D;ry+=`M270 214L${P(270+380*Math.cos(a-.035))} ${P(214+380*Math.sin(a-.035))}L${P(270+380*Math.cos(a+.035))} ${P(214+380*Math.sin(a+.035))}Z`;}
  s+=`<path d="${ry}" fill="#fff6d0" opacity=".34"/><circle cx="270" cy="200" r="190" fill="url(#lv2)"/><circle cx="270" cy="196" r="46" fill="#fff8d8"/>`;
  s+=`<path d="M0 262L40 238L86 250L142 206L176 218L214 178L246 190L290 158L330 188L368 180L412 216L456 204L502 238L540 226V400H0Z" fill="url(#lv3)"/><path d="M290 158L330 188L368 180L412 216L380 210L352 228L322 206L300 232L286 196ZM142 206L176 218L160 240L146 230ZM456 204L502 238L472 232Z" fill="#4f7d7c" opacity=".45"/><path d="M290 158L246 190L262 214L276 188L284 226L300 194Z" fill="#dfe8cf" opacity=".45"/>`;
  s+=`<path d="M0 306C40 276 84 268 128 286C170 256 214 262 246 280C300 250 350 256 392 280C440 258 500 262 540 290V420H0Z" fill="url(#lv4)"/>`;
  const r=rnd(19);let t1='',t2='';
  for(let i=0;i<70;i++){const x=r()*540,y=290+r()*40+Math.abs(x-270)*.02,q=5+r()*6;const d=`M${P(x-q)} ${P(y)}a${P(q)} ${P(q)} 0 1 1 ${P(2*q)} 0z`;i%2?t1+=d:t2+=d;}
  s+=`<path d="${t1}" fill="#3a6d55" opacity=".6"/><path d="${t2}" fill="#6b9a6a" opacity=".75"/>`;
  s+=`<path d="M0 348C120 318 420 316 540 346V460C420 474 120 474 0 460Z" fill="url(#lv5)"/><path d="M176 474C188 440 192 424 190 404H226C234 424 262 446 300 474Z" fill="#ecd7a8"/><path d="M190 404H226C230 414 236 422 243 430H188C190 420 191 412 190 404Z" fill="#b99b66" opacity=".45"/>`;
  // дърво в двора
  s+=`<path d="M424 398C428 360 426 330 432 296L442 296C440 330 444 366 450 398Z" fill="#6b4526"/><path d="M434 330L414 306M438 318L462 292" stroke="#6b4526" stroke-width="5" stroke-linecap="round"/>`;
  [[410,292,30,'#3f7d45'],[466,286,32,'#3a7340'],[438,262,36,'#4f9150'],[420,270,22,'#6aab5c'],[452,254,20,'#76b565'],[474,276,15,'#5c9d52'],[402,284,13,'#6aab5c']].forEach(([x,y,q,c])=>s+=`<circle cx="${x}" cy="${y}" r="${q}" fill="${c}"/>`);
  // къщата: ниска, на един етаж, варосана, с каменна основа, дървен чардак и покрив с керемиди
  s+=`<ellipse cx="258" cy="406" rx="150" ry="9" fill="#1c4527" opacity=".4"/>`;
  s+=`<rect x="132" y="316" width="246" height="66" fill="url(#lv7)"/><rect x="128" y="380" width="254" height="24" fill="#a89a86"/>`;
  let st='';for(let y=0;y<3;y++)for(let x=130;x<376;x+=20+r()*8)st+=`M${P(x+(y%2)*7)} ${381+y*8}q8-2 ${P(12+r()*5)} 0q3 4-1 6.5h-13q-4-3 0-6.5z`;s+=`<path d="${st}" fill="#cfc3ae"/><path d="${st}" fill="none" stroke="#7a6c5a" stroke-width=".8" opacity=".6"/>`;
  s+=`<path d="M132 316H378V326H132Z" fill="#6b4a30" opacity=".35"/>`;
  // чардак вляво
  s+=`<rect x="134" y="322" width="108" height="60" fill="#7d5a3c"/><rect x="134" y="322" width="108" height="14" fill="#4a301e" opacity=".6"/><rect x="191" y="332" width="32" height="50" fill="#3c2414"/><rect x="194" y="335" width="26" height="47" fill="#8a5a34"/><path d="M207 335V382M194 350H220M194 366H220" stroke="#5a3a22" stroke-width="1.4"/><circle cx="216" cy="359" r="1.5" fill="#f0c25a"/><rect x="146" y="335" width="30" height="24" fill="#3c2a20"/><rect x="148.500" y="337.500" width="25" height="19" fill="#ffd98a"/><path d="M161 337V357M148 347H174" stroke="#5a3a22" stroke-width="2"/>`;
  s+=`<path d="M136 362H188M226 362H240" stroke="#c08a54" stroke-width="4"/><path d="M136 381H240" stroke="#8a5c36" stroke-width="4"/>`;let bl='';for(let x=141;x<240;x+=7)if(x<188||x>226)bl+=`M${x} 363V380`;s+=`<path d="${bl}" stroke="#b07a48" stroke-width="2.4"/>`;
  [136,187,227].forEach(x=>s+=`<rect x="${x-3}" y="320" width="6" height="62" fill="#a06f42"/><rect x="${x-3}" y="320" width="2" height="62" fill="#d9a870"/><path d="M${x-10} 321H${x+10}L${x+3} 329H${x-3}Z" fill="#a06f42"/>`);
  s+=`<path d="M190 384h34v8h-34z" fill="#e4dac6"/><path d="M188 392h38v8h-38z" fill="#cfc3ae"/><path d="M186 400h42v7h-42z" fill="#e4dac6"/><path d="M190 384h34M188 392h38M186 400h42" stroke="#fff" stroke-width="1.4" opacity=".8"/><path d="M193 362h29v20h-29z" fill="#5a3a22"/>`;
  // стени с прозорци
  [266,328].forEach(x=>s+=`<rect x="${x-3}" y="337" width="34" height="33" fill="#7d5230"/><rect x="${x}" y="340" width="28" height="27" fill="#3a4a4e"/><path d="M${x} 340h28v27z" fill="#8fb3b4" opacity=".55"/><path d="M${x+9.500} 340v27M${x+18.500} 340v27M${x} 353.500h28" stroke="#7d5230" stroke-width="2"/><path d="M${x-13} 337h9v33h-9zM${x+32} 337h9v33h-9z" fill="#9c6a3e"/><path d="M${x-13} 348h9M${x-13} 359h9M${x+32} 348h9M${x+32} 359h9" stroke="#6b4526" stroke-width="1"/>`);
  // входът към зимника
  s+=`<path d="M300 404V392a12 10 0 0 1 24 0V404Z" fill="#4a301e"/><path d="M312 383V404" stroke="#2c1a10" stroke-width="1.4"/>`;
  // покрив
  s+=`<path d="M112 322L162 272H350L400 322C300 316 210 316 112 322Z" fill="url(#lv6)"/><path d="M112 322C210 316 300 316 400 322L397 328C300 321 212 321 115 328Z" fill="#6b2a1a"/>`;
  let tl='',tr='';for(let i=0;i<5;i++){const y=279+i*9,a=162-(y-272),b=350+(y-272);for(let x=a+3;x<b-13;x+=10)tl+=`M${P(x+(i%2)*4)} ${y}q4.500 5.500 9 0`;}s+=`<path d="${tl}" stroke="#7a2a18" stroke-width="1.500" fill="none" opacity=".65"/><path d="M162 272H350" stroke="#e98f5e" stroke-width="5" stroke-linecap="round"/><path d="M162 272L112 322M350 272L400 322" stroke="#e58350" stroke-width="3.400" stroke-linecap="round"/>`;
  s+=`<rect x="296" y="244" width="26" height="36" fill="#f3e6cb"/><rect x="311" y="244" width="11" height="36" fill="#cbb48e"/><path d="M292 246L309 234L326 246Z" fill="#b34a2c"/><path d="M308 230c-8-12 8-16 0-28s8-14 2-24" stroke="#fff" stroke-width="5" opacity=".5" fill="none" stroke-linecap="round"/>`;
  // каменен дувар
  [[0,104],[404,540]].forEach(([a,b])=>{s+=`<path d="M${a} 392H${b}V424H${a}Z" fill="#a89a86"/>`;let d='';for(let y=0;y<4;y++)for(let x=a+1;x<b-14;x+=17+r()*8)d+=`M${P(x+(y%2)*5)} ${394+y*7.500}h${P(12+r()*4)}v6h-14z`;s+=`<path d="${d}" fill="#d3c8b2"/><path d="M${a} 392H${b}" stroke="#b5532f" stroke-width="6"/><path d="M${a} 389H${b}" stroke="#e58350" stroke-width="2"/>`;});
  // карловски рози пред къщата
  const rose=(x,y,q,c)=>{let o='';for(let i=0;i<6;i++)o+=`<circle cx="${P(x+q*.52*Math.cos((i*60+9)*D))}" cy="${P(y+q*.52*Math.sin((i*60+9)*D))}" r="${P(q*.5)}" fill="${i%2?c[1]:c[0]}"/>`;return o+`<circle cx="${P(x)}" cy="${P(y)}" r="${P(q*.52)}" fill="${c[2]}"/><path d="M${P(x-q*.4)} ${P(y)}A${P(q*.4)} ${P(q*.4)} 0 0 1 ${P(x+q*.34)} ${P(y-q*.18)}M${P(x+q*.3)} ${P(y+q*.12)}A${P(q*.3)} ${P(q*.3)} 0 1 1 ${P(x-q*.06)} ${P(y-q*.16)}" stroke="${c[3]}" stroke-width="${P(q*.1)}" fill="none" stroke-linecap="round"/>`;};
  const pk=['#d4557f','#e6789b','#f5a8bf','#a83560'],pl=['#e58aa8','#f3abc1','#fbd0dc','#c25f82'];
  for(let i=0;i<64;i++){const L=i%2,x=L?6+r()*160:350+r()*184,y=424+r()*24;s+=`<path d="${leaf(P(15+r()*9),P(5+r()*2.5))}" fill="url(#lv${i%3?9:8})" transform="translate(${P(x)} ${P(y)}) rotate(${P(r()*360)})"/>`;}
  [[24,440,15],[60,452,13],[94,436,14],[128,454,12],[160,442,12],[42,424,10],[116,428,9],[380,444,12],[412,454,13],[444,436,14],[480,452,13],[516,438,15],[430,424,9],[498,424,10],[352,456,9]].forEach(([x,y,q],i)=>s+=rose(x,y,q,i%3?pk:pl));
  s+=`<path d="M108 150q9-9 16 0q7-9 16 0q-9-3-16 6q-7-9-16-6ZM150 124q6-6 11 0q5-6 11 0q-6-2-11 4q-5-6-11-4ZM398 132q7-7 13 0q6-7 13 0q-7-2-13 5q-6-7-13-5Z" fill="#5a5146"/>`;
  const M=["...a....b...","..aaa..bbb..",".aacaabbcbb.","aac.caac.cbb",".aacaabbcbb.","..aaa..bbb..","...a....b..."];
  return s+grainRect(26,.1)+bands(M,{a:'#2f6f44',b:'#b5382c',c:'#e0952f'},3);
}
card({
  id: 'levski_birth', art: artLevskiBirth, top: 490,
  colors: { ink: '#3a4430', title: '#1f5136', accent: '#a63322', muted: '#566047', line: 'rgba(47,111,68,.32)', head: '#6e4312', seal: '#1f5136', panel: 'rgba(255,255,255,.42)', leaf: '#fdd592' },
  demo: { h: 'Поклон,<br>Апостоле!', w: 'Днес се е родил човекът, чието име носи нашето читалище. Нека пазим делото му живо.', l: 'Васил Иванов Кунчев — Левски — е роден в Карлово на 18 юли 1837 г. (6 юли стар стил). Родната му къща днес е национален музей.' },
});
