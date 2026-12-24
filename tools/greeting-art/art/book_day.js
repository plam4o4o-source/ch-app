function artBookDay(){
  let s=`<defs>${grain(29)}<radialGradient id="bd1" cx=".5" cy=".27" r=".85"><stop offset="0" stop-color="#2f8f94"/><stop offset=".38" stop-color="#17646d"/><stop offset=".72" stop-color="#0d434d"/><stop offset="1" stop-color="#072a33"/></radialGradient>
  <radialGradient id="bd2"><stop offset="0" stop-color="#ffe2b0" stop-opacity=".6"/><stop offset="1" stop-color="#ffcf90" stop-opacity="0"/></radialGradient>
  <linearGradient id="bd3" x2="0" y2="1"><stop offset="0" stop-color="#fff" stop-opacity=".34"/><stop offset=".3" stop-color="#fff" stop-opacity=".06"/><stop offset=".6" stop-color="#000" stop-opacity=".04"/><stop offset="1" stop-color="#000" stop-opacity=".42"/></linearGradient>
  <linearGradient id="bd4" x2="0" y2="1"><stop offset="0" stop-color="#7fbf74"/><stop offset="1" stop-color="#2c6b3e"/></linearGradient>
  <radialGradient id="bd5" cx=".4" cy=".34" r=".75"><stop offset="0" stop-color="#ff8f86"/><stop offset=".5" stop-color="#dc3540"/><stop offset="1" stop-color="#8c1022"/></radialGradient>
  <linearGradient id="bd6" x2="0" y2="1"><stop offset="0" stop-color="#8a5430"/><stop offset="1" stop-color="#3c2114"/></linearGradient>
  <linearGradient id="bd7" x2="1" y2="0"><stop offset="0" stop-color="#fffaf0"/><stop offset=".6" stop-color="#e9ddc8"/><stop offset="1" stop-color="#a8997f"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#bd1)"/><circle cx="270" cy="250" r="230" fill="url(#bd2)"/>`;
  // полица
  s+=`<ellipse cx="270" cy="452" rx="214" ry="12" fill="#041d24" opacity=".5"/><rect x="42" y="440" width="456" height="14" rx="3" fill="url(#bd6)"/><path d="M46 441.500H494" stroke="#d79a62" stroke-width="2" opacity=".7"/>`;
  // книгите: x, y, ширина, височина, цвят, светъл цвят на корицата, украса
  const B=[[86,384,364,56,'#a3272f','#c9515a',0],[104,334,322,50,'#e0a33a','#f3c874',1],[78,288,340,46,'#24506e','#4a7f9e',2],[118,240,300,48,'#e9dcc0','#fff8e6',3],[140,202,250,38,'#4f7a4a','#7fa874',4]];
  B.forEach(([x,y,w,h,c,lt,t],i)=>{
    s+=`<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="9" fill="${c}"/>`;
    const cells=(rows,col,cs,y0,x0,x1)=>{let d='';const mw=rows[0].length;for(let X=x0;X+mw*cs<=x1;X+=mw*cs)rows.forEach((row,j)=>[...row].forEach((ch,k)=>{if(ch==='a')d+=`M${P(X+k*cs)} ${P(y0+j*cs)}h${cs}v${cs}h-${cs}z`;}));return `<path d="${d}" fill="${col}"/>`;};
    if(t===0)s+=cells(["..a..a..",".aa..aa.","aaa..aaa","...aa...","aaa..aaa",".aa..aa.","..a..a.."],'#f6d9a0',4,y+14,x+50,x+w-50)+`<path d="M${x+32} ${y}v${h}M${x+38} ${y}v${h}M${x+w-32} ${y}v${h}M${x+w-38} ${y}v${h}" stroke="#f0c25a" stroke-width="2.200"/>`;
    if(t===1)s+=`<path d="M${x+28} ${y}h10v${h}h-10zM${x+w-38} ${y}h10v${h}h-10z" fill="#8c3a1e"/><rect x="${x+92}" y="${y+12}" width="${w-184}" height="${h-24}" rx="4" fill="#8c3a1e"/><path d="M${x+110} ${y+22}h${w-220}M${x+130} ${y+29}h${w-260}" stroke="#ffe2a0" stroke-width="2.600" stroke-linecap="round"/><path d="M${x+58} ${y+h/2}l9-9l9 9l-9 9zM${x+w-76} ${y+h/2}l9-9l9 9l-9 9z" fill="#8c3a1e"/>`;
    if(t===2){s+=`<path d="M${x+24} ${y}v${h}M${x+72} ${y}v${h}M${x+w-24} ${y}v${h}M${x+w-72} ${y}v${h}" stroke="#d9b160" stroke-width="3"/>`;for(let k=0;k<6;k++)s+=`<circle cx="${x+100+k*28}" cy="${y+h/2}" r="8" fill="none" stroke="#d9b160" stroke-width="2"/><path d="${star(x+100+k*28,y+h/2,6,2.4,4)}" fill="#ffe2a0"/>`;}
    if(t===3)s+=cells(["...a...","..aaa..",".aa.aa.","aa...aa",".aa.aa.","..aaa..","...a..."],'#b3262e',4,y+10,x+34,x+w-30)+`<path d="M${x+18} ${y}v${h}M${x+w-18} ${y}v${h}" stroke="#2a5a48" stroke-width="4"/>`;
    if(t===4)s+=`<path d="M${x+22} ${y}v${h}M${x+28} ${y}v${h}M${x+w-22} ${y}v${h}M${x+w-28} ${y}v${h}" stroke="#f3dfa8" stroke-width="2"/><path d="M${x+66} ${y+h/2}H${x+w-66}" stroke="#f3dfa8" stroke-width="3" stroke-linecap="round" stroke-dasharray="26 7 14 7"/>`;
    s+=`<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="9" fill="url(#bd3)"/><path d="M${x+8} ${y+3}H${x+w-8}" stroke="${lt}" stroke-width="2.600" stroke-linecap="round" opacity=".9"/>`;
  });
  // лентичка-разделител
  s+=`<path d="M352 288C356 300 350 318 354 334L346 352L356 348L366 354C362 330 368 306 364 288Z" fill="#e25a4a"/><path d="M358 290C361 306 357 326 359 346" stroke="#ffb9a4" stroke-width="1.600" fill="none" opacity=".7"/>`;
  // чаша липов чай
  s+=`<ellipse cx="320" cy="202" rx="52" ry="6" fill="#152f1e" opacity=".4"/><ellipse cx="320" cy="199" rx="48" ry="6.500" fill="#f4ead6"/><ellipse cx="320" cy="198" rx="36" ry="4" fill="#c9b897"/><path d="M356 160c24-6 28 26 -6 26" fill="none" stroke="#e9ddc8" stroke-width="6.500" stroke-linecap="round"/><path d="M282 146H358C360 176 348 196 334 198H306C292 196 280 176 282 146Z" fill="url(#bd7)"/><ellipse cx="320" cy="146" rx="38" ry="7.500" fill="#fffaf0"/><ellipse cx="320" cy="147" rx="33" ry="5.500" fill="#c98a2e"/><path d="M292 148q14 5 34 4" stroke="#f3c66a" stroke-width="2" fill="none" stroke-linecap="round"/>`;
  let ch='';for(let i=0;i<9;i++)ch+=`M${P(286+i*7.6)} ${P(168+Math.sin(i/8*3.14)*3)}l4-4.500l4 4.500l-4 4.500z`;s+=`<path d="${ch}" fill="#b3262e"/>`;
  s+=`<path d="M306 134c-10-14 10-20 0-36s8-18 2-28M330 134c-8-12 8-18 1-32s8-14 4-24" stroke="#fff" stroke-width="4.500" fill="none" opacity=".34" stroke-linecap="round"/>`;
  // розата
  const lf=(x,y,l,w,a)=>`<g transform="translate(${x} ${y}) rotate(${a})"><path d="${leaf(l,w)}" fill="url(#bd4)"/><path d="M4 0H${l-6}M${l*.3} 0l8-6M${l*.3} 0l8 6M${l*.55} 0l8-5M${l*.55} 0l8 5" stroke="#1c4a2a" stroke-width="1.200" opacity=".5" fill="none"/></g>`;
  s+=`<path d="M176 196C226 268 300 330 426 424" stroke="#031a20" stroke-width="9" opacity=".25" fill="none" stroke-linecap="round" transform="translate(5 9)"/><path d="M168 180C214 262 296 330 428 424" stroke="#2c6b3e" stroke-width="6.500" fill="none" stroke-linecap="round"/><path d="M168 180C214 262 296 330 428 424" stroke="#8fce80" stroke-width="1.800" fill="none" stroke-linecap="round" transform="translate(1 -2)"/><path d="M262 292l3-11l5 16zM330 348l-10 7l16 0zM376 384l3-11l6 15z" fill="#2c6b3e"/>`;
  s+=lf(236,268,62,15,-18)+lf(296,324,60,15,100)+lf(224,254,50,13,112)+lf(346,364,48,12,-24);
  s+=`<circle cx="158" cy="168" r="54" fill="#041d24" opacity=".22"/>`;
  [[150,60],[96,58],[30,54],[-160,50]].forEach(([a,l])=>s+=`<path d="${leaf(l,9)}" fill="url(#bd4)" transform="translate(152 158) rotate(${a})"/>`);
  const pet=(a,q,w,c,k=.3)=>{const x=152+q*k*Math.cos(a*D),y=156+q*k*Math.sin(a*D);return `<g transform="translate(${P(x)} ${P(y)}) rotate(${a})"><path d="M${-q*.35} 0C${-q*.3} ${-w} ${q*.45} ${-w*1.15} ${q*.68} ${-w*.42}C${q*.8} ${-w*.1} ${q*.8} ${w*.1} ${q*.68} ${w*.42}C${q*.45} ${w*1.15} ${-q*.3} ${w} ${-q*.35} 0Z" fill="${c}"/><path d="M${q*.5} ${-w*.78}C${q*.82} ${-w*.4} ${q*.82} ${w*.4} ${q*.5} ${w*.78}" stroke="#ffb0a4" stroke-width="1.800" fill="none" opacity=".55" stroke-linecap="round"/></g>`.replace(/\d+\.\d{3,}/g,v=>P(+v));};
  [0,72,144,216,288].forEach((a,i)=>s+=pet(a+18,52,38,i%2?'#b01c2c':'#9c1526',.42));
  [36,108,180,252,324].forEach((a,i)=>s+=pet(a+14,42,32,i%2?'#cf2f3a':'#bf2432',.36));
  [0,90,180,270].forEach((a,i)=>s+=pet(a+30,32,25,i%2?'#e4484a':'#d6393f',.3));
  s+=`<circle cx="152" cy="156" r="19" fill="url(#bd5)"/><path d="M137 158A16 16 0 0 1 166 148M168 154A17 17 0 0 1 146 172M142 160A10.500 10.500 0 0 1 161 151M162 157A11 11 0 0 1 148 166M148 157a5 5 0 1 1 6 5" stroke="#7a0c1c" stroke-width="2" fill="none" stroke-linecap="round"/>`;
  s+=sparkle(440,120,8,'#ffe2a0',.7)+sparkle(70,238,6,'#ffe2a0',.55)+sparkle(466,226,6,'#ffe2a0',.55)+sparkle(224,96,5,'#fff',.5)+sparkle(76,96,5,'#fff',.5);
  return s+grainRect(29,.15)+bands(["oo....oo....","o.oo.o.oo...","..o.r.o..oo.","o.oo.o.oo...","oo....oo...."],{o:'#f0b860',r:'#f0705c'},4);
}
card({
  id: 'book_day', art: artBookDay, top: 484,
  colors: { ink: '#e8f3f0', title: '#fff4dc', accent: '#f5c26e', muted: '#c2dbd8', line: 'rgba(245,194,110,.38)', head: '#ffe0a4', seal: '#f0b860', panel: 'rgba(0,20,28,.18)', leaf: '#0d434d' },
  demo: { h: 'Честит Ден<br>на книгата!', w: 'Една добра книга, малко тишина и чаша чай — пожелаваме ви много такива вечери!', l: '23 април е Световният ден на книгата и авторското право. В Каталония, откъдето тръгва традицията, на този ден си подаряват книга и роза.' },
});
