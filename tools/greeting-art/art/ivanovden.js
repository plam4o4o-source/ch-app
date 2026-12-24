function artIvanovden(){
  let s=`<defs>${grain(33)}<radialGradient id="iv1" cx=".5" cy=".3" r=".85"><stop offset="0" stop-color="#8fe0e4"/><stop offset=".32" stop-color="#37a5b5"/><stop offset=".62" stop-color="#11667e"/><stop offset="1" stop-color="#06364a"/></radialGradient>
  <radialGradient id="iv2"><stop offset="0" stop-color="#f4ffff" stop-opacity=".9"/><stop offset=".5" stop-color="#d0f7f7" stop-opacity=".35"/><stop offset="1" stop-color="#c0f2f4" stop-opacity="0"/></radialGradient>
  <linearGradient id="iv3" x2="1" y2="0"><stop offset="0" stop-color="#7a3216"/><stop offset=".16" stop-color="#c8703c"/><stop offset=".34" stop-color="#ffc593"/><stop offset=".52" stop-color="#d67f48"/><stop offset=".8" stop-color="#9a4520"/><stop offset="1" stop-color="#5e220e"/></linearGradient>
  <linearGradient id="iv4" x2="1" y2="0"><stop offset="0" stop-color="#9a4a24"/><stop offset=".35" stop-color="#ffd9b0"/><stop offset=".6" stop-color="#d98a54"/><stop offset="1" stop-color="#6e2c12"/></linearGradient>
  <radialGradient id="iv5" cx=".4" cy=".34" r=".8"><stop offset="0" stop-color="#8a3a18"/><stop offset="1" stop-color="#4c1a0a"/></radialGradient>
  <linearGradient id="iv6" x2="0" y2="1"><stop offset="0" stop-color="#fff2cf"/><stop offset="1" stop-color="#ffc67a"/></linearGradient>
  <linearGradient id="iv7" x2="0" y2="1"><stop offset="0" stop-color="#8fd07c"/><stop offset="1" stop-color="#2d7a44"/></linearGradient>
  <linearGradient id="iv8" x2="0" y2="1"><stop offset="0" stop-color="#5aa658"/><stop offset="1" stop-color="#1c5a38"/></linearGradient>
  <linearGradient id="iv9" x2="0" y2="1"><stop offset="0" stop-color="#e9ffff"/><stop offset="1" stop-color="#5fc0d0"/></linearGradient>
  <linearGradient id="iv10" x2="0" y2="1"><stop offset="0" stop-color="#2f93a8"/><stop offset=".5" stop-color="#11667e"/><stop offset="1" stop-color="#0e5a72" stop-opacity="0"/></linearGradient><linearGradient id="iv11" x2="0" y2="1"><stop offset="0" stop-color="#05364a" stop-opacity="0"/><stop offset=".12" stop-color="#05364a" stop-opacity="0"/><stop offset=".42" stop-color="#05364a" stop-opacity="0"/><stop offset=".56" stop-color="#05364a" stop-opacity="0.62"/><stop offset=".85" stop-color="#05364a" stop-opacity="0"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#iv1)"/><circle cx="270" cy="250" r="230" fill="url(#iv2)"/>`;
  // водата, в която стои менчето
  s+=`<path d="M0 404C90 392 180 398 270 402C360 406 450 394 540 402V560H0Z" fill="url(#iv10)"/>`;
  s+=`<rect width="540" height="960" fill="url(#iv11)"/>`;
  // ледени късове
  [[58,420,84],[474,414,92],[112,452,58],[432,452,62]].forEach(([x,y,w],i)=>s+=`<path d="M${x-w/2} ${y}L${x-w*.3} ${y-11}L${x+w*.12} ${y-13}L${x+w*.42} ${y-7}L${x+w/2} ${y+2}L${x+w*.3} ${y+10}L${x-w*.2} ${y+11}Z" fill="#8fd4de"/><path d="M${x-w/2} ${y-3}L${x-w*.3} ${y-14}L${x+w*.12} ${y-16}L${x+w*.42} ${y-10}L${x+w/2} ${y-1}L${x+w*.3} ${y+6}L${x-w*.2} ${y+7}Z" fill="#f2feff"/><path d="M${P(x-w*.2)} ${y-9}L${P(x+w*.05)} ${y-3}L${P(x+w*.3)} ${y-6}" stroke="#9adbe4" stroke-width="1.600" fill="none"/>`);
  s+=`<ellipse cx="270" cy="428" rx="150" ry="17" fill="none" stroke="#d9fbfb" stroke-width="2.600" opacity=".65"/><ellipse cx="270" cy="432" rx="196" ry="26" fill="none" stroke="#d9fbfb" stroke-width="1.800" opacity=".4"/><ellipse cx="270" cy="422" rx="108" ry="12" fill="#06364a" opacity=".45"/>`;
  // босилек
  const lf=(x,y,l,w,a,k)=>`<g transform="translate(${P(x)} ${P(y)}) rotate(${P(a)})"><path d="${leaf(P(l),P(w))}" fill="url(#iv${k})"/><path d="M3 0H${P(l-5)}" stroke="#d2f0b8" stroke-width="1" opacity=".55"/></g>`;
  const basil=(x,y,a,L)=>{let o=`<g transform="translate(${x} ${y}) rotate(${a})"><path d="M0 0Q4 ${-L/2} 0 ${-L}" stroke="#3a7a48" stroke-width="3.600" fill="none" stroke-linecap="round"/>`;for(let i=0;i<5;i++){const t=.3+i*.125,Y=-L*t,l=31-i*4.200;o+=lf(1,Y,l,l*.3,-24-i*7,i%2?7:8)+lf(1,Y,l,l*.3,204+i*7,i%2?8:7);}
    for(let i=0;i<4;i++){const Y=-L*(.86+i*.055);[-1,1].forEach(m=>o+=`<path d="M0 ${P(Y)}q${m*6}-6 ${m*(8-i)}-1q${-m*2} 5 ${-m*(8-i)} 3z" fill="#fff"/>`);o+=`<circle cy="${P(Y)}" r="2.600" fill="#dfeac2"/>`;}return o+'</g>';};
  // дръжката отзад и китката
  s+=`<path d="M184 208C176 92 364 92 356 208" fill="none" stroke="#5e220e" stroke-width="10" stroke-linecap="round"/><path d="M184 208C176 92 364 92 356 208" fill="none" stroke="#d98a54" stroke-width="6" stroke-linecap="round"/>`;
  s+=`<ellipse cx="270" cy="212" rx="94" ry="14" fill="#4c1a0a"/><path d="M184 214C200 226 340 226 356 214C340 203 200 203 184 214Z" fill="url(#iv9)" opacity=".9"/>`;
  s+=basil(260,222,-40,138)+basil(280,222,40,138)+basil(265,224,-20,148)+basil(275,224,20,148)+basil(270,225,0,143);
  // червеният конец
  s+=`<path d="M247 192Q270 202 293 192L290 206Q270 215 250 206Z" fill="#c4202c"/><path d="M248 197Q270 207 292 197M249 202Q270 212 291 202" stroke="#ff8a80" stroke-width="1.200" fill="none"/><path d="M290 198C308 200 318 212 314 226M289 202C300 208 304 216 300 226" stroke="#c4202c" stroke-width="3.200" fill="none" stroke-linecap="round"/>`;
  // менчето
  s+=`<path d="M176 212C184 228 192 234 194 244C160 264 142 292 144 326C146 368 178 406 206 420H334C362 406 394 368 396 326C398 292 380 264 346 244C348 234 356 228 364 212C340 230 200 230 176 212Z" fill="url(#iv3)"/>`;
  s+=`<path d="M176 212C200 231 340 231 364 212C364 218 362 221 359 224C338 239 202 239 181 224C178 221 176 218 176 212Z" fill="url(#iv4)"/><path d="M194 244C214 254 326 254 346 244L350 247C326 260 214 260 190 247Z" fill="#5e220e" opacity=".55"/><path d="M206 420H334L330 426H210Z" fill="#5e220e"/>`;
  // калаени удари и пояси
  let hm='';for(let j=0;j<3;j++)for(let i=0;i<26;i++){const a=i/25,y=266+j*0,x=184+a*172;if(j===0)hm+=`M${P(x)} ${P(262+8*Math.sin(a*3.14))}l3 4l3-4l-3-4z`;}
  s+=`<path d="${hm}" fill="#ffdcb4" opacity=".75"/><path d="M168 268C200 286 340 286 372 268M160 278C196 297 344 297 380 278" stroke="#5e220e" stroke-width="1.800" fill="none" opacity=".5"/><path d="M172 384C206 408 334 408 368 384" stroke="#5e220e" stroke-width="1.800" fill="none" opacity=".5"/><path d="M180 393C212 415 328 415 360 393" stroke="#ffdcb4" stroke-width="1.800" fill="none" opacity=".55"/>`;
  s+=`<path d="M160 300C154 330 166 362 188 384" stroke="#fff" stroke-width="6" opacity=".35" fill="none" stroke-linecap="round"/>`;
  // ушите
  [184,356].forEach(x=>s+=`<circle cx="${x}" cy="212" r="9" fill="#5e220e"/><circle cx="${x}" cy="211" r="6.500" fill="#e39a62"/><circle cx="${x-1.500}" cy="209.500" r="2" fill="#fff" opacity=".8"/>`);
  // медальонът
  s+=`<circle cx="270" cy="335" r="78" fill="url(#iv4)"/><circle cx="270" cy="335" r="73" fill="url(#iv5)" stroke="#5e220e" stroke-width="1.600"/><circle cx="270" cy="335" r="68" fill="none" stroke="#ffc67a" stroke-width="1.800" stroke-dasharray="2 5" stroke-linecap="round"/>`;
  s+=initialSlot({x:270,y:354,size:92,fill:'url(#iv6)'})+dateSlot({x:270,y:376,size:8.6,spacing:1.6,fill:'#ffe3b4'});
  // пръски и капки
  const drop=(x,y,q,a)=>`<g transform="translate(${x} ${y}) rotate(${a})"><path d="M0 ${-q*1.6}C${P(q*.5)} ${P(-q*.7)} ${q} ${P(-q*.2)} ${q} ${P(q*.35)}A${q} ${q} 0 0 1 ${-q} ${P(q*.35)}C${-q} ${P(-q*.2)} ${P(-q*.5)} ${P(-q*.7)} 0 ${-q*1.6}Z" fill="url(#iv9)"/><path d="M${P(-q*.45)} ${P(q*.2)}A${P(q*.5)} ${P(q*.5)} 0 0 0 0 ${P(q*.75)}" stroke="#fff" stroke-width="${P(q*.22)}" fill="none" stroke-linecap="round"/></g>`;
  [[118,232,9,-28],[92,276,7,-18],[142,186,6,-36],[70,214,5,-30],[104,170,5,-34],[422,232,9,28],[450,276,7,18],[398,186,6,36],[470,214,5,30],[436,170,5,34],[84,336,5,-10],[458,338,5,10]].forEach(q=>s+=drop(...q));
  s+=`<path d="M150 420C130 412 122 396 126 380C134 394 146 396 156 408C152 394 156 384 162 376C164 392 172 402 184 414ZM390 420C410 412 418 396 414 380C406 394 394 396 384 408C388 394 384 384 378 376C376 392 368 402 356 414Z" fill="url(#iv9)" opacity=".92"/>`;
  // снежинки
  const sn=(x,y,q,o)=>{let d='';for(let k=0;k<6;k++){const a=k*60*D,c=Math.cos(a),n=Math.sin(a),e=(u,t)=>P(x+q*u*Math.cos(a+t))+' '+P(y+q*u*Math.sin(a+t));d+=`M${x} ${y}L${P(x+q*c)} ${P(y+q*n)}M${e(.55,0)}L${e(.85,.35)}M${e(.55,0)}L${e(.85,-.35)}`;}return `<path d="${d}" stroke="#fff" stroke-width="1.700" opacity="${o}" fill="none" stroke-linecap="round"/>`;};
  s+=sn(62,120,14,.85)+sn(478,116,16,.85)+sn(116,92,8,.6)+sn(426,90,8,.6)+sn(506,300,9,.55)+sn(34,300,9,.55)+sn(496,172,7,.5)+sn(30,184,7,.5);
  return s+grainRect(33,.13)+bands(["w......w","ww....ww",".ww..ww.","..wwww..","r..ww..r","rr....rr"],{w:'#e9ffff',r:'#f0885a'},4);
}
card({
  id: 'ivanovden', art: artIvanovden, top: 492,
  colors: { ink: '#e6f7f8', title: '#ffffff', accent: '#ffc58c', muted: '#c4e4e8', line: 'rgba(200,245,248,.36)', head: '#083c50', seal: '#ffc58c', panel: 'rgba(0,30,45,.2)', leaf: '#11667e' },
  demo: { h: 'Честит<br>Ивановден!', w: 'Бъдете здрави като кремък и бистри като изворна вода. Нека името ви се носи с радост!', l: 'На 7 януари, Събора на св. Йоан Кръстител, именниците и младоженците се къпят или поръсват с вода — за здраве. Празнуват Иван, Иванка, Ивайло, Калоян и други.' },
});
