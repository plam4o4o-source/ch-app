function artMarta(){
  const red='#c21f30',bg='#fbf4e7';
  let s=`<defs>${grain(5)}<radialGradient id="m1" cx=".5" cy=".3" r=".8"><stop offset="0" stop-color="#fffaf0"/><stop offset="1" stop-color="#f5ead6"/></radialGradient>
  <pattern id="m2" width="6" height="6" patternUnits="userSpaceOnUse"><path d="M0 .5H6M.5 0V6" stroke="#b08a6a" stroke-opacity=".07"/></pattern>
  <radialGradient id="m3"><stop offset="0" stop-color="#ffd9df" stop-opacity=".7"/><stop offset="1" stop-color="#ffd9df" stop-opacity="0"/></radialGradient></defs>
  <rect width="540" height="960" fill="url(#m1)"/><rect width="540" height="960" fill="url(#m2)"/><circle cx="380" cy="150" r="230" fill="url(#m3)"/>`;
  // клонът
  const br='#6f4b35';
  s+=`<g fill="none" stroke-linecap="round"><path d="M560 84C450 128 350 76 236 108C172 128 112 164 26 150" stroke="${br}" stroke-width="10"/><path d="M556 82C450 124 350 72 236 104" stroke="#8a634a" stroke-width="2.5"/>
  <path d="M424 98C410 66 428 46 458 34" stroke="${br}" stroke-width="5.5"/><path d="M318 86C300 124 316 156 350 168" stroke="${br}" stroke-width="5.5"/><path d="M168 134C150 104 126 94 98 92" stroke="${br}" stroke-width="5.5"/><path d="M96 158C80 180 58 186 40 184" stroke="${br}" stroke-width="4.5"/><path d="M488 106C500 132 520 140 540 138" stroke="${br}" stroke-width="4.5"/></g>`;
  const blossom=(x,y,q,rot=0)=>{let o=`<g transform="translate(${x} ${y}) rotate(${rot}) scale(${q})">`;for(let k=0;k<5;k++)o+=`<ellipse cx="0" cy="-10" rx="7.2" ry="10" fill="#fff" stroke="#efb9c4" stroke-width=".9" transform="rotate(${k*72})"/>`;for(let k=0;k<5;k++)o+=`<path d="M0-3V-9" stroke="#e38a9c" stroke-width="1" transform="rotate(${k*72+36})"/>`;return o+`<circle r="3.6" fill="#f2b84b"/></g>`;};
  const bud=(x,y)=>`<circle cx="${x}" cy="${y}" r="5" fill="#f7c4cf" stroke="#e79fb0" stroke-width=".8"/>`;
  [[458,34,1.25,10],[432,62,1,40],[392,96,1.15,0],[350,168,1.3,20],[322,128,.95,50],[286,92,1,10],[214,112,1.2,30],[168,134,.9,0],[98,92,1.3,15],[128,104,.95,45],[60,150,1.1,5],[40,184,1.05,30],[498,104,1.1,25],[540,138,1,0],[516,82,.9,60]].forEach(b=>s+=blossom(...b));
  s+=bud(444,48)+bud(338,150)+bud(142,112)+bud(76,170)+bud(250,100)+bud(476,90);
  // усуканият конец
  const cord=d=>`<path d="${d}" fill="none" stroke="#8f1622" stroke-opacity=".35" stroke-width="9.5" stroke-linecap="round" transform="translate(1.5 2)"/><path d="${d}" fill="none" stroke="${red}" stroke-width="7.5" stroke-linecap="round"/><path d="${d}" fill="none" stroke="#fff" stroke-width="7.5" stroke-dasharray="7 7"/>`;
  s+=cord('M262 104C254 160 232 196 216 232')+cord('M270 104C286 164 326 206 344 250');
  s+=`<g transform="translate(266 102)">${cord('M0 0C-22-20-40-6-30 8C-22 18-8 10 0 0')}${cord('M0 0C22-20 40-6 30 8C22 18 8 10 0 0')}<circle r="7" fill="${red}"/><circle r="3.2" fill="#fff"/></g>`;
  // Пижо
  s+=`<g transform="translate(216 228) rotate(-5)"><path d="M-13 58L-44 96" stroke="${red}" stroke-width="12" stroke-linecap="round"/><path d="M-13 58L-44 96" stroke="#fff" stroke-width="8" stroke-linecap="round"/><path d="M13 58L44 96" stroke="${red}" stroke-width="12" stroke-linecap="round"/><path d="M13 58L44 96" stroke="#fff" stroke-width="8" stroke-linecap="round"/><circle cx="-45" cy="97" r="6" fill="${red}"/><circle cx="45" cy="97" r="6" fill="${red}"/>
   <path d="M-15 50H15L32 148H-32Z" fill="#fff" stroke="${red}" stroke-width="2.4" stroke-linejoin="round"/>${[-18,-9,0,9,18].map(x=>`<path d="M${x*.5} 54L${x} 146" stroke="#e9b9be" stroke-width="1.3"/>`).join('')}
   <path d="M-5 148L0 112L5 148Z" fill="${bg}" stroke="${red}" stroke-width="2"/><rect x="-23" y="84" width="46" height="9" fill="${red}"/><rect x="-12" y="44" width="24" height="9" rx="2" fill="${red}"/>
   <circle cy="22" r="21" fill="#fff" stroke="${red}" stroke-width="2.4"/><path d="M-21 18C-14 0 14 0 21 18C10 10-10 10-21 18Z" fill="${red}"/><circle cx="-7" cy="25" r="1.8" fill="${red}"/><circle cx="7" cy="25" r="1.8" fill="${red}"/></g>`;
  // Пенда
  s+=`<g transform="translate(344 246) rotate(5)"><path d="M-13 58L-44 96" stroke="#fff" stroke-width="12" stroke-linecap="round"/><path d="M-13 58L-44 96" stroke="${red}" stroke-width="8" stroke-linecap="round"/><path d="M13 58L44 96" stroke="#fff" stroke-width="12" stroke-linecap="round"/><path d="M13 58L44 96" stroke="${red}" stroke-width="8" stroke-linecap="round"/><circle cx="-45" cy="97" r="6" fill="#fff" stroke="${red}" stroke-width="1.5"/><circle cx="45" cy="97" r="6" fill="#fff" stroke="${red}" stroke-width="1.5"/>
   <path d="M-15 50H15L44 148H-44Z" fill="${red}" stroke="#9a1624" stroke-width="1.5" stroke-linejoin="round"/><path d="M-9 70H9L18 148H-18Z" fill="#fff"/>${[-12,-6,0,6,12].map(x=>`<path d="M${x*.5} 74L${x} 146" stroke="#e9b9be" stroke-width="1.2"/>`).join('')}
   <path d="M-44 148H44" stroke="#fff" stroke-width="5" stroke-dasharray="6 5"/><rect x="-21" y="84" width="42" height="8" fill="#fff"/><rect x="-12" y="44" width="24" height="9" rx="2" fill="#fff" stroke="${red}" stroke-width="1"/>
   <circle cy="22" r="21" fill="${red}"/><path d="M-21 20C-16-6 16-6 21 20C10 8-10 8-21 20Z" fill="#fff"/><circle cx="-7" cy="26" r="1.8" fill="#fff"/><circle cx="7" cy="26" r="1.8" fill="#fff"/></g>`;
  [[120,250,20],[448,300,-30],[92,360,50],[470,210,10],[176,420,-10],[404,440,35]].forEach(([x,y,a])=>s+=`<ellipse cx="${x}" cy="${y}" rx="5" ry="8" fill="#fde1e7" stroke="#efb9c4" stroke-width=".7" transform="rotate(${a} ${x} ${y})"/>`);
  return s+grainRect(5,.1)+bands(M3,{a:red,b:'#e58a94'});
}
card({
  id: 'baba_marta', art: artMarta, top: 470,
  colors: { ink: '#4d2c2b', title: '#9b1826', accent: '#c21f30', muted: '#7a5a52', line: 'rgba(194,31,48,.26)', head: '#b3202d', seal: '#c21f30', panel: 'rgba(255,255,255,.5)', leaf: '#fff' },
  demo: { h: 'Честита<br>Баба Марта!', w: 'Носете мартеницата със здраве — докато видите първия щъркел или цъфнало дръвче!', l: 'Бялата кукла е Пижо, червената — Пенда. Щом дойде пролетта, мартеницата се сваля и се връзва на цъфнало дърво.' },
});
