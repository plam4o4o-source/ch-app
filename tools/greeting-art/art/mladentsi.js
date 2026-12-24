function artMladentsi(){
  const cx=270,cy=280;
  let s=`<defs>${grain(32)}<radialGradient id="ml1" cx=".5" cy=".29" r=".85"><stop offset="0" stop-color="#e09a45"/><stop offset=".45" stop-color="#b8651f"/><stop offset=".72" stop-color="#83400f"/><stop offset="1" stop-color="#532405"/></radialGradient>
  <linearGradient id="ml2" x2="1" y2="1"><stop offset="0" stop-color="#fffaf0"/><stop offset="1" stop-color="#ead9b8"/></linearGradient>
  <radialGradient id="ml3" cx=".4" cy=".36" r=".75"><stop offset="0" stop-color="#f4c296"/><stop offset=".55" stop-color="#cf7f48"/><stop offset="1" stop-color="#8f451f"/></radialGradient>
  <radialGradient id="ml4" cx=".42" cy=".32" r=".8"><stop offset="0" stop-color="#ffdf96"/><stop offset=".5" stop-color="#eaa33f"/><stop offset="1" stop-color="#b8671c"/></radialGradient>
  <radialGradient id="ml5" cx=".4" cy=".34" r=".8"><stop offset="0" stop-color="#c9760f"/><stop offset=".55" stop-color="#8f4406"/><stop offset="1" stop-color="#5e2503"/></radialGradient>
  <linearGradient id="ml6" x2="0" y2="1"><stop offset="0" stop-color="#fff3bd"/><stop offset="1" stop-color="#ffc848"/></linearGradient>
  <linearGradient id="ml7" x2="1" y2="0"><stop offset="0" stop-color="#e9bd80"/><stop offset=".5" stop-color="#c08a4a"/><stop offset="1" stop-color="#8a5626"/></linearGradient><linearGradient id="ml8" x2="0" y2="1"><stop offset="0" stop-color="#4a1d04" stop-opacity="0.62"/><stop offset=".12" stop-color="#4a1d04" stop-opacity="0"/><stop offset=".42" stop-color="#4a1d04" stop-opacity="0"/><stop offset=".56" stop-color="#4a1d04" stop-opacity="0.6"/><stop offset=".85" stop-color="#4a1d04" stop-opacity="0"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#ml1)"/>`;
  s+=`<rect width="540" height="960" fill="url(#ml8)"/>`;
  // ленен месал с тъкани ивици и ресни
  let fr='';for(let y=94;y<474;y+=7)fr+=`M44 ${y}l-13 ${y%2?2:-1}M496 ${y}l13 ${y%2?-1:2}`;
  s+=`<rect x="42" y="96" width="456" height="386" fill="#3a1803" opacity=".28"/><path d="${fr}" stroke="#f3e6c8" stroke-width="2.400" stroke-linecap="round"/><rect x="42" y="88" width="456" height="386" fill="url(#ml2)"/>`;
  s+=`<path d="M60 88V474M480 88V474" stroke="#b3261e" stroke-width="8"/><path d="M71 88V474M469 88V474M49 88V474M491 88V474" stroke="#d99a2e" stroke-width="2.200"/><path d="M80 88V474M460 88V474M42 106H498M42 456H498" stroke="#b3261e" stroke-width="2"/><path d="M42 112H498M42 450H498" stroke="#b3261e" stroke-width="1" opacity=".7"/>`;
  let ro='';for(let y=122;y<446;y+=14)ro+=`M60 ${y}l3.500 4.500l-3.500 4.500l-3.500-4.500zM480 ${y}l3.500 4.500l-3.500 4.500l-3.500-4.500z`;s+=`<path d="${ro}" fill="#fff3dc"/>`;
  // медна тава
  s+=`<circle cx="${cx}" cy="${cy+9}" r="190" fill="#3a1803" opacity=".32"/><circle cx="${cx}" cy="${cy}" r="188" fill="#a85a2c"/><circle cx="${cx}" cy="${cy}" r="186" fill="none" stroke="#ffcfa0" stroke-width="2.600" opacity=".8"/><circle cx="${cx}" cy="${cy}" r="178" fill="url(#ml3)" stroke="#7a3514" stroke-width="2.400"/>`;
  let ha='';for(let i=0;i<60;i++){const a=i*6*D;ha+=`M${P(cx+180.5*Math.cos(a))} ${P(cy+180.5*Math.sin(a))}L${P(cx+185.5*Math.cos(a+.04))} ${P(cy+185.5*Math.sin(a+.04))}`;}s+=`<path d="${ha}" stroke="#6b2c10" stroke-width="1.600" opacity=".55"/>`;
  // четиридесет хлебчета „младенчета“, намазани с мед: 24 + 16
  const baby=(q,a,k)=>{const x=cx+q*Math.sin(a*D),y=cy-q*Math.cos(a*D);return `<g transform="translate(${P(x)} ${P(y)}) rotate(${P(a)}) scale(${k})"><path d="M0 26C-13 24-16 6-13-3C-11-10-8-12-8-16C-8-30 8-30 8-16C8-12 11-10 13-3C16 6 13 24 0 26Z" fill="#5a2608" opacity=".4" transform="translate(1.500 3)"/><path d="M0 24C-13 22-15 6-12-3C-10-9-5-11 0-11C5-11 10-9 12-3C15 6 13 22 0 24Z" fill="url(#ml4)" stroke="#8f4a12" stroke-width="1.100"/><circle cy="-17" r="8.600" fill="url(#ml4)" stroke="#8f4a12" stroke-width="1.100"/><path d="M-12.500-1C-5 4 5 8 12 11M12.500-1C5 4-5 8-12 11M-8 19C-3 17 3 17 8 19" stroke="#8f4a12" stroke-width="2.200" fill="none" stroke-linecap="round" opacity=".75"/><path d="M-7 0Q-9 7-7 14M-4.500-21Q-2-23.500 1-23" stroke="#fff4c8" stroke-width="2.200" fill="none" stroke-linecap="round" opacity=".85"/></g>`;};
  for(let i=0;i<24;i++)s+=baby(147,i*15,1);
  for(let i=0;i<16;i++)s+=baby(98.5,i*22.5+11.25,.9);
  // паницата с мед
  s+=`<circle cx="${cx}" cy="${cy+4}" r="71" fill="#4a1c06" opacity=".4"/><circle cx="${cx}" cy="${cy}" r="70" fill="#f6ead2"/><circle cx="${cx}" cy="${cy}" r="67" fill="none" stroke="#b3261e" stroke-width="3" stroke-dasharray="6 5"/><circle cx="${cx}" cy="${cy}" r="61" fill="#7a3a08"/><circle cx="${cx}" cy="${cy}" r="59.500" fill="url(#ml5)"/><path d="M226 262A48 48 0 0 1 256 236" stroke="#ffdf96" stroke-width="4" fill="none" opacity=".7" stroke-linecap="round"/>`;
  s+=initialSlot({x:cx,y:cy+10,size:78,fill:'url(#ml6)'})+dateSlot({x:cx,y:cy+33,size:8.4,spacing:1.5,fill:'#ffe9b0'});
  return s+grainRect(32,.14)+bands([".aa..aa.","a..aa..a","a.b..b.a","a..aa..a",".aa..aa."],{a:'#ffd577',b:'#fff3d0'},4);
}
card({
  id: 'mladentsi', art: artMladentsi, top: 492,
  colors: { ink: '#fbeed6', title: '#fff6e0', accent: '#ffd577', muted: '#f0dcb8', line: 'rgba(255,213,119,.42)', head: '#fff0c4', seal: '#ffd577', panel: 'rgba(40,15,0,.2)', leaf: '#7a3a0e' },
  demo: { h: 'Честит ден на<br>светите Младенци!', w: 'Нека домът ви е пълен с деца, гости и благи думи — сладки като меда върху хлебчетата!', l: 'На 9 март се почитат светите 40 мъченици. Месят се четиридесет хлебчета „младенчета“, намазват се с мед и се раздават за здраве.' },
});
