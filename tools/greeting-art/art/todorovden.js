function artTodor(){
  let s=`<defs>${grain(47)}<radialGradient id="td1" cx=".5" cy=".24" r=".84"><stop offset="0" stop-color="#ee9150"/><stop offset=".4" stop-color="#b8492a"/><stop offset="1" stop-color="#571a15"/></radialGradient>
  <linearGradient id="td2" x1=".1" y1="0" x2=".9" y2="1"><stop offset="0" stop-color="#ffffff"/><stop offset=".5" stop-color="#efe6de"/><stop offset="1" stop-color="#b59f98"/></linearGradient>
  <linearGradient id="td3" x2="1"><stop offset="0" stop-color="#f7f0ea"/><stop offset=".5" stop-color="#ddcfc7"/><stop offset="1" stop-color="#a78f8a"/></linearGradient>
  <linearGradient id="td4" x2="0" y2="1"><stop offset="0" stop-color="#fbeac0"/><stop offset=".55" stop-color="#e9b95c"/><stop offset="1" stop-color="#b97f28"/></linearGradient>
  <radialGradient id="td5" cx=".42" cy=".34" r=".8"><stop offset="0" stop-color="#f8d592"/><stop offset=".55" stop-color="#d99a4c"/><stop offset="1" stop-color="#a05a22"/></radialGradient>
  <radialGradient id="td6"><stop offset="0" stop-color="#8c2f1e"/><stop offset="1" stop-color="#5a1a15"/></radialGradient>
  <radialGradient id="td7"><stop offset="0" stop-color="#ffe0a0" stop-opacity=".7"/><stop offset="1" stop-color="#ffd08a" stop-opacity="0"/></radialGradient>
  <linearGradient id="td8" x2="0" y2="1"><stop offset="0" stop-color="#fdf3e0"/><stop offset="1" stop-color="#e5d3b4"/></linearGradient><linearGradient id="td9" x2="0" y2="1"><stop offset="0" stop-color="#571a15" stop-opacity=".75"/><stop offset=".5" stop-color="#571a15" stop-opacity=".5"/><stop offset="1" stop-color="#571a15" stop-opacity="0"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#td1)"/><circle cx="262" cy="196" r="230" fill="url(#td7)"/><rect width="540" height="130" fill="url(#td9)"/>`;
  const red='#c1222b',cx=270,cy=342;
  // голямата подкова зад коня
  s+=`<path d="M118 330C70 190 150 92 270 92C390 92 470 190 422 330" fill="none" stroke="#7a2718" stroke-width="42" stroke-linecap="butt" opacity=".32"/>`;
  for(let i=0;i<9;i++){const a=(180+12+i*19.5)*D;if(i===4)continue;s+=`<rect x="-4" y="-8" width="8" height="16" rx="2" fill="#4b1410" opacity=".4" transform="translate(${P(270+160*Math.cos(a))} ${P(252+160*Math.sin(a))}) rotate(${P(a/D+90)})"/>`;}
  // гривата зад шията
  const strand=(d,f)=>`<path d="${d}" fill="${f}"/>`;
  s+=strand('M322 108C372 96 420 128 440 178C464 206 474 246 468 286C484 312 486 350 476 380C470 352 452 338 440 330L372 160Z','#cbb7ae');
  // шия и гърди
  s+=`<path d="M318 112C372 112 420 160 434 226C446 282 462 340 466 470H252C262 410 300 360 312 306C318 276 312 250 306 238Z" fill="url(#td3)"/><path d="M314 244C322 300 296 360 268 420L252 470H330C360 400 350 300 314 244Z" fill="#8f7672" opacity=".28"/><path d="M420 300C432 350 440 410 440 470H466C462 340 446 282 434 226Z" fill="#7d6460" opacity=".3"/>`;
  s+=strand('M322 104C362 104 396 128 412 164C392 148 372 144 356 144C384 160 410 190 418 226C400 200 382 190 366 188C396 214 420 250 424 292C408 260 392 244 376 238C406 270 428 306 434 352C446 330 450 300 446 272C458 290 464 316 462 342C474 310 470 272 456 244C458 212 442 176 420 152C396 118 356 96 322 104Z','#fffaf4');
  s+=`<path d="M340 112C378 124 410 156 424 196M366 150C400 172 430 214 438 262M382 196C416 224 440 270 446 310" stroke="#c4aea4" stroke-width="2.200" fill="none" stroke-linecap="round"/>`;
  // уши
  s+=`<path d="M330 118C327 101 332 86 343 76C351 90 351 106 344 122Z" fill="#cdbbb2"/><path d="M302 122C297 102 301 84 311 72C322 84 327 102 322 124Z" fill="url(#td2)"/><path d="M308 116C305 102 307 92 311 84C317 94 319 106 316 118Z" fill="#c98f88"/>`;
  // главата
  s+=`<path d="M326 116C308 106 292 112 280 126C264 146 244 164 222 184C202 200 180 214 168 230C158 242 158 256 166 264C168 274 178 276 186 276C188 286 200 288 212 282C232 274 246 262 262 258C284 262 308 256 322 240C338 220 344 192 342 164C341 144 338 126 326 116Z" fill="url(#td2)"/>`;
  s+=`<path d="M322 240C308 256 284 262 262 258C246 262 232 274 212 282C224 268 240 254 254 244C276 250 300 244 314 226C326 210 332 186 330 160C342 190 338 220 322 240Z" fill="#8f7672" opacity=".4"/><path d="M292 208C300 224 294 238 280 246" stroke="#a08982" stroke-width="2.400" fill="none" stroke-linecap="round" opacity=".7"/><path d="M262 160C240 184 214 204 192 222" stroke="#c9b8af" stroke-width="3" fill="none" stroke-linecap="round" opacity=".7"/>`;
  // муцуна
  s+=`<path d="M168 230C158 242 158 256 166 264C168 274 178 276 186 276C188 286 200 288 212 282C210 262 200 240 186 218C178 222 172 226 168 230Z" fill="#9c7f7d" opacity=".55"/><path d="M174 240C176 234 184 232 188 238C188 244 180 250 174 248C172 246 172 242 174 240Z" fill="#3b2422"/><path d="M168 264C178 266 190 264 202 256" stroke="#5a3b38" stroke-width="2.600" fill="none" stroke-linecap="round"/>`;
  // око
  s+=`<path d="M262 170C268 158 284 156 294 164C288 178 272 182 262 170Z" fill="#2a1512"/><circle cx="279" cy="168" r="6.500" fill="#5b2c1a"/><circle cx="279" cy="168" r="3.600" fill="#120807"/><circle cx="276.500" cy="165" r="2" fill="#fff"/><path d="M258 168C264 152 284 148 298 160" stroke="#7a625c" stroke-width="3" fill="none" stroke-linecap="round"/>`;
  // перчем
  s+=strand('M326 104C306 98 286 110 278 134C274 148 266 158 254 164C270 164 284 156 290 144C288 158 284 168 276 176C294 170 304 154 306 140C308 150 308 158 304 168C320 152 326 128 326 104Z','#fffaf4')+`<path d="M318 108C300 112 292 130 284 146M320 112C310 124 306 138 304 150" stroke="#c4aea4" stroke-width="2" fill="none" stroke-linecap="round"/>`;
  // юзда
  const strap=(d,w=7)=>`<path d="${d}" fill="none" stroke="#6b0f17" stroke-width="${w+2}" stroke-linecap="round" transform="translate(1 2)" opacity=".5"/><path d="${d}" fill="none" stroke="${red}" stroke-width="${w}" stroke-linecap="round"/><path d="${d}" fill="none" stroke="#f6d27a" stroke-width="1.600" stroke-dasharray="3 5"/>`;
  s+=strap('M208 196C216 214 226 236 230 264')+strap('M330 124C326 160 306 196 226 238')+strap('M286 120C300 128 318 130 334 126');
  s+=[[221,240],[330,126],[288,121]].map(([x,y])=>`<circle cx="${x}" cy="${y}" r="7.500" fill="url(#td4)" stroke="#7a4d12" stroke-width="1.400"/><circle cx="${x}" cy="${y}" r="2.600" fill="#7a4d12"/>`).join('');
  const tas=(x,y,c)=>`<g transform="translate(${x} ${y})"><rect x="-4.500" y="0" width="9" height="7" rx="2" fill="#f0c25a"/>${[-7,-3.5,0,3.5,7].map(d=>`<path d="M0 7Q${d*.8} 16 ${d} 27" stroke="${c}" stroke-width="3" stroke-linecap="round" fill="none"/>`).join('')}</g>`;
  s+=tas(330,134,'#2c7fa8')+tas(300,126,red);
  // трапезата с месала
  s+=`<path d="M0 440C120 432 420 432 540 440V492H0Z" fill="url(#td8)"/><path d="M0 453C120 445 420 445 540 453" stroke="${red}" stroke-width="3" fill="none"/><path d="M0 482C120 476 420 476 540 482" stroke="${red}" stroke-width="3" fill="none"/>`;
  for(let i=0;i<27;i++){const x=10+i*20,y=465-4*(1-((x-270)/270)**2)+3;s+=`<path d="M${x-7} ${P(y+6)}L${x} ${P(y-6)}L${x+7} ${P(y+6)}" stroke="${i%2?'#2f7a4d':red}" stroke-width="3" fill="none" stroke-linejoin="round"/>`;}
  // венецът на победителя — медальон
  const G=['#4b9a4f','#2f7540','#79b85a','#3c8748'];
  s+=`<ellipse cx="270" cy="452" rx="96" ry="9" fill="#5a2a18" opacity=".35"/><circle cx="${cx}" cy="${cy}" r="92" fill="url(#td6)"/><circle cx="${cx}" cy="${cy}" r="80" fill="none" stroke="#f0c25a" stroke-width="1.400" opacity=".7"/>`;
  for(let i=0;i<34;i++){const a=i*360/34,x=cx+96*Math.cos(a*D),y=cy+96*Math.sin(a*D);s+=`<path d="${leaf(34,8)}" fill="${G[i%4]}" transform="translate(${P(x)} ${P(y)}) rotate(${P(a+90+32)})"/><path d="${leaf(28,7)}" fill="${G[(i+2)%4]}" transform="translate(${P(x)} ${P(y)}) rotate(${P(a+90-34)})"/>`;}
  const fl=(x,y,q,c,m)=>{let o=`<g transform="translate(${P(x)} ${P(y)}) scale(${q})">`;for(let k=0;k<6;k++)o+=`<ellipse cy="-8" rx="4.800" ry="8" fill="${c}" transform="rotate(${k*60})"/>`;return o+`<circle r="4.400" fill="${m}"/></g>`;};
  for(let i=0;i<9;i++){const a=(i*40-90)*D;s+=fl(cx+98*Math.cos(a),cy+98*Math.sin(a),i%3===0?1.15:.9,['#fff','#ffd45e','#f6a5b4'][i%3],['#f2b13c','#c4701c','#fff2c0'][i%3]);}
  // обредни хлебчета „конче“
  const bun=(x,y,k)=>`<g transform="translate(${x} ${y}) scale(${k} ${Math.abs(k)})"><ellipse cx="0" cy="43" rx="54" ry="6" fill="#5a2a18" opacity=".35"/>
   <g fill="none" stroke="#8a4a1a" stroke-linecap="round" stroke-width="21"><path d="M-24 14L-27 34M-4 18L-6 36M18 18L18 36M36 12L40 34"/></g><g fill="none" stroke="#d99a4c" stroke-linecap="round" stroke-width="18"><path d="M-24 14L-27 34M-4 18L-6 36M18 18L18 36M36 12L40 34"/></g>
   <path d="M44 -2C62 -6 66 12 58 28" fill="none" stroke="#8a4a1a" stroke-width="14" stroke-linecap="round"/><path d="M44 -2C62 -6 66 12 58 28" fill="none" stroke="#e0a558" stroke-width="11" stroke-linecap="round"/>
   <path d="M-40 -46C-34 -56 -20 -56 -14 -44C-8 -30 0 -20 16 -18C38 -18 50 -8 48 8C46 22 32 26 8 26C-16 26 -34 22 -36 6C-36 -4 -34 -14 -36 -22C-44 -14 -58 -12 -62 -20C-66 -28 -54 -40 -40 -46Z" fill="url(#td5)" stroke="#8a4a1a" stroke-width="2"/><path d="M-28 -52C-30 -62 -24 -66 -20 -62C-16 -58 -18 -52 -20 -48Z" fill="#e0a558" stroke="#8a4a1a" stroke-width="1.600"/>
   ${[[-16,-44],[-11,-32],[-4,-23],[6,-17]].map(([a,b])=>`<circle cx="${a}" cy="${b}" r="7" fill="#eab767" stroke="#8a4a1a" stroke-width="1.400"/>`).join('')}<circle cx="-40" cy="-34" r="2.800" fill="#3b1a0c"/><path d="M-60 -20C-56 -20 -52 -22 -50 -24" stroke="#8a4a1a" stroke-width="2" stroke-linecap="round"/><path d="M-24 -4C-10 4 10 6 28 0" stroke="#fbe3b0" stroke-width="3.400" stroke-linecap="round" fill="none" opacity=".75"/><path d="M-6 14L4 6L14 14L24 6L34 13" stroke="#9a5a24" stroke-width="2.200" fill="none" stroke-linejoin="round" stroke-linecap="round"/></g>`;
  s+=bun(78,408,.98)+bun(462,408,-.98);
  s+=`${initialSlot({x:270,y:374,size:124,fill:'url(#td4)'})}${dateSlot({x:270,y:400,size:9.5,spacing:2.2,fill:'#ffe2a8'})}`;
  return s+grainRect(47)+bands([".aaa....","aa.aa...","a...a.b.","a...a.bb","a...a.b.","aa.aa..."],{a:'#f0c25a',b:'#fff2dc'});
}
card({
  id: 'todorovden', art: artTodor, top: 502,
  colors: { ink: '#fbe8dc', title: '#fff4e2', accent: '#ffd07a', muted: '#f8e0d2', line: 'rgba(255,208,122,.4)', head: '#fff3dc', seal: '#f0c25a', panel: 'rgba(0,0,0,.16)', leaf: '#6b1f16' },
  demo: { h: 'Честит Тодоровден!', to: 'За Теодора и Тодор', w: 'Здраве, сила и устрем — и винаги първи на финала!', l: 'На Конски Великден се надбягват коне, а победителят се накичва с венец. Жените раздават обредни хлебчета „конче“ и „копито“ — за здраве на конете.' },
});
