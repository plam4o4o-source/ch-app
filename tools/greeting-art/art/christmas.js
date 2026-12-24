function artXmas(){
  let s=`<defs>${grain(2)}<linearGradient id="x1" x2="0" y2="1"><stop offset="0" stop-color="#07182b"/><stop offset=".5" stop-color="#12364d"/></linearGradient>
  <radialGradient id="x2"><stop offset="0" stop-color="#ffe9a8" stop-opacity=".7"/><stop offset=".45" stop-color="#ffd980" stop-opacity=".2"/><stop offset="1" stop-color="#ffd980" stop-opacity="0"/></radialGradient>
  <linearGradient id="x3" x2="0" y2="1"><stop offset="0" stop-color="#fff3c9"/><stop offset="1" stop-color="#eeb83f"/></linearGradient>
  <linearGradient id="x4" x2="0" y2="1"><stop offset="0" stop-color="#ffe9a8" stop-opacity=".5"/><stop offset="1" stop-color="#ffe9a8" stop-opacity="0"/></linearGradient>
  <linearGradient id="x5" x2="0" y2="1"><stop offset="0" stop-color="#f7fafb"/><stop offset="1" stop-color="#e6eef2"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#x1)"/>`;
  const r=rnd(21);
  for(let i=0;i<90;i++)s+=`<circle cx="${P(r()*540)}" cy="${P(40+r()*330)}" r="${P(.5+r()*1.2)}" fill="#fff" opacity="${P(.25+r()*.6)}"/>`;
  s+=`<circle cx="270" cy="150" r="170" fill="url(#x2)"/>`;
  for(let i=0;i<16;i++){const a=i*22.5*D,L=i%2?120:190;s+=`<path d="M270 150L${P(270+L*Math.cos(a))} ${P(150+L*Math.sin(a))}" stroke="#ffe9a8" stroke-opacity=".22" stroke-width="1"/>`;}
  s+=`<path d="M265 160L275 160L271.5 404L268.5 404Z" fill="url(#x4)"/>`;
  s+=`<path d="${star(270,150,46,8,4,45)}" fill="#f6d27a"/><path d="${star(270,150,84,9,4)}" fill="url(#x3)"/><circle cx="270" cy="150" r="5" fill="#fff"/>`;
  // Балканът
  s+=`<path d="M0 384L52 350L104 372L176 322L236 360L318 300L384 352L446 326L540 372V480H0Z" fill="#1c475c"/><path d="M318 300L338 322L326 320L312 334L304 322Z M176 322L192 340L180 338L168 350L162 338Z M446 326L460 342L450 340L440 350L434 338Z" fill="#dfeaf0" opacity=".85"/>
  <path d="M0 410L80 380L150 400L240 366L330 398L420 372L540 404V480H0Z" fill="#143a4d"/>`;
  s+=`<path d="M0 436C110 398 220 404 300 420C390 438 470 422 540 408V960H0Z" fill="#d6e3ea"/>`;
  const pine=(x,y,h)=>{let o=`<rect x="${x-2}" y="${y-6}" width="4" height="8" fill="#3b2a1e"/>`;for(let k=0;k<3;k++){const w=h*(.5-k*.11),t=y-6-k*h*.26;o+=`<path d="M${x-w} ${t}L${x} ${P(t-h*.42)}L${x+w} ${t}Z" fill="#0f3a35"/><path d="M${P(x-w*.55)} ${P(t-h*.19)}L${x} ${P(t-h*.42)}L${P(x+w*.55)} ${P(t-h*.19)}L${x} ${P(t-h*.25)}Z" fill="#eef4f7"/>`;}return o;};
  const house=(x,y,w,h,win)=>{let o=`<rect x="${x}" y="${y-h}" width="${w}" height="${h}" fill="#2b4a5a"/><path d="M${x-7} ${y-h+2}L${x+w/2} ${P(y-h-w*.42)}L${x+w+7} ${y-h+2}Z" fill="#1d3442"/><path d="M${x-9} ${y-h+2}L${x+w/2} ${P(y-h-w*.46)}L${x+w+9} ${y-h+2}L${x+w+3} ${y-h+2}L${x+w/2} ${P(y-h-w*.34)}L${x-3} ${y-h+2}Z" fill="#f4f8fa"/><rect x="${P(x+w*.68)}" y="${P(y-h-w*.36)}" width="6" height="14" fill="#1d3442"/><rect x="${P(x+w*.66)}" y="${P(y-h-w*.39)}" width="10" height="4" rx="2" fill="#f4f8fa"/>`;
    for(let k=0;k<win;k++){const wx=x+8+k*((w-16-10)/(Math.max(1,win-1)));o+=`<rect x="${P(wx-3)}" y="${P(y-h*.72-3)}" width="16" height="${P(h*.42+6)}" rx="3" fill="#ffd36b" opacity=".25"/><rect x="${P(wx)}" y="${P(y-h*.72)}" width="10" height="${P(h*.42)}" rx="1.5" fill="#ffd36b"/>`;}return o;};
  s+=pine(58,420,54)+pine(196,410,46)+pine(488,418,58)+pine(352,424,40);
  s+=house(104,416,52,30,2)+house(232,414,76,38,3)+house(400,424,50,28,2);
  s+=`<path d="M152 366c-6-10 6-14 0-24s6-14 0-24" stroke="#cfe0e8" stroke-opacity=".35" stroke-width="3" fill="none" stroke-linecap="round"/><path d="M296 356c-6-10 6-14 0-24s6-14 0-24" stroke="#cfe0e8" stroke-opacity=".3" stroke-width="3" fill="none" stroke-linecap="round"/>`;
  s+=`<path d="M0 458C130 428 250 452 350 444C430 438 500 450 540 456V960H0Z" fill="url(#x5)"/>`;
  for(let i=0;i<46;i++)s+=`<circle cx="${P(r()*540)}" cy="${P(60+r()*380)}" r="${P(1+r()*1.6)}" fill="#fff" opacity="${P(.5+r()*.4)}"/>`;
  return s+grainRect(2,.12)+band(10,M2,{a:'#f0c75e',b:'#fff',c:'#fff'},3)+band(960-10-18,M2,{a:'#1c475c',b:'#c9992e',c:'#c9992e'},3);
}
card({
  id: 'christmas', art: artXmas, top: 484,
  colors: { ink: '#27465a', title: '#143246', accent: '#a8741a', muted: '#46616f', line: 'rgba(20,50,70,.2)', head: '#f0deaa', seal: '#143246', panel: 'rgba(255,255,255,.55)', leaf: '#f0c75e' },
  demo: { h: 'Честито Рождество<br>Христово!', w: 'Нека коледарските благословии за здраве и берекет стигнат и до вашия дом.', l: 'В нощта срещу Коледа коледарите тръгват в полунощ и обикалят къщите до сутринта — с песни и благословии за здраве и плодородие.' },
});
