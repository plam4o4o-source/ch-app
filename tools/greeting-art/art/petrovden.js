function artPetar(){
  let s=`<defs>${grain(49)}<linearGradient id="ptr1" x2="0" y2="1"><stop offset="0" stop-color="#ffd58c"/><stop offset=".3" stop-color="#ffe9b8"/><stop offset=".55" stop-color="#fff6de"/><stop offset="1" stop-color="#fde6bb"/></linearGradient>
  <radialGradient id="ptr2"><stop offset="0" stop-color="#ffffff" stop-opacity=".95"/><stop offset=".6" stop-color="#fff3c4" stop-opacity=".4"/><stop offset="1" stop-color="#fff3c4" stop-opacity="0"/></radialGradient>
  <linearGradient id="ptr3" x2="1"><stop offset="0" stop-color="#fff0b0"/><stop offset=".35" stop-color="#eebb48"/><stop offset=".7" stop-color="#c8871f"/><stop offset="1" stop-color="#8f5a10"/></linearGradient>
  <linearGradient id="ptr4" x2="1"><stop offset="0" stop-color="#ffffff"/><stop offset=".35" stop-color="#cfd8de"/><stop offset=".7" stop-color="#93a2ad"/><stop offset="1" stop-color="#5d6d79"/></linearGradient>
  <radialGradient id="ptr5" cx=".4" cy=".3" r=".85"><stop offset="0" stop-color="#2f8a63"/><stop offset=".6" stop-color="#17604a"/><stop offset="1" stop-color="#0c3f33"/></radialGradient>
  <linearGradient id="ptr6" x2="0" y2="1"><stop offset="0" stop-color="#fff2c0"/><stop offset=".55" stop-color="#efc25c"/><stop offset="1" stop-color="#c8871f"/></linearGradient>
  <radialGradient id="ptr7" cx=".36" cy=".3" r=".85"><stop offset="0" stop-color="#fdf3a8"/><stop offset=".45" stop-color="#d9d957"/><stop offset=".8" stop-color="#9dbb3a"/><stop offset="1" stop-color="#6d922a"/></radialGradient>
  <radialGradient id="ptr8" cx=".72" cy=".42" r=".62"><stop offset="0" stop-color="#e5452f" stop-opacity=".95"/><stop offset=".6" stop-color="#ea6a3c" stop-opacity=".5"/><stop offset="1" stop-color="#ea6a3c" stop-opacity="0"/></radialGradient></defs>
  <rect width="540" height="960" fill="url(#ptr1)"/>`;
  const cx=270,cy=202,kx=270,ky=372;
  for(let i=0;i<30;i++)s+=`<path d="M0 -60L-15 -400H15Z" fill="#ffb84a" opacity="${i%2?.13:.05}" transform="translate(${cx} ${cy}) rotate(${i*12})"/>`;
  s+=`<circle cx="${cx}" cy="${cy}" r="230" fill="url(#ptr2)"/>`;
  // клони с петровки
  const G=['#4f9a3c','#6fb54a','#3b8236','#8bc75a'];
  const lf=(x,y,a,l,k)=>`<g transform="translate(${P(x)} ${P(y)}) rotate(${P(a)})"><path d="${leaf(l,l*.3)}" fill="${G[k%4]}"/><path d="M0 0C${P(l*.3)} ${P(l*.3)} ${P(l*.7)} ${P(l*.3)} ${l} 0Z" fill="#1f5a28" opacity=".22"/><path d="M2 0H${P(l*.88)}M${P(l*.3)} 0L${P(l*.45)} ${P(-l*.13)}M${P(l*.3)} 0L${P(l*.45)} ${P(l*.13)}M${P(l*.55)} 0L${P(l*.68)} ${P(-l*.1)}M${P(l*.55)} 0L${P(l*.68)} ${P(l*.1)}" stroke="#d9f0a8" stroke-width="1.100" fill="none" opacity=".75"/></g>`;
  const apple=(x,y,q,a)=>`<g transform="translate(${x} ${y}) rotate(${a}) scale(${q})"><ellipse cx="4" cy="8" rx="25" ry="23" fill="#7a4a10" opacity=".2"/><path d="M0 -17C-10 -25 -27 -18 -26 2C-25 20 -10 27 0 22C10 27 25 20 26 2C27 -18 10 -25 0 -17Z" fill="url(#ptr7)"/><path d="M0 -17C-10 -25 -27 -18 -26 2C-25 20 -10 27 0 22C10 27 25 20 26 2C27 -18 10 -25 0 -17Z" fill="url(#ptr8)"/><path d="M-8 -17C-4 -12 4 -12 8 -17" stroke="#5b6e1c" stroke-width="2.400" fill="none" stroke-linecap="round"/><path d="M0 -14C0 -22 2 -28 7 -33" stroke="#6b4422" stroke-width="3.400" fill="none" stroke-linecap="round"/><ellipse cx="-12" cy="-6" rx="4.500" ry="8" fill="#fff" opacity=".7" transform="rotate(20 -12 -6)"/>${[[10,2],[14,10],[4,8],[17,-4],[9,14]].map(([u,v])=>`<circle cx="${u}" cy="${v}" r="1" fill="#ffe9a8" opacity=".8"/>`).join('')}</g>`;
  const R=128,pt=(b,q=R)=>[cx+q*Math.cos(b*D),cy+q*Math.sin(b*D)];
  [1,-1].forEach(d=>{const B=i=>90-d*(48+i*8.5);let p='';for(let i=0;i<=11;i++){const [x,y]=pt(B(i),R-6+i*.9);p+=(i?'L':'M')+P(x)+' '+P(y);}
    s+=`<path d="${p}" fill="none" stroke="#5d3d1f" stroke-width="7" stroke-linecap="round" stroke-linejoin="round"/><path d="${p}" fill="none" stroke="#a5794a" stroke-width="2" stroke-linecap="round"/>`;
    for(let i=0;i<12;i++){const b=B(i),[x,y]=pt(b,R-5+i*.9),t=b-d*90;s+=lf(x,y,t+d*46,54-i*1.6,i)+lf(x,y,t-d*36,38-i*.9,i+2);}
    const [ex,ey]=pt(B(11.4),R+5);s+=lf(ex,ey,B(11.4)-d*90,36,1);});
  s+=apple(118,152,.98,-10)+apple(100,214,1.12,6)+apple(130,272,1.08,-14)+apple(422,152,.98,10)+apple(440,214,1.12,-6)+apple(410,272,1.08,14)+apple(148,106,.8,14)+apple(392,106,.8,-14);
  // ключовете
  const key=(a,g,dk,lt)=>{const body='<path d="M-8 -150Q0 -160 8 -150V100H-8ZM8 -144H42V-128H32V-120H42V-104H28V-96H8Z"/><path d="M-13 -88H13V-78H-13ZM-11 -72H11V-64H-11ZM-12 70H12V80H-12ZM-15 86H15V98H-15Z"/>',
    bow='<path d="M0 94C-8 96 -14 100 -12 108C-38 94 -62 112 -56 136C-52 156 -30 160 -18 150C-24 170 -10 184 0 184C10 184 24 170 18 150C30 160 52 156 56 136C62 112 38 94 12 108C14 100 8 96 0 94Z"/>';
    return `<g transform="translate(${kx} ${ky}) rotate(${a})"><g fill="#8a4a10" opacity=".22" transform="translate(${P(4*Math.cos(a*D)+11*Math.sin(a*D))} ${P(11*Math.cos(a*D)-4*Math.sin(a*D))})">${body}${bow}</g><g fill="url(#${g})" stroke="${dk}" stroke-width="2" stroke-linejoin="round">${body}${bow}</g>
    <path d="M-3.500 -144V-92M-3.500 -60V66" stroke="${lt}" stroke-width="3" stroke-linecap="round" opacity=".85"/><g fill="#fff0cc" stroke="${dk}" stroke-width="2"><circle cx="-34" cy="131" r="11.500"/><circle cx="34" cy="131" r="11.500"/><circle cy="162" r="10.500"/></g><circle cy="131" r="8" fill="${dk}" opacity=".5"/><circle cy="131" r="5" fill="${lt}"/><path d="M20 -136V-128M20 -120V-108" stroke="${dk}" stroke-width="3" stroke-linecap="round" opacity=".7"/></g>`;};
  s+=key(-62,'ptr4','#4b5a66','#ffffff')+key(62,'ptr3','#7a4a0c','#fff6cf');
  s+=`<g transform="translate(${kx} ${ky})"><path d="M-15 -8C-4 -14 6 -14 15 -8M-16 0C-4 -6 6 -6 16 0M-15 8C-4 2 6 2 15 8" stroke="#b8252c" stroke-width="6" fill="none" stroke-linecap="round"/><path d="M10 8C22 20 14 36 26 50M4 10C10 26 -2 38 4 56" stroke="#b8252c" stroke-width="4.500" fill="none" stroke-linecap="round"/></g>`;
  // медальонът
  s+=`<circle cx="${cx+3}" cy="${cy+8}" r="99" fill="#7a4a10" opacity=".25"/><circle cx="${cx}" cy="${cy}" r="98" fill="url(#ptr6)" stroke="#8f5a10" stroke-width="1.600"/><circle cx="${cx}" cy="${cy}" r="87" fill="url(#ptr5)" stroke="#8f5a10" stroke-width="1.600"/>`;
  for(let i=0;i<40;i++){const a=i*9*D;s+=`<circle cx="${P(cx+92.5*Math.cos(a))}" cy="${P(cy+92.5*Math.sin(a))}" r="2.200" fill="#fff6d0" stroke="#a86c16" stroke-width=".7"/>`;}
  s+=`<circle cx="${cx}" cy="${cy}" r="80" fill="none" stroke="#efc25c" stroke-width="1.200" opacity=".6"/><path d="M204 166C220 128 262 116 296 128C262 128 228 142 204 166Z" fill="#fff" opacity=".12"/>`;
  s+=`${initialSlot({x:270,y:231,size:116,fill:'url(#ptr6)'})}${dateSlot({x:270,y:260,size:9.5,spacing:2.2,fill:'#ffe9b0'})}`;
  return s+grainRect(49,.1)+bands([".aaa............","a...a......b....","a...aaaaa.bbb.c.","a...a..a.a.b....",".aaa...a.a......"],{a:'#b0761a',b:'#3f8a3c',c:'#d5452f'});
}
card({
  id: 'petrovden', art: artPetar, top: 494,
  colors: { ink: '#4a3718', title: '#14553f', accent: '#97560c', muted: '#66502c', line: 'rgba(150,90,20,.3)', head: '#6b440c', seal: '#17604a', panel: 'rgba(255,255,255,.5)', leaf: '#ffe08a' },
  demo: { h: 'Честит Петровден!', to: 'За Петя, Петър и Павел', w: 'Нека всяка врата се отваря пред вас, а лятото ви бъде сладко като първите ябълки!', l: 'В народната вяра свети Петър е райски ключар. На празника жените раздават петровско пиле и ранните ябълки петровки.' },
});
