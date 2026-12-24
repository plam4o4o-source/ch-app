function artEve(){
  let s=`<defs>${grain(1)}<radialGradient id="e1" cx=".5" cy=".31" r=".8"><stop offset="0" stop-color="#7a3d1c"/><stop offset=".5" stop-color="#3f1d10"/><stop offset="1" stop-color="#1c0c07"/></radialGradient>
  <radialGradient id="e2" cx=".5" cy=".45" r=".6"><stop offset="0" stop-color="#9a6336"/><stop offset="1" stop-color="#6c3f20"/></radialGradient>
  <radialGradient id="e3" cx=".42" cy=".38" r=".7"><stop offset="0" stop-color="#f0c684"/><stop offset=".6" stop-color="#d39a52"/><stop offset="1" stop-color="#a9692a"/></radialGradient>
  <radialGradient id="e4"><stop offset="0" stop-color="#ffd27a" stop-opacity=".75"/><stop offset=".5" stop-color="#ffb84d" stop-opacity=".25"/><stop offset="1" stop-color="#ffb84d" stop-opacity="0"/></radialGradient>
  <linearGradient id="e5" x1="0" x2="1"><stop offset="0" stop-color="#fff8e6"/><stop offset="1" stop-color="#dcc79a"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#e1)"/>`;
  const cx=270,cy=296;
  s+=`<circle cx="${cx}" cy="${cy+8}" r="182" fill="#120704" opacity=".35"/><circle cx="${cx}" cy="${cy}" r="178" fill="url(#e2)" stroke="#4a2812" stroke-width="3"/>`;
  s+=`<circle cx="${cx}" cy="${cy}" r="170" fill="none" stroke="#f0dcb0" stroke-opacity=".45" stroke-width="2" stroke-dasharray="3 7"/>`;
  // месал
  s+=`<circle cx="${cx}" cy="${cy}" r="116" fill="#f4e7cd"/><circle cx="${cx}" cy="${cy}" r="108" fill="none" stroke="#b3261e" stroke-width="3" stroke-dasharray="5 4"/><circle cx="${cx}" cy="${cy}" r="102" fill="none" stroke="#2f6b46" stroke-width="1.6" stroke-dasharray="2 5"/>`;
  // седем постни ястия
  const food=[['#dcb96b','#f1dba0'],['#9a4a29','#c27a4c'],['#5a6d30','#7f9447'],['#b8281f','#e0574a'],['#6a3320','#93503a'],['#8a5a2c','#b98950'],['#e58c1f','#f7b955']];
  const r=rnd(7);
  food.forEach((f,i)=>{const a=(-90+360/14+i*360/7)*D,x=cx+146*Math.cos(a),y=cy+146*Math.sin(a);
    s+=`<circle cx="${P(x)}" cy="${P(y+2)}" r="23" fill="#2a1208" opacity=".35"/><circle cx="${P(x)}" cy="${P(y)}" r="22" fill="#f1e4c8" stroke="#bfa67a" stroke-width="2"/><circle cx="${P(x)}" cy="${P(y)}" r="15.5" fill="${f[0]}"/>`;
    for(let k=0;k<7;k++){const b=r()*6.28,q=r()*10;s+=`<circle cx="${P(x+q*Math.cos(b))}" cy="${P(y+q*Math.sin(b))}" r="${P(2+r()*2)}" fill="${f[1]}"/>`;}});
  // питата
  s+=`<circle cx="${cx}" cy="${cy+3}" r="93" fill="#5b3413" opacity=".35"/><circle cx="${cx}" cy="${cy}" r="90" fill="url(#e3)"/>`;
  for(let i=0;i<22;i++){const a=i*360/22*D;s+=`<circle cx="${P(cx+81*Math.cos(a))}" cy="${P(cy+81*Math.sin(a))}" r="10.5" fill="#e0aa63" stroke="#9a5f24" stroke-width=".9"/>`;}
  s+=`<circle cx="${cx}" cy="${cy}" r="68" fill="url(#e3)" stroke="#9a5f24" stroke-width=".9"/>`;
  [45,135].forEach(a=>s+=`<rect x="${cx-62}" y="${cy-6.5}" width="124" height="13" rx="6.5" fill="#cf9247" stroke="#9a5f24" stroke-width=".8" transform="rotate(${a} ${cx} ${cy})"/>`);
  [0,90,180,270].forEach(a=>{const x=cx+43*Math.cos(a*D),y=cy+43*Math.sin(a*D);for(let k=0;k<6;k++){const b=k*60*D;s+=`<circle cx="${P(x+8.5*Math.cos(b))}" cy="${P(y+8.5*Math.sin(b))}" r="4.6" fill="#f3d39b" stroke="#9a5f24" stroke-width=".6"/>`;}s+=`<circle cx="${P(x)}" cy="${P(y)}" r="4" fill="#c98b45" stroke="#9a5f24" stroke-width=".6"/>`;});
  s+=`<circle cx="${cx}" cy="${cy}" r="15" fill="#e6b26c" stroke="#9a5f24" stroke-width=".9"/>`;
  // свещта
  s+=`<circle cx="270" cy="168" r="120" fill="url(#e4)"/><rect x="263" y="194" width="14" height="${cy-194}" rx="3" fill="url(#e5)"/><path d="M270 194v-8" stroke="#4a2812" stroke-width="2"/>
  <path d="M270 142C282 162 285 176 270 192C255 176 258 162 270 142Z" fill="#ffc94f"/><path d="M270 160C276 170 277 180 270 189C263 180 264 170 270 160Z" fill="#fff5cf"/>`;
  s+=sparkle(66,112,9,'#f2c75c',.8)+sparkle(476,96,7,'#f2c75c',.7)+sparkle(498,404,6,'#f2c75c',.5)+sparkle(44,410,7,'#f2c75c',.55)+sparkle(110,70,4,'#fff',.5)+sparkle(430,150,4,'#fff',.4);
  return s+grainRect(1)+bands(M1,{a:'#e9b84f',b:'#b3261e',c:'#f6ead6'});
}
card({
  id: 'christmas_eve', art: artEve, top: 488,
  colors: { ink: '#f3e6cf', title: '#fff3dc', accent: '#f0c05a', muted: '#e0cda8', line: 'rgba(240,192,90,.38)', head: '#ecd096', seal: '#f0c05a', panel: 'rgba(0,0,0,.14)', leaf: '#3a1a0d' },
  demo: { h: 'Весела<br>Бъдни вечер!', w: 'Нека питата се разчупи с обич, а паричката в нея донесе късмет на целия дом.', l: 'Трапезата е постна, но богата — с нечетен брой ястия: 7, 9 или 11. На когото се падне парата от питата, той е късметлията през годината.' },
});
