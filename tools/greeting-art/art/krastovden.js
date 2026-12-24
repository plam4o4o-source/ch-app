function artKrastovden(){
  let s=`<defs>${grain(34)}<radialGradient id="kr1" cx=".5" cy=".28" r=".9"><stop offset="0" stop-color="#fffdf0"/><stop offset=".45" stop-color="#eef0d4"/><stop offset="1" stop-color="#d3dcb4"/></radialGradient>
  <radialGradient id="kr2"><stop offset="0" stop-color="#ffe9a8" stop-opacity=".95"/><stop offset=".5" stop-color="#ffe39a" stop-opacity=".4"/><stop offset="1" stop-color="#fff0c0" stop-opacity="0"/></radialGradient>
  <radialGradient id="kr10"><stop offset=".25" stop-color="#e8b84a" stop-opacity=".32"/><stop offset=".92" stop-color="#e8b84a" stop-opacity="0"/></radialGradient><linearGradient id="kr3" x2="1" y2="1"><stop offset="0" stop-color="#fff0b8"/><stop offset=".45" stop-color="#e0ab42"/><stop offset="1" stop-color="#8f5c14"/></linearGradient>
  <linearGradient id="kr4" x2="1" y2="1"><stop offset="0" stop-color="#a5673a"/><stop offset="1" stop-color="#5c3018"/></linearGradient>
  <linearGradient id="kr5" x2="0" y2="1"><stop offset="0" stop-color="#8cc873"/><stop offset="1" stop-color="#357f43"/></linearGradient>
  <linearGradient id="kr6" x2="0" y2="1"><stop offset="0" stop-color="#5a9f55"/><stop offset="1" stop-color="#1d5735"/></linearGradient>
  <radialGradient id="kr7" cx=".36" cy=".3" r=".8"><stop offset="0" stop-color="#a77fc4"/><stop offset=".5" stop-color="#5f3582"/><stop offset="1" stop-color="#321650"/></radialGradient>
  <radialGradient id="kr8" cx=".42" cy=".34" r=".8"><stop offset="0" stop-color="#2f7a4e"/><stop offset="1" stop-color="#123f2a"/></radialGradient>
  <linearGradient id="kr9" x2="0" y2="1"><stop offset="0" stop-color="#fff3c4"/><stop offset="1" stop-color="#eab650"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#kr1)"/>`;
  const cx=270,cy=176;
  let ry='';for(let i=0;i<24;i++){const a=(i*15+7.5)*D,q=i%2?210:270;ry+=`M${cx} ${cy}L${P(cx+q*Math.cos(a-.03))} ${P(cy+q*Math.sin(a-.03))}L${P(cx+q*Math.cos(a+.03))} ${P(cy+q*Math.sin(a+.03))}Z`;}
  s+=`<circle cx="${cx}" cy="${cy}" r="215" fill="url(#kr2)"/><path d="${ry}" fill="url(#kr10)"/>`;
  // босилек — ветрило зад кръста
  const lf=(x,y,l,w,a,k)=>`<g transform="translate(${P(x)} ${P(y)}) rotate(${P(a)})"><path d="${leaf(P(l),P(w))}" fill="url(#kr${k})"/><path d="M3 0H${P(l-5)}" stroke="#d6efb4" stroke-width="1" opacity=".55"/></g>`;
  const basil=(x,y,a,L,z)=>{let o=`<g transform="translate(${x} ${y}) rotate(${a})"><path d="M0 0Q${z*10} ${-L/2} 0 ${-L}" stroke="#3f7f46" stroke-width="4" fill="none" stroke-linecap="round"/>`;for(let i=0;i<6;i++){const t=.3+i*.11,Y=-L*t,X=z*20*t*(1-t),l=38-i*4.400;o+=lf(X,Y,l,l*.3,-22-i*7,i%2?5:6)+lf(X,Y,l,l*.3,202+i*7,i%2?6:5);}
    for(let i=0;i<4;i++){const Y=-L*(.88+i*.05);[-1,1].forEach(m=>o+=`<path d="M0 ${P(Y)}q${m*6}-6 ${m*(9-i)}-1q${-m*2} 6 ${-m*(9-i)} 3z" fill="#fff" stroke="#b9c79a" stroke-width=".700"/>`);o+=`<circle cy="${P(Y)}" r="2.600" fill="#b8d48c"/>`;}return o+'</g>';};
  s+=basil(262,330,-62,196,-1)+basil(278,330,62,196,1)+basil(264,326,-42,222,-1)+basil(276,326,42,222,1)+basil(268,322,-23,212,-1)+basil(272,322,23,212,1);
  // кръстът: дърворезба в позлатен обков
  const arm=(w,l,f)=>`M${-w*.62} ${-w*.62}L${-w} ${-l}C${-w-f} ${-l-2} ${-w-f} ${-l-f*1.8} ${-w*.55} ${-l-f*1.500}C${-w*.500} ${-l-f*2.900} ${w*.500} ${-l-f*2.900} ${w*.55} ${-l-f*1.500}C${w+f} ${-l-f*1.800} ${w+f} ${-l-2} ${w} ${-l}L${w*.62} ${-w*.62}Z`;
  const cross=(w,l,l2,f,fill,ex='')=>[0,90,180,270].map(a=>`<path d="${arm(w,a===180?l2:l,f)}" fill="${fill}" ${ex} transform="translate(${cx} ${cy}) rotate(${a})"/>`).join('')+`<rect x="${P(cx-w*.8)}" y="${P(cy-w*.8)}" width="${P(w*1.6)}" height="${P(w*1.6)}" fill="${fill}"/>`;
  s+=`<g transform="translate(4 7)">${cross(17,56,92,9,'#3a4a20','opacity=".22"')}</g>`+cross(17,56,92,9,'url(#kr3)')+cross(11,54,90,6,'url(#kr4)');
  // резба: ромбове и точки по раменете, лъчиста розета в средата
  [[0,-46],[0,-30],[0,30],[0,46],[0,62],[0,78],[-46,0],[-30,0],[30,0],[46,0]].forEach(([x,y])=>s+=`<path d="M${cx+x} ${cy+y-6}l5 6l-5 6l-5-6z" fill="none" stroke="#f0c870" stroke-width="1.600"/><circle cx="${cx+x}" cy="${cy+y}" r="1.500" fill="#ffe7a6"/>`);
  s+=`<circle cx="${cx}" cy="${cy}" r="17" fill="url(#kr3)"/><circle cx="${cx}" cy="${cy}" r="12.500" fill="#7a1424"/><path d="${star(cx,cy,11,3.600,8)}" fill="#ffe7a6"/><circle cx="${cx}" cy="${cy}" r="3" fill="#7a1424"/>`;
  [[0,-70],[-70,0],[70,0]].forEach(([x,y])=>s+=`<circle cx="${cx+x}" cy="${cy+y}" r="5" fill="#a81c30"/><circle cx="${cx+x-1.500}" cy="${cy+y-1.600}" r="1.600" fill="#ffc0b4"/>`);
  // грозде от двете страни — на Кръстовден започва гроздоберът
  const vine=(x,y,q,a)=>{let o=`<g transform="translate(${x} ${y}) rotate(${a}) scale(${q})"><path d="M0 34C-6 26-14 30-20 38C-20 26-28 22-40 24C-32 14-34 6-44-2C-32-4-28-10-30-24C-20-18-12-20-6-34C0-20 10-18 20-26C18-12 24-4 40-4C30 6 30 14 40 24C26 22 20 26 20 38C14 30 6 26 0 34Z" fill="url(#kr6)"/><path d="M0 32L-5-30M-1 26L-38-2M-1 26L36-4M-1 28L-36 23M0 28L36 23M-3 0L-27-20M-3-2L17-22" stroke="#b7dc98" stroke-width="1.600" fill="none" opacity=".6" stroke-linecap="round"/></g>`;return o;};
  const gr=(x,y,m)=>{let o='',rows=[4,5,4,4,3,2,1];o+=`<path d="M${x} ${y-14}C${x+m*2} ${y-28} ${x-m*8} ${y-38} ${x-m*22} ${y-42}" stroke="#7a5228" stroke-width="4.500" fill="none" stroke-linecap="round"/>`;rows.forEach((n,j)=>{for(let i=0;i<n;i++){const X=x+(i-(n-1)/2)*16.500+(j%2?m*1.500:-m*1),Y=y+j*13.200;o+=`<circle cx="${P(X)}" cy="${P(Y)}" r="9.600" fill="url(#kr7)"/><circle cx="${P(X-3)}" cy="${P(Y-3.400)}" r="2.200" fill="#efe0ff" opacity=".75"/>`;}});return o;};
  s+=vine(74,352,1.05,-24)+vine(466,352,1.05,24)+gr(118,364,-1)+gr(422,364,1)+vine(146,342,.72,14)+vine(394,342,.72,-14);
  // медальонът
  const my=364;
  s+=`<circle cx="270" cy="${my+5}" r="88" fill="#2f3c18" opacity=".25"/><circle cx="270" cy="${my}" r="87" fill="url(#kr3)"/><circle cx="270" cy="${my}" r="79" fill="url(#kr8)" stroke="#7a4e12" stroke-width="1.600"/><circle cx="270" cy="${my}" r="73" fill="none" stroke="#eab650" stroke-width="1.600"/>`;
  let pr='';for(let i=0;i<40;i++){const a=i*9*D,x=270+83*Math.cos(a),y=my+83*Math.sin(a);pr+=`M${P(x-1.800)} ${P(y)}a1.800 1.800 0 1 0 3.600 0a1.800 1.800 0 1 0-3.600 0z`;}s+=`<path d="${pr}" fill="#fff6d4"/>`;
  s+=initialSlot({x:270,y:my+17,size:94,fill:'url(#kr9)'})+dateSlot({x:270,y:my+45,size:8.800,spacing:1.700,fill:'#f7e3a6'});
  // червен конец, с който е вързан босилекът
  s+=`<path d="M236 282Q270 296 304 282L302 293Q270 306 238 293Z" fill="#c4202c"/><path d="M237 286Q270 300 303 286M238 290Q270 303 302 290" stroke="#ff9a8c" stroke-width="1.200" fill="none"/>`;
  s+=sparkle(66,110,7,'#c98f24',.6)+sparkle(476,110,7,'#c98f24',.6)+sparkle(40,250,5,'#c98f24',.5)+sparkle(500,250,5,'#c98f24',.5);
  return s+grainRect(34,.1)+bands(["g...y...g..","gg.yyy.gg..",".gyyryyg..p","gg.yyy.gg..","g...y...g.."],{g:'#2f7a4a',y:'#d99a2a',r:'#a81c30',p:'#5f3582'},4);
}
card({
  id: 'krastovden', art: artKrastovden, top: 494,
  colors: { ink: '#33452c', title: '#1b5235', accent: '#8f1a2e', muted: '#50603f', line: 'rgba(47,110,60,.34)', head: '#4c5f22', seal: '#1b5235', panel: 'rgba(255,255,255,.45)', leaf: '#ffe7a6' },
  demo: { h: 'Честит<br>Кръстовден!', w: 'Нека кръстната сила ви пази, а китката босилек носи здраве и мир в дома ви!', l: 'На 14 септември църквата чества Въздвижение на Светия кръст и се пости. С празника започва гроздоберът. Празнуват Кръстьо, Кръстина, Ставри, Кънчо.' },
});
