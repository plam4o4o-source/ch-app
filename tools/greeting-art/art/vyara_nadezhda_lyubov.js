function artVnl(){
  let s=`<defs>${grain(57)}<linearGradient id="vl1" x2="0" y2="1"><stop offset="0" stop-color="#f3c6b4"/><stop offset=".3" stop-color="#fbe3d3"/><stop offset=".6" stop-color="#fff3e8"/><stop offset="1" stop-color="#f8dfd0"/></linearGradient>
  <radialGradient id="vl2"><stop offset="0" stop-color="#fffbe6"/><stop offset=".4" stop-color="#ffeab0" stop-opacity=".75"/><stop offset="1" stop-color="#ffe3a0" stop-opacity="0"/></radialGradient>
  <linearGradient id="vl3" x2="0" y2="1"><stop offset="0" stop-color="#fff2bf"/><stop offset=".5" stop-color="#e6b64e"/><stop offset="1" stop-color="#a8701c"/></linearGradient>
  <linearGradient id="vl4" x2="1"><stop offset="0" stop-color="#a8701c"/><stop offset=".3" stop-color="#fff2bf"/><stop offset=".6" stop-color="#e0ac42"/><stop offset="1" stop-color="#8f5a12"/></linearGradient>
  <radialGradient id="vlb" cx=".45" cy=".12" r=".95"><stop offset="0" stop-color="#d6ecff"/><stop offset=".35" stop-color="#5a9be0"/><stop offset="1" stop-color="#173a80"/></radialGradient>
  <radialGradient id="vlg" cx=".45" cy=".12" r=".95"><stop offset="0" stop-color="#e6ffd8"/><stop offset=".35" stop-color="#55ae72"/><stop offset="1" stop-color="#0f5238"/></radialGradient>
  <radialGradient id="vlr" cx=".45" cy=".12" r=".95"><stop offset="0" stop-color="#ffe2cc"/><stop offset=".35" stop-color="#e2505a"/><stop offset="1" stop-color="#7f1230"/></radialGradient>
  <radialGradient id="vl5" cx=".45" cy=".38" r=".75"><stop offset="0" stop-color="#a5456a"/><stop offset=".6" stop-color="#7f2a50"/><stop offset="1" stop-color="#561838"/></radialGradient>
  <radialGradient id="vlB"><stop offset="0" stop-color="#7fb4ee" stop-opacity=".5"/><stop offset="1" stop-color="#7fb4ee" stop-opacity="0"/></radialGradient>
  <radialGradient id="vlG"><stop offset="0" stop-color="#7fce98" stop-opacity=".5"/><stop offset="1" stop-color="#7fce98" stop-opacity="0"/></radialGradient>
  <radialGradient id="vlR"><stop offset="0" stop-color="#f08a8a" stop-opacity=".5"/><stop offset="1" stop-color="#f08a8a" stop-opacity="0"/></radialGradient></defs>
  <rect width="540" height="960" fill="url(#vl1)"/>`;
  const r=rnd(3);
  s+=`<circle cx="270" cy="190" r="240" fill="url(#vl2)" opacity=".85"/>`;
  // куполна арка с нежен орнамент
  s+=`<path d="M22 470V250C22 128 128 78 270 78C412 78 518 128 518 250V470" fill="none" stroke="#dca27e" stroke-width="2" opacity=".65"/><path d="M34 470V254C34 140 136 90 270 90C404 90 506 140 506 254V470" fill="none" stroke="#dca27e" stroke-width="1.200" stroke-dasharray="2 6" opacity=".9"/>`;
  // сияния
  [[104,322,'vlB'],[436,322,'vlR'],[270,388,'vlG']].forEach(([x,y,g])=>s+=`<circle cx="${x}" cy="${y+8}" r="112" fill="url(#${g})"/>`);
  // верижки
  const chain=(x1,y1,x2,y2)=>{const L=Math.hypot(x2-x1,y2-y1),n=Math.round(L/9),a=Math.atan2(y2-y1,x2-x1)/D;let o=`<g transform="translate(${P(x1)} ${P(y1)}) rotate(${P(a)})">`;let d='';for(let i=0;i<n;i++){const u=(i+.5)*L/n;d+=`M${P(u-4.6)} 0a4.600 2.700 0 0 1 9.200 0a4.600 2.700 0 0 1 -9.200 0Z`;}return o+`<path d="${d}" fill="none" stroke="#8f5a12" stroke-width="2.600"/><path d="${d}" fill="none" stroke="#efc566" stroke-width="1.400"/></g>`;};
  const lamp=(x,y,g,sym,top,q)=>{let o='';const Y=y-q*52;
    o+=chain(x,top,x,Y-78*q);
    o+=`<circle cx="${x}" cy="${P(Y-74*q)}" r="${6*q}" fill="none" stroke="#a8701c" stroke-width="3"/>`;
    o+=chain(x-3,Y-68*q,x-41*q,Y+2)+chain(x+3,Y-68*q,x+41*q,Y+2);
    o+=`<g transform="translate(${x} ${P(y)}) scale(${q})"><circle cy="-66" r="62" fill="url(#vl2)" opacity=".9"/><path d="M0 -112C12 -92 15 -80 0 -62C-15 -80 -12 -92 0 -112Z" fill="#ffb93a"/><path d="M0 -94C6 -84 7 -76 0 -66C-7 -76 -6 -84 0 -94Z" fill="#fffbe0"/><path d="M0 -64V-54" stroke="#5a3412" stroke-width="2.600" stroke-linecap="round"/>`;
    o+=`<path d="M-42 -50C-46 -12 -34 26 0 42C34 26 46 -12 42 -50Z" fill="url(#${g})"/><path d="M-36 -44C-38 -14 -30 14 -12 28C-24 8 -28 -18 -26 -44Z" fill="#fff" opacity=".28"/><path d="M34 -38C36 -14 28 10 14 24" stroke="#fff" stroke-width="2.600" stroke-linecap="round" fill="none" opacity=".4"/>`;
    o+=`<ellipse cy="-50" rx="46" ry="9.500" fill="url(#vl4)" stroke="#8f5a12" stroke-width="1.300"/><ellipse cy="-51.500" rx="37" ry="5.600" fill="#fff0b8"/><ellipse cy="-51.500" rx="37" ry="5.600" fill="none" stroke="#8f5a12" stroke-width="1"/>`;
    for(let i=0;i<9;i++){const u=-40+i*10,v=-44+8*Math.sqrt(1-(u/46)**2)-1;o+=`<circle cx="${u}" cy="${P(v+2)}" r="2.600" fill="#fff2bf" stroke="#8f5a12" stroke-width=".8"/>`;}
    o+=`<path d="M-20 30C-12 40 12 40 20 30L14 44H-14Z" fill="url(#vl4)" stroke="#8f5a12" stroke-width="1.200"/><circle cy="50" r="6" fill="url(#vl3)" stroke="#8f5a12" stroke-width="1.200"/><path d="M0 56L4 66L0 76L-4 66Z" fill="url(#vl3)" stroke="#8f5a12" stroke-width="1"/>`;
    return o+`<g transform="translate(0 -8)">${sym}</g></g>`;};
  const gold=(d)=>`<path d="${d}" fill="none" stroke="#5a2a08" stroke-width="9.500" stroke-linecap="round" stroke-linejoin="round" opacity=".4" transform="translate(1 2)"/><path d="${d}" fill="none" stroke="#a8701c" stroke-width="8" stroke-linecap="round" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#ffe59a" stroke-width="5" stroke-linecap="round" stroke-linejoin="round"/>`;
  const cross=gold('M0 -23V23M-14 -8H14');
  const anchor=gold('M0 -13V22M-10 -7H10M-19 6C-17 18 -8 23 0 23C8 23 17 18 19 6')+`<circle cy="-19" r="5.500" fill="none" stroke="#a8701c" stroke-width="6"/><circle cy="-19" r="5.500" fill="none" stroke="#ffe59a" stroke-width="3.400"/><path d="M-24 11L-19 2L-12 9ZM24 11L19 2L12 9Z" fill="#ffe59a" stroke="#a8701c" stroke-width="1.400" stroke-linejoin="round"/>`;
  const heart=`<path d="M0 22C-24 6 -26 -16 -12 -19C-5 -20 -1 -15 0 -11C1 -15 5 -20 12 -19C26 -16 24 6 0 22Z" fill="#5a2a08" opacity=".35" transform="translate(1 2.500)"/><path d="M0 22C-24 6 -26 -16 -12 -19C-5 -20 -1 -15 0 -11C1 -15 5 -20 12 -19C26 -16 24 6 0 22Z" fill="url(#vl3)" stroke="#8f5a12" stroke-width="1.600"/><path d="M-14 -11C-18 -6 -15 2 -10 7" stroke="#fffbe6" stroke-width="3" fill="none" stroke-linecap="round" opacity=".85"/>`;
  s+=lamp(94,354,'vlb',cross,122,.98)+lamp(446,354,'vlr',heart,122,.98);
  s+=`<circle cx="94" cy="120" r="6" fill="url(#vl3)" stroke="#8f5a12" stroke-width="1.300"/><circle cx="446" cy="120" r="6" fill="url(#vl3)" stroke="#8f5a12" stroke-width="1.300"/>`;
  s+=lamp(270,418,'vlg',anchor,262,.98);
  // медальонът
  const cx=270,cy=182;
  s+=`<circle cx="${cx+2}" cy="${cy+7}" r="90" fill="#7a3a20" opacity=".25"/><circle cx="${cx}" cy="${cy}" r="89" fill="url(#vl3)" stroke="#8f5a12" stroke-width="1.500"/><circle cx="${cx}" cy="${cy}" r="77" fill="url(#vl5)" stroke="#8f5a12" stroke-width="1.500"/>`;
  for(let i=0;i<30;i++){const a=i*12*D,c=['#3f7fcb','#3f9a62','#c93a48'][i%3];s+=`<circle cx="${P(cx+83*Math.cos(a))}" cy="${P(cy+83*Math.sin(a))}" r="3.200" fill="${c}" stroke="#fff2bf" stroke-width="1"/>`;}
  s+=`<circle cx="${cx}" cy="${cy}" r="70" fill="none" stroke="#efc566" stroke-width="1.100" opacity=".65"/><path d="M212 152C226 122 262 112 290 120C260 122 230 134 212 152Z" fill="#fff" opacity=".13"/>`;
  s+=`${initialSlot({x:270,y:210,size:112,fill:'url(#vl3)'})}${dateSlot({x:270,y:234,size:8.8,spacing:1.8,fill:'#ffe9b8'})}`;
  for(let i=0;i<26;i++){const x=30+r()*480,y=96+r()*370;if(Math.hypot(x-cx,y-cy)<100)continue;s+=`<circle cx="${P(x)}" cy="${P(y)}" r="${P(1+r()*1.700)}" fill="#e0a53a" opacity="${P(.35+r()*.4)}"/>`;}
  s+=sparkle(40,210,7,'#d9942a',.7)+sparkle(502,214,7,'#d9942a',.7)+sparkle(176,300,6,'#d9942a',.6)+sparkle(364,300,6,'#d9942a',.6);
  return s+grainRect(57,.1)+bands([".a......b......c.c..",".a.....b.b....ccccc.","aaa.d...b...d.ccccc.",".a.....bbb.....ccc..",".a...b..b..b....c...",".a....bbbbb........."],{a:'#2c5fae',b:'#2f8a58',c:'#c23446',d:'#d39a2e'});
}
card({
  id: 'vyara_nadezhda_lyubov', art: artVnl, top: 512,
  colors: { ink: '#54303a', title: '#7a2348', accent: '#9a560c', muted: '#6e4a4c', line: 'rgba(150,80,50,.3)', head: '#7a3340', seal: '#7f2a50', panel: 'rgba(255,255,255,.5)', leaf: '#ffe2a0' },
  demo: { h: 'Честит имен ден!', to: 'За Вяра, Надежда и Любов', w: 'Нека вярата ви крепи, надеждата ви води, а любовта ви топли всеки ден!', l: 'Св. мъченици Вяра, Надежда и Любов и майка им София. Кръстът е знак на вярата, котвата — на надеждата, сърцето — на любовта.' },
});
