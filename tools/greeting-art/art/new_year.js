function artSurva(){
  let s=`<defs>${grain(4)}<linearGradient id="s1" x2="0" y2="1"><stop offset="0" stop-color="#b92a34"/><stop offset=".5" stop-color="#8a1826"/><stop offset="1" stop-color="#560c17"/></linearGradient>
  <radialGradient id="s2"><stop offset="0" stop-color="#ff8a6b" stop-opacity=".35"/><stop offset="1" stop-color="#ff8a6b" stop-opacity="0"/></radialGradient></defs>
  <rect width="540" height="960" fill="url(#s1)"/><circle cx="270" cy="250" r="260" fill="url(#s2)"/>
  ${yearSlot({x:270,y:356,size:236,fill:'#3c0810',opacity:.2})}`;
  const r=rnd(5),wood='#7c4f27',W='#fff5e1',G='#4c9a66',Y='#f4c95f';
  for(let i=0;i<34;i++){const x=r()*540,y=50+r()*400;s+=`<circle cx="${P(x)}" cy="${P(y)}" r="${P(1.2+r()*2.2)}" fill="${[Y,W,'#ffb08a'][i%3]}" opacity="${P(.35+r()*.5)}"/>`;}
  s+=`<g transform="translate(6 40) rotate(9 270 280) translate(27 28) scale(.9)">`;
  const loop=(x,y,rx,ry)=>`<ellipse cx="${x}" cy="${y}" rx="${rx}" ry="${ry}" fill="none" stroke="#3a0a10" stroke-opacity=".35" stroke-width="9" transform="translate(2 3)"/><ellipse cx="${x}" cy="${y}" rx="${rx}" ry="${ry}" fill="none" stroke="${wood}" stroke-width="7"/><ellipse cx="${x}" cy="${y}" rx="${rx-13}" ry="${ry-13}" fill="none" stroke="${W}" stroke-width="8.5" stroke-linecap="round" stroke-dasharray="0.1 14.2"/>`;
  s+=loop(202,318,66,50)+loop(338,318,66,50)+loop(216,196,52,39)+loop(324,196,52,39);
  s+=`<path d="M272 455L272 98" stroke="#3a0a10" stroke-opacity=".35" stroke-width="11" stroke-linecap="round" transform="translate(2 3)"/><path d="M270 455L270 98" stroke="${wood}" stroke-width="9.5" stroke-linecap="round"/><path d="M267.5 448L267.5 104" stroke="#a87545" stroke-width="2" stroke-linecap="round"/>
  <path d="M270 112L240 66M270 112L300 66" stroke="${wood}" stroke-width="6" stroke-linecap="round"/>`;
  const wrap=y=>[W,G,Y,W].map((c,i)=>`<rect x="262" y="${y+i*7}" width="16" height="7" fill="${c}"/>`).join('');
  s+=wrap(304)+wrap(182);
  const pom=(x,y,c,q=11)=>{let o='';for(let k=0;k<14;k++){const a=k*360/14*D;o+=`<path d="M${x} ${y}L${P(x+q*Math.cos(a))} ${P(y+q*Math.sin(a))}" stroke="${c}" stroke-width="3" stroke-linecap="round"/>`;}return o+`<circle cx="${x}" cy="${y}" r="${q*.55}" fill="${c}"/>`;};
  s+=pom(240,62,W)+pom(300,62,Y)+pom(270,92,G,10);
  const thread=(x,y,l)=>`<path d="M${x} ${y}v${l}" stroke="${W}" stroke-width="1.6"/>`;
  // портокалов резен, пара, орех, пискюл
  s+=thread(202,368,26)+`<g transform="translate(202 410)"><circle r="16" fill="#f59b2d" stroke="#c96f12" stroke-width="2"/><circle r="11" fill="#ffc876"/>${[0,60,120].map(a=>`<path d="M-11 0H11" stroke="#f59b2d" stroke-width="1.6" transform="rotate(${a})"/>`).join('')}</g>`;
  s+=thread(338,368,30)+`<g transform="translate(338 412)"><circle r="14" fill="${Y}" stroke="#b98a1e" stroke-width="2"/><circle r="9" fill="none" stroke="#b98a1e" stroke-width="1.4"/><path d="${star(0,0,5.5,2.2,5)}" fill="#b98a1e"/></g>`;
  s+=thread(164,196,22)+`<g transform="translate(164 230)"><ellipse rx="11" ry="13" fill="#a8733f" stroke="#6f4520" stroke-width="1.6"/><path d="M0-13V13M-6-9C-2-4-2 4-6 9M6-9C2-4 2 4 6 9" stroke="#6f4520" stroke-width="1.2" fill="none"/></g>`;
  s+=thread(376,196,18)+`<g transform="translate(376 214)"><rect x="-5" y="0" width="10" height="7" rx="2" fill="${G}"/>${[-8,-4,0,4,8].map(d=>`<path d="M0 7L${d} 34" stroke="${W}" stroke-width="3" stroke-linecap="round"/>`).join('')}</g>`;
  s+=`</g>`+sparkle(84,150,9,Y,.8)+sparkle(458,120,8,Y,.75)+sparkle(478,330,6,W,.6)+sparkle(60,350,6,W,.55);
  return s+grainRect(4)+bands(M1,{a:Y,b:W,c:G});
}
card({
  id: 'new_year', art: artSurva, top: 488,
  colors: { ink: '#fdeedd', title: '#fff6e6', accent: '#f6cf6e', muted: '#f3d3c0', line: 'rgba(246,207,110,.42)', head: '#f6dba2', seal: '#f6cf6e', panel: 'rgba(0,0,0,.13)', leaf: '#5c0e18' },
  demo: { h: 'Сурва,<br>весела година!', w: 'Сурва, сурва година, весела година!<br>Златен клас на нива, червена ябълка в градина.<br>Живо-здраво догодина, догодина, до амина!', q: 1, l: 'На 1 януари, Васильовден, най-малките сурвакат близките си с украсена дрянова сурвачка — за здраве през годината.' },
});
