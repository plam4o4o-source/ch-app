function artBirthday(){
  let s=`<defs>${grain(30)}<linearGradient id="bh1" x2="0" y2="1"><stop offset="0" stop-color="#3a1550"/><stop offset=".2" stop-color="#7a2566"/><stop offset=".36" stop-color="#d84f6c"/><stop offset=".47" stop-color="#ff9a6b"/><stop offset=".53" stop-color="#5a1c56"/><stop offset="1" stop-color="#2a0f3c"/></linearGradient>
  <radialGradient id="bh2"><stop offset="0" stop-color="#fff0b8" stop-opacity=".95"/><stop offset=".5" stop-color="#ffcf7a" stop-opacity=".4"/><stop offset="1" stop-color="#ffb56a" stop-opacity="0"/></radialGradient>
  <linearGradient id="bh3" x2="0" y2="1"><stop offset="0" stop-color="#fff6e2"/><stop offset="1" stop-color="#efcfa4"/></linearGradient>
  <linearGradient id="bh4" x2="0" y2="1"><stop offset="0" stop-color="#d9553f"/><stop offset="1" stop-color="#94283a"/></linearGradient>
  <linearGradient id="bh5" x2="0" y2="1"><stop offset="0" stop-color="#b3202f"/><stop offset="1" stop-color="#7a1022"/></linearGradient>
  <radialGradient id="bh6" cx=".45" cy=".35" r=".7"><stop offset="0" stop-color="#fffdf4"/><stop offset="1" stop-color="#f8e4c2"/></radialGradient>
  <linearGradient id="bh7" x2="0" y2="1"><stop offset="0" stop-color="#fff" stop-opacity=".3"/><stop offset=".35" stop-color="#fff" stop-opacity="0"/><stop offset="1" stop-color="#000" stop-opacity=".4"/></linearGradient>
  <linearGradient id="bh8" x2="0" y2="1"><stop offset="0" stop-color="#ffe9a6"/><stop offset="1" stop-color="#f7a94a"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#bh1)"/><circle cx="270" cy="236" r="240" fill="url(#bh2)"/>`;
  // фойерверки
  [[86,150,48,'#ffd77a'],[456,140,52,'#ffb3c8'],[142,92,22,'#9fe3e0'],[402,92,20,'#ffe9a8'],[486,246,24,'#ffd77a'],[52,256,22,'#ffb3c8']].forEach(([x,y,q,c],j)=>{let d='',e='';for(let i=0;i<20;i++){const a=(i*18+j*7)*D,u=i%2?.7:1;d+=`M${P(x+q*.28*Math.cos(a))} ${P(y+q*.28*Math.sin(a))}L${P(x+q*.86*u*Math.cos(a))} ${P(y+q*.86*u*Math.sin(a))}`;const X=x+q*u*Math.cos(a),Y=y+q*u*Math.sin(a),g=i%2?1.4:2.1;e+=`M${P(X-g)} ${P(Y)}a${g} ${g} 0 1 0 ${2*g} 0a${g} ${g} 0 1 0 ${-2*g} 0z`;}s+=`<path d="${d}" stroke="${c}" stroke-width="1.8" stroke-linecap="round" fill="none" opacity=".85"/><path d="${e}" fill="#fff6da"/>`;});
  // медальонът с годините — слънце с шевица
  const cx=270,cy=172;
  s+=`<circle cx="${cx}" cy="${cy+4}" r="100" fill="#3a1030" opacity=".28"/><circle cx="${cx}" cy="${cy}" r="98" fill="url(#bh5)"/><circle cx="${cx}" cy="${cy}" r="96" fill="none" stroke="#ffd77a" stroke-width="2.4"/><circle cx="${cx}" cy="${cy}" r="73" fill="url(#bh6)" stroke="#ffd77a" stroke-width="2.4"/>`;
  let e1='',e2='',e3='';for(let i=0;i<16;i++){const g=i*22.5*D,pt=(u,v)=>{const q=84.5+v,a=g+u/84.5;return P(cx+q*Math.sin(a))+' '+P(cy-q*Math.cos(a));};
    e1+=`M${pt(0,-9)}L${pt(9,0)}L${pt(0,9)}L${pt(-9,0)}ZM${pt(0,-4)}L${pt(-4,0)}L${pt(0,4)}L${pt(4,0)}Z`;e2+=`M${pt(0,-2.6)}L${pt(2.6,0)}L${pt(0,2.6)}L${pt(-2.6,0)}Z`;e3+=`M${pt(16.6,-8)}L${pt(16.6,8)}M${pt(12.6,-4)}L${pt(20.6,4)}M${pt(12.6,4)}L${pt(20.6,-4)}`;}
  s+=`<path d="${e1}" fill="#fff3dc"/><path d="${e2}" fill="#ffd77a"/><path d="${e3}" stroke="#ffd77a" stroke-width="1.8" stroke-linecap="round"/>`;
  s+=initialSlot({x:cx,y:cy+26,size:80,fill:'#8c1526'});
  // гирлянди
  const flag=(x0,y0,x1,y1,sag,n)=>{let o='';const q=t=>[x0+(x1-x0)*t,y0+(y1-y0)*t+sag*4*t*(1-t)];let d='M'+q(0).map(P).join(' ');for(let i=1;i<=14;i++)d+='L'+q(i/14).map(P).join(' ');o+=`<path d="${d}" stroke="#fff0cf" stroke-width="1.6" fill="none" opacity=".9"/>`;const c=['#fff8ea','#2f9a68','#e0393f','#ffc94f','#3f8fc4'];for(let i=0;i<n;i++){const a=q((i+.14)/n),b=q((i+.86)/n);o+=`<path d="M${a.map(P).join(' ')}L${b.map(P).join(' ')}L${P((a[0]+b[0])/2)} ${P((a[1]+b[1])/2+17)}Z" fill="${c[i%5]}"/>`;}return o;};
  s+=flag(-6,196,176,206,26,8)+flag(364,206,546,196,26,8);
  // сградата на читалището (обобщен образ)
  s+=`<ellipse cx="270" cy="392" rx="190" ry="8" fill="#2a0f3c" opacity=".35"/>`;
  s+=`<rect x="112" y="308" width="316" height="82" fill="url(#bh3)"/><path d="M104 308L122 290H418L436 308Z" fill="url(#bh4)"/><path d="M104 308H436V313H104Z" fill="#7a1f30"/>`;
  s+=`<rect x="204" y="296" width="132" height="94" fill="#fff8e8"/><path d="M194 298L270 260L346 298Z" fill="#fff8e8"/><path d="M190 299L270 258L350 299" stroke="#c9543f" stroke-width="6" fill="none" stroke-linejoin="round"/><path d="M190 299H350" stroke="#e8c79a" stroke-width="4"/>`;
  // разтворена книга във фронтона
  s+=`<path d="M270 291C264 286 254 285 246 287V275C254 273 264 274 270 279C276 274 286 273 294 275V287C286 285 276 286 270 291Z" fill="#b3202f"/><path d="M270 279V291" stroke="#fff8e8" stroke-width="1.6"/>`;
  [126,160,350,384].forEach(x=>s+=`<path d="M${x-3} 372V334a14.500 14.500 0 0 1 29 0V372Z" fill="#d9a878"/><path d="M${x} 370V334a11.500 11.500 0 0 1 23 0V370Z" fill="url(#bh8)"/><path d="M${x+11.500} 323V370M${x} 336H${x+23}M${x} 353H${x+23}" stroke="#a8603a" stroke-width="1.8"/><path d="M${x-5} 372h33v4h-33z" fill="#fff8ea"/>`);
  s+=`<path d="M250 390V338a20 20 0 0 1 40 0V390Z" fill="#6a2a2c"/><path d="M254 390V339a16 16 0 0 1 32 0V390Z" fill="url(#bh8)"/><path d="M270 323V390M254 340H286" stroke="#6a2a2c" stroke-width="2.4"/><path d="M257 346h10v18h-10zM273 346h10v18h-10z" fill="none" stroke="#b86a34" stroke-width="1.4"/>`;
  [212,232,302,322].forEach(x=>s+=`<rect x="${x-1}" y="306" width="12" height="82" fill="url(#bh3)"/><path d="M${x+7} 306h4v82h-4z" fill="#d9ac7c"/><path d="M${x+2} 310v74" stroke="#fff" stroke-width="1.6" opacity=".9"/><rect x="${x-4}" y="301" width="18" height="6" rx="1" fill="#fff"/><rect x="${x-4}" y="385" width="18" height="5" rx="1" fill="#f4dcb6"/>`);
  s+=`<path d="M196 390H344V394H196ZM188 394H352V399H188Z" fill="#fff3da"/><path d="M196 394H344M188 399H352" stroke="#d0a274" stroke-width="1.2"/>`;
  // две дебели книги с шевица — основата
  const bk=(x,y,w,h,c)=>`<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="8" fill="${c}"/>`,sh=(x,y,w,h)=>`<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="8" fill="url(#bh7)"/>`;
  const emb=(rows,cs,x0,x1,y0,cols)=>{const o={};const mw=rows[0].length;for(let X=x0;X+mw*cs<=x1+1;X+=mw*cs)rows.forEach((row,j)=>[...row].forEach((k,i)=>{if(k!=='.')o[k]=(o[k]||'')+`M${X+i*cs} ${y0+j*cs}h${cs}v${cs}h-${cs}z`;}));return Object.entries(o).map(([k,d])=>`<path d="${d}" fill="${cols[k]}"/>`).join('');};
  s+=bk(84,399,372,36,'#f6e6c8')+emb(["...r....g...","..rrr..ggg..",".rr.rrgg.gg.","..rrr..ggg..","...r....g..."],4,102,438,407,{r:'#b3202f',g:'#2a7a55'})+`<path d="M96 399v36M444 399v36" stroke="#b3202f" stroke-width="3"/>`+sh(84,399,372,36);
  s+=bk(62,435,416,38,'#1f6a72')+`<path d="M92 435v38M100 435v38M440 435v38M448 435v38" stroke="#ffd77a" stroke-width="2.400"/><path d="M150 454H390" stroke="#ffd77a" stroke-width="3" stroke-linecap="round" stroke-dasharray="40 9 22 9 64 9"/><path d="M126 454l7-7l7 7l-7 7zM400 454l7-7l7 7l-7 7z" fill="#ffd77a"/>`+sh(62,435,416,38);
  // конфети
  const r=rnd(61),cc=['#ffd77a','#fff8ea','#ff8f9c','#8fe0c8','#8cc8f0'];
  for(let i=0;i<54;i++){const x=16+r()*508,y=84+r()*300;if(Math.hypot(x-cx,y-cy)<108||(y>250&&x>96&&x<444))continue;const w=3+r()*4;s+=`<rect x="${P(-w/2)}" y="${P(-w/4)}" width="${P(w*1.3)}" height="${P(w*.6)}" fill="${cc[i%5]}" opacity="${P(.65+r()*.35)}" transform="translate(${P(x)} ${P(y)}) rotate(${P(r()*180)})"/>`;}
  return s+grainRect(30,.13)+bands(["...r....y...","..rrr..yyy..",".rrwrryywyy.","..rrr..yyy..","...r....y..."],{r:'#ff6f7c',y:'#ffd77a',w:'#fff8ea'},4);
}
card({
  id: 'birthday', art: artBirthday, top: 496,
  colors: { ink: '#f8e8f0', title: '#fff4dc', accent: '#ffd07a', muted: '#e2c8dc', line: 'rgba(255,208,122,.38)', head: '#ffe3ae', seal: '#ffd07a', panel: 'rgba(20,0,30,.2)', leaf: '#5a1c56' },
  demo: { note: 'В медальона приложението изписва годините (напр. „105“) на мястото на initialSlot.', h: 'Честит рожден ден,<br>читалище!', w: 'Благодарим на всички, които го пазят живо — с книги, песни, танци и добри сърца!', l: 'НЧ „Васил Левски – 1922“ събира яворчани повече от век. Името си носи в чест на Апостола на свободата.' },
});
