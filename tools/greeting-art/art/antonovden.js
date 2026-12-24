function artAnton(){
  let s=`<defs>${grain(42)}<radialGradient id="an1" cx=".5" cy=".24" r=".8"><stop offset="0" stop-color="#7a3a1c"/><stop offset=".38" stop-color="#352229"/><stop offset="1" stop-color="#14121b"/></radialGradient>
  <radialGradient id="an2"><stop offset="0" stop-color="#ff9a3c" stop-opacity=".6"/><stop offset=".55" stop-color="#ff7a24" stop-opacity=".2"/><stop offset="1" stop-color="#ff7a24" stop-opacity="0"/></radialGradient>
  <linearGradient id="an3" x2="0" y2="1"><stop offset="0" stop-color="#d8501c"/><stop offset=".55" stop-color="#ff9b2e"/><stop offset="1" stop-color="#fff0a8"/></linearGradient>
  <linearGradient id="an4" x2="0" y2="1"><stop offset="0" stop-color="#8d95a6"/><stop offset=".25" stop-color="#565d70"/><stop offset="1" stop-color="#272b38"/></linearGradient>
  <linearGradient id="an5" x2="0" y2="1"><stop offset="0" stop-color="#5d6477"/><stop offset="1" stop-color="#1d202b"/></linearGradient>
  <linearGradient id="an6" x2="0" y2="1"><stop offset="0" stop-color="#ffefb0"/><stop offset=".5" stop-color="#ffc04d"/><stop offset="1" stop-color="#f0862b"/></linearGradient>
  <radialGradient id="an7" cx=".4" cy=".25" r=".85"><stop offset="0" stop-color="#f3bd6c"/><stop offset=".5" stop-color="#cc7f33"/><stop offset="1" stop-color="#7a3d14"/></radialGradient>
  <linearGradient id="an8" x2="0" y2="1"><stop offset="0" stop-color="#8a5a34"/><stop offset="1" stop-color="#4b2c18"/></linearGradient>
  <radialGradient id="an9"><stop offset="0" stop-color="#4a1c10"/><stop offset="1" stop-color="#2a1419"/></radialGradient></defs>
  <rect width="540" height="960" fill="url(#an1)"/>`;
  const r=rnd(9),cx=270,cy=212,R=106;
  // каменната стена на ковачницата
  for(let j=0;j<8;j++){let x=-20-(j%2)*34;while(x<540){const w=58+r()*34;s+=`<rect x="${P(x)}" y="${78+j*46}" width="${P(w-5)}" height="41" rx="9" fill="${r()>.5?'#ffb37a':'#000'}" opacity="${P(.03+r()*.055)}"/>`;x+=w;}}
  s+=`<circle cx="270" cy="${cy}" r="250" fill="url(#an2)"/>`;
  // тезгяхът
  s+=`<rect x="0" y="440" width="540" height="24" fill="url(#an8)"/><rect x="0" y="440" width="540" height="3" fill="#c98f5a" opacity=".7"/><path d="M0 449H190M240 453H420M330 447H540M60 457H300" stroke="#3a2010" stroke-width="1.4" opacity=".55"/><rect x="0" y="464" width="540" height="12" fill="#000" opacity=".22"/>`;
  // наковалнята
  s+=`<ellipse cx="272" cy="441" rx="128" ry="7" fill="#0c0a10" opacity=".55"/>
  <path d="M110 338C146 334 168 330 190 330H378V360H330C312 364 306 384 316 402L346 418V440H198V418L228 402C238 384 232 366 214 362C172 362 134 356 110 338Z" fill="url(#an4)"/>
  <path d="M110 338C146 334 168 330 190 330H378V337H190C160 338 136 341 110 338Z" fill="#ffc27a" opacity=".9"/><path d="M190 337V361" stroke="#1d202b" stroke-width="2" opacity=".5"/><path d="M198 420H346" stroke="#9aa3b6" stroke-width="2" opacity=".5"/><rect x="352" y="337" width="9" height="9" fill="#171923"/><path d="M228 402C238 384 232 366 214 362H240C250 380 250 396 244 404Z" fill="#fff" opacity=".07"/>`;
  // нажежената халка — медальонът
  s+=`<circle cx="${cx}" cy="${cy}" r="${R-4}" fill="url(#an9)"/><circle cx="${cx}" cy="${cy}" r="${R+6}" fill="none" stroke="#ff7a24" stroke-width="30" opacity=".16"/><circle cx="${cx}" cy="${cy}" r="${R}" fill="none" stroke="url(#an3)" stroke-width="19"/><circle cx="${cx}" cy="${cy}" r="${R+7}" fill="none" stroke="#8c2a10" stroke-width="2.4" opacity=".75"/><circle cx="${cx}" cy="${cy}" r="${R-8}" fill="none" stroke="#fff3bf" stroke-width="2.6" opacity=".75"/>`;
  for(let i=0;i<26;i++){const a=i*360/26;s+=`<path d="M${P(cx+(R-3)*Math.cos(a*D))} ${P(cy+(R-3)*Math.sin(a*D))}L${P(cx+(R+4)*Math.cos((a+3)*D))} ${P(cy+(R+4)*Math.sin((a+3)*D))}" stroke="#a5360f" stroke-width="2.4" stroke-linecap="round" opacity=".5"/>`;}
  // клещите
  const arm=(d,w=13)=>`<path d="${d}" fill="none" stroke="#0b0a10" stroke-width="${w}" stroke-linecap="round" stroke-linejoin="round" opacity=".45" transform="translate(3 6)"/><path d="${d}" fill="none" stroke="#454c5e" stroke-width="${w}" stroke-linecap="round" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#a9b2c5" stroke-width="${w*.22}" stroke-linecap="round" stroke-linejoin="round" transform="translate(-1 -${P(w*.24)})" opacity=".8"/>`;
  s+=`<g transform="translate(${cx} ${cy}) rotate(-20)">${arm('M95 17C108 24 120 14 133 2C152 -13 180 -11 268 -13',10)}${arm('M95 -17C108 -24 120 -14 133 -2C152 13 180 11 268 13',10)}<path d="M92 17C98 21 104 22 110 20" stroke="#ff9b2e" stroke-width="4.5" stroke-linecap="round" fill="none"/><path d="M92 -17C98 -21 104 -22 110 -20" stroke="#ff9b2e" stroke-width="4.5" stroke-linecap="round" fill="none"/><circle cx="133" cy="0" r="9.5" fill="#6d7589" stroke="#22252f" stroke-width="2"/><circle cx="130.5" cy="-2.5" r="3" fill="#d4dae6"/></g>`;
  // чукът
  s+=`<g transform="translate(74 392) rotate(-15)"><path d="M-5 -56L5 -56L8 52L-8 52Z" fill="#000" opacity=".35" transform="translate(6 3)"/><path d="M-5.500 -60H5.500L8 52Q0 57 -8 52Z" fill="url(#an8)"/><path d="M-3 -40L-4 46" stroke="#d6a070" stroke-width="1.8" opacity=".7"/><path d="M-36 -86Q-40 -72 -36 -58H22L40 -68V-76L22 -86Z" fill="url(#an4)"/><path d="M-36 -86Q-40 -72 -36 -58H-28V-86Z" fill="#aab2c4"/><path d="M-28 -84H21L38 -75" stroke="#ffc27a" stroke-width="2.4" fill="none" opacity=".75"/></g>`;
  // содените питки с петмез
  const pit=(x,y,q)=>{let o=`<g transform="translate(${x} ${y}) scale(${q})"><ellipse cy="19" rx="46" ry="6" fill="#0c0a10" opacity=".5"/><path d="M-44 6C-46 -20 -22 -30 0 -30C22 -30 46 -20 44 6C44 18 26 20 0 20C-26 20 -44 18 -44 6Z" fill="url(#an7)"/><path d="M-41 -6C-38 -23 -18 -29 1 -29C22 -29 39 -21 41 -6C36 1 31 -1 25 0C18 1 17 7 10 7C3 7 3 1 -5 1C-13 1 -15 5 -22 3C-29 1 -35 2 -41 -6Z" fill="#5e210d"/><path d="M-36 -9C-30 -22 -14 -27 2 -27C18 -27 30 -21 36 -10C22 -16 -18 -17 -36 -9Z" fill="#a8501f" opacity=".7"/><path d="M-28 -12C-20 -23 -6 -25 6 -25" stroke="#e9a066" stroke-width="3.4" stroke-linecap="round" fill="none" opacity=".85"/><circle cx="16" cy="-22" r="2" fill="#f5c493" opacity=".8"/>`;return o+`</g>`;};
  s+=`<path d="M366 440C396 428 508 428 532 438L520 462C486 456 412 456 380 464Z" fill="#efe3cd"/><path d="M371 446C402 435 500 434 528 443" stroke="#b3261e" stroke-width="3" stroke-dasharray="6 4" fill="none"/>`;
  s+=pit(412,416,.92)+pit(490,417,.92)+pit(451,378,.92);
  // искрите
  for(let i=0;i<54;i++){const a=(-168+r()*156)*D,q=R+24+r()*r()*210,x=cx+q*Math.cos(a)*1.05,y=cy+58+q*Math.sin(a)*.92,l=2+r()*9;if(Math.hypot(x-cx,y-cy)<R+14||y<74||x<14||x>526||y>326)continue;s+=`<path d="M${P(x)} ${P(y)}l${P(l*Math.cos(a))} ${P(l*Math.sin(a))}" stroke="${['#ffd97a','#ffb03a','#ff7a24'][i%3]}" stroke-width="${P(1.4+r()*1.8)}" stroke-linecap="round" opacity="${P(.45+r()*.5)}"/>`;}
  for(let i=0;i<20;i++){const a=(188+i*8.6)*D,l=24+r()*52,q0=8;s+=`<path d="M${P(270+q0*Math.cos(a))} ${P(326+q0*Math.sin(a)*.5)}L${P(270+l*1.7*Math.cos(a))} ${P(327+l*.32*Math.sin(a))}" stroke="#ffe08a" stroke-width="1.7" stroke-linecap="round" opacity="${P(.4+r()*.5)}"/>`;}
  s+=`${initialSlot({x:270,y:244,size:130,fill:'url(#an6)'})}${dateSlot({x:270,y:276,size:10,spacing:2.6,fill:'#ffdf9e'})}`;
  return s+grainRect(42)+bands(["..aaaa..","..a..a..",".ab..ba.",".a....a.",".ab..ba.",".aa..aa.","cccccccc"],{a:'#e88a35',b:'#ffd97a',c:'#7a3a1c'});
}
card({
  id: 'antonovden', art: artAnton, top: 494,
  colors: { ink: '#f1e2d6', title: '#fff0da', accent: '#ffb04a', muted: '#dcc6b8', line: 'rgba(255,160,70,.36)', head: '#f3c68d', seal: '#f09a3a', panel: 'rgba(0,0,0,.2)', leaf: '#241218' },
  demo: { h: 'Честит<br>Антоновден!', to: 'За Антон и Тони', w: 'Желязно здраве, топъл дом и искрица радост във всеки ден!', l: 'Днес се раздават содени питки, намазани с петмез — за здраве. В народните представи Андон и Атанас са братя ковачи, които измислили клещите.' },
});
