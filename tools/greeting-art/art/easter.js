function artEaster(){
  let s=`<defs>${grain(6)}<linearGradient id="v1" x2="0" y2="1"><stop offset="0" stop-color="#fbf6dc"/><stop offset=".55" stop-color="#e9eec6"/><stop offset="1" stop-color="#dfe8bb"/></linearGradient>
  <radialGradient id="v2"><stop offset="0" stop-color="#ffd35c" stop-opacity=".7"/><stop offset=".6" stop-color="#ffd35c" stop-opacity=".18"/><stop offset="1" stop-color="#ffd35c" stop-opacity="0"/></radialGradient>
  <radialGradient id="v3" cx=".36" cy=".3" r=".8"><stop offset="0" stop-color="#ee5248"/><stop offset=".55" stop-color="#bb2222"/><stop offset="1" stop-color="#861318"/></radialGradient>
  <radialGradient id="v4" cx=".36" cy=".3" r=".8"><stop offset="0" stop-color="#f8cf62"/><stop offset=".55" stop-color="#dd9c27"/><stop offset="1" stop-color="#b47412"/></radialGradient>
  <radialGradient id="v5" cx=".36" cy=".3" r=".8"><stop offset="0" stop-color="#8fbf78"/><stop offset=".55" stop-color="#528c47"/><stop offset="1" stop-color="#34652d"/></radialGradient>
  <clipPath id="vc1"><path d="${egg(90,118)}"/></clipPath><clipPath id="vc2"><path d="${egg(62,82)}"/></clipPath></defs>
  <rect width="540" height="960" fill="url(#v1)"/><circle cx="270" cy="240" r="250" fill="url(#v2)"/>`;
  for(let i=0;i<24;i++)s+=`<path d="M270 240L${P(270+330*Math.cos((i*15-3)*D))} ${P(240+330*Math.sin((i*15-3)*D))}L${P(270+330*Math.cos((i*15+3)*D))} ${P(240+330*Math.sin((i*15+3)*D))}Z" fill="#f2b84b" opacity=".09"/>`;
  const zig=(y,w,a,st)=>{let d='';for(let x=-w,i=0;x<=w;x+=st,i++)d+=(i?'L':'M')+x+' '+(y+(i%2?a:-a));return d;};
  const dots=(y,w,st,q,c)=>{let o='';for(let x=-w;x<=w;x+=st)o+=`<circle cx="${x}" cy="${y}" r="${q}" fill="${c}"/>`;return o;};
  const hl=(w,h)=>`<ellipse cx="${P(-w*.36)}" cy="${P(-h*.42)}" rx="${P(w*.2)}" ry="${P(h*.3)}" fill="#fff" opacity=".2" transform="rotate(-22 ${P(-w*.36)} ${P(-h*.42)})"/>`;
  // охра
  s+=`<ellipse cx="146" cy="404" rx="64" ry="12" fill="#5c6a2c" opacity=".2"/><g transform="translate(144 322) rotate(-14)"><path d="${egg(62,82)}" fill="url(#v4)"/><g clip-path="url(#vc2)" fill="none" stroke="#7a2a16" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round">
   ${[-44,0,44].map(y=>{let d='';for(let x=-70;x<=70;x+=5)d+=(x===-70?'M':'L')+x+' '+P(y+6*Math.sin(x/9));return `<path d="${d}"/>`;}).join('')}${dots(-22,60,15,3.2,'#7a2a16')}${dots(22,60,15,3.2,'#7a2a16')}<path d="${zig(-64,40,4,8)}"/><path d="${zig(66,40,4,8)}"/></g>${hl(62,82)}</g>`;
  // зелено
  s+=`<ellipse cx="396" cy="404" rx="64" ry="12" fill="#5c6a2c" opacity=".2"/><g transform="translate(398 322) rotate(14)"><path d="${egg(62,82)}" fill="url(#v5)"/><g clip-path="url(#vc2)" fill="none" stroke="#fdf3c8" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round">
   ${[-46,-14,18,50].map(y=>`<path d="${zig(y,66,6,11)}"/>`).join('')}${dots(-30,55,22,3,'#fdf3c8')}${dots(2,55,22,3,'#fdf3c8')}${dots(34,55,22,3,'#fdf3c8')}</g>${hl(62,82)}</g>`;
  // червеното
  s+=`<ellipse cx="270" cy="386" rx="96" ry="15" fill="#5c6a2c" opacity=".22"/><g transform="translate(270 262)"><path d="${egg(90,118)}" fill="url(#v3)"/><g clip-path="url(#vc1)" fill="none" stroke="#fff3df" stroke-width="3" stroke-linecap="round" stroke-linejoin="round">
   <path d="${zig(-78,90,6,12)}"/>${dots(-56,84,17,3.4,'#fff3df')}<path d="M-95-40H95M-95 34H95" stroke-width="2.4"/>
   ${[-72,-36,0,36,72].map(x=>`<path d="M${x}-28L${x+15}-3L${x} 22L${x-15}-3Z"/><circle cx="${x}" cy="-3" r="4" fill="#fff3df" stroke="none"/>`).join('')}${[-54,-18,18,54].map(x=>`<circle cx="${x}" cy="-3" r="2.4" fill="#fff3df" stroke="none"/>`).join('')}
   ${dots(50,84,17,3.4,'#fff3df')}<path d="${zig(74,90,6,12)}"/><path d="M0-108V-92M-8-100H8" stroke-width="2.6"/><path d="M-20 98H20" stroke-width="2.4"/></g>${hl(90,118)}</g>`;
  // тревата
  const r=rnd(11),gs=['#5f9a45','#7bb35a','#4a8238','#93c26b'];
  for(let x=-4;x<548;x+=6){const h=18+r()*46,dx=(r()-.5)*22;s+=`<path d="M${x} 462Q${P(x+dx*.2)} ${P(462-h*.6)} ${P(x+dx)} ${P(462-h)}" stroke="${gs[Math.floor(r()*4)]}" stroke-width="${P(2.4+r()*1.6)}" fill="none" stroke-linecap="round"/>`;}
  const daisy=(x,y,q)=>{let o=`<g transform="translate(${x} ${y}) scale(${q})">`;for(let k=0;k<9;k++)o+=`<ellipse cy="-8" rx="3" ry="7" fill="#fff" stroke="#e3e6c8" stroke-width=".5" transform="rotate(${k*40})"/>`;return o+`<circle r="3.6" fill="#f2b84b"/></g>`;};
  s+=daisy(58,430,1.1)+daisy(92,446,.8)+daisy(484,428,1.15)+daisy(450,448,.8)+daisy(212,444,.7)+daisy(330,446,.75);
  s+=`<path d="M0 462H540V470H0Z" fill="#dfe8bb" opacity="0"/>`;
  return s+grainRect(6,.1)+bands(M1,{a:'#b3261e',b:'#d9a22a',c:'#4f8a45'});
}
card({
  id: 'easter', art: artEaster, top: 502,
  colors: { ink: '#38452d', title: '#a11c26', accent: '#b3261e', muted: '#5c6a4c', line: 'rgba(110,130,60,.42)', head: '#8a6d1c', seal: '#a11c26', panel: 'rgba(255,255,255,.45)', leaf: '#fff' },
  demo: { h: 'Христос воскресе!', w: 'Воистина воскресе! Нека първото червено яйце донесе здраве на целия дом.', l: 'Първото яйце се боядисва в червено на Велики четвъртък — по обичай от най-възрастната жена в семейството — и се пази до следващия Великден.' },
});
