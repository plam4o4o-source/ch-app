function artPetkovden(){
  let s=`<defs>${grain(37)}<radialGradient id="pt1" cx=".5" cy=".28" r=".88"><stop offset="0" stop-color="#d98a3c"/><stop offset=".4" stop-color="#a8501f"/><stop offset=".7" stop-color="#6f2a14"/><stop offset="1" stop-color="#3f140c"/></radialGradient>
  <radialGradient id="pt2" cx=".4" cy=".34" r=".75"><stop offset="0" stop-color="#ffdc9c"/><stop offset=".55" stop-color="#e09f4c"/><stop offset="1" stop-color="#a55d1e"/></radialGradient>
  <radialGradient id="pt3" cx=".42" cy=".36" r=".75"><stop offset="0" stop-color="#ffe9bd"/><stop offset="1" stop-color="#eab468"/></radialGradient>
  <linearGradient id="pt4" x2="0" y2="1"><stop offset="0" stop-color="#a8461c"/><stop offset="1" stop-color="#611d0c"/></linearGradient>
  <radialGradient id="pt5" cx=".4" cy=".3" r=".85"><stop offset="0" stop-color="#ffc061"/><stop offset=".5" stop-color="#ee8322"/><stop offset="1" stop-color="#a5430e"/></radialGradient>
  <radialGradient id="pt6" cx=".36" cy=".3" r=".8"><stop offset="0" stop-color="#ff8f6a"/><stop offset=".5" stop-color="#cf2c2c"/><stop offset="1" stop-color="#7a0f1c"/></radialGradient>
  <radialGradient id="pt7" cx=".36" cy=".3" r=".8"><stop offset="0" stop-color="#b48ad0"/><stop offset=".5" stop-color="#5e2f7c"/><stop offset="1" stop-color="#2f1248"/></radialGradient>
  <radialGradient id="pt8" cx=".38" cy=".3" r=".8"><stop offset="0" stop-color="#fff39a"/><stop offset=".55" stop-color="#e8c23a"/><stop offset="1" stop-color="#a87c14"/></radialGradient>
  <linearGradient id="pt9" x2="0" y2="1"><stop offset="0" stop-color="#8fae4e"/><stop offset="1" stop-color="#41692c"/></linearGradient>
  <linearGradient id="pt10" x2="0" y2="1"><stop offset="0" stop-color="#000" stop-opacity=".32"/><stop offset=".25" stop-color="#000" stop-opacity="0"/><stop offset="1" stop-color="#000" stop-opacity=".3"/></linearGradient><linearGradient id="pt11" x2="0" y2="1"><stop offset="0" stop-color="#3f140c" stop-opacity="0.4"/><stop offset=".12" stop-color="#3f140c" stop-opacity="0"/><stop offset=".42" stop-color="#3f140c" stop-opacity="0"/><stop offset=".56" stop-color="#3f140c" stop-opacity="0.3"/><stop offset=".85" stop-color="#3f140c" stop-opacity="0"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#pt1)"/>`;
  s+=`<rect width="540" height="960" fill="url(#pt11)"/>`;
  // тъканата — висящ пъстър тъкан плат зад трапезата
  const x0=54,x1=486,y0=80;
  s+=`<rect x="${x0+5}" y="${y0+4}" width="${x1-x0}" height="336" fill="#2a0c06" opacity=".35"/>`;
  const st=[[0,14,'#2a2136'],[14,10,'#e3a93a'],[24,54,'#a3201f'],[78,10,'#e3a93a'],[88,8,'#2a2136'],[96,60,'#1f5a4c'],[156,8,'#2a2136'],[164,10,'#e3a93a'],[174,54,'#a3201f'],[228,10,'#e3a93a'],[238,8,'#2a2136'],[246,60,'#1f5a4c'],[306,8,'#2a2136'],[314,22,'#e3a93a']];
  st.forEach(([y,h,c])=>s+=`<rect x="${x0}" y="${y0+y}" width="${x1-x0}" height="${h}" fill="${c}"/>`);
  const row=(y,rows,cs,cols)=>{const o={},mw=rows[0].length;for(let X=x0;X+mw*cs<=x1+1;X+=mw*cs)rows.forEach((q,j)=>[...q].forEach((k,i)=>{if(k!=='.')o[k]=(o[k]||'')+`M${X+i*cs} ${y+j*cs}h${cs}v${cs}h-${cs}z`;}));return Object.entries(o).map(([k,d])=>`<path d="${d}" fill="${cols[k]}"/>`).join('');};
  const dia=(y,a,b,c)=>{let d1='',d2='',d3='';for(let x=x0+27;x<x1;x+=54){d1+=`M${x-27} ${y}L${x} ${y-23}L${x+27} ${y}L${x} ${y+23}Z`;d2+=`M${x-17} ${y}L${x} ${y-14}L${x+17} ${y}L${x} ${y+14}Z`;d3+=`M${x-7} ${y}L${x} ${y-6}L${x+7} ${y}L${x} ${y+6}Z`;}return `<path d="${d1}" fill="${a}"/><path d="${d2}" fill="${b}"/><path d="${d3}" fill="${c}"/>`;};
  s+=dia(y0+51,'#f0e0bd','#2a2136','#e3a93a')+dia(y0+126,'#e3a93a','#a3201f','#f0e0bd')+dia(y0+201,'#f0e0bd','#1f5a4c','#e3a93a')+dia(y0+276,'#e3a93a','#a3201f','#f0e0bd');
  let wf='';for(let y=y0+4;y<y0+336;y+=4)wf+=`M${x0} ${y}H${x1}`;s+=`<path d="${wf}" stroke="#1c0a06" stroke-width=".900" opacity=".22"/><rect x="${x0}" y="${y0}" width="${x1-x0}" height="336" fill="url(#pt10)"/>`;
  s+=`<rect x="36" y="${y0-10}" width="468" height="11" rx="5.500" fill="#7a4a24"/><path d="M42 ${y0-7}H498" stroke="#d9a466" stroke-width="2.400" stroke-linecap="round" opacity=".7"/><circle cx="34" cy="${y0-4.500}" r="9" fill="#8f5a2c"/><circle cx="506" cy="${y0-4.500}" r="9" fill="#8f5a2c"/><circle cx="31.500" cy="${y0-7}" r="2.600" fill="#e9bd86"/><circle cx="503.500" cy="${y0-7}" r="2.600" fill="#e9bd86"/>`;
  // масата
  s+=`<path d="M0 404H540V560H0Z" fill="url(#pt4)" opacity="0"/><path d="M0 408H540V470H0Z" fill="url(#pt4)"/><path d="M0 408H540" stroke="#e59a5a" stroke-width="2.400" opacity=".7"/><path d="M0 470H540V476H0Z" fill="#2f0e07" opacity=".55"/><path d="M20 426H150M210 438H330M390 424H520M60 454H190M360 456H500" stroke="#3a1008" stroke-width="1.600" opacity=".4" stroke-linecap="round"/>`;
  // листа от лоза и дъб
  const lf=(x,y,l,w,a,c)=>`<path d="${leaf(l,w)}" fill="${c}" transform="translate(${x} ${y}) rotate(${a})"/><path d="M4 0H${l-6}" stroke="#fff0c0" stroke-width="1" opacity=".4" transform="translate(${x} ${y}) rotate(${a})"/>`;
  // тиквата
  s+=`<ellipse cx="96" cy="450" rx="86" ry="10" fill="#1c0604" opacity=".5"/><ellipse cx="50" cy="398" rx="34" ry="46" fill="url(#pt5)"/><ellipse cx="142" cy="398" rx="34" ry="46" fill="url(#pt5)"/><ellipse cx="68" cy="396" rx="34" ry="51" fill="url(#pt5)"/><ellipse cx="124" cy="396" rx="34" ry="51" fill="url(#pt5)"/><ellipse cx="96" cy="395" rx="30" ry="54" fill="url(#pt5)"/><path d="M72 350C62 380 62 416 74 442M120 350C130 380 130 416 118 442M46 362C36 384 36 416 48 436M146 362C156 384 156 416 144 436" stroke="#9a3e0c" stroke-width="2.200" fill="none" opacity=".55" stroke-linecap="round"/><path d="M84 366C80 382 80 400 84 416" stroke="#fff0b8" stroke-width="4" fill="none" opacity=".55" stroke-linecap="round"/><path d="M88 348C90 334 84 326 74 322L82 314C98 318 106 332 106 348Q97 353 88 348Z" fill="url(#pt9)"/>`;
  // хлябът
  const cx=270,cy=300,R=124;
  s+=`<ellipse cx="270" cy="428" rx="136" ry="12" fill="#1c0604" opacity=".5"/><circle cx="${cx}" cy="${cy+3}" r="${R}" fill="#7a3a10"/><circle cx="${cx}" cy="${cy}" r="${R}" fill="url(#pt2)"/>`;
  for(let i=0;i<30;i++){const a=i*12*D;s+=`<ellipse cx="${P(cx+(R-14)*Math.cos(a))}" cy="${P(cy+(R-14)*Math.sin(a))}" rx="14" ry="9.500" fill="${i%2?'#e9ae5e':'#d8954a'}" stroke="#96531a" stroke-width="1" transform="rotate(${i*12+48} ${P(cx+(R-14)*Math.cos(a))} ${P(cy+(R-14)*Math.sin(a))})"/>`;}
  s+=`<circle cx="${cx}" cy="${cy}" r="94" fill="url(#pt2)" stroke="#96531a" stroke-width="1.400"/>`;
  // класове и листа от тесто
  for(let i=0;i<28;i++){const a=i*360/28,q=84;s+=`<path d="${leaf(15,4.200)}" fill="#f3c583" stroke="#96531a" stroke-width=".900" transform="translate(${P(cx+q*Math.cos(a*D))} ${P(cy+q*Math.sin(a*D))}) rotate(${P(a+90+(i%2?26:-26))})"/>`;}
  s+=`<circle cx="${cx}" cy="${cy}" r="74" fill="url(#pt3)" stroke="#96531a" stroke-width="1.600"/><circle cx="${cx}" cy="${cy}" r="69" fill="none" stroke="#96531a" stroke-width="1.200" stroke-dasharray="1.500 5" stroke-linecap="round"/><path d="M168 250A116 116 0 0 1 226 192" stroke="#fff3cf" stroke-width="6" fill="none" opacity=".45" stroke-linecap="round"/>`;
  s+=initialSlot({x:cx,y:cy+17,size:94,fill:'#7a2410'})+dateSlot({x:cx,y:cy+44,size:8.800,spacing:1.700,fill:'#7a2410'});
  // грозде, ябълки, дюли
  s+=lf(388,372,54,17,-150,'#8f9a34')+lf(470,352,50,16,-40,'#c9621f')+lf(456,342,46,14,-100,'#7f8f2e');
  s+=`<path d="M440 366C444 350 452 342 464 338" stroke="#6b4220" stroke-width="5" fill="none" stroke-linecap="round"/>`;
  [4,5,5,4,3,2].forEach((n,j)=>{for(let i=0;i<n;i++){const x=P(440+(i-(n-1)/2)*17+(j%2)*1.500),y=P(366+j*13);s+=`<circle cx="${x}" cy="${y}" r="10" fill="url(#pt7)"/><circle cx="${P(x-3)}" cy="${P(y-3.500)}" r="2.300" fill="#f0e2ff" opacity=".7"/>`;}});
  const apple=(x,y,q,g)=>`<ellipse cx="${x}" cy="${y+q*.95}" rx="${P(q*1.050)}" ry="${P(q*.2)}" fill="#1c0604" opacity=".5"/><path d="M${x} ${P(y-q*.7)}C${P(x+q*.5)} ${P(y-q*1.150)} ${P(x+q*1.150)} ${P(y-q*.75)} ${P(x+q*1.050)} ${y}C${x+q} ${P(y+q*.75)} ${P(x+q*.45)} ${P(y+q*1.080)} ${x} ${P(y+q*.9)}C${P(x-q*.45)} ${P(y+q*1.080)} ${x-q} ${P(y+q*.75)} ${P(x-q*1.050)} ${y}C${P(x-q*1.150)} ${P(y-q*.75)} ${P(x-q*.5)} ${P(y-q*1.150)} ${x} ${P(y-q*.7)}Z" fill="url(#pt${g})"/><path d="M${x} ${P(y-q*.68)}Q${x+2} ${P(y-q*1.100)} ${P(x+q*.3)} ${P(y-q*1.300)}" stroke="#4a2812" stroke-width="3" fill="none" stroke-linecap="round"/><ellipse cx="${P(x-q*.45)}" cy="${P(y-q*.3)}" rx="${P(q*.16)}" ry="${P(q*.28)}" fill="#fff" opacity=".55" transform="rotate(24 ${P(x-q*.45)} ${P(y-q*.3)})"/>`;
  s+=apple(496,424,27,8)+apple(378,428,26,6)+apple(172,432,25,6)+lf(384,398,24,7,-24,'#8fae4e')+lf(180,402,22,7,-24,'#8fae4e');
  // орехи
  [[214,446],[236,450],[322,449]].forEach(([x,y])=>s+=`<ellipse cx="${x}" cy="${y+8}" rx="13" ry="3" fill="#1c0604" opacity=".45"/><path d="M${x-11} ${y}C${x-11} ${y-13} ${x+11} ${y-13} ${x+11} ${y}C${x+11} ${y+11} ${x-11} ${y+11} ${x-11} ${y}Z" fill="#b57a42"/><path d="M${x} ${y-10}V${y+8}M${x-7} ${y-5}q4 4 0 10M${x+7} ${y-5}q-4 4 0 10" stroke="#6b3c1a" stroke-width="1.500" fill="none"/>`);
  return s+grainRect(37,.15)+bands(["yyyyyyyyyyyy","r..rr..rr..r",".rr..rr..rr.","r..rr..rr..r","yyyyyyyyyyyy"],{y:'#e3a93a',r:'#f0e0bd'},4);
}
card({
  id: 'petkovden', art: artPetkovden, top: 492,
  colors: { ink: '#f8e6d2', title: '#fff2d8', accent: '#f6bd62', muted: '#e6c6a8', line: 'rgba(246,189,98,.38)', head: '#ffe2b0', seal: '#f6bd62', panel: 'rgba(30,5,0,.2)', leaf: '#6f2a14' },
  demo: { h: 'Честит<br>Петковден!', w: 'Нека трапезата ви е богата, домът — топъл, а света Петка да закриля семейството ви!', l: 'На 14 октомври почитаме св. Петка Търновска. От този ден започва времето на есенните семейни служби и курбани. Празнуват Петка, Петко, Пенка, Пенко.' },
});
