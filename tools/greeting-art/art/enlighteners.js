function artEnlighteners(){
  let s=`<defs>${grain(25)}<radialGradient id="eb1" cx=".34" cy=".25" r=".85"><stop offset="0" stop-color="#4d5a3e"/><stop offset=".3" stop-color="#203c3a"/><stop offset=".62" stop-color="#0f2629"/><stop offset="1" stop-color="#081618"/></radialGradient>
  <radialGradient id="eb2"><stop offset="0" stop-color="#ffdf8c" stop-opacity=".85"/><stop offset=".35" stop-color="#ffbf55" stop-opacity=".34"/><stop offset="1" stop-color="#ffae3d" stop-opacity="0"/></radialGradient>
  <linearGradient id="eb3" x2="1" y2="0"><stop offset="0" stop-color="#fff3d2"/><stop offset=".55" stop-color="#ecd3a0"/><stop offset="1" stop-color="#b28f58"/></linearGradient>
  <linearGradient id="eb4" x2="1" y2="0"><stop offset="0" stop-color="#fdeecb"/><stop offset=".72" stop-color="#eed8a8"/><stop offset="1" stop-color="#a58350"/></linearGradient>
  <linearGradient id="eb5" x2="1" y2="0"><stop offset="0" stop-color="#9c7a48"/><stop offset=".25" stop-color="#e9d09c"/><stop offset="1" stop-color="#dcbf88"/></linearGradient>
  <linearGradient id="eb6" x2="1" y2="0"><stop offset="0" stop-color="#8a5a1c"/><stop offset=".35" stop-color="#ffdf8e"/><stop offset=".6" stop-color="#d59a3c"/><stop offset="1" stop-color="#6e4313"/></linearGradient>
  <linearGradient id="eb7" x2="0" y2="1"><stop offset="0" stop-color="#6e4224"/><stop offset=".35" stop-color="#43261a"/><stop offset="1" stop-color="#1a2422" stop-opacity="0"/></linearGradient>
  <linearGradient id="eb8" x2="1" y2="1"><stop offset="0" stop-color="#fffaf0"/><stop offset=".6" stop-color="#dfe3d8"/><stop offset="1" stop-color="#8fa39c"/></linearGradient>
  <linearGradient id="eb9" x2="1" y2="0"><stop offset="0" stop-color="#4a6d7a"/><stop offset=".3" stop-color="#23414e"/><stop offset="1" stop-color="#0c1d26"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#eb1)"/>`;
  // сводеста ниша с книги
  s+=`<path d="M84 392V214C84 122 168 76 270 76C372 76 456 122 456 214V392Z" fill="#0a1d20" opacity=".5"/><path d="M84 392V214C84 122 168 76 270 76C372 76 456 122 456 214V392" fill="none" stroke="#c89a4e" stroke-width="2" opacity=".5"/><path d="M96 392V216C96 132 176 88 270 88C364 88 444 132 444 216V392" fill="none" stroke="#c89a4e" stroke-width="1" opacity=".4"/>`;
  const r=rnd(41),bc=['#5b2a26','#294a45','#6b5128','#3a3248','#6a3a22','#24404f'];
  s+=`<rect x="196" y="252" width="240" height="7" fill="#3c2517"/><rect x="196" y="252" width="240" height="2" fill="#a8763a" opacity=".6"/>`;
  for(let x=262,i=0;x<424;i++){const w=13+Math.floor(r()*10),h=58+r()*30;if(x+w>430)break;s+=`<rect x="${x}" y="${P(252-h)}" width="${w}" height="${P(h)}" rx="1.5" fill="${bc[i%6]}"/><rect x="${x}" y="${P(252-h)}" width="3" height="${P(h)}" fill="#ffcf7a" opacity=".22"/><path d="M${x} ${P(262-h)}h${w}M${x} ${P(266-h)}h${w}M${x} 240h${w}" stroke="#d9a951" stroke-width="1.2" opacity=".6"/>`;x+=w+1;}
  s+=`<circle cx="110" cy="166" r="225" fill="url(#eb2)"/>`;
  // масата
  s+=`<path d="M0 392H540V600H0Z" fill="url(#eb7)"/><path d="M0 392H540" stroke="#d99a52" stroke-width="2" opacity=".5"/>`;
  [[20,410,150],[330,406,180],[60,470,120],[380,466,130]].forEach(([x,y,w])=>s+=`<path d="M${x} ${y}q${w/2} -5 ${w} 1" stroke="#1f100a" stroke-width="1.6" fill="none" opacity=".45"/>`);
  // разтворената книга
  s+=`<ellipse cx="290" cy="464" rx="196" ry="14" fill="#050d0e" opacity=".5"/>`;
  s+=`<path d="M284 470C240 448 160 446 92 462L84 452L120 352C172 336 246 340 284 362C322 340 396 336 448 352L488 452L480 462C408 446 328 448 284 470Z" fill="#54231d"/><path d="M84 452L92 462C160 446 240 448 284 470C328 448 408 446 480 462L488 452" fill="none" stroke="#a8763a" stroke-width="1.6"/>`;
  [9,6,3].forEach((d,i)=>s+=`<path d="M284 ${452+d}C240 ${430+d} 166 ${428+d} 98 ${444+d}L128 348C178 332 248 336 284 356C320 336 390 332 440 348L474 ${444+d}C402 ${428+d} 328 ${430+d} 284 ${452+d}Z" fill="${['#8a6a3c','#b8965c','#d2b47a'][i]}"/>`);
  s+=`<path d="M284 452C240 430 166 428 98 444L128 348C178 332 248 336 284 356Z" fill="url(#eb4)"/><path d="M284 452C328 430 402 428 474 444L440 348C390 332 320 336 284 356Z" fill="url(#eb5)"/><path d="M284 356V452" stroke="#6b4a24" stroke-width="2"/>`;
  // редовете: по извивката на страницата
  const pg=(m,u,v)=>{const T=[284+m*(6+148*u),356-20*Math.sin(Math.min(1,u*1.25)*1.9)+ (u>.7?(u-.7)*34:0)],B=[284+m*(6+178*u),452-24*Math.sin(Math.min(1,u*1.2)*1.75)+(u>.7?(u-.7)*42:0)];return P(T[0]+(B[0]-T[0])*v)+' '+P(T[1]+(B[1]-T[1])*v);};
  [-1,1].forEach(m=>{let d='';for(let i=0;i<9;i++){const v=.14+i*.09,a=.12,b=(m<0&&i<4)?.62:(i===8?.5:.88),k=8;for(let j=0;j<=k;j++)d+=(j?'L':'M')+pg(m,a+(b-a)*j/k,v);}
    s+=`<path d="${d}" stroke="#5a3a20" stroke-width="2.3" stroke-dasharray="9 3 5 3 13 3" fill="none" opacity=".68"/>`;});
  // червена заглавка с плетеница — като в старите ръкописи
  s+=`<path d="M${pg(-1,.9,.12)}L${pg(-1,.68,.12)}L${pg(-1,.68,.44)}L${pg(-1,.9,.44)}Z" fill="#a62a1e" opacity=".9"/><path d="M${pg(-1,.87,.18)}L${pg(-1,.71,.38)}M${pg(-1,.71,.18)}L${pg(-1,.87,.38)}M${pg(-1,.79,.14)}L${pg(-1,.79,.42)}M${pg(-1,.88,.28)}L${pg(-1,.7,.28)}" stroke="#f6d995" stroke-width="2" stroke-linecap="round"/>`;
  s+=`<path d="M${pg(1,.12,.06)}L${pg(1,.88,.06)}" stroke="#a62a1e" stroke-width="2.6" stroke-dasharray="3 3"/>`;
  s+=`<path d="M276 354C274 392 276 430 279 468L272 492L282 484L290 494L288 468C292 430 290 392 288 354Z" fill="#a62a1e"/><path d="M282 356V484" stroke="#e06a4c" stroke-width="1.4" opacity=".7"/>`;
  // свещникът
  s+=`<g transform="translate(-20 0)">`;
  s+=`<ellipse cx="112" cy="404" rx="64" ry="12" fill="#050d0e" opacity=".5"/><path d="M50 388C54 404 82 410 110 410C138 410 166 404 170 388Z" fill="url(#eb6)"/><ellipse cx="110" cy="388" rx="60" ry="11" fill="#e8b65a"/><ellipse cx="110" cy="388" rx="50" ry="8" fill="#8a5a1c"/><path d="M168 388c26-10 30 20 4 16" fill="none" stroke="#c8933a" stroke-width="5.5" stroke-linecap="round"/>
  <path d="M96 388L99 346H121L124 388Q110 394 96 388Z" fill="url(#eb6)"/><ellipse cx="110" cy="346" rx="17" ry="4.6" fill="#ffdf8e"/><ellipse cx="110" cy="367" rx="15" ry="4" fill="#ffdf8e" opacity=".7"/>`;
  s+=`<path d="M98 346V206C98 198 122 198 122 206V346Q110 351 98 346Z" fill="url(#eb3)"/><path d="M98 206C98 199 122 199 122 206C122 212 98 212 98 206Z" fill="#fff6d8"/><path d="M100 208C98 226 103 232 102 250C101 258 96 256 96 246C95 232 97 222 98 208ZM119 210C120 220 117 230 119 240C121 246 125 242 124 234C124 224 122 218 122 208Z" fill="#fffaea"/>`;
  s+=`<path d="M110 206V190" stroke="#3a1f12" stroke-width="2.6" stroke-linecap="round"/><path d="M110 122C128 150 133 174 110 198C87 174 95 150 110 122Z" fill="#ffb73a"/><path d="M110 140C121 160 125 178 110 194C97 178 101 160 110 140Z" fill="#ffe38a"/><path d="M110 164C116 176 117 184 110 193C103 184 104 176 110 164Z" fill="#fffbe6"/><circle cx="110" cy="164" r="74" fill="url(#eb2)"/>`;
  s+='</g>';
  // мастилницата и перото
  s+=`<ellipse cx="446" cy="404" rx="42" ry="9" fill="#050d0e" opacity=".5"/><g transform="translate(444 372) rotate(-4)"><path d="M-2 0C-4-60 2-120 26-196C34-222 46-246 62-262C66-226 62-176 48-130C38-92 22-50 5-10Z" fill="url(#eb8)"/><path d="M0 0C4-70 16-150 60-258C40-190 24-110 6-10Z" fill="#8fa39c" opacity=".55"/><path d="M-1 14C2-60 14-150 60-258" stroke="#f4e6bf" stroke-width="2.6" fill="none" stroke-linecap="round"/>`;
  let bd='';[[-216,34,-10,-13],[-190,27,-9,-14],[-160,19,-9,-14],[-130,13,-9,-13],[-100,8,-7,-13],[-70,5,-6,-12]].forEach(([y,x,dx,dy])=>bd+=`M${x+6} ${y+8}l${dx} ${dy}M${x+8} ${y+16}l${22} ${-20}`);
  s+=`<path d="${bd}" stroke="#7b8f88" stroke-width="1.2" opacity=".7" fill="none" stroke-linecap="round"/><path d="M58-164l-16 14l14-4ZM10-108l10 8l-9 6Z" fill="#17302f"/></g>`;
  s+=`<path d="M414 400C410 384 416 372 430 368V358H458V368C472 372 478 384 474 400C462 408 426 408 414 400Z" fill="url(#eb9)"/><ellipse cx="444" cy="358" rx="15" ry="4.4" fill="#7fa0a8"/><ellipse cx="444" cy="358" rx="10.5" ry="2.8" fill="#08141a"/><path d="M421 396C418 386 422 378 430 374" stroke="#cfe8ea" stroke-width="2.6" fill="none" opacity=".7" stroke-linecap="round"/><path d="M440 362L444 350L446 362Z" fill="#f4e6bf"/>`;
  for(let i=0;i<26;i++){const a=r()*6.28,q=50+r()*150;const x=130+q*Math.cos(a),y=170+q*.75*Math.sin(a);if(y>70&&y<330&&x>10)s+=`<circle cx="${P(x)}" cy="${P(y)}" r="${P(.8+r()*1.6)}" fill="#ffd98a" opacity="${P(.3+r()*.5)}"/>`;}
  const M=["a...a...","aa.aaa..",".aaa.aaa","..a.b.a.",".aaa.aaa","aa.aaa..","a...a..."];
  return s+grainRect(25,.16)+bands(M,{a:'#d9a24a',b:'#d8553a'},3);
}
card({
  id: 'enlighteners', art: artEnlighteners, top: 506,
  colors: { ink: '#eee6d2', title: '#fff4da', accent: '#eebb62', muted: '#cbc9b2', line: 'rgba(238,187,98,.36)', head: '#f0d398', seal: '#eebb62', panel: 'rgba(0,0,0,.18)', leaf: '#0f2629' },
  demo: { h: 'Честит Ден на<br>народните будители!', w: 'Поклон пред всички, които палят светлината на знанието — вчера, днес и утре.', l: 'На 1 ноември почитаме книжовниците, учителите и просветителите, съхранили езика и духа на българите. Празникът е от 1922 г. — колкото е и читалището ни.' },
});
