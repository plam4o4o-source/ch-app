function artKonstantinElena(){
  let s=`<defs>${grain(36)}<radialGradient id="ke1" cx=".5" cy=".29" r=".88"><stop offset="0" stop-color="#b03a78"/><stop offset=".35" stop-color="#7c1a5a"/><stop offset=".68" stop-color="#4d0d3e"/><stop offset="1" stop-color="#2a0524"/></radialGradient>
  <radialGradient id="ke2"><stop offset="0" stop-color="#ffe0a0" stop-opacity=".75"/><stop offset=".45" stop-color="#ffb867" stop-opacity=".26"/><stop offset="1" stop-color="#ff9a50" stop-opacity="0"/></radialGradient>
  <radialGradient id="ke11"><stop offset=".3" stop-color="#ffd890" stop-opacity=".22"/><stop offset=".92" stop-color="#ffd890" stop-opacity="0"/></radialGradient><linearGradient id="ke3" x2="1" y2="1"><stop offset="0" stop-color="#fff1ba"/><stop offset=".45" stop-color="#e3ae45"/><stop offset="1" stop-color="#93591a"/></linearGradient>
  <linearGradient id="ke4" x2="0" y2="1"><stop offset="0" stop-color="#fff0b8"/><stop offset=".5" stop-color="#e9b64e"/><stop offset="1" stop-color="#a8691c"/></linearGradient>
  <radialGradient id="ke5" cx=".42" cy=".34" r=".8"><stop offset="0" stop-color="#8a1f50"/><stop offset="1" stop-color="#3d0a2e"/></radialGradient>
  <linearGradient id="ke6" x2="1" y2="0"><stop offset="0" stop-color="#d99a3c"/><stop offset=".35" stop-color="#ffe9a8"/><stop offset="1" stop-color="#b87420"/></linearGradient>
  <radialGradient id="ke7" cx=".4" cy=".35" r=".75"><stop offset="0" stop-color="#ffd86a"/><stop offset=".3" stop-color="#ff8a2a"/><stop offset=".7" stop-color="#c22c12"/><stop offset="1" stop-color="#5a0f10"/></radialGradient>
  <radialGradient id="ke8" cx=".38" cy=".32" r=".8"><stop offset="0" stop-color="#ff8a8a"/><stop offset=".5" stop-color="#c81e3c"/><stop offset="1" stop-color="#6e0820"/></radialGradient>
  <radialGradient id="ke9" cx=".38" cy=".32" r=".8"><stop offset="0" stop-color="#9ae8c0"/><stop offset=".5" stop-color="#1f8f62"/><stop offset="1" stop-color="#0a4a34"/></radialGradient>
  <linearGradient id="ke10" x2="0" y2="1"><stop offset="0" stop-color="#ff7a2e" stop-opacity="0"/><stop offset=".55" stop-color="#ff6a24" stop-opacity=".5"/><stop offset="1" stop-color="#ff6a24" stop-opacity="0"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#ke1)"/>`;
  const cx=270,cy=290,r=rnd(83);
  let ry='';for(let i=0;i<32;i++){const a=(i*11.25)*D,q=i%2?236:290;ry+=`M${cx} ${cy}L${P(cx+q*Math.cos(a-.022))} ${P(cy+q*Math.sin(a-.022))}L${P(cx+q*Math.cos(a+.022))} ${P(cy+q*Math.sin(a+.022))}Z`;}
  s+=`<circle cx="${cx}" cy="${cy}" r="230" fill="url(#ke2)"/><path d="${ry}" fill="url(#ke11)"/>`;
  // свещите
  const candle=(x,y,h)=>`<circle cx="${x}" cy="${y-24}" r="88" fill="url(#ke2)"/><rect x="${x-9}" y="${y}" width="18" height="${h}" rx="3" fill="url(#ke6)"/><path d="M${x-9} ${y+5}C${x-9} ${y-3} ${x+9} ${y-3} ${x+9} ${y+5}C${x+8} ${y+9} ${x-8} ${y+9} ${x-9} ${y+5}Z" fill="#fff0bc"/><path d="M${x-9} ${y+6}C${x-10} ${y+24} ${x-6} ${y+30} ${x-6} ${y+44}C${x-7} ${y+52} ${x-12} ${y+50} ${x-12} ${y+40}C${x-13} ${y+26} ${x-10} ${y+16} ${x-9} ${y+6}Z" fill="#ffefb8"/><path d="M${x} ${y+2}V${y-12}" stroke="#3a1420" stroke-width="2.400" stroke-linecap="round"/><path d="M${x} ${y-70}C${x+14} ${y-46} ${x+18} ${y-26} ${x} ${y-7}C${x-18} ${y-26} ${x-14} ${y-46} ${x} ${y-70}Z" fill="#ffb33a"/><path d="M${x} ${y-54}C${x+9} ${y-38} ${x+12} ${y-22} ${x} ${y-9}C${x-12} ${y-22} ${x-9} ${y-38} ${x} ${y-54}Z" fill="#ffe58e"/><path d="M${x} ${y-34}C${x+5} ${y-24} ${x+6} ${y-17} ${x} ${y-10}C${x-6} ${y-17} ${x-5} ${y-24} ${x} ${y-34}Z" fill="#fffce8"/>`;
  const stand=(x,y)=>`<path d="M${x-22} ${y}C${x-20} ${y+10} ${x-8} ${y+12} ${x-7} ${y+18}V${y+40}C${x-10} ${y+48} ${x-26} ${y+48} ${x-28} ${y+58}H${x+28}C${x+26} ${y+48} ${x+10} ${y+48} ${x+7} ${y+40}V${y+18}C${x+8} ${y+12} ${x+20} ${y+10} ${x+22} ${y}Z" fill="url(#ke6)"/><ellipse cx="${x}" cy="${y}" rx="22" ry="5" fill="#fff0b8"/><ellipse cx="${x}" cy="${y+29}" rx="10" ry="5" fill="#ffe9a8"/>`;
  s+=candle(78,226,160)+candle(462,226,160);
  // жаравата
  s+=`<rect x="0" y="392" width="540" height="130" fill="url(#ke10)"/>`;
  const hill=x=>440-15*Math.exp(-Math.pow((x-270)/190,2))+6*Math.sin(x/31);
  let bed='M0 '+P(hill(0)+4);for(let x=12;x<=540;x+=12)bed+=`L${x} ${P(hill(x)+3*Math.sin(x*1.7))}`;s+=`<path d="${bed}L540 474C420 488 330 478 270 484C190 490 90 476 0 484Z" fill="#2a0712"/>`;
  let glow='';
  for(let j=0;j<4;j++)for(let i=0;i<31;i++){const x=i*18.4-6+(j%2)*9+(r()-.5)*7,y=hill(x)+5+j*10+(r()-.5)*4,w=8+r()*5.5,n=7,t0=r()*6;let d='';for(let k=0;k<n;k++){const a=t0+k*2*Math.PI/n,u=.72+r()*.42;d+=(k?'L':'M')+P(x+w*u*Math.cos(a))+' '+P(y+w*.66*u*Math.sin(a));}const c=r();s+=`<path d="${d}Z" fill="${c<.5?'url(#ke7)':c<.74?'#7e1a14':'#36101a'}"/>`;if(c>=.5&&r()<.62){const g=(r()-.5)*w*.9,f=(r()-.5)*w*.5;glow+=`M${P(x-w*.45)} ${P(y+g*.5)}L${P(x+f*.6)} ${P(y-g*.35)}${r()<.5?`L${P(x+w*.4)} ${P(y+f*.6)}`:''}`;}}
  s+=`<path d="${glow}" stroke="#ff8a2a" stroke-width="1.700" stroke-linecap="round" stroke-linejoin="round" fill="none" opacity=".85"/>`;
  let sp='';for(let i=0;i<34;i++){const x=40+r()*460,y=300+r()*140;if(Math.hypot(x-cx,y-cy)<128)continue;const q=1+r()*1.800;sp+=`M${P(x-q)} ${P(y)}a${P(q)} ${P(q)} 0 1 0 ${P(2*q)} 0a${P(q)} ${P(q)} 0 1 0 ${P(-2*q)} 0z`;}s+=`<path d="${sp}" fill="#ffb04a" opacity=".85"/>`;
  s+=stand(78,384)+stand(462,384);
  // медальонът с перли и камъни
  s+=`<circle cx="${cx}" cy="${cy+6}" r="120" fill="#1c0318" opacity=".45"/><circle cx="${cx}" cy="${cy}" r="119" fill="url(#ke3)"/><circle cx="${cx}" cy="${cy}" r="116" fill="none" stroke="#fff3c4" stroke-width="1.600" opacity=".8"/><circle cx="${cx}" cy="${cy}" r="92" fill="url(#ke5)" stroke="#7a4210" stroke-width="2"/><circle cx="${cx}" cy="${cy}" r="86" fill="none" stroke="#e9b64e" stroke-width="1.500"/>`;
  for(let i=0;i<16;i++){const a=(i*22.5+11.25)*D,x=P(cx+105*Math.cos(a)),y=P(cy+105*Math.sin(a));s+=`<circle cx="${x}" cy="${y}" r="9" fill="#8a5216"/><circle cx="${x}" cy="${y}" r="7" fill="url(#ke${i%2?8:9})"/><circle cx="${P(x-2)}" cy="${P(y-2.400)}" r="1.700" fill="#fff" opacity=".85"/>`;const b=i*22.5*D;[-1,0,1].forEach(j=>{const c=b,q=105+j*7;s+=`<circle cx="${P(cx+q*Math.cos(c))}" cy="${P(cy+q*Math.sin(c))}" r="2.900" fill="#fff8e6"/>`;});}
  s+=initialSlot({x:cx,y:cy+28,size:118,fill:'url(#ke4)'})+dateSlot({x:cx,y:cy+56,size:9.400,spacing:2.200,fill:'#ffe3a0'});
  // короната
  s+=`<g transform="translate(270 168)"><path d="M-62 14C-84-22-66-54-40-50C-20-48-6-30 0-16C6-30 20-48 40-50C66-54 84-22 62 14Z" fill="#5c0f3c"/><path d="M-62 14C-84-22-66-54-40-50C-20-48-6-30 0-16C6-30 20-48 40-50C66-54 84-22 62 14" fill="none" stroke="url(#ke3)" stroke-width="8"/><path d="M-30 12C-34-22-22-50 0-56C22-50 34-22 30 12" fill="none" stroke="url(#ke3)" stroke-width="7"/><path d="M0-56V14" stroke="#e3ae45" stroke-width="7"/>`;
  [[-69,-14],[-58,-40],[-38,-47],[-17,-36],[69,-14],[58,-40],[38,-47],[17,-36],[-31,-10],[31,-10],[-24,-34],[24,-34],[0,-38],[0,-18]].forEach(([x,y])=>s+=`<circle cx="${x}" cy="${y}" r="3" fill="#fff8e6"/>`);
  s+=`<path d="M-68 12Q0 32 68 12L64 38Q0 56-64 38Z" fill="url(#ke4)"/><path d="M-67 16Q0 36 67 16M-64 35Q0 53 64 35" stroke="#8a5216" stroke-width="1.600" fill="none"/>`;
  [[-46,28,9],[-24,33,8],[0,35,9],[24,33,8],[46,28,9]].forEach(([x,y,k],i)=>s+=i%2?`<circle cx="${x}" cy="${y}" r="6" fill="url(#ke8)" stroke="#8a5216" stroke-width="1.200"/>`:`<path d="M${x} ${y-8}L${x+7} ${y}L${x} ${y+8}L${x-7} ${y}Z" fill="url(#ke${i===2?8:9})" stroke="#8a5216" stroke-width="1.200"/><circle cx="${x-2}" cy="${y-2}" r="1.400" fill="#fff"/>`);
  s+=`<circle cy="-60" r="7" fill="url(#ke3)"/><path d="M-3.500-66L-5-78H-13V-85H-5L-6-93H6L5-85H13V-78H5L3.500-66Z" fill="url(#ke3)" stroke="#8a5216" stroke-width=".900"/></g>`;
  s+=sparkle(150,112,7,'#ffe3a0',.75)+sparkle(392,112,7,'#ffe3a0',.75)+sparkle(34,120,5,'#fff',.5)+sparkle(508,120,5,'#fff',.5);
  return s+grainRect(36,.15)+bands(["yy..yy..yy..","y.yy..yy..yy",".y.rr.y.pp.y","y.yy..yy..yy","yy..yy..yy.."],{y:'#e9b64e',r:'#f05a5a',p:'#e08fc0'},4);
}
card({
  id: 'konstantin_elena', art: artKonstantinElena, top: 500,
  colors: { ink: '#f9e6ee', title: '#fff3d6', accent: '#f4c469', muted: '#e6c4d4', line: 'rgba(244,196,105,.38)', head: '#ffe1a4', seal: '#f4c469', panel: 'rgba(20,0,18,.2)', leaf: '#4d0d3e' },
  demo: { h: 'Честит празник,<br>Константин и Елена!', w: 'Царски имена за хора с добри сърца. Бъдете здрави, силни и обичани!', l: 'На 21 май почитаме св. равноапостоли Константин и майка му Елена. В Странджа вечерта нестинарите играят боси върху жарава.' },
});
