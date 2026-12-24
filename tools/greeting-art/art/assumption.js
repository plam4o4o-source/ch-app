function artBogo(){
  let s=`<defs>${grain(51)}<radialGradient id="as1" cx=".5" cy=".25" r=".8"><stop offset="0" stop-color="#4a7bd0"/><stop offset=".4" stop-color="#2450a6"/><stop offset="1" stop-color="#0d2058"/></radialGradient>
  <radialGradient id="as2"><stop offset="0" stop-color="#fff3c0" stop-opacity=".95"/><stop offset=".4" stop-color="#ffdf8c" stop-opacity=".45"/><stop offset="1" stop-color="#ffdf8c" stop-opacity="0"/></radialGradient>
  <linearGradient id="as3" x2="1"><stop offset="0" stop-color="#12296b"/><stop offset=".3" stop-color="#2f62c2"/><stop offset=".55" stop-color="#1b3f92"/><stop offset=".8" stop-color="#3a72d2"/><stop offset="1" stop-color="#18378a"/></linearGradient>
  <linearGradient id="as4" x2="0" y2="1"><stop offset="0" stop-color="#fff0b8"/><stop offset=".5" stop-color="#e9bb4f"/><stop offset="1" stop-color="#b47c1f"/></linearGradient>
  <radialGradient id="as5" cx=".42" cy=".28" r=".85"><stop offset="0" stop-color="#fbdc9c"/><stop offset=".45" stop-color="#e0a352"/><stop offset=".85" stop-color="#ad6a28"/><stop offset="1" stop-color="#7c4415"/></radialGradient>
  <radialGradient id="as6" cx=".34" cy=".3" r=".8"><stop offset="0" stop-color="#a58be0"/><stop offset=".45" stop-color="#5a3a9c"/><stop offset="1" stop-color="#24124f"/></radialGradient>
  <radialGradient id="as7" cx=".34" cy=".3" r=".8"><stop offset="0" stop-color="#fdf6b8"/><stop offset=".5" stop-color="#cfd35c"/><stop offset="1" stop-color="#7d9430"/></radialGradient>
  <linearGradient id="as8" x2="1"><stop offset="0" stop-color="#fffbe9"/><stop offset=".5" stop-color="#f5e3b4"/><stop offset="1" stop-color="#cfae6c"/></linearGradient>
  <linearGradient id="as9" x2="0" y2="1"><stop offset="0" stop-color="#ffffff"/><stop offset="1" stop-color="#cfd9ee"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#as1)"/><circle cx="270" cy="216" r="235" fill="url(#as2)"/>`;
  
  // нимб от светлина и звезди
  for(let i=3;i<34;i++)s+=`<path d="M0 -${i%2?104:100}L${i%2?-2.4:-3.6} -122L0 -${i%2?140:158}L${i%2?2.4:3.6} -122Z" fill="url(#as4)" opacity=".85" transform="translate(270 212) rotate(${i*10})"/>`;
  s+=`<circle cx="270" cy="212" r="96" fill="none" stroke="url(#as4)" stroke-width="3"/><circle cx="270" cy="212" r="88" fill="none" stroke="#ffe9a8" stroke-width="1.200" stroke-dasharray="2 5"/>`;
  s+=`<rect width="540" height="74" fill="#0d2058" opacity=".45"/>`;
  // синьото покривало, отворено като завеса
  const side=f=>`<g transform="translate(${f>0?0:540} 0) scale(${f} 1)"><path d="M0 74H252C236 112 196 146 150 170C112 192 96 250 104 320C108 372 96 420 84 470H0Z" fill="#081540" opacity=".35" transform="translate(9 8)"/><path d="M0 74H252C236 112 196 146 150 170C112 192 96 250 104 320C108 372 96 420 84 470H0Z" fill="url(#as3)"/>
   <path d="M210 74C190 112 140 134 104 160C70 188 62 250 70 320C74 372 64 420 56 470M150 74C130 110 90 132 60 160C34 190 30 250 36 330C38 380 32 430 28 470M84 74C70 104 44 122 20 146" fill="none" stroke="#0c1f5c" stroke-width="9" opacity=".45" stroke-linecap="round"/><path d="M226 74C204 114 152 136 116 164C84 190 74 250 82 320M166 74C146 110 104 132 72 160C46 190 42 250 48 330C50 370 46 400 44 440M100 74C84 106 54 124 28 148" fill="none" stroke="#8fb6f2" stroke-width="2.400" opacity=".5" stroke-linecap="round"/>
   <path d="M252 74C236 112 196 146 150 170C112 192 96 250 104 320C108 372 96 420 84 470" fill="none" stroke="#7d5412" stroke-width="13"/><path d="M252 74C236 112 196 146 150 170C112 192 96 250 104 320C108 372 96 420 84 470" fill="none" stroke="url(#as4)" stroke-width="10"/><path d="M252 74C236 112 196 146 150 170C112 192 96 250 104 320C108 372 96 420 84 470" fill="none" stroke="#b8402f" stroke-width="3.400" stroke-dasharray=".1 9" stroke-linecap="round"/></g>`;
  s+=side(1)+side(-1);
  s+=`<path d="M-10 66H550V80H-10Z" fill="url(#as4)"/><path d="M0 80H540" stroke="#7d5412" stroke-width="1.600"/>`;
  const st8=(x,y,q)=>`<g transform="translate(${x} ${y}) scale(${q})"><path d="${star(0,0,22,6.500,8)}" fill="url(#as4)"/><path d="${star(0,0,30,5,4)}" fill="url(#as4)"/><circle r="6" fill="#1b3f92" stroke="#fff0b8" stroke-width="1.600"/><circle r="2.200" fill="#fff0b8"/></g>`;
  s+=st8(62,232,.8)+st8(478,232,.8);
  // масата
  s+=`<path d="M0 424C130 410 410 410 540 424V492H0Z" fill="url(#as9)"/><path d="M0 440C130 426 410 426 540 440M0 480C130 466 410 466 540 480" stroke="#2450a6" stroke-width="2.600" fill="none"/>`;
  for(let i=0;i<18;i++){const x=15+i*30,y=462-13*(1-((x-270)/270)**2)+1;s+=`<path d="M${x} ${P(y-10)}L${x+9} ${P(y)}L${x} ${P(y+10)}L${x-9} ${P(y)}Z" fill="${i%2?'#2450a6':'#c99327'}"/><path d="M${x} ${P(y-4)}L${x+3.5} ${P(y)}L${x} ${P(y+4)}L${x-3.5} ${P(y)}Z" fill="#fff"/><circle cx="${x+15}" cy="${P(y)}" r="2" fill="#2450a6"/>`;}
  // житни класове зад хляба
  const ear=(x,y,a,q)=>{let g='';for(let k=0;k<6;k++)[-1,1].forEach(d=>g+=`M0 ${-60-k*9}C${d*10} ${-61-k*9} ${d*12} ${-71-k*9} ${d*5} ${-78-k*9}C${-d} ${-72-k*9} 0 ${-66-k*9} 0 ${-60-k*9}Z`);return `<g transform="translate(${x} ${y}) rotate(${a}) scale(${q})"><path d="M0 0V-64" stroke="#b47c1f" stroke-width="3.400"/><path d="M5 -80L13 -106M-5 -80L-13 -106M5 -98L13 -124M-5 -98L-13 -124M0 -120V-146" stroke="#ffe9a8" stroke-width="1.400" opacity=".9"/><path d="${g}M0 -113C-6 -119 -4 -128 0 -132C4 -128 6 -119 0 -113Z" fill="url(#as4)" stroke="#8a5a14" stroke-width="1"/></g>`;};
  s+=ear(210,372,-58,.98)+ear(216,366,-40,1)+ear(228,360,-23,.98)+ear(330,372,58,.98)+ear(324,366,40,1)+ear(312,360,23,.98);
  // хлябът
  s+=`<ellipse cx="270" cy="428" rx="146" ry="16" fill="#1a2550" opacity=".35"/><path d="M130 374C128 412 170 434 270 434C370 434 412 412 410 374C408 330 350 306 270 306C190 306 132 330 130 374Z" fill="url(#as5)"/>`;
  s+=`<ellipse cx="270" cy="362" rx="108" ry="42" fill="#f0bf74" opacity=".55"/><ellipse cx="270" cy="362" rx="108" ry="42" fill="none" stroke="#9a5f24" stroke-width="1.800" opacity=".7"/>`;
  for(let i=0;i<28;i++){const a=i*360/28*D,x=270+121*Math.cos(a),y=364+50*Math.sin(a);s+=`<ellipse cx="${P(x)}" cy="${P(y)}" rx="13.500" ry="10" fill="${Math.sin(a)>.2?'#e9b262':'#dda052'}" stroke="#9a5f24" stroke-width="1.200" transform="rotate(${P(Math.cos(a)*20)} ${P(x)} ${P(y)})"/><path d="M${P(x-6)} ${P(y-4)}q6 -4 11 0" stroke="#fff0c4" stroke-width="1.800" fill="none" stroke-linecap="round" opacity=".7"/>`;}
  s+=`<path d="M176 356C210 350 330 350 364 356V368C330 374 210 374 176 368ZM262 324H278C282 340 282 384 278 401H262C258 384 258 340 262 324Z" fill="#d9974a" stroke="#9a5f24" stroke-width="1.400"/><path d="M182 359C214 354 326 354 358 359M266 328C263 345 263 380 266 397" stroke="#ffe7b4" stroke-width="2.200" fill="none" opacity=".8" stroke-linecap="round"/>`;
  [[214,342],[326,342],[214,384],[326,384]].forEach(([x,y])=>{for(let k=0;k<6;k++){const b=k*60*D;s+=`<ellipse cx="${P(x+10*Math.cos(b))}" cy="${P(y+5.500*Math.sin(b))}" rx="6" ry="4" fill="#f6d293" stroke="#9a5f24" stroke-width=".9"/>`;}s+=`<ellipse cx="${x}" cy="${y}" rx="4.600" ry="3" fill="#c98b45" stroke="#9a5f24" stroke-width=".8"/>`;});
  // свещта
  s+=`<circle cx="270" cy="192" r="86" fill="url(#as2)"/><ellipse cx="270" cy="360" rx="14" ry="5.500" fill="#8a5220" opacity=".6"/><path d="M260 226Q270 221 280 226V360Q270 365 260 360Z" fill="url(#as8)"/><path d="M260 226C262 236 258 246 262 254C265 262 260 270 264 274C268 268 264 250 268 238Z" fill="#fffdf2"/><path d="M270 225V214" stroke="#4a2812" stroke-width="2.400" stroke-linecap="round"/><path d="M270 158C286 182 290 200 270 218C250 200 254 182 270 158Z" fill="#ffc23f"/><path d="M270 180C278 194 279 206 270 215C261 206 262 194 270 180Z" fill="#fffbe0"/>`;
  // гроздето
  const bunch=(x,y,g,f,hl)=>{let o=`<g transform="translate(${x} ${y}) scale(${f} 1)">`;const pts=[];const rows=[[-44,-8,5],[-52,6,6],[-46,20,5],[-38,34,4],[-26,46,3],[-10,56,2]];rows.forEach(([x0,yy,n],j)=>{for(let i=0;i<n;i++)pts.push([x0+i*18+(j%2)*3,yy+((i*7+j*3)%5)-2]);});
    o+=`<path d="M-6 -16C-6 -32 4 -40 14 -44" stroke="#6b4a22" stroke-width="5" fill="none" stroke-linecap="round"/>`;pts.forEach(([a,b])=>o+=`<circle cx="${P(a)}" cy="${P(b)}" r="11.200" fill="url(#${g})"/>`);pts.forEach(([a,b])=>o+=`<ellipse cx="${P(a-3.5)}" cy="${P(b-4)}" rx="2.800" ry="2" fill="${hl}" opacity=".8"/>`);return o+`</g>`;};
  const vine=(x,y,a,q)=>`<g transform="translate(${x} ${y}) rotate(${a}) scale(${q})"><path d="M0 6C-8 0 -20 4 -28 -4C-24 -10 -28 -18 -36 -20C-30 -28 -20 -26 -16 -34C-10 -32 -6 -40 0 -50C6 -40 10 -32 16 -34C20 -26 30 -28 36 -20C28 -18 24 -10 28 -4C20 4 8 0 0 6Z" fill="#4f9a48"/><path d="M0 6C-8 0 -20 4 -28 -4C-24 -10 -28 -18 -36 -20C-30 -28 -20 -26 -16 -34C-10 -32 -6 -40 0 -50Z" fill="#2f7540" opacity=".6"/><path d="M0 6V-42M0 0L-26 -18M0 0L26 -18M0 -8L-13 -28M0 -8L13 -28" stroke="#d3ecb0" stroke-width="1.500" fill="none" opacity=".8"/></g>`;
  s+=`<ellipse cx="106" cy="450" rx="66" ry="9" fill="#1a2550" opacity=".3"/><ellipse cx="434" cy="450" rx="66" ry="9" fill="#1a2550" opacity=".3"/>`;
  s+=vine(74,376,-46,.95)+vine(140,374,40,.8)+bunch(106,390,'as6',1,'#e9defc')+vine(466,376,46,.95)+vine(400,374,-40,.8)+bunch(434,390,'as7',-1,'#ffffff');
  return s+grainRect(51)+bands(["......a.....","..a...a...a.","...a.aba.a..","..aaab.baaa.","...a.aba.a..","..a...a...a.","......a....."],{a:'#e9bb4f',b:'#dce8ff'});
}
card({
  id: 'assumption', art: artBogo, top: 504,
  colors: { ink: '#e6edfb', title: '#fff6df', accent: '#f3ca68', muted: '#c3d1ee', line: 'rgba(243,202,104,.4)', head: '#ffe9ae', seal: '#e9bb4f', panel: 'rgba(0,0,0,.14)', leaf: '#12296b' },
  demo: { h: 'Честита Голяма<br>Богородица!', w: 'Нека Божията майка пази дома ви, а хлябът и гроздето никога да не свършват на трапезата ви!', l: 'На 15 август в храма се освещават обредни хлябове и първото грозде и се раздават за здраве.' },
});
