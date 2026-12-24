function artName(){
  let s=`<defs>${grain(3)}<radialGradient id="n1" cx=".5" cy=".28" r=".85"><stop offset="0" stop-color="#2a6e56"/><stop offset=".5" stop-color="#143a2e"/><stop offset="1" stop-color="#081a14"/></radialGradient>
  <linearGradient id="n2" x2="0" y2="1"><stop offset="0" stop-color="#fbe7a6"/><stop offset=".55" stop-color="#e2b659"/><stop offset="1" stop-color="#b98a2e"/></linearGradient>
  <radialGradient id="n3"><stop offset="0" stop-color="#f6dd95" stop-opacity=".28"/><stop offset="1" stop-color="#f6dd95" stop-opacity="0"/></radialGradient></defs>
  <rect width="540" height="960" fill="url(#n1)"/><circle cx="270" cy="266" r="210" fill="url(#n3)"/>`;
  const cx=270,cy=266,R=148,g=['#56a874','#2f7d50','#73b884','#3d8f5e','#89c493'];
  for(let i=0;i<44;i++){const a=i*360/44,x=cx+R*Math.cos(a*D),y=cy+R*Math.sin(a*D),gold=i%11===5;
    s+=`<path d="${leaf(48,10)}" fill="${gold?'#d9b253':g[i%5]}" transform="translate(${P(x)} ${P(y)}) rotate(${a+90+30})"/><path d="${leaf(42,9)}" fill="${gold?'#efd07e':g[(i+2)%5]}" transform="translate(${P(x)} ${P(y)}) rotate(${a+90-32})"/>`;}
  s+=`<circle cx="${cx}" cy="${cy}" r="${R}" fill="none" stroke="#1d5a41" stroke-width="3" opacity=".6"/>`;
  for(let i=0;i<8;i++){const a=(i*45+22)*D,x=cx+(R+4)*Math.cos(a),y=cy+(R+4)*Math.sin(a);[[0,0],[9,5],[-2,10]].forEach(([dx,dy])=>s+=`<circle cx="${P(x+dx)}" cy="${P(y+dy)}" r="5.2" fill="#c9403a"/><circle cx="${P(x+dx-1.5)}" cy="${P(y+dy-1.6)}" r="1.5" fill="#f3a39b"/>`);}
  // панделка
  s+=`<g transform="translate(270 ${cy+R+6})" fill="url(#n2)"><path d="M0 0C-26-22-52-14-46 6C-42 20-18 14 0 0Z"/><path d="M0 0C26-22 52-14 46 6C42 20 18 14 0 0Z"/><path d="M-3 2L-22 46L-12 40L-6 50L3 6Z"/><path d="M3 2L22 46L12 40L6 50L-3 6Z"/><circle r="7"/></g>`;
  s+=`${initialSlot({x:270,y:318,size:188,fill:'url(#n2)'})}
  ${dateSlot({x:270,y:356,size:10.5,spacing:3.4,fill:'#e9d9a8'})}`;
  s+=sparkle(74,120,8,'#f2c75c',.7)+sparkle(470,104,7,'#f2c75c',.65)+sparkle(486,420,6,'#f2c75c',.5)+sparkle(56,426,6,'#f2c75c',.5);
  return s+grainRect(3)+bands(M3,{a:'#e2b659',b:'#c9403a'});
}
card({
  id: 'w_laurel', art: artName, top: 488,
  colors: { ink: '#eef0e2', title: '#fbf6e6', accent: '#e6bd62', muted: '#cdd8c6', line: 'rgba(230,189,98,.38)', head: '#e3cf98', seal: '#e6bd62', panel: 'rgba(0,0,0,.14)', leaf: '#0e2a21' },
  demo: { h: 'Честит<br>Стефановден!', w: 'Името Стефан идва от гръцката дума за „венец“. Носете го със здраве и радост!', l: 'Св. първомъченик и архидякон Стефан — третият ден на Коледа. Празнуват Стефан, Стефка, Стефания, Стоян, Стоянка, Станислав и други.' },
});
